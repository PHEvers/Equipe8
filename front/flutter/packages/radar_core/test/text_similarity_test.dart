import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  group('TextSimilarity', () {
    test('textos iguais dão 100', () {
      expect(TextSimilarity.percent('Cobrança automática', 'cobrança AUTOMÁTICA'),
          100);
    });

    test('textos sem palavra em comum dão 0', () {
      expect(TextSimilarity.percent('Folha de ponto', 'Roteirização entregas'),
          0);
    });

    test('ignora acento, plural e palavras vazias', () {
      final tokens = TextSimilarity.tokens('Cobrança dos clientes');
      expect(tokens, {'cobranca', 'cliente'});
    });

    test('iniciativas parecidas ficam acima de 60', () {
      final p = TextSimilarity.percent(
        'Cobrança automática de clientes',
        'Cobrança recorrente automática',
      );
      expect(p, 67);
    });

    test('texto vazio não quebra', () {
      expect(TextSimilarity.dice('', 'qualquer coisa'), 0);
    });
  });

  group('enums', () {
    test('parse de status com valor desconhecido cai em noPrazo', () {
      expect(InitiativeStatus.parse('xpto'), InitiativeStatus.noPrazo);
      expect(InitiativeStatus.parse('atrasado'), InitiativeStatus.atrasado);
    });

    test('isRisk cobre atrasado, em risco e parado', () {
      final risky = InitiativeStatus.values.where((s) => s.isRisk).toSet();
      expect(risky, {
        InitiativeStatus.atrasado,
        InitiativeStatus.emRisco,
        InitiativeStatus.parado,
      });
    });

    test('OverlapDecision.tryParse devolve null para desconhecido', () {
      expect(OverlapDecision.tryParse('unify'), OverlapDecision.unify);
      expect(OverlapDecision.tryParse('nada'), isNull);
    });
  });
}
