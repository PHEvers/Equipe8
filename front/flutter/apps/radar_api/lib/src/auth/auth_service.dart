import 'package:radar_core/radar_core.dart';

import '../config.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';
import '../util/ids.dart';
import 'mailer.dart';
import 'password_hasher.dart';
import 'throttle.dart';
import 'token_service.dart';

/// Resultado de um login: os dois tokens e os dados da pessoa.
class AuthResult {
  AuthResult({
    required this.user,
    required this.accessToken,
    required this.refreshToken,
    required this.expiresIn,
  });

  final DocMap user;
  final String accessToken;
  final String refreshToken;
  final int expiresIn;

  Map<String, Object?> toJson() => {
        'user': user,
        'accessToken': accessToken,
        'refreshToken': refreshToken,
        'expiresIn': expiresIn,
      };
}

/// Quem está fazendo a requisição (já autenticado).
class Principal {
  Principal({required this.user, required this.sessionId});

  final DocMap user;
  final String sessionId;

  String get id => user.id;
  UserRole get role => roleOf(user);
}

/// Regras de autenticação: senha, sessões, recuperação por código, convites.
class AuthService {
  AuthService({
    required this.db,
    required this.config,
    required this.hasher,
    required this.tokens,
    required this.mailer,
    this.clock = const Clock(),
    LoginThrottle? loginThrottle,
    ResendThrottle? resendThrottle,
  })  : loginThrottle = loginThrottle ?? LoginThrottle(clock: clock),
        resendThrottle = resendThrottle ?? ResendThrottle(clock: clock);

  final Db db;
  final AppConfig config;
  final PasswordHasher hasher;
  final TokenService tokens;
  final Mailer mailer;
  final Clock clock;
  final LoginThrottle loginThrottle;
  final ResendThrottle resendThrottle;

  static const Duration codeTtl = Duration(minutes: 15);
  static const Duration resetTokenTtl = Duration(minutes: 10);
  static const Duration inviteTtl = Duration(days: 7);
  static const int maxCodeAttempts = 5;

  // ------------------------------------------------------------ busca
  DocMap? findByLogin(String login) {
    final key = login.trim().toLowerCase();
    return db.users.firstWhere(
      (u) => u.str('username') == key || u.str('email') == key,
    );
  }

  DocMap? findByEmail(String email) {
    final key = email.trim().toLowerCase();
    return db.users.firstWhere((u) => u.str('email') == key);
  }

  // ------------------------------------------------------------ login
  Future<AuthResult> login({
    required String login,
    required String password,
    String? userAgent,
  }) async {
    final key = login.trim().toLowerCase();
    if (key.isEmpty || password.isEmpty) {
      throw ApiError.unprocessable('Informe usuário e senha.', 'missing_credentials');
    }
    if (password.length > PasswordHasher.maxLength) {
      throw ApiError(401, 'invalid_credentials', 'Usuário ou senha incorretos.');
    }

    final locked = loginThrottle.lockedFor(key);
    if (locked != null) throw _lockedError(locked);

    final user = findByLogin(key);
    final hash = user?.strOrNull('passwordHash');
    bool ok = false;
    if (user != null && hash != null && user.flag('active', true)) {
      ok = hasher.verify(password, hash);
    } else {
      hasher.verifyDummy(password);
    }

    if (!ok) {
      final left = loginThrottle.fail(key);
      if (left <= 0) throw _lockedError(loginThrottle.lockedFor(key) ?? const Duration(minutes: 15));
      final word = left == 1 ? 'Resta 1 tentativa' : 'Restam $left tentativas';
      throw ApiError(
        401,
        'invalid_credentials',
        'Usuário ou senha incorretos. $word.',
        {'attemptsLeft': left},
      );
    }

    loginThrottle.reset(key);
    return startSession(user!, userAgent: userAgent);
  }

  ApiError _lockedError(Duration left) {
    final minutes = (left.inSeconds / 60).ceil();
    return ApiError(
      423,
      'locked',
      'Muitas tentativas. Tente de novo em $minutes min ou recupere a senha.',
      {'retryAfterSeconds': left.inSeconds},
    );
  }

  // ----------------------------------------------------------- sessão
  Future<AuthResult> startSession(DocMap user, {String? userAgent}) async {
    final now = clock.now();
    final refresh = randomToken();
    final session = <String, Object?>{
      'id': newId('s_'),
      'userId': user.id,
      'tokenHash': sha256Hex(refresh),
      'prevTokenHash': null,
      'createdAt': isoUtc(now),
      'lastUsedAt': isoUtc(now),
      'expiresAt': isoUtc(now.add(config.refreshTtl)),
      'device': deviceLabel(userAgent),
    };
    await db.sessions.put(session);
    user['lastAccessAt'] = isoUtc(now);
    await db.users.put(user);
    return _result(user, session.id, refresh);
  }

  AuthResult _result(DocMap user, String sessionId, String refresh) {
    return AuthResult(
      user: publicUser(db, user),
      accessToken: tokens.issue(
        userId: user.id,
        sessionId: sessionId,
        role: user.str('role'),
      ),
      refreshToken: refresh,
      expiresIn: tokens.ttl.inSeconds,
    );
  }

  /// Troca o refresh token por um novo par. O antigo deixa de valer; se ele
  /// for usado de novo, a sessão inteira é derrubada (indício de roubo).
  Future<AuthResult> refresh(String refreshToken) async {
    final hash = sha256Hex(refreshToken);
    final session = db.sessions.firstWhere((s) => s.str('tokenHash') == hash);
    if (session == null) {
      final reused = db.sessions.firstWhere((s) => s.strOrNull('prevTokenHash') == hash);
      if (reused != null) await db.sessions.remove(reused.id);
      throw _sessionExpired();
    }
    final now = clock.now();
    final expires = parseIso(session['expiresAt']);
    if (expires == null || !expires.isAfter(now)) {
      await db.sessions.remove(session.id);
      throw _sessionExpired();
    }
    final user = db.users.byId(session.str('userId'));
    if (user == null || !user.flag('active', true)) {
      await db.sessions.remove(session.id);
      throw _sessionExpired();
    }
    final next = randomToken();
    session['prevTokenHash'] = hash;
    session['tokenHash'] = sha256Hex(next);
    session['lastUsedAt'] = isoUtc(now);
    session['expiresAt'] = isoUtc(now.add(config.refreshTtl));
    await db.sessions.put(session);
    return _result(user, session.id, next);
  }

  ApiError _sessionExpired() =>
      ApiError(401, 'session_expired', 'Sua sessão expirou. Entre de novo.');

  /// Valida o token de acesso e confere sessão e usuário no banco.
  Principal? authenticate(String? bearer) {
    if (bearer == null) return null;
    final claims = tokens.verify(bearer);
    if (claims == null) return null;
    final session = db.sessions.byId(claims.sessionId);
    if (session == null || session.str('userId') != claims.userId) return null;
    final user = db.users.byId(claims.userId);
    if (user == null || !user.flag('active', true)) return null;
    return Principal(user: user, sessionId: session.id);
  }

  Future<void> logout(String sessionId) => db.sessions.remove(sessionId);

  Future<void> revokeAllSessions(String userId, {String? except}) async {
    final ids = [
      for (final s in db.sessions.all)
        if (s.str('userId') == userId && s.id != except) s.id,
    ];
    for (final id in ids) {
      await db.sessions.remove(id);
    }
  }

  List<DocMap> sessionsOf(String userId, String currentId) {
    final list = [
      for (final s in db.sessions.all)
        if (s.str('userId') == userId)
          <String, Object?>{
            'id': s.id,
            'device': s.str('device'),
            'lastUsedAt': s.str('lastUsedAt'),
            'createdAt': s.str('createdAt'),
            'current': s.id == currentId,
          },
    ];
    list.sort((a, b) => b.str('lastUsedAt').compareTo(a.str('lastUsedAt')));
    return list;
  }

  /// Nome amigável do aparelho a partir do User-Agent (ex.: "Chrome · Windows").
  static String deviceLabel(String? ua) {
    final s = (ua ?? '').toLowerCase();
    final browser = s.contains('edg/')
        ? 'Edge'
        : s.contains('chrome') || s.contains('crios')
            ? 'Chrome'
            : s.contains('firefox')
                ? 'Firefox'
                : s.contains('safari')
                    ? 'Safari'
                    : s.contains('dart')
                        ? 'App Radar'
                        : 'Navegador';
    final os = s.contains('windows')
        ? 'Windows'
        : s.contains('iphone') || s.contains('ipad')
            ? 'iOS'
            : s.contains('android')
                ? 'Android'
                : s.contains('mac os')
                    ? 'macOS'
                    : s.contains('linux')
                        ? 'Linux'
                        : '';
    return os.isEmpty ? browser : '$browser · $os';
  }

  // ------------------------------------------------- recuperar senha
  /// Pede um código de 6 dígitos. Sempre responde igual, exista ou não a
  /// conta, para não revelar quem está cadastrado.
  Future<int> requestReset(String email) async {
    final key = email.trim().toLowerCase();
    if (!isValidEmail(key)) {
      throw ApiError.unprocessable('Informe um e-mail válido.', 'invalid_email');
    }
    final wait = resendThrottle.remainingSeconds(key);
    if (wait > 0) {
      throw ApiError(429, 'resend_wait', 'Aguarde ${wait}s para pedir outro código.',
          {'retryAfterSeconds': wait});
    }
    resendThrottle.mark(key);

    final user = findByEmail(key);
    if (user != null && user.flag('active', true)) {
      final code = randomCode6();
      await db.resetCodes.put(<String, Object?>{
        'id': user.id,
        'codeHash': _codeHash(user.id, code),
        'expiresAt': isoUtc(clock.now().add(codeTtl)),
        'attempts': 0,
        'sentAt': isoUtc(clock.now()),
      });
      await mailer.send(
        to: key,
        subject: 'Seu código de recuperação do Radar',
        text: 'Olá, ${user.str('name')}.\n\n'
            'Seu código para criar uma nova senha é $code.\n'
            'Ele vale por 15 minutos. Se não foi você, ignore este e-mail.\n',
      );
    }
    return resendThrottle.wait.inSeconds;
  }

  String _codeHash(String userId, String code) =>
      hmacSha256Hex(config.jwtSecret, 'reset:$userId:$code');

  /// Confere o código e devolve um token de uso único para trocar a senha.
  Future<String> verifyCode(String email, String code) async {
    final user = findByEmail(email);
    final record = user == null ? null : db.resetCodes.byId(user.id);
    if (user == null || record == null) {
      throw ApiError(400, 'invalid_code', 'Código incorreto. Confira e tente de novo.');
    }
    final expires = parseIso(record['expiresAt']);
    if (expires == null || !expires.isAfter(clock.now())) {
      await db.resetCodes.remove(record.id);
      throw ApiError(410, 'code_expired', 'Código expirado. Peça um novo.');
    }
    final good = constantTimeEquals(record.str('codeHash'), _codeHash(user.id, code.trim()));
    if (!good) {
      final attempts = record.integer('attempts') + 1;
      if (attempts >= maxCodeAttempts) {
        await db.resetCodes.remove(record.id);
        throw ApiError(410, 'code_expired', 'Muitas tentativas. Peça um novo código.');
      }
      record['attempts'] = attempts;
      await db.resetCodes.put(record);
      throw ApiError(400, 'invalid_code', 'Código incorreto. Confira e tente de novo.',
          {'attemptsLeft': maxCodeAttempts - attempts});
    }
    await db.resetCodes.remove(record.id);
    final token = randomToken();
    await db.resetTokens.put(<String, Object?>{
      'id': sha256Hex(token),
      'userId': user.id,
      'expiresAt': isoUtc(clock.now().add(resetTokenTtl)),
    });
    return token;
  }

  /// Valida a senha pela política do Radar e contra as últimas 3.
  void checkNewPassword(String password, {DocMap? user}) {
    if (password.length > PasswordHasher.maxLength) {
      throw ApiError.unprocessable(
          'A senha pode ter no máximo ${PasswordHasher.maxLength} caracteres.', 'password_too_long');
    }
    final check = PasswordPolicy.check(password);
    if (!check.isValid) {
      throw ApiError.unprocessable(
          'A senha precisa de 8 caracteres, uma letra maiúscula, um número e um caractere especial.',
          'weak_password');
    }
    if (user != null) {
      for (final h in user.strings('passwordHistory')) {
        if (hasher.verify(password, h)) {
          throw ApiError.unprocessable(
              'Ela precisa ser diferente das últimas 3 senhas.', 'password_reused');
        }
      }
    }
  }

  Future<void> resetPassword(String resetToken, String password) async {
    final record = db.resetTokens.byId(sha256Hex(resetToken));
    final expires = parseIso(record?['expiresAt']);
    if (record == null || expires == null || !expires.isAfter(clock.now())) {
      if (record != null) await db.resetTokens.remove(record.id);
      throw ApiError(410, 'code_expired', 'Esta etapa expirou. Peça um novo código.');
    }
    final user = db.users.byId(record.str('userId'));
    if (user == null) throw ApiError(410, 'code_expired', 'Esta etapa expirou. Peça um novo código.');
    checkNewPassword(password, user: user);
    await _setPassword(user, password);
    await db.resetTokens.remove(record.id);
    await revokeAllSessions(user.id);
    loginThrottle.reset(user.str('username'));
    loginThrottle.reset(user.str('email'));
  }

  Future<void> _setPassword(DocMap user, String password) async {
    final hash = hasher.hash(password);
    user['passwordHash'] = hash;
    user['passwordHistory'] = <String>[hash, ...user.strings('passwordHistory')].take(3).toList();
    user['passwordChangedAt'] = isoUtc(clock.now());
    await db.users.put(user);
  }

  /// Troca de senha dentro do perfil (pede a atual).
  Future<void> changePassword(Principal p, String current, String next) async {
    final hash = p.user.strOrNull('passwordHash');
    if (hash == null || !hasher.verify(current, hash)) {
      throw ApiError.unprocessable('A senha atual está incorreta.', 'wrong_password');
    }
    checkNewPassword(next, user: p.user);
    await _setPassword(p.user, next);
    await revokeAllSessions(p.id, except: p.sessionId);
  }

  // ------------------------------------------------------ convites
  Future<Map<String, Object?>> invite({
    required Principal by,
    required List<String> emails,
    required UserRole role,
    required List<String> unitIds,
  }) async {
    final access = Permissions.of(by.role, Feature.people);
    if (!access.canWrite) throw ApiError.forbidden();
    if (access == Access.scoped) {
      if (role == UserRole.diretoria) throw ApiError.forbidden('Só a diretoria convida diretoria.');
      final mine = by.user.strings('unitIds').toSet();
      if (unitIds.isEmpty || !unitIds.every(mine.contains)) {
        throw ApiError.forbidden('Você só pode convidar para as unidades que coordena.');
      }
    }
    for (final id in unitIds) {
      if (db.units.byId(id) == null) throw ApiError.unprocessable('Unidade inválida.', 'invalid_unit');
    }
    if (emails.isEmpty) throw ApiError.unprocessable('Informe ao menos um e-mail.', 'missing_emails');
    if (emails.length > 50) throw ApiError.unprocessable('Convide até 50 pessoas por vez.', 'too_many');

    final sent = <String>[];
    final skipped = <Map<String, Object?>>[];
    final base = config.appUrl.endsWith('/')
        ? config.appUrl.substring(0, config.appUrl.length - 1)
        : config.appUrl;
    for (final raw in emails.map((e) => e.trim().toLowerCase()).toSet()) {
      if (!isValidEmail(raw)) {
        skipped.add({'email': raw, 'reason': 'E-mail inválido'});
        continue;
      }
      if (findByEmail(raw) != null) {
        skipped.add({'email': raw, 'reason': 'Já tem acesso'});
        continue;
      }
      final token = randomToken();
      await db.invites.put(<String, Object?>{
        'id': sha256Hex(token),
        'email': raw,
        'role': role.name,
        'unitIds': unitIds,
        'invitedBy': by.id,
        'createdAt': isoUtc(clock.now()),
        'expiresAt': isoUtc(clock.now().add(inviteTtl)),
      });
      await mailer.send(
        to: raw,
        subject: 'Você foi convidado para o Radar',
        text: '${by.user.str('name')} convidou você para o Radar como ${role.label}.\n\n'
            'Crie seu acesso por este link (vale por 7 dias):\n'
            '$base/#/primeiro-acesso?token=$token\n',
      );
      sent.add(raw);
    }
    final counters = by.user.sub('gamification').sub('counters');
    counters['invited'] = (counters['invited'] is num ? (counters['invited']! as num).toInt() : 0) + sent.length;
    await db.users.put(by.user);
    return {'sent': sent, 'skipped': skipped};
  }

  DocMap _validInvite(String token) {
    final invite = db.invites.byId(sha256Hex(token));
    final expires = parseIso(invite?['expiresAt']);
    if (invite == null || expires == null || !expires.isAfter(clock.now())) {
      throw ApiError(410, 'invite_expired', 'Este convite expirou. Peça um novo a quem convidou.');
    }
    return invite;
  }

  Map<String, Object?> inviteInfo(String token) {
    final invite = _validInvite(token);
    final role = UserRole.tryParse(invite.str('role')) ?? UserRole.desenvolvedor;
    return {
      'email': invite.str('email'),
      'role': role.name,
      'roleLabel': role.label,
      'unitNames': [
        for (final id in invite.strings('unitIds'))
          if (db.units.byId(id) != null) db.units.byId(id)!.str('name'),
      ],
    };
  }

  Future<AuthResult> acceptInvite({
    required String token,
    required String name,
    required String username,
    required String password,
    String? userAgent,
  }) async {
    final invite = _validInvite(token);
    final user = await _createLocalUser(
      name: name,
      username: username,
      email: invite.str('email'),
      password: password,
      role: UserRole.tryParse(invite.str('role')) ?? UserRole.desenvolvedor,
      unitIds: invite.strings('unitIds'),
    );
    await db.invites.remove(invite.id);
    return startSession(user, userAgent: userAgent);
  }

  /// Cadastro aberto (só se ALLOW_OPEN_SIGNUP=true). Entra sem unidades e
  /// como desenvolvedor (o menor acesso); a diretoria ajusta depois.
  ///
  /// O telefone é obrigatório (formato brasileiro) e é guardado normalizado
  /// como `+55DDDNUMERO`.
  Future<AuthResult> register({
    required String name,
    required String username,
    required String email,
    required String password,
    required String? phone,
    String? userAgent,
  }) async {
    if (!config.allowOpenSignup) {
      throw ApiError.forbidden('O cadastro é só por convite. Peça acesso à diretoria.');
    }
    final user = await _createLocalUser(
      name: name,
      username: username,
      email: email,
      password: password,
      role: UserRole.desenvolvedor,
      unitIds: const [],
      phone: phone,
      requirePhone: true,
    );
    return startSession(user, userAgent: userAgent);
  }

  Future<DocMap> _createLocalUser({
    required String name,
    required String username,
    required String email,
    required String password,
    required UserRole role,
    required List<String> unitIds,
    String? phone,
    bool requirePhone = false,
  }) async {
    final cleanName = name.trim();
    if (cleanName.length < 2) throw ApiError.unprocessable('Informe seu nome.', 'invalid_name');
    final handle = username.trim().toLowerCase();
    if (!isValidUsername(handle)) {
      throw ApiError.unprocessable(
          'Use de 3 a 30 letras minúsculas, números, ponto, hífen ou sublinhado.', 'invalid_username');
    }
    if (!isValidEmail(email)) throw ApiError.unprocessable('Informe um e-mail válido.', 'invalid_email');
    String? cleanPhone;
    if (requirePhone || (phone != null && phone.trim().isNotEmpty)) {
      cleanPhone = parsePhone(phone);
    }
    if (findByLogin(handle) != null) {
      throw ApiError(409, 'username_taken', 'Este usuário já está em uso.');
    }
    if (findByEmail(email) != null) {
      throw ApiError(409, 'email_taken', 'Este e-mail já tem acesso.');
    }
    checkNewPassword(password);
    final user = newUserDoc(
      name: cleanName,
      username: handle,
      email: email,
      role: role,
      unitIds: unitIds,
      passwordHash: hasher.hash(password),
      phone: cleanPhone,
      now: clock.now(),
    );
    await db.users.put(user);
    return user;
  }

  /// Valida e normaliza um telefone brasileiro (422 `invalid_phone`).
  static String parsePhone(String? phone) {
    final normalized = phone == null ? null : normalizeBrPhone(phone);
    if (normalized == null) {
      throw ApiError.unprocessable(
          'Informe um telefone válido com DDD, ex.: (47) 99999-0000.', 'invalid_phone');
    }
    return normalized;
  }

  // ------------------------------------------------- troca social
  /// Cria um código de uso único (2 min) que o app troca por tokens.
  Future<String> createExchangeCode(DocMap user) async {
    final code = randomToken();
    await db.oauthCodes.put(<String, Object?>{
      'id': sha256Hex(code),
      'userId': user.id,
      'expiresAt': isoUtc(clock.now().add(const Duration(minutes: 2))),
    });
    return code;
  }

  Future<AuthResult> exchange(String code, {String? userAgent}) async {
    final record = db.oauthCodes.byId(sha256Hex(code));
    if (record == null) throw ApiError(400, 'invalid_code', 'Código de login inválido ou já usado.');
    await db.oauthCodes.remove(record.id);
    final expires = parseIso(record['expiresAt']);
    final user = db.users.byId(record.str('userId'));
    if (expires == null || !expires.isAfter(clock.now()) || user == null || !user.flag('active', true)) {
      throw ApiError(400, 'invalid_code', 'Código de login inválido ou já usado.');
    }
    return startSession(user, userAgent: userAgent);
  }
}
