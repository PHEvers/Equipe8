/// Similaridade simples entre textos (coeficiente de Dice sobre palavras).
///
/// Serve de fallback quando nenhum provedor de IA está configurado e como
/// pré-filtro para a IA. Não entende sinônimos.
abstract final class TextSimilarity {
  static const Set<String> _stop = {
    'de', 'da', 'do', 'das', 'dos', 'em', 'no', 'na', 'nos', 'nas', 'ao',
    'aos', 'para', 'por', 'com', 'sem', 'uma', 'uns', 'umas', 'que', 'ou',
    'e', 'a', 'o', 'as', 'os', 'um',
  };

  static const Map<String, String> _accents = {
    'á': 'a', 'à': 'a', 'â': 'a', 'ã': 'a', 'ä': 'a',
    'é': 'e', 'è': 'e', 'ê': 'e', 'ë': 'e',
    'í': 'i', 'ì': 'i', 'î': 'i', 'ï': 'i',
    'ó': 'o', 'ò': 'o', 'ô': 'o', 'õ': 'o', 'ö': 'o',
    'ú': 'u', 'ù': 'u', 'û': 'u', 'ü': 'u',
    'ç': 'c',
  };

  static String _fold(String text) {
    final buffer = StringBuffer();
    for (final rune in text.toLowerCase().runes) {
      final ch = String.fromCharCode(rune);
      buffer.write(_accents[ch] ?? ch);
    }
    return buffer.toString();
  }

  static Set<String> tokens(String text) {
    final result = <String>{};
    for (final raw in _fold(text).split(RegExp(r'[^a-z0-9]+'))) {
      if (raw.length < 3 || _stop.contains(raw)) continue;
      // Plural simples: "clientes" e "cliente" contam como a mesma palavra.
      final word = raw.length > 3 && raw.endsWith('s')
          ? raw.substring(0, raw.length - 1)
          : raw;
      result.add(word);
    }
    return result;
  }

  /// Valor de 0 a 1.
  static double dice(String a, String b) {
    final ta = tokens(a);
    final tb = tokens(b);
    if (ta.isEmpty || tb.isEmpty) return 0;
    final shared = ta.intersection(tb).length;
    return 2 * shared / (ta.length + tb.length);
  }

  /// Valor de 0 a 100, arredondado.
  static int percent(String a, String b) => (dice(a, b) * 100).round();
}
