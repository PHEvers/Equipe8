/// Nível de força exibido ao criar uma senha.
enum PasswordStrength { weak, medium, strong }

/// Resultado da checagem de cada regra da senha.
class PasswordCheck {
  const PasswordCheck({
    required this.hasMinLength,
    required this.hasUppercase,
    required this.hasDigit,
    required this.hasSpecial,
    required this.length,
  });

  final bool hasMinLength;
  final bool hasUppercase;
  final bool hasDigit;
  final bool hasSpecial;
  final int length;

  /// Verdadeiro quando todas as regras foram atendidas.
  bool get isValid => hasMinLength && hasUppercase && hasDigit && hasSpecial;

  PasswordStrength get strength {
    if (!isValid) return PasswordStrength.weak;
    return length >= PasswordPolicy.strongLength
        ? PasswordStrength.strong
        : PasswordStrength.medium;
  }
}

/// Regras de senha da tela "Crie uma nova senha".
abstract final class PasswordPolicy {
  static const int minLength = 8;
  static const int strongLength = 10;

  static final RegExp _upper = RegExp(r'\p{Lu}', unicode: true);
  static final RegExp _digit = RegExp(r'\d');
  static final RegExp _special = RegExp(r'[^\p{L}\p{N}\s]', unicode: true);

  static PasswordCheck check(String password) {
    return PasswordCheck(
      hasMinLength: password.length >= minLength,
      hasUppercase: _upper.hasMatch(password),
      hasDigit: _digit.hasMatch(password),
      hasSpecial: _special.hasMatch(password),
      length: password.length,
    );
  }
}
