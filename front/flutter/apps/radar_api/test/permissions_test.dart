import 'package:radar_core/radar_core.dart';
import 'package:test/test.dart';

import 'support.dart';

/// Acesso por perfil às rotas principais. A fonte da verdade é a matriz de
/// radar_core (Permissions): a API deve negar (403) exatamente o que a matriz nega.
void main() {
  late TestApi api;

  setUpAll(() async => api = await TestApi.start());
  tearDownAll(() => api.close());

  const people = {
    UserRole.diretoria: 'ana.lima',
    UserRole.gestao: 'carla.mendes',
    UserRole.po: 'bruno.souza',
    UserRole.desenvolvedor: 'rafael.dias',
  };

  // Rotas de leitura e a feature que as controla.
  const reads = {
    '/v1/dashboard': Feature.dashboard,
    '/v1/feed': Feature.dashboard,
    '/v1/initiatives': Feature.initiatives,
    '/v1/report': Feature.initiatives,
    '/v1/overlaps': Feature.overlaps,
    '/v1/risks': Feature.risks,
    '/v1/sources': Feature.sources,
    '/v1/goals': Feature.goals,
    '/v1/people': Feature.people,
    '/v1/deliveries': Feature.myDeliveries,
  };

  final tokens = <UserRole, String>{};
  setUpAll(() async {
    for (final e in people.entries) {
      tokens[e.key] = await api.login(e.value);
    }
  });

  group('leitura segue a matriz de radar_core', () {
    for (final role in UserRole.values) {
      for (final entry in reads.entries) {
        final allowed = Permissions.canRead(role, entry.value);
        test('${role.label} ${allowed ? 'abre' : 'não abre'} ${entry.key}', () async {
          final r = await api.get(entry.key, token: tokens[role]);
          expect(r.status, allowed ? 200 : 403, reason: r.text);
        });
      }
    }
  });

  group('escrita segue a matriz de radar_core', () {
    // Corpos propositalmente incompletos: quem pode escrever recebe 4xx de
    // validação (≠ 403); quem não pode recebe 403 antes de validar.
    final writes = <String, (Feature, Map<String, Object?>)>{
      '/v1/goals': (Feature.goals, <String, Object?>{}),
      '/v1/sources': (Feature.sources, <String, Object?>{}),
      '/v1/projects': (Feature.projectRegistry, <String, Object?>{}),
      '/v1/overlaps/o1/decision': (Feature.overlaps, {'decision': 'xpto'}),
      '/v1/people/invite': (Feature.people, {'emails': <String>[], 'role': 'desenvolvedor', 'unitIds': ['fin']}),
    };
    for (final role in UserRole.values) {
      for (final entry in writes.entries) {
        final (feature, body) = entry.value;
        final allowed = Permissions.canWrite(role, feature);
        test('${role.label} ${allowed ? 'pode' : 'não pode'} escrever em ${entry.key}', () async {
          final r = await api.post(entry.key, token: tokens[role], body: body);
          if (allowed) {
            expect(r.status, isNot(403), reason: r.text);
            expect(r.status, inInclusiveRange(400, 499), reason: r.text);
          } else {
            expect(r.status, 403, reason: r.text);
          }
        });
      }
    }
  });

  test('/v1/me devolve exatamente a matriz do perfil', () async {
    for (final role in UserRole.values) {
      final r = await api.get('/v1/me', token: tokens[role]);
      final perms = (r.json['permissions']! as Map).cast<String, Object?>();
      for (final f in Feature.values) {
        final p = perms[f.name]! as Map;
        expect(p['access'], Permissions.of(role, f).name, reason: '${role.name}/${f.name}');
        expect(p['read'], Permissions.canRead(role, f));
        expect(p['write'], Permissions.canWrite(role, f));
      }
    }
  });

  test('/v1/roles lista os 4 perfis', () async {
    final r = await api.get('/v1/roles', token: tokens[UserRole.desenvolvedor]);
    expect(r.status, 200);
    expect(r.text, contains('diretoria'));
    expect(r.text, contains('desenvolvedor'));
  });

  group('gestão só enxerga as próprias unidades', () {
    const mine = {'Financeiro', 'Logística'};

    test('unidades', () async {
      final r = await api.get('/v1/units', token: tokens[UserRole.gestao]);
      final names = [for (final u in (r.json['items']! as List).cast<Map>()) u['name']];
      expect(names.toSet(), mine);

      final all = await api.get('/v1/units', token: tokens[UserRole.diretoria]);
      expect((all.json['items']! as List), hasLength(6));
    });

    test('pessoas', () async {
      final r = await api.get('/v1/people?pageSize=100', token: tokens[UserRole.gestao]);
      expect(r.status, 200);
      final items = (r.json['items']! as List).cast<Map>();
      expect(items, isNotEmpty);
      for (final u in items) {
        final units = ((u['unitNames'] as List?) ?? const []).cast<String>();
        final isSelf = u['username'] == 'carla.mendes';
        expect(isSelf || units.any(mine.contains), isTrue, reason: '${u['username']} $units');
      }
      final usernames = items.map((u) => u['username']).toSet();
      expect(usernames, isNot(contains('sofia.brito'))); // só Vendas
      expect(usernames, isNot(contains('ana.lima'))); // diretoria sem unidade

      final all = await api.get('/v1/people?pageSize=100', token: tokens[UserRole.diretoria]);
      expect(all.json['total'] as int, greaterThan(r.json['total'] as int));
    });

    test('iniciativas', () async {
      final r = await api.get('/v1/initiatives?pageSize=100', token: tokens[UserRole.gestao]);
      final total = r.json['total']! as int;
      expect(total, 8);
      final dir = await api.get('/v1/initiatives?pageSize=100', token: tokens[UserRole.diretoria]);
      expect(dir.json['total'], 24);
      // Pedir uma unidade que não coordena é recusado.
      expect((await api.get('/v1/initiatives?units=vendas', token: tokens[UserRole.gestao])).status, 403);
      // Pedir uma das suas filtra.
      final fin = await api.get('/v1/initiatives?units=fin&pageSize=100', token: tokens[UserRole.gestao]);
      expect(fin.json['total'] as int, lessThan(total));
    });

    test('fontes', () async {
      final r = await api.get('/v1/sources', token: tokens[UserRole.gestao]);
      final units = {for (final s in (r.json['items']! as List).cast<Map>()) s['unitName']};
      expect(units, mine);
    });

    test('não convida para unidade alheia nem cria diretoria', () async {
      final t = tokens[UserRole.gestao];
      final other = await api.post('/v1/people/invite',
          token: t, body: {'emails': ['a@exemplo.com'], 'role': 'desenvolvedor', 'unitIds': ['vendas']});
      expect(other.status, 403);
      final dir = await api.post('/v1/people/invite',
          token: t, body: {'emails': ['a@exemplo.com'], 'role': 'diretoria', 'unitIds': ['fin']});
      expect(dir.status, 403);
    });

    test('não altera pessoa de outra unidade', () async {
      final r = await api.patch('/v1/people/u_sofia.brito', token: tokens[UserRole.gestao], body: {'active': false});
      expect(r.status, 404);
    });

    test('não promove ninguém a diretoria', () async {
      final r = await api.patch('/v1/people/u_rafael.dias', token: tokens[UserRole.gestao], body: {'role': 'diretoria'});
      expect(r.status, 403);
    });
  });

  group('ajustes exclusivos da diretoria', () {
    test('ninguém muda o próprio perfil', () async {
      final r = await api.patch('/v1/people/u_ana.lima', token: tokens[UserRole.diretoria], body: {'role': 'po'});
      expect(r.status, 403);
    });

    test('só a diretoria cria unidade', () async {
      for (final role in [UserRole.gestao, UserRole.po, UserRole.desenvolvedor]) {
        final r = await api.post('/v1/units', token: tokens[role], body: {'name': 'Nova'});
        expect(r.status, 403, reason: role.name);
      }
    });

    test('desenvolvedor não acessa a visão do PO', () async {
      final r = await api.get('/v1/po/overview', token: tokens[UserRole.desenvolvedor]);
      expect(r.status, 403);
    });
  });
}
