import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  test('toda feature tem uma coluna para cada perfil', () {
    for (final f in Feature.values) {
      for (final r in UserRole.values) {
        expect(() => Permissions.of(r, f), returnsNormally);
      }
    }
  });

  test('diretoria enxerga tudo e decide sobreposições', () {
    expect(Permissions.of(UserRole.diretoria, Feature.overlaps), Access.full);
    expect(Permissions.canWrite(UserRole.diretoria, Feature.goals), isTrue);
    expect(Permissions.seesAllUnits(UserRole.diretoria), isTrue);
  });

  test('gestão só lê sobreposições e objetivos', () {
    expect(Permissions.of(UserRole.gestao, Feature.overlaps), Access.readOnly);
    expect(Permissions.canWrite(UserRole.gestao, Feature.goals), isFalse);
    expect(Permissions.of(UserRole.gestao, Feature.dashboard), Access.scoped);
    expect(Permissions.seesAllUnits(UserRole.gestao), isFalse);
  });

  test('só o PO aceita etapas', () {
    for (final r in UserRole.values) {
      expect(Permissions.canWrite(r, Feature.projectAcceptance),
          r == UserRole.po);
    }
  });

  test('PO apenas pede prioridade', () {
    final a = Permissions.of(UserRole.po, Feature.priorityRequests);
    expect(a.canRequest, isTrue);
    expect(a.canWrite, isFalse);
  });

  test('desenvolvedor não vê painéis, mas edita suas entregas', () {
    expect(Permissions.canRead(UserRole.desenvolvedor, Feature.dashboard),
        isFalse);
    expect(Permissions.canWrite(UserRole.desenvolvedor, Feature.myDeliveries),
        isTrue);
    expect(Permissions.of(UserRole.desenvolvedor, Feature.initiatives),
        Access.readOnly);
  });
}
