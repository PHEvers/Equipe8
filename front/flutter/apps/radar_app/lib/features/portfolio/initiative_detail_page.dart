import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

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
import '../auth/auth_controller.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

class InitiativeDetailPage extends ConsumerStatefulWidget {
  const InitiativeDetailPage({super.key, required this.id});

  final String id;

  @override
  ConsumerState<InitiativeDetailPage> createState() => _InitiativeDetailPageState();
}

class _InitiativeDetailPageState extends ConsumerState<InitiativeDetailPage> {
  String? _suggestion;
  bool _suggesting = false;

  Future<void> _setGoal(String? goalId) async {
    try {
      await ref.read(apiProvider).patchMap('/v1/initiatives/${widget.id}', data: {'goalId': goalId});
      ref.invalidate(initiativeProvider(widget.id));
      ref.invalidate(initiativesProvider);
      ref.invalidate(dashboardProvider);
      if (mounted) Toast.show(context, 'Objetivo atualizado.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _suggest() async {
    setState(() => _suggesting = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/initiatives/${widget.id}/suggest-action');
      if (mounted) setState(() => _suggestion = json['text'] is String ? json['text'] as String : null);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _suggesting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(initiativeProvider(widget.id));
    final session = ref.watch(sessionProvider);
    final canAssign = session?.canWrite(Feature.initiatives) ?? false;
    final goals = ref.watch(goalsProvider).value?.list('items') ?? const <Json>[];

    return RadarPage(
      title: data.value?.s('name') ?? 'Iniciativa',
      leading: IconButton(
        tooltip: 'Voltar',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.canPop() ? context.pop() : context.go(Paths.initiatives),
      ),
      titleSuffix: data.value == null ? null : statusBadgeOf(data.value!),
      subtitle: data.value == null ? null : '${data.value!.s('unitName')} · equipe ${data.value!.s('team')}',
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(initiativeProvider(widget.id)),
        builder: (i) {
          final risk = i.mapOrNull('risk');
          final overlap = i.mapOrNull('overlap');
          final days = i.i('daysToDue');
          final stages = i.list('stages');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Progresso', value: Fmt.percent(i.i('progress'))),
                  KpiCard(label: 'Entregas', value: Fmt.number(i.i('deliveries'))),
                  KpiCard(label: 'Horas investidas', value: Fmt.hours(i.i('hours'))),
                  KpiCard(
                    label: 'Prazo',
                    value: Fmt.date(i.sOrNull('dueDate')),
                    caption: Fmt.dueIn(days),
                    valueColor: days < 0 && i.s('status') != 'concluida' ? c.danger : null,
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Etapas do projeto',
                help: 'As 12 etapas padrão. A etapa atual é estimada pelo progresso.',
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    StageSegments(total: stages.length, current: i.i('currentStage'), doneAll: i.i('progress') >= 100),
                    const SizedBox(height: 12),
                    Wrap(
                      spacing: 8,
                      runSpacing: 8,
                      children: [
                        for (final s in stages)
                          RadarBadge(
                            label: '${s.i('number')}. ${s.s('name')}',
                            tone: s.s('state') == 'done'
                                ? BadgeTone.success
                                : (s.s('state') == 'current' ? BadgeTone.info : BadgeTone.neutral),
                          ),
                      ],
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [3, 2],
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      if (risk != null) ...[
                        SectionCard(
                          title: 'Por que está em risco',
                          icon: Icons.warning_amber_rounded,
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(risk.s('cause'), style: const TextStyle(fontWeight: FontWeight.w600)),
                              const SizedBox(height: 6),
                              Text(
                                'Há ${risk.i('sinceDays')} dias · impacto previsto de ${risk.i('impactDays')} dias no prazo · motivo: ${risk.s('reason')}',
                                style: TextStyle(color: c.textMuted),
                              ),
                              const SizedBox(height: 6),
                              Text('Ação sugerida: ${risk.s('action')}'),
                              const SizedBox(height: 12),
                              SecondaryButton(
                                label: 'Pedir sugestão à IA',
                                icon: Icons.auto_awesome_rounded,
                                small: true,
                                loading: _suggesting,
                                onPressed: _suggest,
                              ),
                              if (_suggestion != null) ...[
                                const SizedBox(height: 10),
                                SelectableText(_suggestion!, style: const TextStyle(height: 1.4)),
                              ],
                            ],
                          ),
                        ),
                        const SizedBox(height: 16),
                      ],
                      SectionCard(
                        title: 'Entregas recentes',
                        child: i.list('deliveriesList').isEmpty
                            ? Text('Ainda não há entregas publicadas.', style: TextStyle(color: c.textMuted))
                            : Column(
                                children: [
                                  for (final d in i.list('deliveriesList'))
                                    Padding(
                                      padding: const EdgeInsets.symmetric(vertical: 7),
                                      child: Row(
                                        crossAxisAlignment: CrossAxisAlignment.start,
                                        children: [
                                          Expanded(
                                            child: Column(
                                              crossAxisAlignment: CrossAxisAlignment.start,
                                              children: [
                                                Text(d.s('text')),
                                                Text(Fmt.ago(d.sOrNull('at')),
                                                    style: TextStyle(color: c.textMuted, fontSize: 12)),
                                              ],
                                            ),
                                          ),
                                          if (d.b('maintenance')) const RadarBadge(label: 'Manutenção'),
                                        ],
                                      ),
                                    ),
                                ],
                              ),
                      ),
                    ],
                  ),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      SectionCard(
                        title: 'Objetivo estratégico',
                        trailing: canAssign
                            ? FilterButton<String>(
                                label: 'Alterar',
                                value: i.sOrNull('goalId') ?? '',
                                options: [
                                  const FilterOption('', 'Sem objetivo'),
                                  for (final g in goals) FilterOption(g.s('id'), g.s('name')),
                                ],
                                onSelected: (v) => _setGoal(v.isEmpty ? null : v),
                              )
                            : null,
                        child: Row(
                          children: [
                            Container(
                              width: 10,
                              height: 10,
                              decoration: BoxDecoration(
                                shape: BoxShape.circle,
                                color: parseHexColor(i.sOrNull('goalColor'), c.danger),
                              ),
                            ),
                            const SizedBox(width: 8),
                            Expanded(child: Text(i.sOrNull('goalName') ?? 'Sem objetivo definido')),
                          ],
                        ),
                      ),
                      const SizedBox(height: 16),
                      SectionCard(
                        title: 'Escopo',
                        child: i.strings('scope').isEmpty
                            ? Text('Sem escopo descrito.', style: TextStyle(color: c.textMuted))
                            : Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  for (final s in i.strings('scope'))
                                    Padding(
                                      padding: const EdgeInsets.symmetric(vertical: 3),
                                      child: Row(
                                        crossAxisAlignment: CrossAxisAlignment.start,
                                        children: [
                                          const Text('• '),
                                          Expanded(child: Text(s)),
                                        ],
                                      ),
                                    ),
                                ],
                              ),
                      ),
                      if (overlap != null) ...[
                        const SizedBox(height: 16),
                        SectionCard(
                          title: 'Sobreposição',
                          icon: Icons.join_inner_rounded,
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('${overlap.i('similarity')}% de semelhança com '
                                  '${overlap.obj('a').s('id') == i.s('id') ? overlap.obj('b').s('name') : overlap.obj('a').s('name')}.'),
                              const SizedBox(height: 8),
                              TextLinkButton(
                                label: 'Comparar escopos',
                                onPressed: () => context.go(Paths.overlap(overlap.s('id'))),
                              ),
                            ],
                          ),
                        ),
                      ],
                      if (i.sOrNull('projectId') != null) ...[
                        const SizedBox(height: 16),
                        SecondaryButton(
                          label: 'Abrir projeto',
                          icon: Icons.folder_open_rounded,
                          onPressed: () => context.go(Paths.project(i.s('projectId'))),
                        ),
                      ],
                    ],
                  ),
                ],
              ),
            ],
          );
        },
      ),
    );
  }
}
