/// Telefones brasileiros: validação e formatação compartilhadas entre o app
/// e a API.
///
/// Aceita formatos comuns como `(47) 99999-0000`, `47999990000`,
/// `+55 47 99999-0000` e `0 47 3333-0000`. O formato guardado é
/// `+55` + DDD + número, só dígitos (ex.: `+5547999990000`).
library;

final RegExp _allowedChars = RegExp(r'^[0-9\s()+\-.]+$');

/// Normaliza para `+55DDDNUMERO`. Devolve `null` se o número for inválido.
///
/// Regras: DDD com dois dígitos de 1 a 9; celular com 9 dígitos começando
/// por 9; fixo com 8 dígitos começando por 2, 3, 4 ou 5.
String? normalizeBrPhone(String input) {
  final raw = input.trim();
  if (raw.isEmpty || !_allowedChars.hasMatch(raw)) return null;
  // "+" só pode aparecer no início.
  if (raw.lastIndexOf('+') > 0) return null;
  var digits = raw.replaceAll(RegExp(r'[^0-9]'), '');
  final hadPlus = raw.startsWith('+');

  if (hadPlus) {
    // Com "+", o código do país é obrigatório e precisa ser 55.
    if (!digits.startsWith('55')) return null;
    digits = digits.substring(2);
  } else if (digits.startsWith('55') && (digits.length == 12 || digits.length == 13)) {
    digits = digits.substring(2);
  } else if (digits.startsWith('0') && (digits.length == 11 || digits.length == 12)) {
    // Prefixo de longa distância (ex.: 0 47 ...).
    digits = digits.substring(1);
  }

  if (digits.length != 10 && digits.length != 11) return null;
  final ddd1 = digits.codeUnitAt(0) - 48;
  final ddd2 = digits.codeUnitAt(1) - 48;
  if (ddd1 < 1 || ddd2 < 1) return null;
  final first = digits.codeUnitAt(2) - 48;
  if (digits.length == 11 && first != 9) return null;
  if (digits.length == 10 && (first < 2 || first > 5)) return null;
  return '+55$digits';
}

/// Formata para exibição: `(47) 99999-0000` ou `(47) 3333-0000`.
///
/// Aceita o valor normalizado ou qualquer formato que [normalizeBrPhone]
/// entenda; se não for um telefone válido, devolve o texto como veio.
String formatBrPhone(String normalized) {
  final n = normalizeBrPhone(normalized);
  if (n == null) return normalized;
  final d = n.substring(3);
  final ddd = d.substring(0, 2);
  final rest = d.substring(2);
  final split = rest.length - 4;
  return '($ddd) ${rest.substring(0, split)}-${rest.substring(split)}';
}
