import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

String _d(DateTime d) =>
    '${d.year}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';

void main() {
  group('PasswordPolicy · casos de borda', () {
    test('exatamente 7 caracteres não basta; 8 basta', () {
      expect(PasswordPolicy.check('Senh1!a').hasMinLength, isFalse);
      expect(PasswordPolicy.check('Senh1!ab').hasMinLength, isTrue);
    });

    test('senha vazia é fraca e não atende nenhuma regra', () {
      final check = PasswordPolicy.check('');
      expect(check.isValid, isFalse);
      expect(check.hasMinLength, isFalse);
      expect(check.hasUppercase, isFalse);
      expect(check.hasDigit, isFalse);
      expect(check.hasSpecial, isFalse);
      expect(check.strength, PasswordStrength.weak);
    });

    test('espaço não conta como caractere especial', () {
      expect(PasswordPolicy.check('Senha 1234').hasSpecial, isFalse);
    });

    test('pontuação e símbolos contam como especiais', () {
      for (final ch in ['!', '@', '#', r'$', '%', '&', '*', '-', '_', '.', '?', '/']) {
        expect(PasswordPolicy.check('Senha123$ch').hasSpecial, isTrue, reason: ch);
      }
    });

    test('letras acentuadas minúsculas não contam como especiais nem maiúsculas', () {
      final check = PasswordPolicy.check('ação1234');
      expect(check.hasSpecial, isFalse);
      expect(check.hasUppercase, isFalse);
    });

    test('limite de força: 9 caracteres é média, 10 é forte', () {
      expect(PasswordPolicy.check('Senha123!').strength, PasswordStrength.medium);
      expect(PasswordPolicy.check('Senha1234!').strength, PasswordStrength.strong);
    });

    test('senha longa sem maiúscula continua fraca', () {
      expect(PasswordPolicy.check('senhamuitolonga123!').strength, PasswordStrength.weak);
    });

    test('length informa o tamanho digitado', () {
      expect(PasswordPolicy.check('abc').length, 3);
    });
  });

  group('isValidEmail · casos de borda', () {
    test('aceita subdomínios, + e hífen', () {
      expect(isValidEmail('ana+radar@mail.empresa.com.br'), isTrue);
      expect(isValidEmail('ana-lima@em-presa.io'), isTrue);
      expect(isValidEmail('a@b.co'), isTrue);
    });

    test('rejeita dois @, @ no início e domínio sem ponto', () {
      expect(isValidEmail('ana@@empresa.com'), isFalse);
      expect(isValidEmail('@empresa.com'), isFalse);
      expect(isValidEmail('ana@'), isFalse);
      expect(isValidEmail('ana@localhost'), isFalse);
    });

    test('rejeita espaço ou tabulação no meio', () {
      expect(isValidEmail('ana@empresa .com'), isFalse);
      expect(isValidEmail('ana\t@empresa.com'), isFalse);
    });

    test('só espaços é inválido', () {
      expect(isValidEmail('   '), isFalse);
    });
  });

  group('maskEmail · casos de borda', () {
    test('usuário de 3 letras mostra 2', () {
      expect(maskEmail('ana@x.com'), 'an•••@x.com');
    });

    test('usuário longo mostra no máximo 5', () {
      expect(maskEmail('fernanda.lopes@x.com'), 'ferna•••@x.com');
    });

    test('@ na primeira posição devolve o original', () {
      expect(maskEmail('@x.com'), '@x.com');
    });
  });

  group('BusinessDays · casos de borda', () {
    test('sábado e domingo não são úteis', () {
      expect(BusinessDays.isBusinessDay(DateTime(2026, 10, 10)), isFalse); // sábado
      expect(BusinessDays.isBusinessDay(DateTime(2026, 10, 11)), isFalse); // domingo
      expect(BusinessDays.isBusinessDay(DateTime(2026, 10, 9)), isTrue); // sexta
    });

    test('sexta + 1 dia útil cai na segunda', () {
      expect(_d(BusinessDays.add(DateTime(2026, 10, 9), 1)), '2026-10-12');
    });

    test('começar no sábado rola para segunda antes de somar', () {
      expect(_d(BusinessDays.add(DateTime(2026, 10, 10), 1)), '2026-10-13');
      expect(_d(BusinessDays.add(DateTime(2026, 10, 11), 0)), '2026-10-12');
    });

    test('atravessa dois fins de semana', () {
      // seg 05/10 + 10 dias úteis = seg 19/10
      expect(_d(BusinessDays.add(DateTime(2026, 10, 5), 10)), '2026-10-19');
    });

    test('atravessa a virada do ano', () {
      // qui 31/12/2026 + 2 dias úteis = sex 01/01 e seg 04/01/2027
      expect(_d(BusinessDays.add(DateTime(2026, 12, 31), 2)), '2027-01-04');
    });

    test('atravessa fevereiro de ano bissexto', () {
      // sex 25/02/2028 → seg 28/02 → ter 29/02
      expect(_d(BusinessDays.add(DateTime(2028, 2, 25), 2)), '2028-02-29');
    });

    test('dateOnly e roll descartam a hora', () {
      final d = BusinessDays.roll(DateTime(2026, 10, 12, 18, 45));
      expect(d.hour, 0);
      expect(d.minute, 0);
      expect(_d(d), '2026-10-12');
    });

    test('add com dias negativos não anda', () {
      expect(_d(BusinessDays.add(DateTime(2026, 10, 7), -3)), '2026-10-07');
    });
  });

  group('TextSimilarity · casos de borda', () {
    test('é simétrica', () {
      const a = 'Cobrança automática de clientes';
      const b = 'Portal de clientes com cobrança';
      expect(TextSimilarity.dice(a, b), TextSimilarity.dice(b, a));
    });

    test('fica entre 0 e 100', () {
      final p = TextSimilarity.percent('Portal do cliente', 'Portal do fornecedor');
      expect(p, inInclusiveRange(0, 100));
      expect(p, 50);
    });

    test('palavras curtas (< 3 letras) e só palavras vazias dão 0', () {
      expect(TextSimilarity.tokens('de da do em ao TI'), isEmpty);
      expect(TextSimilarity.dice('de da do', 'de da do'), 0);
    });

    test('ç, ã e maiúsculas são normalizados', () {
      expect(TextSimilarity.tokens('INTEGRAÇÃO'), {'integracao'});
      expect(TextSimilarity.percent('Integração', 'integracao'), 100);
    });

    test('números entram como palavra', () {
      expect(TextSimilarity.tokens('Versão 2026 do app'), containsAll(['versao', '2026', 'app']));
    });

    test('pontuação separa palavras', () {
      expect(TextSimilarity.tokens('ERP/CRM-integração'), {'erp', 'crm', 'integracao'});
    });

    test('plural de 4 letras vira singular; de 3 letras fica', () {
      expect(TextSimilarity.tokens('apps'), {'app'});
      expect(TextSimilarity.tokens('bis'), {'bis'});
    });

    test('palavras repetidas não inflam o resultado', () {
      expect(TextSimilarity.percent('portal portal portal', 'portal'), 100);
    });
  });
}
