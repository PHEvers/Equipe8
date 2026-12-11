import 'package:test/test.dart';

import 'support.dart';

void main() {
  late TestApi api;

  setUp(() async => api = await TestApi.start({'INGEST_API_KEY': 'chave-de-teste-123'}));
  tearDown(() => api.close());

  group('minhas entregas', () {
    test('dev vê só as próprias, publica e oculta', () async {
      final token = await api.login('rafael.dias');
      final list = await api.get('/v1/deliveries?tab=all', token: token);
      expect(list.status, 200);
      final items = (list.json['items']! as List).cast<Map>();
      expect(items, isNotEmpty);

      final pending = items.firstWhere((d) => d['state'] == 'pending');
      final published = await api.post('/v1/deliveries/${pending['id']}/publish',
          token: token, body: {'text': 'Frase ajustada pelo dev.'});
      expect(published.status, 200);
      expect(published.json['state'], 'published');
      expect(published.json['text'], 'Frase ajustada pelo dev.');

      final hidden = await api.post('/v1/deliveries/${pending['id']}/hide', token: token);
      expect(hidden.json['state'], 'hidden');
    });

    test('dev não mexe em entrega de outra pessoa', () async {
      final rafael = await api.login('rafael.dias');
      final other = await api.login('sofia.brito');
      final theirs = await api.get('/v1/deliveries?tab=all', token: rafael);
      final id = ((theirs.json['items']! as List).first as Map)['id'];
      expect((await api.post('/v1/deliveries/$id/hide', token: other)).status, 404);
    });

    test('diretoria não tem a tela de entregas', () async {
      final token = await api.login('ana.lima');
      expect((await api.get('/v1/deliveries', token: token)).status, 403);
    });
  });

  group('fontes', () {
    test('lista com indicadores e sincronização em modo demonstração', () async {
      final token = await api.login('ana.lima');
      final r = await api.get('/v1/sources', token: token);
      expect(r.status, 200);
      expect((r.json['items']! as List), hasLength(6));
      expect((r.json['kpis']! as Map)['connected'], 6);
      expect(r.json['githubConfigured'], false);

      final sync = await api.post('/v1/sources/s_fin/sync', token: token);
      expect(sync.status, 200);
      expect(sync.json['demo'], true);
      expect(sync.json['imported'], 0);
    });

    test('ingestão exige a chave e cria entregas sem duplicar', () async {
      final body = {
        'items': [
          {
            'externalId': 'PLAN-1',
            'initiative': 'Conciliação bancária',
            'title': 'Tela de conciliação ganhou filtro por banco.',
            'author': 'rafael.dias',
          },
        ],
      };
      final denied = await api.call('POST', '/v1/ingest/deliveries', body: body);
      expect(denied.status, 401);

      final ok = await api.call('POST', '/v1/ingest/deliveries',
          body: body, headers: {'x-api-key': 'chave-de-teste-123'});
      expect(ok.status, 201);
      expect(ok.json['created'], 1);

      final again = await api.call('POST', '/v1/ingest/deliveries',
          body: body, headers: {'x-api-key': 'chave-de-teste-123'});
      expect(again.json['created'], 0);
      expect(again.json['skipped'], 1);

      final dev = await api.login('rafael.dias');
      final mine = await api.get('/v1/deliveries?tab=review', token: dev);
      final texts = ((mine.json['items']! as List).cast<Map>()).map((e) => e['text']);
      expect(texts, contains('Tela de conciliação ganhou filtro por banco.'));
    });
  });

  group('relatório', () {
    test('grade respeita filtros e o escopo da pessoa', () async {
      final dir = await api.login('ana.lima');
      final all = await api.get('/v1/report', token: dir);
      expect(all.json['total'], 24);
      final risk = await api.get('/v1/report?status=atrasado,em_risco', token: dir);
      expect(risk.json['total'], 3);

      final gestao = await api.login('carla.mendes');
      final mine = await api.get('/v1/report', token: gestao);
      expect(mine.json['total'], 8);
    });

    test('CSV abre no Excel (BOM e ;) e o link só vale uma vez', () async {
      final token = await api.login('ana.lima');
      final export = await api.post('/v1/report/export', token: token, body: {'format': 'csv'});
      expect(export.status, 200);
      final url = Uri.parse(export.json['url']! as String);

      final first = await api.get(url.path);
      expect(first.status, 200);
      expect(first.headers['content-disposition'], contains('attachment'));
      expect(first.bytes.take(3).toList(), [0xEF, 0xBB, 0xBF]); // BOM (utf8.decode o remove ao ler)
      expect(first.text.replaceFirst('\uFEFF', '').startsWith('Unidade;Iniciativa;Objetivo'), isTrue);
      expect(first.text.trim().split('\n'), hasLength(25));

      expect((await api.get(url.path)).status, 410);
    });

    test('PDF é gerado', () async {
      final token = await api.login('ana.lima');
      final export = await api.post('/v1/report/export', token: token, body: {'format': 'pdf'});
      final file = await api.get(Uri.parse(export.json['url']! as String).path);
      expect(file.status, 200);
      expect(String.fromCharCodes(file.bytes.take(4)), '%PDF');
    });
  });

  group('IA em modo local', () {
    test('responde sem chave e informa o provedor', () async {
      final token = await api.login('ana.lima');
      final status = await api.get('/v1/ai/status', token: token);
      expect(status.json['provider'], 'local');

      final ask = await api.post('/v1/ai/ask', token: token, body: {'question': 'Quais são os riscos?'});
      expect(ask.status, 200);
      expect(ask.json['provider'], 'local');
      expect(ask.json['text'], contains('Integração com o CRM'));
    });

    test('sugestão de frase transforma o commit', () async {
      final token = await api.login('rafael.dias');
      final list = await api.get('/v1/deliveries?tab=all', token: token);
      final id = ((list.json['items']! as List).first as Map)['id'];
      final r = await api.post('/v1/deliveries/$id/suggest', token: token);
      expect(r.status, 200);
      expect(r.json['text'], isNotEmpty);
    });

    test('detecção acha pares parecidos e não duplica', () async {
      final token = await api.login('ana.lima');
      final first = await api.post('/v1/overlaps/detect', token: token);
      expect(first.status, 200);
      final second = await api.post('/v1/overlaps/detect', token: token);
      expect(second.json['created'], 0);
    });
  });

  test('configurações: só a diretoria altera', () async {
    final gestao = await api.login('carla.mendes');
    final denied = await api.call('PATCH', '/v1/settings', token: gestao, body: {'autoPublish': false});
    expect(denied.status, 403);
    final dir = await api.login('ana.lima');
    final ok = await api.call('PATCH', '/v1/settings', token: dir, body: {'autoPublish': false});
    expect(ok.status, 200);
    expect(ok.json['autoPublish'], false);
  });
}
