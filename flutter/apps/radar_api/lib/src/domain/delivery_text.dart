/// Transforma uma mensagem de commit/PR em uma frase simples, sem IA.
/// É o texto padrão quando nenhum provedor de IA está ligado.
String plainSummary(String raw) {
  var s = raw.trim();
  final match = RegExp(r'^(\w+)(\([^)]*\))?!?:\s*(.*)$').firstMatch(s);
  var type = '';
  var scope = '';
  if (match != null) {
    type = match.group(1)!.toLowerCase();
    scope = (match.group(2) ?? '').replaceAll(RegExp(r'[()]'), '');
    s = match.group(3)!;
  }
  if (s.isEmpty) return 'Entrega registrada.';
  final first = s.substring(0, 1).toUpperCase() + s.substring(1);
  final where = scope.isEmpty ? '' : ' ($scope)';
  final end = first.endsWith('.') ? first : '$first.';
  switch (type) {
    case 'feat':
      return 'Nova funcionalidade$where: $end';
    case 'fix':
      return 'Correção$where: $end';
    case 'perf':
      return 'Melhoria de desempenho$where: $end';
    default:
      return end;
  }
}

/// Commits de manutenção (chore, deps, ci...) não aparecem para a diretoria.
bool isMaintenance(String raw) {
  final m = RegExp(r'^(\w+)').firstMatch(raw.trim().toLowerCase());
  const types = {'chore', 'ci', 'build', 'refactor', 'style', 'test', 'docs', 'deps', 'bump'};
  return m != null && types.contains(m.group(1));
}
