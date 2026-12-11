import 'package:test/test.dart';

import 'support.dart';

void main() {
  late TestApi api;

  setUp(() async => api = await TestApi.start());
  tearDown(() => api.close());

  group('login', () {
    test('entra com usuário e com e-mail', () async {
      final a = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': demoPassword});
      expect(a.status, 200);
      expect((a.json['user']! as Map)['role'], 'diretoria');
      expect(a.json['refreshToken'], isNotEmpty);

      final b = await api.post('/v1/auth/login',
          body: {'login': 'ANA.LIMA@novacode.com.br', 'password': demoPassword});
      expect(b.status, 200);
    });

    test('não devolve hash de senha', () async {
      final a = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': demoPassword});
      expect(a.text.contains('passwordHash'), isFalse);
      expect(a.text.contains(r'$2'), isFalse);
    });

    test('conta as tentativas e bloqueia na terceira', () async {
      final first = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': 'errada'});
      expect(first.status, 401);
      expect((first.json['error']! as Map)['message'], contains('Restam 2 tentativas'));

      final second = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': 'errada'});
      expect((second.json['error']! as Map)['message'], contains('Resta 1 tentativa'));

      final third = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': 'errada'});
      expect(third.status, 423);

      // Mesmo com a senha certa, continua bloqueado.
      final blocked = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': demoPassword});
      expect(blocked.status, 423);
    });

    test('usuário inexistente recebe a mesma resposta de senha errada', () async {
      final r = await api.post('/v1/auth/login', body: {'login': 'ninguem', 'password': 'x'});
      expect(r.status, 401);
      expect(r.errorCode, 'invalid_credentials');
    });
  });

  group('sessão', () {
    test('rotas protegidas exigem token', () async {
      expect((await api.get('/v1/me')).status, 401);
      expect((await api.get('/v1/me', token: 'lixo')).status, 401);
    });

    test('refresh troca o token e detecta reuso', () async {
      final login = await api.post('/v1/auth/login', body: {'login': 'ana.lima', 'password': demoPassword});
      final r1 = login.json['refreshToken']! as String;

      final next = await api.post('/v1/auth/refresh', body: {'refreshToken': r1});
      expect(next.status, 200);
      final r2 = next.json['refreshToken']! as String;
      expect(r2, isNot(r1));

      // Usar o token antigo derruba a sessão inteira.
      final reuse = await api.post('/v1/auth/refresh', body: {'refreshToken': r1});
      expect(reuse.status, 401);
      final after = await api.post('/v1/auth/refresh', body: {'refreshToken': r2});
      expect(after.status, 401);
    });

    test('logout invalida o token de acesso na hora', () async {
      final token = await api.login('ana.lima');
      expect((await api.get('/v1/me', token: token)).status, 200);
      await api.post('/v1/auth/logout', token: token);
      expect((await api.get('/v1/me', token: token)).status, 401);
    });
  });

  group('recuperação de senha', () {
    test('código por e-mail, nova senha e sessões antigas derrubadas', () async {
      final old = await api.login('bruno.souza');

      final forgot = await api.post('/v1/auth/forgot', body: {'email': 'bruno.souza@novacode.com.br'});
      expect(forgot.status, 200);
      expect(api.mailer.outbox, hasLength(1));
      final code = RegExp(r'\b(\d{6})\b').firstMatch(api.mailer.outbox.single.text)!.group(1)!;

      final wrong = await api.post('/v1/auth/verify-code',
          body: {'email': 'bruno.souza@novacode.com.br', 'code': code == '000000' ? '111111' : '000000'});
      expect(wrong.status, 400);

      final verified = await api.post('/v1/auth/verify-code',
          body: {'email': 'bruno.souza@novacode.com.br', 'code': code});
      expect(verified.status, 200);
      final resetToken = verified.json['resetToken']! as String;

      final weak = await api.post('/v1/auth/reset', body: {'resetToken': resetToken, 'password': 'fraca'});
      expect(weak.status, 422);

      final same = await api.post('/v1/auth/reset', body: {'resetToken': resetToken, 'password': demoPassword});
      expect(same.errorCode, 'password_reused');

      final ok = await api.post('/v1/auth/reset', body: {'resetToken': resetToken, 'password': 'Nova@Senha9'});
      expect(ok.status, 200);

      expect((await api.get('/v1/me', token: old)).status, 401);
      expect((await api.post('/v1/auth/login', body: {'login': 'bruno.souza', 'password': 'Nova@Senha9'})).status, 200);
      // O token de recuperação só vale uma vez.
      final again = await api.post('/v1/auth/reset', body: {'resetToken': resetToken, 'password': 'Outra@Senha1'});
      expect(again.status, 410);
    });

    test('e-mail desconhecido responde igual e não envia nada', () async {
      final r = await api.post('/v1/auth/forgot', body: {'email': 'ninguem@exemplo.com'});
      expect(r.status, 200);
      expect(api.mailer.outbox, isEmpty);
    });

    test('segundo pedido em menos de 60 s é recusado', () async {
      await api.post('/v1/auth/forgot', body: {'email': 'bruno.souza@novacode.com.br'});
      final again = await api.post('/v1/auth/forgot', body: {'email': 'bruno.souza@novacode.com.br'});
      expect(again.status, 429);
    });
  });

  group('convites', () {
    test('diretoria convida e a pessoa cria o acesso', () async {
      final token = await api.login('ana.lima');
      final invite = await api.post('/v1/people/invite',
          token: token,
          body: {'emails': ['nova.pessoa@exemplo.com'], 'role': 'desenvolvedor', 'unitIds': ['fin']});
      expect(invite.status, 201);
      expect(invite.json['sent'], ['nova.pessoa@exemplo.com']);

      final link = RegExp(r'token=([A-Za-z0-9_-]+)').firstMatch(api.mailer.outbox.last.text)!.group(1)!;
      final info = await api.get('/v1/auth/invite/$link');
      expect(info.status, 200);
      expect(info.json['email'], 'nova.pessoa@exemplo.com');

      final accepted = await api.post('/v1/auth/accept-invite', body: {
        'token': link,
        'name': 'Nova Pessoa',
        'username': 'nova.pessoa',
        'password': 'Primeiro@Acesso1',
      });
      expect(accepted.status, 201);
      expect((accepted.json['user']! as Map)['role'], 'desenvolvedor');
      // Convite é de uso único.
      expect((await api.get('/v1/auth/invite/$link')).status, 410);
    });

    test('gestão não convida para unidade que não coordena', () async {
      final token = await api.login('carla.mendes');
      final r = await api.post('/v1/people/invite',
          token: token,
          body: {'emails': ['x@exemplo.com'], 'role': 'desenvolvedor', 'unitIds': ['vendas']});
      expect(r.status, 403);
    });
  });

  test('cadastro aberto vem desligado', () async {
    final r = await api.post('/v1/auth/register', body: {
      'name': 'Teste',
      'username': 'teste.um',
      'email': 'teste@exemplo.com',
      'password': 'Senha@Forte1',
    });
    expect(r.status, 403);
  });

  test('login social sem configuração responde 501 e config informa', () async {
    final cfg = await api.get('/v1/auth/config');
    expect(cfg.json['google'], false);
    expect(cfg.json['apple'], false);
    expect((await api.get('/v1/auth/google/start')).status, 501);
  });
}
