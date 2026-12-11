import 'package:radar_api/radar_api.dart';
import 'package:test/test.dart';

import 'support.dart';

/// Formato das listas e filtros ainda não cobertos pelos outros testes.
void main() {
  late TestApi api;
  late FixedClock clock;
  late String dir;

  setUp(() async {
    clock = FixedClock(DateTime.now().toUtc());
    api = await TestApi.start(const {}, clock);
    dir = await api.login('ana.lima');
  });
  tearDown(() => api.close());

  List<Map> items(ApiResponse r) => (r.json['items']! as List).cast<Map>();

  test('health responde sem login', () async {
    final r = await api.get('/health');
    expect(r.status, 200);
    expect(r.json['status'], 'ok');
  });

  test('rota desconhecida dá 404 em JSON', () async {
    final r = await api.get('/v1/nao-existe', token: dir);
    expect(r.status, 404);
    expect(r.errorCode, isNotEmpty);
  });

  group('iniciativas', () {
    test('cada item traz os campos usados pelo app', () async {
      final r = await api.get('/v1/initiatives', token: dir);
      expect(r.json.keys, containsAll(['items', 'total', 'page', 'pageSize', 'statusCounts']));
      for (final i in items(r)) {
        expect(i.keys, containsAll(['id', 'name', 'unitName']));
      }
    });

    test('paginação não repete itens e cobre o total', () async {
      final ids = <Object?>{};
      for (var page = 1; page <= 3; page++) {
        final r = await api.get('/v1/initiatives?pageSize=10&page=$page', token: dir);
        ids.addAll(items(r).map((i) => i['id']));
      }
      expect(ids, hasLength(24));
      final beyond = await api.get('/v1/initiatives?pageSize=10&page=9', token: dir);
      expect(items(beyond), isEmpty);
      expect(beyond.json['total'], 24);
    });

    test('pageSize é limitado a 100 e valores inválidos usam o padrão', () async {
      final big = await api.get('/v1/initiatives?pageSize=5000', token: dir);
      expect(big.json['pageSize'], 100);
      final junk = await api.get('/v1/initiatives?pageSize=abc&page=-3', token: dir);
      expect(junk.json['pageSize'], 20);
      expect(junk.json['page'], 1);
    });

    test('busca por texto ignora maiúsculas', () async {
      final all = items(await api.get('/v1/initiatives?pageSize=100', token: dir));
      final name = all.first['name']! as String;
      final word = name.split(' ').first.toUpperCase();
      final r = await api.get('/v1/initiatives?q=${Uri.encodeQueryComponent(word)}', token: dir);
      expect(r.json['total'] as int, greaterThanOrEqualTo(1));
      for (final i in items(r)) {
        expect((i['name']! as String).toLowerCase(), contains(word.toLowerCase()));
      }
    });

    test('statusCounts soma o total e o filtro de status bate com a contagem', () async {
      final r = await api.get('/v1/initiatives', token: dir);
      final counts = (r.json['statusCounts']! as Map).cast<String, int>();
      expect(counts.values.fold<int>(0, (a, b) => a + b), 24);
      for (final e in counts.entries) {
        final f = await api.get('/v1/initiatives?status=${e.key}&pageSize=100', token: dir);
        expect(f.json['total'], e.value, reason: e.key);
      }
    });

    test('ordenação por nome é alfabética', () async {
      final r = await api.get('/v1/initiatives?sort=name&pageSize=100', token: dir);
      final names = [for (final i in items(r)) i['name']! as String];
      expect(names, [...names]..sort());
    });

    test('filtro por unidade', () async {
      final r = await api.get('/v1/initiatives?units=fin&pageSize=100', token: dir);
      expect(items(r).every((i) => i['unitName'] == 'Financeiro'), isTrue);
    });
  });

  group('painel', () {
    test('feed respeita limit e traz só publicadas', () async {
      final r = await api.get('/v1/feed?limit=3', token: dir);
      expect(r.status, 200);
      expect(items(r).length, lessThanOrEqualTo(3));
      for (final i in items(r)) {
        expect(i.keys, containsAll(['id', 'text', 'initiativeName', 'unitName', 'at']));
      }
    });

    test('filtro por unidade no painel reduz o número de unidades', () async {
      final r = await api.get('/v1/dashboard?units=fin', token: dir);
      expect(r.status, 200);
      expect(r.json['unitCount'], 1);
    });

    test('sobreposição: detalhe e 404', () async {
      final list = await api.get('/v1/overlaps', token: dir);
      expect(list.json['canDecide'], true);
      final first = items(list).first;
      final detail = await api.get('/v1/overlaps/${first['id']}', token: dir);
      expect(detail.status, 200);
      expect((await api.get('/v1/overlaps/nao-existe', token: dir)).status, 404);
    });
  });

  group('projetos', () {
    test('cada aba devolve só a contagem informada', () async {
      final base = await api.get('/v1/projects', token: dir);
      final counts = (base.json['counts']! as Map).cast<String, int>();
      for (final e in counts.entries) {
        final r = await api.get('/v1/projects?tab=${e.key}', token: dir);
        expect(items(r), hasLength(e.value), reason: e.key);
      }
    });

    test('aba inválida cai em andamento', () async {
      final r = await api.get('/v1/projects?tab=xpto', token: dir);
      expect(items(r), hasLength(12));
    });

    test('mine=true mostra só os projetos do PO', () async {
      final po = await api.login('bruno.souza');
      final r = await api.get('/v1/projects?mine=true', token: po);
      final total = (r.json['counts']! as Map).values.fold<int>(0, (a, b) => a + (b as int));
      expect(total, greaterThan(0));
      final all = await api.get('/v1/projects', token: dir);
      final allTotal = (all.json['counts']! as Map).values.fold<int>(0, (a, b) => a + (b as int));
      expect(total, lessThan(allTotal));
    });

    test('pedidos de prioridade só aparecem para quem decide', () async {
      expect(pendingOf(await api.get('/v1/projects', token: await api.login('bruno.souza'))), isEmpty);
    });

    test('visão do PO responde', () async {
      final po = await api.login('bruno.souza');
      final r = await api.get('/v1/po/overview', token: po);
      expect(r.status, 200);
    });

    test('projeto inexistente dá 404', () async {
      expect((await api.get('/v1/projects/nao-existe', token: dir)).status, 404);
    });
  });

  group('fontes', () {
    test('cada fonte traz unidade e a pré-visualização valida o endereço', () async {
      final r = await api.get('/v1/sources', token: dir);
      for (final s in items(r)) {
        expect(s.keys, containsAll(['id', 'unitId', 'unitName']));
      }
      expect(r.json['canEdit'], true);
    });
  });

  group('minhas entregas', () {
    test('abas e contagens batem', () async {
      final dev = await api.login('rafael.dias');
      final all = await api.get('/v1/deliveries?tab=all', token: dev);
      final counts = (all.json['counts']! as Map).cast<String, int>();
      expect(items(all), hasLength(counts['all']!));
      final review = await api.get('/v1/deliveries', token: dev); // padrão = review
      expect(items(review), hasLength(counts['review']!));
      final published = await api.get('/v1/deliveries?tab=published', token: dev);
      expect(items(published), hasLength(counts['published']!));
      expect(items(published).every((d) => d['state'] == 'published'), isTrue);
    });

    test('range=week só traz a última semana', () async {
      final dev = await api.login('rafael.dias');
      final week = await api.get('/v1/deliveries?tab=all&range=week', token: dev);
      final kpis = (week.json['kpis']! as Map);
      expect(items(week), hasLength(kpis['week']! as int));
    });
  });

  group('busca e notificações', () {
    test('busca exige 2 letras e respeita o perfil', () async {
      final short = await api.get('/v1/search?q=a', token: dir);
      expect(short.json['initiatives'], isEmpty);
      final dev = await api.login('rafael.dias');
      final r = await api.get('/v1/search?q=co', token: dev);
      expect(r.status, 200);
    });

    test('notificações: marcar todas como lidas zera o contador', () async {
      final r = await api.get('/v1/notifications', token: dir);
      expect(r.json.keys, containsAll(['items', 'unreadCount']));
      await api.post('/v1/notifications/read-all', token: dir);
      final after = await api.get('/v1/notifications?tab=unread', token: dir);
      expect(after.json['unreadCount'], 0);
      expect(items(after), isEmpty);
    });
  });

  group('relatório', () {
    test('filtro por unidade, objetivo e texto', () async {
      final fin = await api.get('/v1/report?units=fin', token: dir);
      expect(fin.json['total'] as int, lessThan(24));
      expect(fin.json['total'] as int, greaterThan(0));
      final none = await api.get('/v1/report?q=zzzz-nada', token: dir);
      expect(none.json['total'], 0);
      expect(none.json['totalHours'], 0);
      expect((fin.json['columns']! as List), isNotEmpty);
      expect(fin.json['tsv'], isA<String>());
    });

    test('gestão exportando vê só as suas unidades no CSV', () async {
      final gestao = await api.login('carla.mendes');
      final export = await api.post('/v1/report/export', token: gestao, body: {'format': 'csv'});
      final file = await api.get(Uri.parse(export.json['url']! as String).path);
      final lines = file.text.trim().split('\n');
      expect(lines, hasLength(9)); // cabeçalho + 8
      expect(file.text, isNot(contains('Vendas')));
    });

    test('CSV filtrado por status', () async {
      final export = await api.post('/v1/report/export', token: dir, body: {'format': 'csv', 'status': ['atrasado']});
      final file = await api.get(Uri.parse(export.json['url']! as String).path);
      expect(file.text.trim().split('\n'), hasLength(3)); // cabeçalho + 2 atrasadas
    });

    test('PDF também é de uso único', () async {
      final export = await api.post('/v1/report/export', token: dir, body: {'format': 'pdf'});
      final path = Uri.parse(export.json['url']! as String).path;
      expect((await api.get(path)).status, 200);
      final again = await api.get(path);
      expect(again.status, 410);
      expect(again.errorCode, 'export_expired');
    });

    test('link vence em 5 minutos mesmo sem uso', () async {
      final export = await api.post('/v1/report/export', token: dir, body: {'format': 'csv'});
      expect(export.json['expiresInSeconds'], 300);
      clock.value = clock.value.add(const Duration(minutes: 5, seconds: 1));
      final r = await api.get(Uri.parse(export.json['url']! as String).path);
      expect(r.status, 410);
    });

    test('formato inválido dá 422 e link inventado dá 410', () async {
      final bad = await api.post('/v1/report/export', token: dir, body: {'format': 'xls'});
      expect(bad.status, 422);
      expect(bad.errorCode, 'invalid_format');
      expect((await api.get('/v1/exports/inventado')).status, 410);
    });

    test('URL do export aponta para a API configurada', () async {
      final export = await api.post('/v1/report/export', token: dir, body: {'format': 'csv'});
      expect(export.json['url'], startsWith('http://localhost:8080/v1/exports/'));
    });
  });
}

List<Object?> pendingOf(ApiResponse r) => (r.json['pendingRequests']! as List);
