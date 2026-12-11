import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/auth_service.dart';
import '../auth/oauth.dart';
import '../config.dart';
import '../util/http.dart';
import 'mock_login_page.dart';

/// Rotas públicas de autenticação (montadas em /v1/auth).
class AuthRoutes {
  AuthRoutes({required this.auth, required this.social, required this.config});

  final AuthService auth;
  final SocialAuth social;
  final AppConfig config;

  Router get router {
    final r = Router();
    r.get('/config', _config);
    r.post('/login', _login);
    r.post('/refresh', _refresh);
    r.post('/logout', _logout);
    r.post('/forgot', _forgot);
    r.post('/verify-code', _verifyCode);
    r.post('/reset', _reset);
    r.get('/invite/<token>', _invite);
    r.post('/accept-invite', _acceptInvite);
    r.post('/register', _register);
    r.post('/exchange', _exchange);
    // Modo de teste do login social (SOCIAL_MOCK). Antes das rotas genéricas.
    r.get('/mock/<provider>', _mockPage);
    r.post('/mock/<provider>', _mockSubmit);
    r.get('/<provider>/start', _socialStart);
    r.get('/<provider>/callback', _socialCallbackGet);
    r.post('/<provider>/callback', _socialCallbackPost);
    return r;
  }

  String? _ua(Request request) => request.headers['user-agent'];

  Response _config(Request request) => jsonOk({
        'google': social.isEnabled(SocialProvider.google),
        'apple': social.isEnabled(SocialProvider.apple),
        'microsoft': social.isEnabled(SocialProvider.microsoft),
        'cognito': social.isEnabled(SocialProvider.cognito),
        'openSignup': config.allowOpenSignup,
        'mock': config.socialMock,
        'ai': config.aiProvider,
      });

  Future<Response> _login(Request request) async {
    final body = await readJson(request);
    final result = await auth.login(
      login: body.reqString('login', max: 254),
      password: (body['password'] as String?) ?? '',
      userAgent: _ua(request),
    );
    return jsonOk(result.toJson());
  }

  Future<Response> _refresh(Request request) async {
    final body = await readJson(request);
    final result = await auth.refresh(body.reqString('refreshToken', max: 200));
    return jsonOk(result.toJson());
  }

  Future<Response> _logout(Request request) async {
    final header = request.headers['authorization'];
    if (header != null && header.toLowerCase().startsWith('bearer ')) {
      final p = auth.authenticate(header.substring(7).trim());
      if (p != null) await auth.logout(p.sessionId);
    }
    return jsonOk({'ok': true});
  }

  Future<Response> _forgot(Request request) async {
    final body = await readJson(request);
    final wait = await auth.requestReset(body.reqString('email', max: 254));
    return jsonOk({'ok': true, 'resendAfterSeconds': wait});
  }

  Future<Response> _verifyCode(Request request) async {
    final body = await readJson(request);
    final token = await auth.verifyCode(
      body.reqString('email', max: 254),
      body.reqString('code', max: 10),
    );
    return jsonOk({'resetToken': token});
  }

  Future<Response> _reset(Request request) async {
    final body = await readJson(request);
    await auth.resetPassword(
      body.reqString('resetToken', max: 200),
      (body['password'] as String?) ?? '',
    );
    return jsonOk({'ok': true});
  }

  Response _invite(Request request, String token) => jsonOk(auth.inviteInfo(token));

  Future<Response> _acceptInvite(Request request) async {
    final body = await readJson(request);
    final result = await auth.acceptInvite(
      token: body.reqString('token', max: 200),
      name: body.reqString('name', max: 120),
      username: body.reqString('username', max: 30),
      password: (body['password'] as String?) ?? '',
      userAgent: _ua(request),
    );
    return jsonOk(result.toJson(), status: 201);
  }

  Future<Response> _register(Request request) async {
    final body = await readJson(request);
    final result = await auth.register(
      name: body.reqString('name', max: 120),
      username: body.reqString('username', max: 30),
      email: body.reqString('email', max: 254),
      password: (body['password'] as String?) ?? '',
      phone: body['phone'] is String ? body['phone']! as String : null,
      userAgent: _ua(request),
    );
    return jsonOk(result.toJson(), status: 201);
  }

  Future<Response> _exchange(Request request) async {
    final body = await readJson(request);
    final result = await auth.exchange(body.reqString('code', max: 200), userAgent: _ua(request));
    return jsonOk(result.toJson());
  }

  SocialProvider _provider(String name) {
    final p = SocialProvider.tryParse(name);
    if (p == null) throw ApiError.notFound();
    return p;
  }

  Response _socialStart(Request request, String provider) {
    final p = _provider(provider);
    final url = social.authorizeUrl(p);
    if (p != SocialProvider.cognito) return Response.found(url);
    return Response.found(url, headers: {
      'cache-control': 'no-store',
      'set-cookie': _cognitoCookie(url.queryParameters['state']!, 600),
    });
  }

  static const _cognitoCookieName = 'radar_cognito_state';

  String _cognitoCookie(String value, int maxAge) {
    final secure = Uri.parse(config.apiUrl).scheme == 'https' ? '; Secure' : '';
    return '$_cognitoCookieName=$value; Path=/v1/auth/cognito/callback; Max-Age=$maxAge; HttpOnly; SameSite=Lax$secure';
  }

  bool _hasCognitoState(Request request, String? state) {
    if (state == null) return false;
    final cookies = request.headers['cookie']?.split(';') ?? const <String>[];
    return cookies.any((cookie) => cookie.trim() == '$_cognitoCookieName=$state');
  }

  // ------------------------------------------------- modo de teste
  SocialProvider _mockProvider(String name) {
    final p = _provider(name);
    if (!social.isMock(p)) throw ApiError.notFound();
    return p;
  }

  Response _mockPage(Request request, String provider) {
    final p = _mockProvider(provider);
    final state = request.url.queryParameters['state'];
    if (!social.validState(state)) {
      return Response.found(social.loginErrorUrl('Pedido de login inválido ou expirado.'));
    }
    return _html(mockLoginPage(provider: p, state: state!));
  }

  Future<Response> _mockSubmit(Request request, String provider) async {
    final p = _mockProvider(provider);
    final text = await request.readAsString();
    final form = text.isEmpty ? <String, String>{} : Uri.splitQueryString(text);
    final state = form['state'];
    if (!social.validState(state)) {
      return Response.found(social.loginErrorUrl('Pedido de login inválido ou expirado.'));
    }
    if (form['cancel'] != null) {
      // Igual ao provedor real quando a pessoa cancela.
      return Response.found(Uri.parse(social.redirectUri(p))
          .replace(queryParameters: {'error': 'access_denied', 'state': state!}));
    }
    final name = (form['name'] ?? '').trim();
    final email = (form['email'] ?? '').trim();
    if (!isValidEmail(email) || name.length > 120) {
      return _html(
        mockLoginPage(provider: p, state: state!, name: name, email: email, error: 'Informe um e-mail válido.'),
        status: 422,
      );
    }
    // Volta pelo MESMO callback do provedor real, com um código assinado.
    final code = social.mockCode(p, name: name, email: email);
    return Response.found(Uri.parse(social.redirectUri(p))
        .replace(queryParameters: {'code': code, 'state': state!}));
  }

  Response _html(String body, {int status = 200}) => Response(
        status,
        body: body,
        headers: {
          'content-type': 'text/html; charset=utf-8',
          'content-security-policy':
              "default-src 'none'; style-src 'unsafe-inline'; frame-ancestors 'none'",
          'x-frame-options': 'DENY',
        },
      );

  Future<Response> _socialCallbackGet(Request request, String provider) async {
    final p = _provider(provider);
    final q = request.url.queryParameters;
    final state = q['state'];
    final cognito = p == SocialProvider.cognito;
    final target = cognito && !_hasCognitoState(request, state)
        ? social.loginErrorUrl('O pedido de login expirou. Tente de novo.')
        : await social.complete(p, code: q['code'], state: state, error: q['error']);
    return Response.found(target, headers: cognito ? {
      'cache-control': 'no-store',
      'set-cookie': _cognitoCookie('', 0),
    } : null);
  }

  /// A Apple devolve os dados por POST (form_post).
  Future<Response> _socialCallbackPost(Request request, String provider) async {
    final p = _provider(provider);
    if (p == SocialProvider.cognito) throw ApiError.notFound();
    final text = await request.readAsString();
    final form = text.isEmpty ? <String, String>{} : Uri.splitQueryString(text);
    final target = await social.complete(
      p,
      code: form['code'],
      state: form['state'],
      error: form['error'],
      appleUserJson: form['user'],
    );
    return Response.found(target);
  }
}
