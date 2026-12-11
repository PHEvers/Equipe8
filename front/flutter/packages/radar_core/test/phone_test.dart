// Contrato: normalizeBrPhone / formatBrPhone exportados por radar_core.
import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  group('normalizeBrPhone', () {
    test('aceita celular em vários formatos', () {
      for (final input in [
        '(47) 99999-0000',
        '47999990000',
        '+55 47 99999-0000',
        '+5547999990000',
        '55 (47) 99999-0000',
        ' 47 9 9999 0000 ',
        '47.99999.0000',
      ]) {
        expect(normalizeBrPhone(input), '+5547999990000', reason: input);
      }
    });

    test('aceita fixo de 8 dígitos', () {
      expect(normalizeBrPhone('(47) 3333-4444'), '+554733334444');
      expect(normalizeBrPhone('4733334444'), '+554733334444');
      expect(normalizeBrPhone('+55 11 3333-4444'), '+551133334444');
    });

    test('recusa números inválidos', () {
      for (final input in [
        '',
        '   ',
        '123',
        '99999-0000', // sem DDD
        '(4) 99999-0000', // DDD com 1 dígito
        '(047) 99999-00000', // dígitos demais
        '479999900001234',
        'abc',
        '(47) 9999A-0000', // letra no meio
        '+1 415 555 0100', // outro país
      ]) {
        expect(normalizeBrPhone(input), isNull, reason: input);
      }
    });

    test('resultado sempre começa com +55 e só tem dígitos depois', () {
      final n = normalizeBrPhone('(11) 98765-4321')!;
      expect(n, startsWith('+55'));
      expect(RegExp(r'^\+\d+$').hasMatch(n), isTrue);
      expect(n.length, anyOf(13, 14));
    });

    test('é idempotente', () {
      final once = normalizeBrPhone('(47) 99999-0000')!;
      expect(normalizeBrPhone(once), once);
    });
  });

  group('formatBrPhone', () {
    test('formata celular', () {
      expect(formatBrPhone('+5547999990000'), '(47) 99999-0000');
    });

    test('formata fixo', () {
      expect(formatBrPhone('+554733334444'), '(47) 3333-4444');
    });

    test('ida e volta preserva o número', () {
      for (final raw in ['(47) 99999-0000', '(11) 3333-4444', '(21) 98765-4321']) {
        expect(formatBrPhone(normalizeBrPhone(raw)!), raw);
      }
    });
  });
}
