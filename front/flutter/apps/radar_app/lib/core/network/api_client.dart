import 'dart:async';

import 'package:dio/dio.dart';

import 'api_exception.dart';
import 'json.dart';
import 'token_store.dart';

/// Cliente HTTP do Radar.
///
/// - Coloca o token de acesso em cada chamada.
/// - Se a API responder 401, troca o refresh token por um novo par e repete
///   a chamada uma vez (várias chamadas ao mesmo tempo esperam a mesma troca).
/// - Converte erros em [ApiException] com mensagem em português.
///
/// Os testes herdam desta classe e sobrescrevem [request].
class ApiClient {
  ApiClient({
    required this.baseUrl,
    required this.tokens,
    this.onSessionExpired,
    Dio? dio,
  })  : _dio = dio ??
            Dio(BaseOptions(
              baseUrl: baseUrl,
              connectTimeout: const Duration(seconds: 15),
              receiveTimeout: const Duration(seconds: 30),
              headers: {'accept': 'application/json'},
            )),
        _refreshDio = Dio(BaseOptions(
          baseUrl: baseUrl,
          connectTimeout: const Duration(seconds: 15),
          receiveTimeout: const Duration(seconds: 30),
        ));

  final String baseUrl;
  final TokenStore tokens;
  final void Function()? onSessionExpired;
  final Dio _dio;
  final Dio _refreshDio;

  Future<bool>? _refreshing;

  /// Caminhos que não levam token nem tentam renovar a sessão.
  static bool _isPublic(String path) => path.startsWith('/v1/auth/');

  /// Chamada genérica. Devolve o JSON decodificado (mapa, lista ou null).
  Future<Object?> request(
    String method,
    String path, {
    Object? data,
    Map<String, dynamic>? query,
  }) async {
    final response = await _send(method, path, data: data, query: query, retry: true);
    return response.data;
  }

  Future<Response<Object?>> _send(
    String method,
    String path, {
    Object? data,
    Map<String, dynamic>? query,
    required bool retry,
  }) async {
    final headers = <String, dynamic>{};
    if (!_isPublic(path)) {
      final access = await tokens.readAccess();
      if (access != null) headers['authorization'] = 'Bearer $access';
    }
    try {
      return await _dio.request<Object?>(
        path,
        data: data,
        queryParameters: query,
        options: Options(method: method, headers: headers),
      );
    } on DioException catch (e) {
      final unauthorized = e.response?.statusCode == 401;
      if (unauthorized && retry && !_isPublic(path)) {
        final ok = await _refreshOnce();
        if (ok) {
          return _send(method, path, data: data, query: query, retry: false);
        }
        onSessionExpired?.call();
      }
      throw _toException(e);
    }
  }

  Future<bool> _refreshOnce() {
    return _refreshing ??= _doRefresh().whenComplete(() => _refreshing = null);
  }

  Future<bool> _doRefresh() async {
    final refresh = await tokens.readRefresh();
    if (refresh == null) return false;
    try {
      final res = await _refreshDio.post<Object?>(
        '/v1/auth/refresh',
        data: {'refreshToken': refresh},
      );
      final body = res.data;
      if (body is Map) {
        final json = body.cast<String, dynamic>();
        await tokens.save(
          access: json.s('accessToken'),
          refresh: json.s('refreshToken'),
        );
        return true;
      }
      return false;
    } on DioException {
      await tokens.clear();
      return false;
    }
  }

  ApiException _toException(DioException e) {
    final status = e.response?.statusCode;
    final body = e.response?.data;
    if (body is Map && body['error'] is Map) {
      final err = (body['error'] as Map).cast<String, dynamic>();
      return ApiException(
        status: status,
        code: err.s('code', 'unknown'),
        message: err.s('message', 'Algo deu errado. Tente de novo.'),
        extra: err,
      );
    }
    switch (e.type) {
      case DioExceptionType.connectionTimeout:
      case DioExceptionType.sendTimeout:
      case DioExceptionType.receiveTimeout:
      case DioExceptionType.connectionError:
        return const ApiException(
          code: 'network',
          message: 'Não foi possível falar com o servidor. Confira a conexão e tente de novo.',
        );
      default:
        return ApiException(
          status: status,
          message: status == null
              ? 'Não foi possível falar com o servidor.'
              : 'O servidor respondeu com erro ($status).',
        );
    }
  }

  // ---- atalhos
  Future<Json> getMap(String path, {Map<String, dynamic>? query}) async =>
      _asMap(await request('GET', path, query: query));

  Future<Json> postMap(String path, {Object? data}) async =>
      _asMap(await request('POST', path, data: data ?? <String, dynamic>{}));

  Future<Json> patchMap(String path, {Object? data}) async =>
      _asMap(await request('PATCH', path, data: data ?? <String, dynamic>{}));

  Future<void> delete(String path) async {
    await request('DELETE', path);
  }

  Json _asMap(Object? body) =>
      body is Map ? body.cast<String, dynamic>() : <String, dynamic>{};
}
