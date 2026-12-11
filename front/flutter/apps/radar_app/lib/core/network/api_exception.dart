/// Erro de chamada à API, já com mensagem pronta para mostrar na tela.
class ApiException implements Exception {
  const ApiException({
    required this.message,
    this.status,
    this.code = 'unknown',
    this.extra = const {},
  });

  final String message;

  /// Status HTTP, ou `null` quando nem chegou ao servidor.
  final int? status;

  /// Código estável da API (invalid_credentials, locked, ...).
  final String code;

  /// Campos extras do erro (attemptsLeft, retryAfterSeconds...).
  final Map<String, dynamic> extra;

  bool get isNetwork => code == 'network';
  bool get isUnauthorized => status == 401;
  bool get isForbidden => status == 403;

  @override
  String toString() => 'ApiException($status, $code, $message)';
}

/// Mensagem amigável para qualquer erro capturado numa tela.
String errorMessage(Object error) {
  if (error is ApiException) return error.message;
  return 'Algo deu errado. Tente de novo.';
}
