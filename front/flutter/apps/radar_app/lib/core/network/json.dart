/// Objeto JSON como chega da API.
typedef Json = Map<String, dynamic>;

/// Leitura tolerante: campo ausente ou de outro tipo vira o valor padrão
/// em vez de derrubar a tela.
extension JsonReader on Map<String, dynamic> {
  String s(String key, [String fallback = '']) {
    final v = this[key];
    return v is String ? v : fallback;
  }

  String? sOrNull(String key) {
    final v = this[key];
    return v is String ? v : null;
  }

  int i(String key, [int fallback = 0]) {
    final v = this[key];
    return v is num ? v.toInt() : fallback;
  }

  int? iOrNull(String key) {
    final v = this[key];
    return v is num ? v.toInt() : null;
  }

  double n(String key, [double fallback = 0]) {
    final v = this[key];
    return v is num ? v.toDouble() : fallback;
  }

  double? nOrNull(String key) {
    final v = this[key];
    return v is num ? v.toDouble() : null;
  }

  bool b(String key, [bool fallback = false]) {
    final v = this[key];
    return v is bool ? v : fallback;
  }

  Json obj(String key) {
    final v = this[key];
    return v is Map ? v.cast<String, dynamic>() : <String, dynamic>{};
  }

  Json? mapOrNull(String key) {
    final v = this[key];
    return v is Map ? v.cast<String, dynamic>() : null;
  }

  List<Json> list(String key) {
    final v = this[key];
    if (v is! List) return <Json>[];
    return [for (final e in v) if (e is Map) e.cast<String, dynamic>()];
  }

  List<String> strings(String key) {
    final v = this[key];
    if (v is! List) return <String>[];
    return [for (final e in v) if (e is String) e];
  }

  List<int> ints(String key) {
    final v = this[key];
    if (v is! List) return <int>[];
    return [for (final e in v) if (e is num) e.toInt()];
  }

  /// Lista de números que aceita `null` (pontos ainda sem valor).
  List<num?> numsOrNull(String key) {
    final v = this[key];
    if (v is! List) return <num?>[];
    return [for (final e in v) e is num ? e : null];
  }
}
