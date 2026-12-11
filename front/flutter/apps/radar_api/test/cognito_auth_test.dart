import 'package:test/test.dart';

import 'support.dart';

void main() {
  late TestApi api;

  setUp(() async {
    api = await TestApi.start({
      'APP_URL': 'https://radar.example/flutter/index.html',
      'API_URL': 'https://radar.example',
      'COGNITO_DOMAIN': 'radar-test.auth.us-east-1.amazoncognito.com',
      'COGNITO_CLIENT_ID': 'public-client',
      'COGNITO_USERS': '{}',
    });
  });

  tearDown(() => api.close());

  test('Cognito usa PKCE e protege state com um cookie do navegador', () async {
    final start = await api.get('/v1/auth/cognito/start');
    expect(start.status, 302);
    final authorize = Uri.parse(start.headers['location']!);
    expect(authorize.queryParameters['code_challenge_method'], 'S256');
    expect(authorize.queryParameters['code_challenge'], hasLength(43));
    expect(
      authorize.queryParameters['redirect_uri'],
      'https://radar.example/v1/auth/cognito/callback',
    );
    final state = authorize.queryParameters['state']!;
    final cookie = start.headers['set-cookie']!;
    expect(cookie, contains('radar_cognito_state=$state'));
    expect(cookie, contains('HttpOnly; SameSite=Lax; Secure'));

    final callback = await api.get('/v1/auth/cognito/callback?state=$state&code=example');
    expect(callback.status, 302);
    final target = Uri.parse(callback.headers['location']!);
    expect(target.path, '/flutter/index.html');
    expect(target.fragment, startsWith('/login?error='));
    expect(callback.headers['set-cookie'], contains('Max-Age=0'));

    final canceled = await api.call(
      'GET',
      '/v1/auth/cognito/callback?state=$state&error=access_denied',
      headers: {'cookie': cookie.split(';').first},
    );
    final redirect = Uri.parse(canceled.headers['location']!);
    expect(redirect.path, '/flutter/index.html');
    expect(Uri.splitQueryString(redirect.fragment.split('?').last)['error'],
        'Login cancelado ou recusado.');
  });
}
