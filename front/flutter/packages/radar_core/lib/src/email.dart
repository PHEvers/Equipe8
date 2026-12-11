final RegExp _emailPattern = RegExp(r'^[^\s@]+@[^\s@]+\.[^\s@]+$');

/// Validação simples de formato. A confirmação real é feita pelo código
/// enviado ao e-mail.
bool isValidEmail(String value) => _emailPattern.hasMatch(value.trim());

/// Esconde parte do e-mail, como na tela "Verifique seu e-mail":
/// `ana.lima@empresa.com` vira `ana.l•••@empresa.com`.
String maskEmail(String email) {
  final at = email.indexOf('@');
  if (at <= 0) return email;
  final local = email.substring(0, at);
  final domain = email.substring(at);
  final visible = local.length <= 2
      ? 1
      : (local.length - 1 < 5 ? local.length - 1 : 5);
  return '${local.substring(0, visible)}•••$domain';
}
