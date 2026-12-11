import 'package:test/test.dart';

import 'support.dart';

void main() {
  late TestApi api;

  setUp(() async => api = await TestApi.start());
  tearDown(() => api.close());

  Map<String, Object?> kpis(ApiResponse r) => (r.json['kpis']! as Map).cast<String, Object?>();

  group('painel', () {
    test('diretoria vê as 6 unidades e os números do seed', () async {
      final token = await api.login('ana.lima');
      final r = await api.get('/v1/dashboard', token: token);
      expect(r.status, 200);
      expect(r.json['unitCount'], 6);
      expect(r.json['initiativeCount'], 24);
      expect(kpis(r)['deliveries'], 148);
      expect(kpis(r)['atRisk'], 4);
      expect(kpis(r)['overlaps'], 2);
      final waterfall = (r.json['waterfall']! as Map);
      expect(waterfall['planned'], 200);
      expect(waterfall['delivered'], 148);
    });

    test('gestão só enxerga as unidades que coordena', () async {
      final token = await api.login('carla.mendes');
      final r = await api.get('/v1/dashboard', token: token);
      expect(r.json['unitCount'], 2);
      expect(kpis(r)['deliveries'], 54); // Financeiro 42 + Logística 12
      // E não consegue pedir outra unidade.
      final other = await api.get('/v1/dashboard?units=vendas', token: token);
      expect(other.status, 403);
    });

    test('desenvolvedor não acessa painéis', () async {
      final token = await api.login('rafael.dias');
      expect((await api.get('/v1/dashboard', token: token)).status, 403);
      expect((await api.get('/v1/initiatives', token: token)).status, 200); // só leitura
      expect((await api.get('/v1/overlaps', token: token)).status, 403);
    });
  });

  group('iniciativas', () {
    test('lista com filtro por situação e paginação', () async {
      final token = await api.login('ana.lima');
      final all = await api.get('/v1/initiatives?pageSize=10', token: token);
      expect(all.json['total'], 24);
      expect((all.json['items']! as List), hasLength(10));

      final risk = await api.get('/v1/initiatives?status=atrasado', token: token);
      expect(risk.json['total'], 2);
    });

    test('detalhe traz as 12 etapas e a sobreposição', () async {
      final token = await api.login('ana.lima');
      final r = await api.get('/v1/initiatives/i01', token: token);
      expect(r.status, 200);
      expect((r.json['stages']! as List), hasLength(12));
      expect(r.json['overlap'], isNotNull);
      expect((await api.get('/v1/initiatives/nao-existe', token: token)).status, 404);
    });

    test('gestão não abre iniciativa de outra unidade', () async {
      final token = await api.login('carla.mendes');
      expect((await api.get('/v1/initiatives/i12', token: token)).status, 404);
    });
  });

  group('sobreposições', () {
    test('só a diretoria decide, e a decisão fica registrada', () async {
      final gestao = await api.login('carla.mendes');
      final denied = await api.post('/v1/overlaps/o1/decision', token: gestao, body: {'decision': 'unify'});
      expect(denied.status, 403);

      final token = await api.login('ana.lima');
      final bad = await api.post('/v1/overlaps/o1/decision', token: token, body: {'decision': 'xpto'});
      expect(bad.status, 422);

      final ok = await api.post('/v1/overlaps/o1/decision', token: token, body: {'decision': 'unify'});
      expect(ok.status, 200);
      expect(ok.json['status'], 'decided');
      expect(ok.json['decision'], 'unify');

      final dash = await api.get('/v1/dashboard', token: token);
      expect(kpis(dash)['overlaps'], 1);
    });

    test('pausar exige dizer qual iniciativa', () async {
      final token = await api.login('ana.lima');
      final r = await api.post('/v1/overlaps/o2/decision', token: token, body: {'decision': 'pause'});
      expect(r.status, 422);
      final ok = await api.post('/v1/overlaps/o2/decision',
          token: token, body: {'decision': 'pause', 'pausedId': 'i07'});
      expect(ok.status, 200);
    });
  });

  test('riscos listam atrasadas primeiro', () async {
    final token = await api.login('ana.lima');
    final r = await api.get('/v1/risks', token: token);
    final items = (r.json['items']! as List).cast<Map>();
    expect(items, hasLength(4));
    expect(items.first['status'], 'atrasado');
    expect(items.last['status'], anyOf('em_risco', 'parado'));
  });

  test('perfil devolve permissões do papel', () async {
    final token = await api.login('bruno.souza');
    final r = await api.get('/v1/me', token: token);
    final perms = (r.json['permissions']! as Map);
    expect((perms['projectAcceptance']! as Map)['write'], true);
    expect((perms['overlaps']! as Map)['write'], false);
    expect(((r.json['user']! as Map)['unitNames']! as List), ['Financeiro']);
  });
}
