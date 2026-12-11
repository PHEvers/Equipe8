import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  group('isValidEmail', () {
    test('aceita e-mail corporativo', () {
      expect(isValidEmail('ana.lima@empresa.com'), isTrue);
      expect(isValidEmail('  ana.lima@empresa.com '), isTrue);
    });

    test('rejeita formatos inválidos', () {
      expect(isValidEmail(''), isFalse);
      expect(isValidEmail('ana.lima'), isFalse);
      expect(isValidEmail('ana@empresa'), isFalse);
      expect(isValidEmail('ana lima@empresa.com'), isFalse);
    });
  });

  group('maskEmail', () {
    test('mantém o início e esconde o resto', () {
      expect(maskEmail('ana.lima@empresa.com'), 'ana.l•••@empresa.com');
    });

    test('trata usuário curto', () {
      expect(maskEmail('jo@x.com'), 'j•••@x.com');
    });

    test('devolve o texto original se não for e-mail', () {
      expect(maskEmail('sem-arroba'), 'sem-arroba');
    });
  });
}
