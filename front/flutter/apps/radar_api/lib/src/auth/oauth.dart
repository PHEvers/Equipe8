import 'dart:convert';

import 'package:crypto/crypto.dart';
import 'package:dart_jsonwebtoken/dart_jsonwebtoken.dart';
import 'package:http/http.dart' as http;
import 'package:radar_core/radar_core.dart';

import '../config.dart';
import '../domain/users.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/http.dart';
import '../util/ids.dart';
import 'auth_service.dart';
import 'token_service.dart';

enum SocialProvider {
  google,
  apple,
  microsoft,
  cognito;

  /// Nome para mostrar nas telas.
  String get label => switch (this) {
        SocialProvider.google => 'Google',
        SocialProvider.apple => 'Apple',
        SocialProvider.microsoft => 'Microsoft',
        SocialProvider.cognito => 'AWS Cognito',
      };

  static SocialProvider? tryParse(String? v) {
    for (final p in values) {
      if (p.name == v) return p;
    }
    return null;
  }
}

/// Login com Google, Apple e Microsoft feito NO SERVIDOR (fluxo
/// "authorization code").
///
/// O app só abre a URL de início e, no fim, recebe um código de uso único.
/// Os segredos (client_secret do Google/Microsoft e a chave privada da Apple)
/// nunca saem daqui.
///
/// Modo de teste (SOCIAL_MOCK=true, nunca em produção): um provedor sem
/// credenciais reais abre uma página local da própria API que pede nome e
/// e-mail, e o resto do caminho (state, callback, criação/vínculo da conta,
/// código de troca) é exatamente o mesmo do login de verdade.
class SocialAuth {
  SocialAuth({
    required this.config,
    required this.auth,
    required this.db,
    http.Client? client,
    Clock clock = const Clock(),
  })  : _http = client ?? http.Client(),
        _clock = clock;

  final AppConfig config;
  final AuthService auth;
  final Db db;
  final http.Client _http;
  final Clock _clock;

  /// Tem credenciais reais configuradas.
  bool isConfigured(SocialProvider p) => switch (p) {
        SocialProvider.google => config.googleEnabled,
        SocialProvider.apple => config.appleEnabled,
        SocialProvider.microsoft => config.microsoftEnabled,
        SocialProvider.cognito => config.cognitoEnabled,
      };

  /// Usa a página de teste no lugar do provedor real.
  bool isMock(SocialProvider p) => p != SocialProvider.cognito && !isConfigured(p) && config.socialMock;

  bool isEnabled(SocialProvider p) => isConfigured(p) || isMock(p);

  String get _apiBase => config.apiUrl.endsWith('/')
      ? config.apiUrl.substring(0, config.apiUrl.length - 1)
      : config.apiUrl;

  String redirectUri(SocialProvider p) => '$_apiBase/v1/auth/${p.name}/callback';

  /// Endereço base do Microsoft identity platform (v2) para o tenant.
  String get _microsoftBase =>
      'https://login.microsoftonline.com/${Uri.encodeComponent(config.microsoftTenant)}/oauth2/v2.0';

  // ---- state assinado (proteção contra CSRF; vale 10 minutos) ----
  String _makeState() {
    final expires = _clock.now().add(const Duration(minutes: 10)).millisecondsSinceEpoch ~/ 1000;
    final body = '${randomHex(8)}.$expires';
    return '$body.${hmacSha256Hex(config.jwtSecret, 'state:$body')}';
  }

  /// Confere o state sem consumir (usado também pela página de teste).
  bool validState(String? state) => _validState(state);

  bool _validState(String? state) {
    if (state == null) return false;
    final parts = state.split('.');
    if (parts.length != 3) return false;
    final body = '${parts[0]}.${parts[1]}';
    if (!constantTimeEquals(hmacSha256Hex(config.jwtSecret, 'state:$body'), parts[2])) return false;
    final expires = int.tryParse(parts[1]);
    return expires != null && expires > _clock.now().millisecondsSinceEpoch ~/ 1000;
  }

  /// URL para onde mandar o navegador para a pessoa autorizar.
  Uri authorizeUrl(SocialProvider p) {
    if (!isEnabled(p)) {
      throw ApiError(501, 'provider_disabled', 'Este login não está configurado no servidor.');
    }
    final state = _makeState();
    if (isMock(p)) {
      return Uri.parse('$_apiBase/v1/auth/mock/${p.name}')
          .replace(queryParameters: {'state': state});
    }
    if (p == SocialProvider.cognito) {
      return Uri.https(config.cognitoDomain!, '/oauth2/authorize', {
        'client_id': config.cognitoClientId!,
        'redirect_uri': redirectUri(p),
        'response_type': 'code',
        'scope': 'openid',
        'state': state,
        'prompt': 'login',
        'code_challenge_method': 'S256',
        'code_challenge': base64UrlNoPad(sha256.convert(utf8.encode(_cognitoVerifier(state))).bytes),
      });
    }
    if (p == SocialProvider.microsoft) {
      return Uri.parse('$_microsoftBase/authorize').replace(queryParameters: {
        'client_id': config.microsoftClientId!,
        'redirect_uri': redirectUri(p),
        'response_type': 'code',
        'response_mode': 'query',
        'scope': 'openid email profile',
        'state': state,
        'prompt': 'select_account',
      });
    }
    if (p == SocialProvider.google) {
      return Uri.https('accounts.google.com', '/o/oauth2/v2/auth', {
        'client_id': config.googleClientId!,
        'redirect_uri': redirectUri(p),
        'response_type': 'code',
        'scope': 'openid email profile',
        'state': state,
        'prompt': 'select_account',
      });
    }
    return Uri.https('appleid.apple.com', '/auth/authorize', {
      'client_id': config.appleServiceId!,
      'redirect_uri': redirectUri(p),
      'response_type': 'code',
      'response_mode': 'form_post',
      'scope': 'name email',
      'state': state,
    });
  }

  /// Chamado pelo callback. Devolve a URL do app que recebe o código de uso
  /// único, ou uma URL com `error=` quando algo falha.
  Future<Uri> complete(
    SocialProvider p, {
    required String? code,
    required String? state,
    String? error,
    String? appleUserJson,
  }) async {
    try {
      if (error != null) throw ApiError(400, 'provider_error', 'Login cancelado ou recusado.');
      if (!isEnabled(p)) throw ApiError(501, 'provider_disabled', 'Este login não está configurado.');
      if (!_validState(state)) throw ApiError(400, 'invalid_state', 'Pedido de login inválido ou expirado.');
      if (code == null || code.isEmpty) throw ApiError(400, 'missing_code', 'Resposta do provedor incompleta.');

      if (p == SocialProvider.cognito) {
        final user = await _cognitoUser(code, state!);
        final exchange = await auth.createExchangeCode(user);
        return _appUrl('/auth/callback', {'code': exchange});
      }

      final identity = isMock(p)
          ? _mockIdentity(p, code)
          : switch (p) {
              SocialProvider.google => await _googleIdentity(code),
              SocialProvider.apple => await _appleIdentity(code, appleUserJson),
              SocialProvider.microsoft => await _microsoftIdentity(code),
              SocialProvider.cognito => throw StateError('Cognito usa a lista explícita de usuários.'),
            };
      final user = await _resolveUser(p, identity);
      final exchange = await auth.createExchangeCode(user);
      return _appUrl('/auth/callback', {'code': exchange});
    } on ApiError catch (e) {
      return _appUrl('/login', {'error': e.message});
    } catch (_) {
      return _appUrl('/login', {'error': 'Não foi possível entrar. Tente de novo.'});
    }
  }

  /// Volta para a tela de login do app com uma mensagem de erro.
  Uri loginErrorUrl(String message) => _appUrl('/login', {'error': message});

  /// O app Flutter web usa roteamento por hash (`/#/rota`).
  Uri _appUrl(String route, Map<String, String> query) {
    final base = config.appUrl.endsWith('/')
        ? config.appUrl.substring(0, config.appUrl.length - 1)
        : config.appUrl;
    final qs = Uri(queryParameters: query).query;
    final page = Uri.parse(base);
    final entry = page.path.endsWith('/index.html') ? base : '$base/';
    return Uri.parse('$entry#$route?$qs');
  }

  String _cognitoVerifier(String state) => hmacSha256Hex(config.jwtSecret, 'cognito:pkce:$state');

  Future<DocMap> _cognitoUser(String code, String state) async {
    final domain = config.cognitoDomain!;
    final tokenResponse = await _http.post(Uri.https(domain, '/oauth2/token'), body: {
      'grant_type': 'authorization_code',
      'client_id': config.cognitoClientId!,
      'redirect_uri': redirectUri(SocialProvider.cognito),
      'code': code,
      'code_verifier': _cognitoVerifier(state),
    }).timeout(const Duration(seconds: 15));
    if (tokenResponse.statusCode != 200) {
      throw ApiError.unauthorized('O Cognito recusou o login. Tente novamente.');
    }
    final tokenBody = jsonDecode(tokenResponse.body);
    final access = tokenBody is Map ? tokenBody['access_token'] : null;
    if (access is! String || access.isEmpty) throw ApiError.unauthorized();

    // O próprio Cognito valida o token e devolve o identificador da conta.
    final infoResponse = await _http.get(
      Uri.https(domain, '/oauth2/userInfo'),
      headers: {'authorization': 'Bearer $access'},
    ).timeout(const Duration(seconds: 15));
    if (infoResponse.statusCode != 200) throw ApiError.unauthorized();
    final info = jsonDecode(infoResponse.body);
    final sub = info is Map ? info['sub'] : null;
    final allowed = jsonDecode(config.cognitoUsers!);
    final profile = sub is String && allowed is Map ? allowed[sub] : null;
    if (profile is! Map) {
      throw ApiError.forbidden('Esta conta Cognito não tem acesso ao Radar.');
    }
    final username = profile['username'];
    final name = profile['name'];
    if (username is! String || !isValidUsername(username) || name is! String || name.isEmpty) {
      throw StateError('Perfil Cognito inválido na configuração do Radar.');
    }
    final existing = db.users.firstWhere(
      (u) => u.sub('providers').sub('cognito').strOrNull('sub') == sub,
    );
    if (existing != null) {
      if (!existing.flag('active', true)) throw ApiError.forbidden('Este acesso está desativado.');
      return existing;
    }
    if (auth.findByLogin(username) != null) {
      throw ApiError.forbidden('Este usuário já está vinculado a outra conta do Radar.');
    }
    final user = newUserDoc(
      name: name,
      username: username,
      email: '$username@radar.invalid',
      role: UserRole.desenvolvedor,
      unitIds: const [],
      now: _clock.now(),
    );
    user.sub('providers')['cognito'] = {'sub': sub, 'linkedAt': isoUtc(_clock.now())};
    await db.users.put(user);
    return user;
  }

  Future<_Identity> _googleIdentity(String code) async {
    final res = await _http.post(
      Uri.https('oauth2.googleapis.com', '/token'),
      body: {
        'code': code,
        'client_id': config.googleClientId!,
        'client_secret': config.googleClientSecret!,
        'redirect_uri': redirectUri(SocialProvider.google),
        'grant_type': 'authorization_code',
      },
    ).timeout(const Duration(seconds: 15));
    if (res.statusCode != 200) {
      throw ApiError(401, 'provider_error', 'O Google recusou o login. Tente de novo.');
    }
    final json = jsonDecode(res.body);
    final idToken = json is Map ? json['id_token'] : null;
    if (idToken is! String) throw ApiError(401, 'provider_error', 'Resposta do Google inválida.');
    // O id_token veio direto do Google por HTTPS, em troca do nosso código
    // e do nosso client_secret; por isso basta conferir os campos abaixo.
    final claims = TokenService.unsafePayload(idToken);
    if (claims == null) throw ApiError(401, 'provider_error', 'Resposta do Google inválida.');
    final iss = '${claims['iss']}';
    if (claims['aud'] != config.googleClientId ||
        (iss != 'https://accounts.google.com' && iss != 'accounts.google.com')) {
      throw ApiError(401, 'provider_error', 'Resposta do Google inválida.');
    }
    if (claims['email_verified'] != true) {
      throw ApiError(403, 'email_unverified', 'O e-mail da conta Google não está verificado.');
    }
    final email = claims['email'];
    final sub = claims['sub'];
    if (email is! String || sub is! String) {
      throw ApiError(401, 'provider_error', 'Resposta do Google sem e-mail.');
    }
    return _Identity(sub: sub, email: email.toLowerCase(), name: claims['name'] as String?);
  }

  /// A Apple exige um "client secret" que é um JWT assinado (ES256) com a
  /// chave privada .p8. Gerado a cada uso, vale 5 minutos.
  String _appleClientSecret() {
    final jwt = JWT(
      <String, Object?>{},
      issuer: config.appleTeamId!,
      subject: config.appleServiceId!,
      audience: Audience.one('https://appleid.apple.com'),
      header: <String, Object?>{'kid': config.appleKeyId!},
    );
    return jwt.sign(
      ECPrivateKey(config.applePrivateKey!),
      algorithm: JWTAlgorithm.ES256,
      expiresIn: const Duration(minutes: 5),
    );
  }

  Future<_Identity> _appleIdentity(String code, String? userJson) async {
    final res = await _http.post(
      Uri.https('appleid.apple.com', '/auth/token'),
      body: {
        'code': code,
        'client_id': config.appleServiceId!,
        'client_secret': _appleClientSecret(),
        'redirect_uri': redirectUri(SocialProvider.apple),
        'grant_type': 'authorization_code',
      },
    ).timeout(const Duration(seconds: 15));
    if (res.statusCode != 200) {
      throw ApiError(401, 'provider_error', 'A Apple recusou o login. Tente de novo.');
    }
    final json = jsonDecode(res.body);
    final idToken = json is Map ? json['id_token'] : null;
    if (idToken is! String) throw ApiError(401, 'provider_error', 'Resposta da Apple inválida.');
    final claims = TokenService.unsafePayload(idToken);
    if (claims == null ||
        claims['iss'] != 'https://appleid.apple.com' ||
        claims['aud'] != config.appleServiceId) {
      throw ApiError(401, 'provider_error', 'Resposta da Apple inválida.');
    }
    final verified = claims['email_verified'];
    if (verified != true && verified != 'true') {
      throw ApiError(403, 'email_unverified', 'O e-mail da conta Apple não está verificado.');
    }
    final email = claims['email'];
    final sub = claims['sub'];
    if (email is! String || sub is! String) {
      throw ApiError(401, 'provider_error', 'Resposta da Apple sem e-mail.');
    }
    String? name;
    if (userJson != null) {
      try {
        final u = jsonDecode(userJson);
        final n = u is Map ? u['name'] : null;
        if (n is Map) {
          name = '${n['firstName'] ?? ''} ${n['lastName'] ?? ''}'.trim();
        }
      } catch (_) {}
    }
    return _Identity(sub: sub, email: email.toLowerCase(), name: name);
  }

  Future<_Identity> _microsoftIdentity(String code) async {
    final res = await _http.post(
      Uri.parse('$_microsoftBase/token'),
      body: {
        'code': code,
        'client_id': config.microsoftClientId!,
        'client_secret': config.microsoftClientSecret!,
        'redirect_uri': redirectUri(SocialProvider.microsoft),
        'grant_type': 'authorization_code',
        'scope': 'openid email profile',
      },
    ).timeout(const Duration(seconds: 15));
    if (res.statusCode != 200) {
      throw ApiError(401, 'provider_error', 'A Microsoft recusou o login. Tente de novo.');
    }
    final json = jsonDecode(res.body);
    final idToken = json is Map ? json['id_token'] : null;
    if (idToken is! String) throw ApiError(401, 'provider_error', 'Resposta da Microsoft inválida.');
    // Como no Google: o id_token veio direto da Microsoft por HTTPS, em troca
    // do nosso código e do nosso client_secret.
    final claims = TokenService.unsafePayload(idToken);
    if (claims == null) throw ApiError(401, 'provider_error', 'Resposta da Microsoft inválida.');
    final tid = claims['tid'];
    final iss = claims['iss'];
    final exp = claims['exp'];
    final now = _clock.now().millisecondsSinceEpoch ~/ 1000;
    final validIssuer = tid is String && iss == 'https://login.microsoftonline.com/$tid/v2.0';
    if (claims['aud'] != config.microsoftClientId || !validIssuer || exp is! num || exp <= now) {
      throw ApiError(401, 'provider_error', 'Resposta da Microsoft inválida.');
    }
    // Tenant fixo (GUID): só aceita contas daquele diretório.
    final tenant = config.microsoftTenant.toLowerCase();
    final isGuid = RegExp(r'^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$').hasMatch(tenant);
    if (isGuid && tid.toLowerCase() != tenant) {
      throw ApiError.forbidden('Esta conta Microsoft não pertence à sua organização.');
    }
    final rawEmail = claims['email'] ?? claims['preferred_username'];
    final email = rawEmail is String ? rawEmail.trim().toLowerCase() : '';
    if (!isValidEmail(email)) {
      throw ApiError(401, 'provider_error', 'A conta Microsoft não informou um e-mail.');
    }
    final oid = claims['oid'];
    final sub = (oid is String && oid.isNotEmpty) ? '$tid:$oid' : claims['sub'];
    if (sub is! String || sub.isEmpty) {
      throw ApiError(401, 'provider_error', 'Resposta da Microsoft inválida.');
    }
    // Contas pessoais (tenant de consumidores) sempre têm e-mail verificado.
    // Em contas de empresa o e-mail só é confiável com a declaração opcional
    // xms_edov; sem ela a conta pode entrar/criar, mas não é vinculada a uma
    // conta já existente só pelo e-mail (evita tomada de conta).
    const consumersTenant = '9188040d-6c67-4c5b-b112-36a304b66dad';
    final edov = claims['xms_edov'];
    final verified = tid == consumersTenant || edov == true || edov == 1 || edov == '1' || edov == 'true';
    return _Identity(sub: sub, email: email, name: claims['name'] as String?, emailVerified: verified);
  }

  // ------------------------------------------------------- modo de teste
  /// Código assinado que a página de teste entrega ao callback no lugar do
  /// código do provedor. Vale 5 minutos.
  String mockCode(SocialProvider p, {required String name, required String email}) {
    if (!isMock(p)) throw ApiError.notFound();
    final clean = email.trim().toLowerCase();
    if (!isValidEmail(clean)) throw ApiError.unprocessable('Informe um e-mail válido.', 'invalid_email');
    final expires = _clock.now().add(const Duration(minutes: 5)).millisecondsSinceEpoch ~/ 1000;
    final body = base64UrlNoPad(utf8.encode(jsonEncode({
      'p': p.name,
      'e': clean,
      'n': name.trim(),
      'x': expires,
    })));
    return '$body.${hmacSha256Hex(config.jwtSecret, 'mock:$body')}';
  }

  _Identity _mockIdentity(SocialProvider p, String code) {
    final dot = code.lastIndexOf('.');
    if (dot <= 0) throw ApiError(401, 'provider_error', 'Código de teste inválido.');
    final body = code.substring(0, dot);
    if (!constantTimeEquals(hmacSha256Hex(config.jwtSecret, 'mock:$body'), code.substring(dot + 1))) {
      throw ApiError(401, 'provider_error', 'Código de teste inválido.');
    }
    final Object? data;
    try {
      data = jsonDecode(utf8.decode(base64UrlDecodeLoose(body)));
    } catch (_) {
      throw ApiError(401, 'provider_error', 'Código de teste inválido.');
    }
    if (data is! Map || data['p'] != p.name) {
      throw ApiError(401, 'provider_error', 'Código de teste inválido.');
    }
    final x = data['x'];
    if (x is! num || x <= _clock.now().millisecondsSinceEpoch ~/ 1000) {
      throw ApiError(401, 'provider_error', 'Código de teste expirado.');
    }
    final email = '${data['e']}';
    final name = '${data['n'] ?? ''}';
    return _Identity(
      sub: 'mock-${sha256Hex('${p.name}:$email').substring(0, 24)}',
      email: email,
      name: name.isEmpty ? null : name,
    );
  }

  /// Encontra a conta pelo vínculo (sub) ou pelo e-mail. Só cria conta nova
  /// se o cadastro aberto estiver ligado.
  Future<DocMap> _resolveUser(SocialProvider p, _Identity id) async {
    DocMap? user = db.users.firstWhere(
      (u) => u.sub('providers').sub(p.name).strOrNull('sub') == id.sub,
    );
    if (user == null) {
      final byEmail = auth.findByEmail(id.email);
      if (byEmail != null && !id.emailVerified) {
        throw ApiError.forbidden('Não foi possível confirmar o e-mail desta conta ${p.label}. '
            'Entre com usuário e senha.');
      }
      user = byEmail;
    }

    if (user == null) {
      if (!config.allowOpenSignup) {
        throw ApiError.forbidden(
            'Este e-mail não tem acesso ao Radar. Peça um convite à diretoria.');
      }
      final name = (id.name == null || id.name!.isEmpty) ? id.email.split('@').first : id.name!;
      var base = id.email.split('@').first.toLowerCase().replaceAll(RegExp(r'[^a-z0-9._-]'), '');
      if (base.length < 3) base = 'user$base';
      if (base.length > 24) base = base.substring(0, 24);
      var handle = base;
      while (auth.findByLogin(handle) != null) {
        handle = '$base${randomHex(2)}';
      }
      user = newUserDoc(
        name: name,
        username: handle,
        email: id.email,
        role: UserRole.desenvolvedor,
        unitIds: const [],
        now: _clock.now(),
      );
    }
    if (!user.flag('active', true)) {
      throw ApiError.forbidden('Este acesso está desativado.');
    }
    final linked = user.sub('providers').sub(p.name).strOrNull('sub');
    if (linked != null && linked != id.sub) {
      throw ApiError.forbidden('Este e-mail já está vinculado a outra conta ${p.name}.');
    }
    user.sub('providers')[p.name] = <String, Object?>{
      'sub': id.sub,
      'linkedAt': isoUtc(_clock.now()),
    };
    await db.users.put(user);
    return user;
  }
}

class _Identity {
  _Identity({required this.sub, required this.email, this.name, this.emailVerified = true});

  final String sub;
  final String email;
  final String? name;

  /// O provedor garante que o e-mail é da pessoa (permite vincular a uma
  /// conta existente com o mesmo e-mail).
  final bool emailVerified;
}
