import 'package:radar_api/radar_api.dart';
import 'package:test/test.dart';

import 'support.dart';

/// Fluxos de autenticação que dependem do tempo (relógio fixo) e casos de
/// borda que os testes básicos de auth_test.dart não cobrem.
void main() {
  late TestApi api;
  late FixedClock clock;

  setUp(() async {
    clock = FixedClock(DateTime.now().toUtc());
    api = await TestApi.start(const {}, clock);
  });
  tearDown(() => api.close());

  void advance(Duration d) => clock.value = clock.value.add(d);

  Future<ApiResponse> login(String who, String password) =>
      api.post('/v1/auth/login', body: {'login': who, 'password': password});

  group('bloqueio de login', () {
    test('3 senhas erradas bloqueiam por 15 min e depois libera', () async {
      for (var i = 0; i < 2; i++) {
        expect((await login('ana.lima', 'errada')).status, 401);
      }
      final third = await login('ana.lima', 'errada');
      expect(third.status, 423);
      expect(third.errorCode, 'locked');
      expect((third.json['error']! as Map)['retryAfterSeconds'], 15 * 60);

      advance(const Duration(minutes: 14));
      expect((await login('ana.lima', demoPassword)).status, 423);

      advance(const Duration(minutes: 1, seconds: 1));
      expect((await login('ana.lima', demoPassword)).status, 200);
    });

    test('login certo zera a contagem de erros', () async {
      await login('ana.lima', 'errada');
      await login('ana.lima', 'errada');
      expect((await login('ana.lima', demoPassword)).status, 200);
      final again = await login('ana.lima', 'errada');
      expect(again.status, 401);
      expect((again.json['error']! as Map)['message'], contains('Restam 2'));
    });

    test('erros espaçados por mais de 15 min não se acumulam', () async {
      await login('ana.lima', 'errada');
      await login('ana.lima', 'errada');
      advance(const Duration(minutes: 16));
      final r = await login('ana.lima', 'errada');
      expect(r.status, 401);
      expect((r.json['error']! as Map)['message'], contains('Restam 2'));
    });

    test('bloquear uma conta não afeta outra', () async {
      for (var i = 0; i < 3; i++) {
        await login('ana.lima', 'errada');
      }
      expect((await login('bruno.souza', demoPassword)).status, 200);
    });

    test('usuário inexistente também é bloqueado (não revela quem existe)', () async {
      for (var i = 0; i < 2; i++) {
        expect((await login('fantasma', 'x')).status, 401);
      }
      expect((await login('fantasma', 'x')).status, 423);
    });
  });

  group('login', () {
    test('aceita e-mail em maiúsculas e com espaços', () async {
      expect((await login('  Ana.Lima@NovaCode.com.br ', demoPassword)).status, 200);
      expect((await login('ANA.LIMA', demoPassword)).status, 200);
    });

    test('campos vazios dão 422 missing_credentials', () async {
      final r = await login('ana.lima', '');
      expect(r.status, 422);
      expect(r.errorCode, 'missing_credentials');
    });

    test('pessoa desativada não entra e perde as sessões', () async {
      final bruno = await api.login('bruno.souza');
      final dir = await api.login('ana.lima');
      final off = await api.patch('/v1/people/u_bruno.souza', token: dir, body: {'active': false});
      expect(off.status, 200);
      expect((await api.get('/v1/me', token: bruno)).status, 401);
      expect((await login('bruno.souza', demoPassword)).status, 401);
    });
  });

  group('sessão e refresh', () {
    test('token de acesso expira em 15 min, refresh renova', () async {
      final r = await login('ana.lima', demoPassword);
      final access = r.json['accessToken']! as String;
      final refresh = r.json['refreshToken']! as String;
      expect(r.json['expiresIn'], 15 * 60);

      advance(const Duration(minutes: 16));
      expect((await api.get('/v1/me', token: access)).status, 401);

      final next = await api.post('/v1/auth/refresh', body: {'refreshToken': refresh});
      expect(next.status, 200);
      expect((await api.get('/v1/me', token: next.json['accessToken']! as String)).status, 200);
    });

    test('refresh token vence depois de 30 dias sem uso', () async {
      final r = await login('ana.lima', demoPassword);
      advance(const Duration(days: 31));
      final next = await api.post('/v1/auth/refresh', body: {'refreshToken': r.json['refreshToken']});
      expect(next.status, 401);
      expect(next.errorCode, 'session_expired');
    });

    test('logout invalida também o refresh token', () async {
      final r = await login('ana.lima', demoPassword);
      await api.post('/v1/auth/logout', token: r.json['accessToken']! as String);
      final next = await api.post('/v1/auth/refresh', body: {'refreshToken': r.json['refreshToken']});
      expect(next.status, 401);
    });

    test('logout sem token responde ok', () async {
      expect((await api.post('/v1/auth/logout')).status, 200);
    });

    test('reuso de refresh derruba só aquela família de tokens', () async {
      final a = await login('ana.lima', demoPassword);
      final b = await login('ana.lima', demoPassword); // outro aparelho
      final a1 = a.json['refreshToken']! as String;

      final a2 = (await api.post('/v1/auth/refresh', body: {'refreshToken': a1})).json;
      expect((await api.post('/v1/auth/refresh', body: {'refreshToken': a1})).status, 401);

      // Família A derrubada (token de acesso e refresh novos não valem mais)...
      expect((await api.get('/v1/me', token: a2['accessToken']! as String)).status, 401);
      expect((await api.post('/v1/auth/refresh', body: {'refreshToken': a2['refreshToken']})).status, 401);
      // ...mas a sessão B continua.
      expect((await api.get('/v1/me', token: b.json['accessToken']! as String)).status, 200);
      expect((await api.post('/v1/auth/refresh', body: {'refreshToken': b.json['refreshToken']})).status, 200);
    });

    test('refresh token inventado dá 401', () async {
      final r = await api.post('/v1/auth/refresh', body: {'refreshToken': 'nao-existe'});
      expect(r.status, 401);
    });

    test('sessões listam o aparelho e encerrar as outras derruba as demais', () async {
      final a = await api.login('ana.lima');
      final b = await api.login('ana.lima');
      final list = await api.get('/v1/me/sessions', token: a);
      final items = (list.json['items']! as List).cast<Map>();
      expect(items, hasLength(2));
      expect(items.where((s) => s['current'] == true), hasLength(1));

      expect((await api.post('/v1/me/sessions/revoke-others', token: a)).status, 200);
      expect((await api.get('/v1/me', token: b)).status, 401);
      expect((await api.get('/v1/me', token: a)).status, 200);
    });
  });

  group('recuperação de senha', () {
    const email = 'bruno.souza@novacode.com.br';

    Future<String> resetTokenFor(String mail) async {
      final f = await api.post('/v1/auth/forgot', body: {'email': mail});
      expect(f.status, 200, reason: f.text);
      final v = await api.post('/v1/auth/verify-code', body: {'email': mail, 'code': api.lastCode()});
      expect(v.status, 200, reason: v.text);
      return v.json['resetToken']! as String;
    }

    test('fluxo completo forgot → verify-code → reset', () async {
      final forgot = await api.post('/v1/auth/forgot', body: {'email': email});
      expect(forgot.json['resendAfterSeconds'], 60);
      final verify = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': api.lastCode()});
      expect(verify.status, 200);
      final reset = await api.post('/v1/auth/reset',
          body: {'resetToken': verify.json['resetToken'], 'password': 'Nova@Senha123'});
      expect(reset.status, 200);
      expect((await login('bruno.souza', 'Nova@Senha123')).status, 200);
      expect((await login('bruno.souza', demoPassword)).status, 401);
    });

    test('código vence em 15 min (410 code_expired)', () async {
      await api.post('/v1/auth/forgot', body: {'email': email});
      final code = api.lastCode();
      advance(const Duration(minutes: 15, seconds: 1));
      final r = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': code});
      expect(r.status, 410);
      expect(r.errorCode, 'code_expired');
    });

    test('5 tentativas erradas invalidam o código', () async {
      await api.post('/v1/auth/forgot', body: {'email': email});
      final code = api.lastCode();
      final wrong = code == '000000' ? '111111' : '000000';
      for (var i = 1; i <= 4; i++) {
        final r = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': wrong});
        expect(r.status, 400);
        expect(r.errorCode, 'invalid_code');
      }
      final fifth = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': wrong});
      expect(fifth.status, 410);
      expect(fifth.errorCode, 'code_expired');
      // Nem o código certo vale mais.
      final right = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': code});
      expect(right.status, 400);
    });

    test('código certo só vale uma vez', () async {
      await api.post('/v1/auth/forgot', body: {'email': email});
      final code = api.lastCode();
      expect((await api.post('/v1/auth/verify-code', body: {'email': email, 'code': code})).status, 200);
      expect((await api.post('/v1/auth/verify-code', body: {'email': email, 'code': code})).status, 400);
    });

    test('novo pedido após 60 s substitui o código anterior', () async {
      await api.post('/v1/auth/forgot', body: {'email': email});
      final first = api.lastCode();
      advance(const Duration(seconds: 61));
      expect((await api.post('/v1/auth/forgot', body: {'email': email})).status, 200);
      final second = api.lastCode();
      if (first != second) {
        final old = await api.post('/v1/auth/verify-code', body: {'email': email, 'code': first});
        expect(old.status, 400);
      }
      expect((await api.post('/v1/auth/verify-code', body: {'email': email, 'code': second})).status, 200);
    });

    test('token de troca vence em 10 min', () async {
      final token = await resetTokenFor(email);
      advance(const Duration(minutes: 11));
      final r = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': 'Nova@Senha123'});
      expect(r.status, 410);
      expect(r.errorCode, 'code_expired');
    });

    test('senha fora da política é recusada com weak_password', () async {
      final token = await resetTokenFor(email);
      for (final weak in ['curta1!', 'semmaiuscula1!', 'SemNumero!!', 'SemEspecial12']) {
        final r = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': weak});
        expect(r.status, 422, reason: weak);
        expect(r.errorCode, 'weak_password', reason: weak);
      }
    });

    test('senha longa demais é recusada', () async {
      final token = await resetTokenFor(email);
      final r = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': 'Aa1!${'x' * 200}'});
      expect(r.status, 422);
      expect(r.errorCode, 'password_too_long');
    });

    test('não reaproveita as últimas 3 senhas, mas a 4ª volta a valer', () async {
      const senhas = ['Primeira@123', 'Segunda@123', 'Terceira@123'];
      for (final s in senhas) {
        advance(const Duration(seconds: 61));
        final token = await resetTokenFor(email);
        final r = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': s});
        expect(r.status, 200, reason: r.text);
      }
      advance(const Duration(seconds: 61));
      final token = await resetTokenFor(email);
      for (final s in senhas) {
        final r = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': s});
        expect(r.errorCode, 'password_reused', reason: s);
      }
      // A senha de demonstração já saiu do histórico das últimas 3.
      final ok = await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': demoPassword});
      expect(ok.status, 200, reason: ok.text);
    });

    test('recuperar a senha destrava o login bloqueado', () async {
      for (var i = 0; i < 3; i++) {
        await login('bruno.souza', 'errada');
      }
      expect((await login('bruno.souza', demoPassword)).status, 423);
      final token = await resetTokenFor(email);
      await api.post('/v1/auth/reset', body: {'resetToken': token, 'password': 'Nova@Senha123'});
      expect((await login('bruno.souza', 'Nova@Senha123')).status, 200);
    });

    test('e-mail inválido no forgot dá 422', () async {
      final r = await api.post('/v1/auth/forgot', body: {'email': 'nao-e-email'});
      expect(r.status, 422);
      expect(r.errorCode, 'invalid_email');
    });
  });

  group('troca de senha no perfil', () {
    test('exige a senha atual, aplica a política e derruba as outras sessões', () async {
      final a = await api.login('ana.lima');
      final b = await api.login('ana.lima');
      final wrong = await api.post('/v1/me/password', token: a, body: {'current': 'x', 'next': 'Nova@Senha123'});
      expect(wrong.errorCode, 'wrong_password');
      final weak = await api.post('/v1/me/password', token: a, body: {'current': demoPassword, 'next': 'fraca'});
      expect(weak.errorCode, 'weak_password');
      final same = await api.post('/v1/me/password', token: a, body: {'current': demoPassword, 'next': demoPassword});
      expect(same.errorCode, 'password_reused');
      final ok = await api.post('/v1/me/password', token: a, body: {'current': demoPassword, 'next': 'Nova@Senha123'});
      expect(ok.status, 200);
      expect((await api.get('/v1/me', token: a)).status, 200);
      expect((await api.get('/v1/me', token: b)).status, 401);
    });
  });

  group('convites', () {
    Future<String> invite(String email, {String role = 'desenvolvedor', List<String> units = const ['fin']}) async {
      final dir = await api.login('ana.lima');
      final r = await api.post('/v1/people/invite', token: dir, body: {'emails': [email], 'role': role, 'unitIds': units});
      expect(r.status, 201, reason: r.text);
      return RegExp(r'token=([A-Za-z0-9_-]+)').firstMatch(api.mailer.outbox.last.text)!.group(1)!;
    }

    test('convite aceito entra com o perfil e as unidades do convite', () async {
      final token = await invite('po.novo@exemplo.com', role: 'po', units: ['log']);
      final info = await api.get('/v1/auth/invite/$token');
      expect(info.json['role'], 'po');
      expect(info.json['unitNames'], ['Logística']);
      final r = await api.post('/v1/auth/accept-invite',
          body: {'token': token, 'name': 'PO Novo', 'username': 'po.novo', 'password': 'Primeiro@Acesso1'});
      expect(r.status, 201);
      expect((r.json['user']! as Map)['role'], 'po');
      expect((await login('po.novo@exemplo.com', 'Primeiro@Acesso1')).status, 200);
    });

    test('convite vence em 7 dias', () async {
      final token = await invite('atrasado@exemplo.com');
      advance(const Duration(days: 7, minutes: 1));
      expect((await api.get('/v1/auth/invite/$token')).status, 410);
      final r = await api.post('/v1/auth/accept-invite',
          body: {'token': token, 'name': 'Atrasado', 'username': 'atrasado', 'password': 'Primeiro@Acesso1'});
      expect(r.status, 410);
      expect(r.errorCode, 'invite_expired');
    });

    test('aceite valida senha e usuário já existente', () async {
      final token = await invite('outra@exemplo.com');
      final weak = await api.post('/v1/auth/accept-invite',
          body: {'token': token, 'name': 'Outra', 'username': 'outra.pessoa', 'password': 'fraca'});
      expect(weak.status, 422);
      final taken = await api.post('/v1/auth/accept-invite',
          body: {'token': token, 'name': 'Outra', 'username': 'ana.lima', 'password': 'Primeiro@Acesso1'});
      expect(taken.status, 409);
      expect(taken.errorCode, 'username_taken');
      final badUser = await api.post('/v1/auth/accept-invite',
          body: {'token': token, 'name': 'Outra', 'username': 'A!', 'password': 'Primeiro@Acesso1'});
      expect(badUser.status, 422);
      // Falhas não consomem o convite.
      expect((await api.get('/v1/auth/invite/$token')).status, 200);
    });

    test('convite para e-mail que já tem acesso é pulado', () async {
      final dir = await api.login('ana.lima');
      final r = await api.post('/v1/people/invite',
          token: dir, body: {'emails': ['bruno.souza@novacode.com.br', 'invalido'], 'role': 'po', 'unitIds': ['fin']});
      expect(r.json['sent'], isEmpty);
      expect((r.json['skipped']! as List), hasLength(2));
    });

    test('token de convite inventado dá 410', () async {
      expect((await api.get('/v1/auth/invite/inventado')).status, 410);
    });
  });

  test('cadastro com ALLOW_OPEN_SIGNUP desligado é recusado (403)', () async {
    final r = await api.post('/v1/auth/register', body: {
      'name': 'Sem Convite',
      'username': 'sem.convite',
      'email': 'sem.convite@exemplo.com',
      'phone': '(47) 99999-1234',
      'password': 'Senha@Forte1',
    });
    expect(r.status, 403);
    expect((await login('sem.convite', 'Senha@Forte1')).status, 401);
  });
}
