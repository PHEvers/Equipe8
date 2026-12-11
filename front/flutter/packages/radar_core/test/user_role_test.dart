import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

void main() {
  test('tryParse reconhece perfis e ignora valores desconhecidos', () {
    expect(UserRole.tryParse('po'), UserRole.po);
    expect(UserRole.tryParse('diretoria'), UserRole.diretoria);
    expect(UserRole.tryParse('admin'), isNull);
    expect(UserRole.tryParse(null), isNull);
  });

  test('rótulos em português', () {
    expect(UserRole.gestao.label, 'Gestão');
  });
}
