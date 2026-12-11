import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  group('PasswordPolicy', () {
    test('rejeita senha curta', () {
      final check = PasswordPolicy.check('Ab1!');
      expect(check.hasMinLength, isFalse);
      expect(check.isValid, isFalse);
    });

    test('exige letra maiúscula, número e caractere especial', () {
      expect(PasswordPolicy.check('senha123!').hasUppercase, isFalse);
      expect(PasswordPolicy.check('Senhaaaa!').hasDigit, isFalse);
      expect(PasswordPolicy.check('Senha1234').hasSpecial, isFalse);
    });

    test('aceita acentuação como maiúscula', () {
      expect(PasswordPolicy.check('Álvaro12!').hasUppercase, isTrue);
    });

    test('senha com 8 caracteres e todas as regras é média', () {
      final check = PasswordPolicy.check('Senha12!');
      expect(check.isValid, isTrue);
      expect(check.strength, PasswordStrength.medium);
    });

    test('senha com 10 ou mais caracteres e todas as regras é forte', () {
      final check = PasswordPolicy.check('Senha12345!');
      expect(check.strength, PasswordStrength.strong);
    });

    test('senha inválida é sempre fraca', () {
      expect(PasswordPolicy.check('senhasenhasenha').strength,
          PasswordStrength.weak);
    });
  });
}
