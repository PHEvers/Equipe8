import 'package:radar_api/radar_api.dart';
import 'package:test/test.dart';

import 'support.dart';

/// Configuração do login social de teste (SOCIAL_MOCK) fora de produção.
const Map<String, String> _mockEnv = {
  'APP_ENV': 'development',
  'SOCIAL_MOCK': 'true',
  'ALLOW_OPEN_SIGNUP': 'true',
  'USERS_XLSX_PATH': 'off',
};

/// Caminho + query de uma URL absoluta (para chamar a API em memória).
String _local(String url) {
  final u = Uri.parse(url);
  return u.hasQuery ? '${u.path}?${u.query}' : u.path;
}

/// Lê o formulário da página de teste: ação e campos (inclui os escondidos).
({String action, Map<String, String> hidden, Set<String> fields}) _parseForm(String html) {
  final form = RegExp(r'<form[^>]*action="([^"]+)"', caseSensitive: false).firstMatch(html);
  expect(form, isNotNull, reason: 'página sem <form action>');
  final hidden = <String, String>{};
  final fields = <String>{};
  for (final m in RegExp(r'<input([^>]*)>', caseSensitive: false).allMatches(html)) {
    final attrs = m.group(1)!;
    final name = RegExp(r'name="([^"]+)"').firstMatch(attrs)?.group(1);
    if (name == null) continue;
    fields.add(name);
    if (attrs.contains('type="hidden"')) {
      hidden[name] = RegExp(r'value="([^"]*)"').firstMatch(attrs)?.group(1) ?? '';
    }
  }
  return (action: form!.group(1)!.replaceAll('&amp;', '&'), hidden: hidden, fields: fields);
}

/// Código de uso único na URL de retorno do app (`.../#/auth/callback?code=...`).
String? _codeFrom(String location) {
  final fragment = Uri.parse(location).fragment; // /auth/callback?code=...
  final q = fragment.contains('?') ? fragment.substring(fragment.indexOf('?') + 1) : '';
  return Uri.splitQueryString(q)['code'];
}

String? _errorFrom(String location) {
  final fragment = Uri.parse(location).fragment;
  final q = fragment.contains('?') ? fragment.substring(fragment.indexOf('?') + 1) : '';
  return Uri.splitQueryString(q)['error'];
}

/// Faz o caminho inteiro do navegador no login de teste e devolve a URL
/// final do app (com `code=` ou `error=`).
Future<String> _mockLogin(TestApi api, String provider, {required String name, required String email}) async {
  final start = await api.get('/v1/auth/$provider/start');
  expect(start.status, 302, reason: start.text);
  final page = await api.get(_local(start.headers['location']!));
  expect(page.status, 200);
  final form = _parseForm(page.text);
  final submit = await api.form(_local(form.action), {...form.hidden, 'name': name, 'email': email});
  expect(submit.status, 302, reason: submit.text);
  final callback = submit.headers['location']!;
  expect(callback, contains('/v1/auth/$provider/callback'));
  final done = await api.get(_local(callback));
  expect(done.status, 302);
  return done.headers['location']!;
}

void main() {
  group('/v1/auth/config', () {
    test('informa google, apple, microsoft, openSignup e mock', () async {
      final api = await TestApi.start();
      try {
        final r = await api.get('/v1/auth/config');
        expect(r.json.keys, containsAll(['google', 'apple', 'microsoft', 'openSignup', 'mock']));
        expect(r.json['microsoft'], false);
        expect(r.json['mock'], false);
        expect((await api.get('/v1/auth/microsoft/start')).status, 501);
        expect((await api.get('/v1/auth/mock/microsoft')).status, 404);
      } finally {
        await api.close();
      }
    });

    test('com SOCIAL_MOCK em desenvolvimento, os três aparecem ligados', () async {
      final api = await TestApi.start(_mockEnv);
      try {
        final r = await api.get('/v1/auth/config');
        expect(r.json['mock'], true);
        expect(r.json['google'], true);
        expect(r.json['apple'], true);
        expect(r.json['microsoft'], true);
        expect(r.json['openSignup'], true);
      } finally {
        await api.close();
      }
    });
  });

  group('login social de teste (SOCIAL_MOCK)', () {
    late TestApi api;
    setUp(() async => api = await TestApi.start(_mockEnv));
    tearDown(() => api.close());

    test('start da Microsoft redireciona para a página de teste', () async {
      final r = await api.get('/v1/auth/microsoft/start');
      expect(r.status, 302);
      final location = Uri.parse(r.headers['location']!);
      expect(location.path, '/v1/auth/mock/microsoft');
      expect(location.queryParameters['state'], isNotEmpty);
    });

    test('página de teste avisa "MODO DE TESTE" e tem nome/e-mail', () async {
      final start = await api.get('/v1/auth/microsoft/start');
      final page = await api.get(_local(start.headers['location']!));
      expect(page.status, 200);
      expect(page.headers['content-type'], contains('text/html'));
      expect(page.text, contains('MODO DE TESTE'));
      final form = _parseForm(page.text);
      expect(form.fields, containsAll(['name', 'email']));
      expect(form.hidden.keys, contains('state'));
    });

    test('página de teste sem state válido volta ao login com erro', () async {
      final r = await api.get('/v1/auth/mock/microsoft?state=inventado');
      expect(r.status, 302);
      expect(_errorFrom(r.headers['location']!), isNotEmpty);
    });

    test('novo e-mail cria conta, código troca por tokens e vale uma vez', () async {
      final location = await _mockLogin(api, 'microsoft', name: 'Pessoa Social', email: 'pessoa.social@exemplo.com');
      expect(location, startsWith('http://localhost:3000/#/auth/callback'));
      final code = _codeFrom(location);
      expect(code, isNotNull);

      final ex = await api.post('/v1/auth/exchange', body: {'code': code});
      expect(ex.status, 200, reason: ex.text);
      final user = (ex.json['user']! as Map);
      expect(user['email'], 'pessoa.social@exemplo.com');
      expect(user['name'], 'Pessoa Social');
      expect(user['role'], 'desenvolvedor');
      expect(user['providers'], contains('microsoft'));
      expect(user['hasPassword'], false);
      expect(ex.json['accessToken'], isNotEmpty);
      expect(ex.json['refreshToken'], isNotEmpty);

      final again = await api.post('/v1/auth/exchange', body: {'code': code});
      expect(again.status, 400);
      expect(again.errorCode, 'invalid_code');
    });

    test('mesmo e-mail pelo Google entra na mesma conta e vincula os dois', () async {
      final first = await _mockLogin(api, 'microsoft', name: 'Vinculo', email: 'vinculo@exemplo.com');
      final a = await api.post('/v1/auth/exchange', body: {'code': _codeFrom(first)});
      final second = await _mockLogin(api, 'google', name: 'Vinculo', email: 'VINCULO@exemplo.com');
      final b = await api.post('/v1/auth/exchange', body: {'code': _codeFrom(second)});
      expect(b.status, 200);
      final ua = a.json['user']! as Map;
      final ub = b.json['user']! as Map;
      expect(ub['id'], ua['id']);
      expect(ub['providers'], containsAll(['microsoft', 'google']));
    });

    test('e-mail de conta existente vincula à conta do seed', () async {
      final location = await _mockLogin(api, 'microsoft', name: 'Ana', email: 'ana.lima@novacode.com.br');
      final ex = await api.post('/v1/auth/exchange', body: {'code': _codeFrom(location)});
      expect(ex.status, 200);
      expect((ex.json['user']! as Map)['username'], 'ana.lima');
      expect((ex.json['user']! as Map)['role'], 'diretoria');
    });

    test('código de troca vence em 2 minutos', () async {
      final clock = FixedClock(DateTime.now().toUtc());
      final timed = await TestApi.start(_mockEnv, clock);
      try {
        final location = await _mockLogin(timed, 'microsoft', name: 'Lento', email: 'lento@exemplo.com');
        clock.value = clock.value.add(const Duration(minutes: 3));
        final ex = await timed.post('/v1/auth/exchange', body: {'code': _codeFrom(location)});
        expect(ex.status, 400);
      } finally {
        await timed.close();
      }
    });

    test('cancelar na página de teste volta ao login com erro', () async {
      final start = await api.get('/v1/auth/microsoft/start');
      final page = await api.get(_local(start.headers['location']!));
      final form = _parseForm(page.text);
      final submit = await api.form(_local(form.action), {...form.hidden, 'cancel': '1'});
      final done = await api.get(_local(submit.headers['location']!));
      expect(_errorFrom(done.headers['location']!), isNotEmpty);
      expect(_codeFrom(done.headers['location']!), isNull);
    });

    test('e-mail inválido reexibe a página com erro', () async {
      final start = await api.get('/v1/auth/microsoft/start');
      final page = await api.get(_local(start.headers['location']!));
      final form = _parseForm(page.text);
      final submit = await api.form(_local(form.action), {...form.hidden, 'name': 'X', 'email': 'nao-e-email'});
      expect(submit.status, 422);
      expect(submit.text, contains('MODO DE TESTE'));
    });

    test('código de teste forjado no callback é recusado', () async {
      final start = await api.get('/v1/auth/microsoft/start');
      final state = Uri.parse(start.headers['location']!).queryParameters['state']!;
      final r = await api.get('/v1/auth/microsoft/callback?code=forjado.abc&state=${Uri.encodeQueryComponent(state)}');
      expect(r.status, 302);
      expect(_codeFrom(r.headers['location']!), isNull);
      expect(_errorFrom(r.headers['location']!), isNotEmpty);
    });

    test('código de teste de um provedor não vale em outro', () async {
      final start = await api.get('/v1/auth/microsoft/start');
      final page = await api.get(_local(start.headers['location']!));
      final form = _parseForm(page.text);
      final submit = await api.form(_local(form.action), {...form.hidden, 'name': 'X', 'email': 'x@exemplo.com'});
      final callback = Uri.parse(submit.headers['location']!);
      final googleStart = await api.get('/v1/auth/google/start');
      final googleState = Uri.parse(googleStart.headers['location']!).queryParameters['state']!;
      final r = await api.get(Uri(
        path: '/v1/auth/google/callback',
        queryParameters: {'code': callback.queryParameters['code']!, 'state': googleState},
      ).toString());
      expect(_codeFrom(r.headers['location']!), isNull);
    });
  });

  test('sem cadastro aberto, e-mail novo pelo login de teste é recusado', () async {
    final api = await TestApi.start({..._mockEnv, 'ALLOW_OPEN_SIGNUP': 'false'});
    try {
      final location = await _mockLogin(api, 'microsoft', name: 'Fora', email: 'fora@exemplo.com');
      expect(_codeFrom(location), isNull);
      expect(_errorFrom(location), contains('convite'));
    } finally {
      await api.close();
    }
  });

  group('cadastro aberto (POST /v1/auth/register)', () {
    late TestApi api;
    setUp(() async => api = await TestApi.start(const {'ALLOW_OPEN_SIGNUP': 'true'}));
    tearDown(() => api.close());

    Map<String, Object?> body([Map<String, Object?> over = const {}]) => {
          'name': 'Nova Pessoa',
          'username': 'nova.pessoa',
          'email': 'nova.pessoa@exemplo.com',
          'phone': '(47) 98888-7777',
          'password': 'Senha@Forte1',
          ...over,
        };

    test('201 com tokens, perfil desenvolvedor e telefone normalizado', () async {
      final r = await api.post('/v1/auth/register', body: body());
      expect(r.status, 201, reason: r.text);
      expect(r.json['accessToken'], isNotEmpty);
      expect(r.json['refreshToken'], isNotEmpty);
      final user = r.json['user']! as Map;
      expect(user['role'], 'desenvolvedor');
      expect(user['username'], 'nova.pessoa');
      expect(user['phone'], '+5547988887777');
      expect(r.text, isNot(contains('Senha@Forte1')));
      expect((await api.get('/v1/me', token: r.json['accessToken']! as String)).status, 200);
      final login = await api.post('/v1/auth/login', body: {'login': 'nova.pessoa', 'password': 'Senha@Forte1'});
      expect(login.status, 200);
    });

    test('telefone ausente ou inválido dá 422 invalid_phone', () async {
      for (final phone in [null, '', '123', '(4) 9999-0000', 'abc', '+1 415 555 0100']) {
        final b = body({'phone': phone});
        if (phone == null) b.remove('phone');
        final r = await api.post('/v1/auth/register', body: b);
        expect(r.status, 422, reason: '$phone → ${r.text}');
        expect(r.errorCode, 'invalid_phone', reason: '$phone');
      }
    });

    test('e-mail repetido dá 409 email_taken (sem diferenciar maiúsculas)', () async {
      final r = await api.post('/v1/auth/register',
          body: body({'username': 'outro.nome', 'email': 'ANA.LIMA@novacode.com.br'}));
      expect(r.status, 409, reason: r.text);
      expect(r.errorCode, 'email_taken');
    });

    test('usuário repetido dá 409 username_taken', () async {
      final r = await api.post('/v1/auth/register', body: body({'username': 'ana.lima'}));
      expect(r.status, 409);
      expect(r.errorCode, 'username_taken');
    });

    test('senha fraca, nome curto e usuário inválido dão 422', () async {
      expect((await api.post('/v1/auth/register', body: body({'password': 'fraca'}))).errorCode, 'weak_password');
      expect((await api.post('/v1/auth/register', body: body({'name': 'A'}))).errorCode, 'invalid_name');
      expect((await api.post('/v1/auth/register', body: body({'username': 'A B'}))).errorCode, 'invalid_username');
      expect((await api.post('/v1/auth/register', body: body({'email': 'x@'}))).errorCode, 'invalid_email');
    });

    test('mesmo cadastro duas vezes: a segunda dá 409', () async {
      expect((await api.post('/v1/auth/register', body: body())).status, 201);
      expect((await api.post('/v1/auth/register', body: body())).status, 409);
    });

    test('PATCH /v1/me aceita telefone válido e limpa com texto vazio', () async {
      final token = await api.login('rafael.dias');
      final ok = await api.patch('/v1/me', token: token, body: {'phone': '+55 47 3333-4444'});
      expect(ok.status, 200);
      expect((ok.json['user']! as Map)['phone'], '+554733334444');
      final bad = await api.patch('/v1/me', token: token, body: {'phone': '99999'});
      expect(bad.errorCode, 'invalid_phone');
      final cleared = await api.patch('/v1/me', token: token, body: {'phone': ''});
      expect(cleared.status, 200);
      expect((cleared.json['user']! as Map)['phone'], '');
    });
  });

  group('produção', () {
    Map<String, String> prod(Map<String, String> extra) => {
          'APP_ENV': 'production',
          'JWT_SECRET': 'prod-secret-prod-secret-prod-secret-123456',
          'APP_URL': 'https://radar.exemplo.com',
          'API_URL': 'https://api.radar.exemplo.com',
          'SEED_DEMO': 'false',
          'USERS_XLSX_PATH': 'off',
          ...extra,
        };

    test('SOCIAL_MOCK em produção é apontado como problema (API não sobe)', () {
      final ok = AppConfig.fromMap(prod(const {}));
      expect(ok.productionProblems(), isEmpty);

      final bad = AppConfig.fromMap(prod(const {'SOCIAL_MOCK': 'true'}));
      expect(bad.productionProblems(), isNotEmpty);
      expect(bad.productionProblems().join(' '), contains('SOCIAL_MOCK'));
    });

    test('mesmo se subir, SOCIAL_MOCK não liga o login de teste em produção', () async {
      final api = await TestApi.start(prod(const {'SOCIAL_MOCK': 'true', 'SEED_DEMO': 'true'}));
      try {
        final cfg = await api.get('/v1/auth/config');
        expect(cfg.json['mock'], false);
        expect(cfg.json['microsoft'], false);
        expect((await api.get('/v1/auth/microsoft/start')).status, 501);
        expect((await api.get('/v1/auth/mock/microsoft?state=x')).status, 404);
      } finally {
        await api.close();
      }
    });
  });
}
