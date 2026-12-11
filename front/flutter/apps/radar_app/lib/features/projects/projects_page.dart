import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/charts/bar_widgets.dart';
import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import '../../core/widgets/radar_tabs.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import 'projects_providers.dart';

/// Lista de projetos: KPIs, abas por situação, etapas e pedidos de prioridade.
class ProjectsPage extends ConsumerStatefulWidget {
  const ProjectsPage({super.key});

  @override
  ConsumerState<ProjectsPage> createState() => _ProjectsPageState();
}

class _ProjectsPageState extends ConsumerState<ProjectsPage> {
  static const _tabs = ['andamento', 'aguardando', 'concluidos', 'fila'];
  int _tab = 0;
  Set<String> _units = {};

  ProjectsQuery get _query => ProjectsQuery(tab: _tabs[_tab], units: (_units.toList()..sort()).join(','));

  Future<void> _decide(String id, bool approve) async {
    try {
      await ref.read(apiProvider).postMap('/v1/priority-requests/$id/decide', data: {'approve': approve});
      invalidateProjects(ref);
      if (mounted) Toast.show(context, approve ? 'Pedido aprovado. Os prazos foram ajustados.' : 'Pedido recusado.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _requestPriority(List<Json> projects) async {
    final result = await showDialog<Map<String, String>>(
      context: context,
      builder: (_) => _PriorityRequestDialog(projects: projects),
    );
    if (result == null) return;
    try {
      await ref.read(apiProvider).postMap('/v1/priority-requests', data: result);
      invalidateProjects(ref);
      if (mounted) Toast.show(context, 'Pedido enviado para a diretoria e a gestão.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final session = ref.watch(sessionProvider);
    final data = ref.watch(projectsProvider(_query));
    final units = ref.watch(unitsProvider).value ?? const <Json>[];
    final counts = data.value?.obj('counts');
    final canRequest = session != null &&
        (session.access(Feature.priorityRequests).canRequest || session.canWrite(Feature.priorityRequests)) &&
        !session.canWrite(Feature.priorityRequests);

    return RadarPage(
      title: 'Projetos',
      subtitle: 'O que está sendo construído, em que etapa e quando entrega.',
      actions: [
        if (units.length > 1)
          MultiSelectButton(
            label: 'Unidades',
            title: 'Escolha as unidades',
            icon: Icons.apartment_rounded,
            options: {for (final u in units) u.s('id'): u.s('name')},
            selected: _units,
            onChanged: (v) => setState(() => _units = v),
          ),
        if (canRequest)
          SecondaryButton(
            label: 'Pedir prioridade',
            icon: Icons.swap_vert_rounded,
            small: true,
            onPressed: () => _requestPriority(data.value?.list('items') ?? const []),
          ),
        if (data.value?.b('canCreate') ?? false)
          PrimaryButton(
            label: 'Novo projeto',
            icon: Icons.add_rounded,
            small: true,
            onPressed: () => context.go(Paths.projectNew),
          ),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(projectsProvider),
        builder: (json) {
          final k = json.obj('kpis');
          final items = json.list('items');
          final pending = json.list('pendingRequests');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 160,
                children: [
                  KpiCard(label: 'Em andamento', value: '${k.i('active')}'),
                  KpiCard(label: 'No prazo', value: '${k.i('noPrazo')}', valueColor: c.success),
                  KpiCard(label: 'Em risco', value: '${k.i('emRisco')}', valueColor: c.warning),
                  KpiCard(label: 'Atrasados', value: '${k.i('atrasados')}', valueColor: k.i('atrasados') > 0 ? c.danger : null),
                  KpiCard(
                    label: 'Horas gastas',
                    value: Fmt.hours(k.i('hoursSpent')),
                    caption: 'de ${Fmt.hours(k.i('hoursEstimated'))} estimadas (${Fmt.percent(k.i('hoursPct'))})',
                  ),
                ],
              ),
              const SizedBox(height: 16),
              if (pending.isNotEmpty) ...[
                SectionCard(
                  title: 'Pedidos de prioridade',
                  icon: Icons.swap_vert_rounded,
                  help: 'Um projeto pede para passar à frente de outro. Aprovar muda os prazos dos dois.',
                  child: Column(
                    children: [
                      for (final r in pending)
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 8),
                          child: Row(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text('${r.s('projectName')} quer passar à frente de ${r.s('overProjectName')}',
                                        style: const TextStyle(fontWeight: FontWeight.w700)),
                                    Text('${r.s('requesterName')} (${r.s('requesterUnit')}): ${r.s('reason')}',
                                        style: TextStyle(color: c.textMuted)),
                                    const SizedBox(height: 4),
                                    Text(
                                      'Entrega de ${r.s('projectName')}: ${Fmt.date(r.sOrNull('enterFrom'))} → ${Fmt.date(r.sOrNull('enterTo'))} · '
                                      '${r.s('overProjectName')}: ${Fmt.date(r.sOrNull('pausedFrom'))} → ${Fmt.date(r.sOrNull('pausedTo'))}',
                                      style: TextStyle(color: c.textMuted, fontSize: 12),
                                    ),
                                  ],
                                ),
                              ),
                              const SizedBox(width: 12),
                              SecondaryButton(label: 'Recusar', small: true, onPressed: () => _decide(r.s('id'), false)),
                              const SizedBox(width: 8),
                              PrimaryButton(label: 'Aprovar', small: true, onPressed: () => _decide(r.s('id'), true)),
                            ],
                          ),
                        ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
              ],
              SectionCard(
                title: 'Projetos em andamento por etapa',
                child: HBarList(
                  labelWidth: 190,
                  items: [
                    for (final s in json.list('byStage'))
                      HBarItem('${s.i('number')}. ${s.s('name')}', s.n('count'), trailing: '${s.i('count')}'),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              RadarTabBar(
                tabs: [
                  RadarTabSpec('Em andamento', count: counts?.i('andamento')),
                  RadarTabSpec('Aguardando aprovação', count: counts?.i('aguardando'), countTone: BadgeTone.warning),
                  RadarTabSpec('Concluídos', count: counts?.i('concluidos')),
                  RadarTabSpec('Fila', count: counts?.i('fila')),
                ],
                index: _tab,
                onChanged: (i) => setState(() => _tab = i),
              ),
              const SizedBox(height: 12),
              SectionCard(
                padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
                child: RadarTable(
                  minWidth: 980,
                  emptyMessage: 'Nenhum projeto nesta aba.',
                  columns: const [
                    TableColumn('Projeto', flex: 4),
                    TableColumn('Unidade', flex: 2),
                    TableColumn('PO', flex: 2),
                    TableColumn('Etapa', flex: 3),
                    TableColumn('Progresso', flex: 3),
                    TableColumn('Situação', flex: 2),
                    TableColumn('Horas', right: true, flex: 2),
                    TableColumn('Entrega', flex: 2),
                  ],
                  onRowTap: (i) => context.go(Paths.project(items[i].s('id'))),
                  rows: [
                    for (final p in items)
                      [
                        Text(p.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                        Text(p.s('unitName')),
                        Text(p.s('poName')),
                        Text(p.i('stage') == 0 ? 'Na fila' : '${p.i('stage')}. ${p.s('stageName')}'),
                        PercentBar(percent: p.i('progressPct')),
                        RadarBadge(label: p.s('statusLabel'), tone: toneForStatus(p.s('status'))),
                        Text('${Fmt.number(p.i('hoursSpent'))}/${Fmt.number(p.i('hoursEstimated'))}'),
                        Text(Fmt.dayMonth(p.sOrNull('dueDate'))),
                      ],
                  ],
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _PriorityRequestDialog extends StatefulWidget {
  const _PriorityRequestDialog({required this.projects});

  final List<Json> projects;

  @override
  State<_PriorityRequestDialog> createState() => _PriorityRequestDialogState();
}

class _PriorityRequestDialogState extends State<_PriorityRequestDialog> {
  String? _project;
  String? _over;
  final _reason = TextEditingController();

  @override
  void dispose() {
    _reason.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final options = [
      for (final p in widget.projects) DropdownMenuItem(value: p.s('id'), child: Text(p.s('name'), overflow: TextOverflow.ellipsis)),
    ];
    final valid = _project != null && _over != null && _project != _over && _reason.text.trim().length >= 5;
    return AlertDialog(
      title: const Text('Pedir prioridade'),
      content: SizedBox(
        width: 420,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            DropdownButtonFormField<String>(
              initialValue: _project,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'Projeto que precisa de prioridade'),
              items: options,
              onChanged: (v) => setState(() => _project = v),
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<String>(
              initialValue: _over,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'Passar à frente de'),
              items: options,
              onChanged: (v) => setState(() => _over = v),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _reason,
              maxLines: 3,
              maxLength: 300,
              onChanged: (_) => setState(() {}),
              decoration: const InputDecoration(labelText: 'Por que?'),
            ),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(
          label: 'Enviar pedido',
          small: true,
          onPressed: valid
              ? () => Navigator.of(context).pop({'projectId': _project!, 'overProjectId': _over!, 'reason': _reason.text.trim()})
              : null,
        ),
      ],
    );
  }
}
