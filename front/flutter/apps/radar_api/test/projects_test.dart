import 'package:test/test.dart';

import 'support.dart';

void main() {
  late TestApi api;

  setUp(() async => api = await TestApi.start());
  tearDown(() => api.close());

  test('prévia de prazos segue a regra de 8 h/dia e 40% para a equipe', () async {
    final token = await api.login('bruno.souza');
    final r = await api.post('/v1/projects/preview-schedule', token: token, body: {
      'startDate': '2026-10-06',
      'devs': 3,
    });
    expect(r.status, 200);
    final stages = (r.json['stages']! as List).cast<Map>();
    expect(stages, hasLength(12));
    expect(r.json['totalHours'], 412);
    expect(stages[0]['start'], '2026-10-06');
    expect(stages[1]['start'], '2026-10-09');
    expect(stages[2]['start'], '2026-10-13');
    expect(stages[3]['start'], '2026-10-15');
    expect(stages[4]['start'], '2026-10-16');
    expect(stages[5]['start'], '2026-11-20');
  });

  test('lista separa abas e calcula os indicadores', () async {
    final token = await api.login('ana.lima');
    final r = await api.get('/v1/projects', token: token);
    final counts = (r.json['counts']! as Map);
    expect(counts['andamento'], 12);
    expect(counts['aguardando'], 2);
    expect(counts['concluidos'], 9);
    expect(counts['fila'], 5);
    final k = (r.json['kpis']! as Map);
    expect(k['active'], 12);
    expect(k['noPrazo'], 8);
    expect(k['emRisco'], 2);
    expect(k['atrasados'], 2);
    expect((r.json['byStage']! as List), hasLength(12));
  });

  test('PO cria projeto e ele entra na etapa 1', () async {
    final token = await api.login('bruno.souza');
    final r = await api.post('/v1/projects', token: token, body: {
      'name': 'Portal de contratos',
      'unitId': 'fin',
      'teamIds': ['u_rafael.dias', 'u_camila.nunes'],
      'goalId': 'g1',
      'expectedGain': 'Menos retrabalho',
    });
    expect(r.status, 201);
    expect(r.json['stage'], 1);
    expect(r.json['status'], 'no_prazo');
    expect(r.json['poName'], 'Bruno Souza');

    final detail = await api.get('/v1/projects/${r.json['id']}', token: token);
    expect((detail.json['stages']! as List), hasLength(12));
  });

  test('desenvolvedor não cria projeto', () async {
    final token = await api.login('rafael.dias');
    final r = await api.post('/v1/projects', token: token, body: {'name': 'X', 'unitId': 'fin'});
    expect(r.status, 403);
  });

  test('aceite de etapa avança o projeto só para o PO dele', () async {
    final other = await api.login('julia.costa');
    expect((await api.post('/v1/acceptances/a1/accept', token: other)).status, 403);

    final po = await api.login('bruno.souza');
    final before = await api.get('/v1/projects/p01', token: po);
    expect(before.json['stage'], 6);
    final ok = await api.post('/v1/acceptances/a1/accept', token: po);
    expect(ok.status, 200);
    expect(ok.json['stage'], 7);
    // Já aceito: não aceita de novo.
    expect((await api.post('/v1/acceptances/a1/accept', token: po)).status, 404);
  });

  test('pedido de prioridade: PO pede e a diretoria aprova trocando prazos', () async {
    final po = await api.login('marcos.lima');
    final created = await api.post('/v1/priority-requests',
        token: po, body: {'projectId': 'p04', 'overProjectId': 'p05', 'reason': 'inventário em 20/12'});
    expect(created.status, 201);
    final id = created.json['id'];

    expect((await api.post('/v1/priority-requests/$id/decide', token: po, body: {'approve': true})).status, 403);

    final dir = await api.login('ana.lima');
    final before = await api.get('/v1/projects/p04', token: dir);
    final decided = await api.post('/v1/priority-requests/$id/decide', token: dir, body: {'approve': true});
    expect(decided.status, 200);
    expect(decided.json['status'], 'approved');
    final after = await api.get('/v1/projects/p04', token: dir);
    expect(after.json['dueDate'], isNot(before.json['dueDate']));
  });

  test('tarefas: quadro, mover para concluída e burndown', () async {
    final token = await api.login('rafael.dias');
    final board = await api.get('/v1/projects/p01/tasks', token: token);
    expect(board.status, 200);
    expect((board.json['columns']! as List), hasLength(4));
    expect((board.json['burndown']! as List), hasLength(10));

    final first = ((board.json['columns']! as List).first as Map)['items'] as List;
    final id = (first.first as Map)['id'];
    final moved = await api.call('PATCH', '/v1/tasks/$id', token: token, body: {'status': 'done'});
    expect(moved.status, 200);
    expect(moved.json['status'], 'done');
    expect(moved.json['doneAt'], isNotNull);
  });

  test('backlog vira tarefa na sprint', () async {
    final po = await api.login('bruno.souza');
    final r = await api.post('/v1/backlog/b1/to-sprint', token: po);
    expect(r.status, 201);
    expect(r.json['key'], startsWith('REC-'));
    expect((await api.post('/v1/backlog/b1/to-sprint', token: po)).status, 404);
  });
}
