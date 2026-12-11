import 'dart:convert';

import 'package:radar_api/radar_api.dart';
import 'package:shelf/shelf.dart';

const String demoPassword = 'Radar@2026!';

AppConfig testConfig([Map<String, String> extra = const {}]) => AppConfig.fromMap({
      'APP_ENV': 'test',
      'JWT_SECRET': 'test-secret-test-secret-test-secret-123456',
      'SEED_DEMO': 'true',
      'APP_URL': 'http://localhost:3000',
      'API_URL': 'http://localhost:8080',
      'AUTH_RATE_LIMIT_PER_MINUTE': '1000',
      ...extra,
    });

class TestApi {
  TestApi(this.runtime, this.mailer);

  final Runtime runtime;
  final ConsoleMailer mailer;

  /// Sobe a API em memória. [clock] permite simular a passagem do tempo
  /// (bloqueio de login, expiração de código, etc.).
  static Future<TestApi> start([
    Map<String, String> extra = const {},
    Clock clock = const Clock(),
  ]) async {
    final mailer = ConsoleMailer(log: (_) {});
    final runtime = await createRuntime(
      testConfig(extra),
      store: MemoryDocStore(),
      mailer: mailer,
      clock: clock,
      log: (_) {},
    );
    return TestApi(runtime, mailer);
  }

  /// Último código de 6 dígitos enviado por e-mail.
  String lastCode() =>
      RegExp(r'\b(\d{6})\b').allMatches(mailer.outbox.last.text).last.group(1)!;

  Future<ApiResponse> call(
    String method,
    String path, {
    Object? body,
    String? token,
    Map<String, String> headers = const {},
  }) async {
    final request = Request(
      method,
      Uri.parse('http://localhost$path'),
      body: body == null ? null : jsonEncode(body),
      headers: {
        if (body != null) 'content-type': 'application/json',
        if (token != null) 'authorization': 'Bearer $token',
        ...headers,
      },
    );
    final response = await runtime.handler(request);
    final bytes = await response.read().expand((c) => c).toList();
    return ApiResponse(response.statusCode, bytes, response.headers);
  }

  Future<ApiResponse> get(String path, {String? token}) => call('GET', path, token: token);

  /// Envia um formulário HTML (application/x-www-form-urlencoded).
  Future<ApiResponse> form(String path, Map<String, String> fields) async {
    final request = Request(
      'POST',
      Uri.parse('http://localhost$path'),
      body: Uri(queryParameters: fields).query,
      headers: {'content-type': 'application/x-www-form-urlencoded'},
    );
    final response = await runtime.handler(request);
    final bytes = await response.read().expand((c) => c).toList();
    return ApiResponse(response.statusCode, bytes, response.headers);
  }

  Future<ApiResponse> patch(String path, {Object? body, String? token}) =>
      call('PATCH', path, body: body ?? <String, Object?>{}, token: token);

  Future<ApiResponse> post(String path, {Object? body, String? token}) =>
      call('POST', path, body: body ?? <String, Object?>{}, token: token);

  /// Entra como um usuário do seed e devolve o token de acesso.
  Future<String> login(String username, {String password = demoPassword}) async {
    final r = await post('/v1/auth/login', body: {'login': username, 'password': password});
    if (r.status != 200) throw StateError('login falhou ($username): ${r.status} ${r.text}');
    return r.json['accessToken']! as String;
  }

  Future<void> close() => runtime.close();
}

class ApiResponse {
  ApiResponse(this.status, this.bytes, this.headers);

  final int status;
  final List<int> bytes;
  final Map<String, String> headers;

  String get text => utf8.decode(bytes);

  Map<String, Object?> get json => (jsonDecode(text) as Map).cast<String, Object?>();

  String get errorCode => ((json['error']! as Map)['code']) as String;
}
