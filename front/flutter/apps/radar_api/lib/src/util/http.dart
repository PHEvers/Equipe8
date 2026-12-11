import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:shelf/shelf.dart';

/// Erro de negócio com status HTTP e código estável para o app.
class ApiError implements Exception {
  ApiError(this.status, this.code, this.message, [this.extra]);

  final int status;
  final String code;
  final String message;
  final Map<String, Object?>? extra;

  factory ApiError.badRequest(String message, [String code = 'bad_request']) =>
      ApiError(400, code, message);
  factory ApiError.unauthorized([String message = 'Faça login para continuar.']) =>
      ApiError(401, 'unauthorized', message);
  factory ApiError.forbidden([String message = 'Você não tem acesso a esta área.']) =>
      ApiError(403, 'forbidden', message);
  factory ApiError.notFound([String message = 'Não encontrado.']) =>
      ApiError(404, 'not_found', message);
  factory ApiError.unprocessable(String message, [String code = 'invalid']) =>
      ApiError(422, code, message);

  @override
  String toString() => 'ApiError($status, $code, $message)';
}

const Map<String, String> _jsonHeaders = {
  'content-type': 'application/json; charset=utf-8',
};

Response jsonOk(Object? body, {int status = 200}) =>
    Response(status, body: jsonEncode(body), headers: _jsonHeaders);

Response jsonError(ApiError e) => Response(
      e.status,
      body: jsonEncode({
        'error': {'code': e.code, 'message': e.message, ...?e.extra},
      }),
      headers: _jsonHeaders,
    );

/// Lê o corpo como objeto JSON. Corpo vazio vira `{}`.
Future<Map<String, Object?>> readJson(Request request) async {
  final text = await request.readAsString();
  if (text.trim().isEmpty) return <String, Object?>{};
  final Object? decoded;
  try {
    decoded = jsonDecode(text);
  } on FormatException {
    throw ApiError.badRequest('O corpo da requisição não é um JSON válido.');
  }
  if (decoded is! Map) {
    throw ApiError.badRequest('Esperava um objeto JSON.');
  }
  return decoded.cast<String, Object?>();
}

/// Campos do corpo, com validação de tipo.
extension BodyReader on Map<String, Object?> {
  String reqString(String key, {int max = 500}) {
    final v = this[key];
    if (v is! String || v.trim().isEmpty) {
      throw ApiError.unprocessable('Informe "$key".', 'missing_$key');
    }
    final t = v.trim();
    if (t.length > max) {
      throw ApiError.unprocessable('"$key" é longo demais.', 'too_long_$key');
    }
    return t;
  }

  String? optString(String key, {int max = 2000}) {
    final v = this[key];
    if (v == null) return null;
    if (v is! String) throw ApiError.unprocessable('"$key" deve ser texto.');
    final t = v.trim();
    if (t.length > max) {
      throw ApiError.unprocessable('"$key" é longo demais.', 'too_long_$key');
    }
    return t.isEmpty ? null : t;
  }

  int? optInt(String key) {
    final v = this[key];
    if (v == null) return null;
    if (v is num) return v.toInt();
    if (v is String) return int.tryParse(v);
    throw ApiError.unprocessable('"$key" deve ser número.');
  }

  bool? optBool(String key) {
    final v = this[key];
    if (v == null) return null;
    if (v is bool) return v;
    throw ApiError.unprocessable('"$key" deve ser verdadeiro ou falso.');
  }

  List<String> stringList(String key) {
    final v = this[key];
    if (v == null) return const [];
    if (v is! List) throw ApiError.unprocessable('"$key" deve ser uma lista.');
    return [for (final e in v) if (e is String && e.trim().isNotEmpty) e.trim()];
  }
}

/// Converte ApiError em JSON e esconde detalhes de erros inesperados.
Middleware errorMiddleware({void Function(Object, StackTrace)? onError}) {
  return (Handler inner) {
    return (Request request) async {
      try {
        return await inner(request);
      } on ApiError catch (e) {
        return jsonError(e);
      } on HijackException {
        rethrow;
      } catch (e, st) {
        onError?.call(e, st);
        return jsonError(ApiError(500, 'internal_error', 'Algo deu errado. Tente de novo em instantes.'));
      }
    };
  };
}

/// Cabeçalhos de segurança básicos para uma API JSON.
Middleware securityHeaders() {
  return (Handler inner) {
    return (Request request) async {
      final response = await inner(request);
      return response.change(headers: {
        'x-content-type-options': 'nosniff',
        'referrer-policy': 'no-referrer',
        if (!response.headers.containsKey('cache-control')) 'cache-control': 'no-store',
      });
    };
  };
}

/// CORS: libera só as origens configuradas. Em desenvolvimento, qualquer
/// `localhost` (o Flutter web usa porta aleatória por padrão).
Middleware corsMiddleware({required List<String> allowedOrigins, required bool isProduction}) {
  bool allowed(String origin) {
    if (allowedOrigins.contains(origin)) return true;
    if (isProduction) return false;
    final uri = Uri.tryParse(origin);
    return uri != null && (uri.host == 'localhost' || uri.host == '127.0.0.1');
  }

  return (Handler inner) {
    return (Request request) async {
      final origin = request.headers['origin'];
      final ok = origin != null && allowed(origin);
      final cors = <String, String>{
        if (ok) 'access-control-allow-origin': origin,
        'vary': 'Origin',
      };
      if (request.method == 'OPTIONS') {
        return Response(
          204,
          headers: {
            ...cors,
            if (ok) ...{
              'access-control-allow-methods': 'GET, POST, PUT, PATCH, DELETE, OPTIONS',
              'access-control-allow-headers': 'authorization, content-type, x-api-key',
              'access-control-max-age': '600',
            },
          },
        );
      }
      final response = await inner(request);
      return response.change(headers: cors);
    };
  };
}

/// Limite de requisições por IP em janela de 1 minuto (em memória).
class RateLimiter {
  RateLimiter({required this.perMinute, this.trustProxy = false});

  final int perMinute;
  final bool trustProxy;
  final Map<String, List<DateTime>> _hits = {};

  String _ip(Request request) {
    if (trustProxy) {
      final fwd = request.headers['x-forwarded-for'];
      if (fwd != null && fwd.isNotEmpty) return fwd.split(',').first.trim();
    }
    final info = request.context['shelf.io.connection_info'];
    if (info is HttpConnectionInfo) return info.remoteAddress.address;
    return 'unknown';
  }

  bool allow(Request request, {DateTime? now}) {
    final t = now ?? DateTime.now();
    final key = _ip(request);
    final list = _hits.putIfAbsent(key, () => <DateTime>[]);
    list.removeWhere((h) => t.difference(h) > const Duration(minutes: 1));
    if (list.length >= perMinute) return false;
    list.add(t);
    if (_hits.length > 5000) {
      _hits.removeWhere((_, v) => v.isEmpty || t.difference(v.last) > const Duration(minutes: 1));
    }
    return true;
  }

  Middleware middleware({String pathPrefix = 'v1/auth'}) {
    return (Handler inner) {
      return (Request request) {
        if (request.url.path.startsWith(pathPrefix) && !allow(request)) {
          return jsonError(ApiError(429, 'rate_limited', 'Muitas tentativas. Aguarde um minuto.'));
        }
        return inner(request);
      };
    };
  }
}

/// Registra método, caminho, status e duração (sem corpo nem cabeçalhos).
Middleware accessLog(void Function(String) log) {
  return (Handler inner) {
    return (Request request) async {
      final sw = Stopwatch()..start();
      final response = await inner(request);
      log('${request.method} /${request.url.path} ${response.statusCode} ${sw.elapsedMilliseconds}ms');
      return response;
    };
  };
}
