import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/charts/line_chart.dart';
import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../auth/auth_controller.dart';
import 'package:radar_core/radar_core.dart';
import 'projects_providers.dart';

/// Quadro de tarefas da sprint (A fazer / Em andamento / Em revisão / Concluído) e burndown.
class ProjectTasksPage extends ConsumerStatefulWidget {
  const ProjectTasksPage({super.key, required this.id});

  final String id;

  @override
  ConsumerState<ProjectTasksPage> createState() => _ProjectTasksPageState();
}

class _ProjectTasksPageState extends ConsumerState<ProjectTasksPage> {
  Future<void> _move(String taskId, String status) async {
    try {
      await ref.read(apiProvider).patchMap('/v1/tasks/$taskId', data: {'status': status});
      ref.invalidate(projectTasksProvider(widget.id));
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _create(List<Json> team) async {
    final result = await showDialog<Map<String, Object?>>(
      context: context,
      builder: (_) => _NewTaskDialog(team: team),
    );
    if (result == null) return;
    try {
      await ref.read(apiProvider).postMap('/v1/projects/${widget.id}/tasks', data: result);
      ref.invalidate(projectTasksProvider(widget.id));
      if (mounted) Toast.show(context, 'Tarefa criada.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(projectTasksProvider(widget.id));
    final session = ref.watch(sessionProvider);
    final canWrite = session?.canWrite(Feature.projectTasks) ?? false;
    final project = data.value?.mapOrNull('project');
    return RadarPage(
      title: project == null ? 'Tarefas' : 'Tarefas · ${project.s('name')}',
      leading: IconButton(
        tooltip: 'Voltar ao projeto',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.go(Paths.project(widget.id)),
      ),
      actions: [
        if (canWrite)
          PrimaryButton(
            label: 'Nova tarefa',
            icon: Icons.add_rounded,
            small: true,
            onPressed: data.value == null ? null : () => _create(data.value!.list('team')),
          ),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(projectTasksProvider(widget.id)),
        builder: (json) {
          final columns = json.list('columns');
          final burn = json.list('burndown');
          final total = json.i('totalHours');
          final done = json.i('doneHours');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Sprint', value: '${json.i('sprint')}', caption: 'início ${Fmt.date(json.sOrNull('sprintStart'))}'),
                  KpiCard(label: 'Horas na sprint', value: Fmt.hours(total)),
                  KpiCard(label: 'Concluídas', value: Fmt.hours(done), caption: total == 0 ? '' : Fmt.percent(done * 100 / total)),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Burndown da sprint',
                help: 'Horas que faltam por dia útil. A linha tracejada é o ritmo ideal.',
                child: LineChart(
                  height: 190,
                  series: [
                    ChartSeries(values: [for (final p in burn) p.nOrNull('ideal')], color: c.textMuted, dashed: true, width: 1.5),
                    ChartSeries(values: [for (final p in burn) p.nOrNull('remaining')], color: c.accent, fill: true),
                  ],
                  xLabels: [for (final p in burn) Fmt.dayMonth(p.sOrNull('date'))],
                  semanticLabel: 'Burndown: horas restantes por dia da sprint',
                ),
              ),
              const SizedBox(height: 16),
              LayoutBuilder(
                builder: (context, constraints) {
                  final narrow = constraints.maxWidth < 900;
                  final cards = [
                    for (final col in columns)
                      _Column(
                        column: col,
                        canMove: canWrite,
                        onMove: _move,
                      ),
                  ];
                  if (narrow) {
                    return Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [for (final w in cards) Padding(padding: const EdgeInsets.only(bottom: 12), child: w)],
                    );
                  }
                  return Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      for (var i = 0; i < cards.length; i++) ...[
                        if (i > 0) const SizedBox(width: 12),
                        Expanded(child: cards[i]),
                      ],
                    ],
                  );
                },
              ),
            ],
          );
        },
      ),
    );
  }
}

class _Column extends StatelessWidget {
  const _Column({required this.column, required this.canMove, required this.onMove});

  final Json column;
  final bool canMove;
  final Future<void> Function(String taskId, String status) onMove;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final items = column.list('items');
    return DecoratedBox(
      decoration: BoxDecoration(
        color: c.surface,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: c.border),
      ),
      child: Padding(
        padding: const EdgeInsets.all(12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(child: Text(column.s('label'), style: const TextStyle(fontWeight: FontWeight.w700))),
                RadarBadge(label: '${items.length} · ${column.i('hours')} h'),
              ],
            ),
            const SizedBox(height: 10),
            if (items.isEmpty) Text('Nada aqui.', style: TextStyle(color: c.textMuted, fontSize: 13)),
            for (final t in items)
              Container(
                margin: const EdgeInsets.only(bottom: 8),
                padding: const EdgeInsets.all(10),
                decoration: BoxDecoration(color: c.surfaceRaised, borderRadius: BorderRadius.circular(8)),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Text(t.s('key'), style: TextStyle(color: c.accent, fontWeight: FontWeight.w700, fontSize: 12)),
                        const Spacer(),
                        Text('${t.i('hours')} h', style: TextStyle(color: c.textMuted, fontSize: 12)),
                        if (canMove)
                          PopupMenuButton<String>(
                            tooltip: 'Mover tarefa',
                            padding: EdgeInsets.zero,
                            icon: const Icon(Icons.more_vert_rounded, size: 18),
                            onSelected: (status) => onMove(t.s('id'), status),
                            itemBuilder: (_) => [
                              for (final s in TaskStatus.values)
                                if (s.wire != t.s('status')) PopupMenuItem(value: s.wire, child: Text('Mover para ${s.label}')),
                            ],
                          ),
                      ],
                    ),
                    Text(t.s('title')),
                    if (t.s('assigneeName').isNotEmpty)
                      Padding(
                        padding: const EdgeInsets.only(top: 4),
                        child: Text(t.s('assigneeName'), style: TextStyle(color: c.textMuted, fontSize: 12)),
                      ),
                  ],
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _NewTaskDialog extends StatefulWidget {
  const _NewTaskDialog({required this.team});

  final List<Json> team;

  @override
  State<_NewTaskDialog> createState() => _NewTaskDialogState();
}

class _NewTaskDialogState extends State<_NewTaskDialog> {
  final _title = TextEditingController();
  final _hours = TextEditingController(text: '4');
  String? _assignee;

  @override
  void dispose() {
    _title.dispose();
    _hours.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Nova tarefa'),
      content: SizedBox(
        width: 420,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: _title,
              autofocus: true,
              maxLength: 160,
              onChanged: (_) => setState(() {}),
              decoration: const InputDecoration(labelText: 'Título'),
            ),
            const SizedBox(height: 8),
            TextField(
              controller: _hours,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(labelText: 'Horas estimadas'),
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<String>(
              initialValue: _assignee,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'Responsável (opcional)'),
              items: [for (final t in widget.team) DropdownMenuItem(value: t.s('id'), child: Text(t.s('name')))],
              onChanged: (v) => setState(() => _assignee = v),
            ),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(
          label: 'Criar',
          small: true,
          onPressed: _title.text.trim().length < 3
              ? null
              : () => Navigator.of(context).pop({
                    'title': _title.text.trim(),
                    'hours': int.tryParse(_hours.text) ?? 1,
                    if (_assignee != null) 'assigneeId': _assignee,
                  }),
        ),
      ],
    );
  }
}
