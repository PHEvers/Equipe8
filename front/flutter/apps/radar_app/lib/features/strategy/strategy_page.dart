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
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import '../portfolio/widgets/portfolio_widgets.dart';

/// Estratégia: objetivos, planejado × realizado e iniciativas sem objetivo.
class StrategyPage extends ConsumerStatefulWidget {
  const StrategyPage({super.key});

  @override
  ConsumerState<StrategyPage> createState() => _StrategyPageState();
}

class _StrategyPageState extends ConsumerState<StrategyPage> {
  void _refresh() {
    ref.invalidate(goalsProvider);
    ref.invalidate(dashboardProvider);
    ref.invalidate(initiativesProvider);
  }

  Future<void> _edit([Json? goal]) async {
    final result = await showDialog<Map<String, Object?>>(
      context: context,
      builder: (_) => _GoalDialog(goal: goal),
    );
    if (result == null) return;
    try {
      if (goal == null) {
        await ref.read(apiProvider).postMap('/v1/goals', data: result);
      } else {
        await ref.read(apiProvider).patchMap('/v1/goals/${goal.s('id')}', data: result);
      }
      _refresh();
      if (mounted) Toast.show(context, goal == null ? 'Objetivo criado.' : 'Objetivo atualizado.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _delete(Json goal) async {
    final ok = await confirmDialog(
      context,
      title: 'Excluir objetivo',
      message: '"${goal.s('name')}" será excluído e as ${goal.i('initiatives')} iniciativas ligadas ficam sem objetivo.',
      confirmLabel: 'Excluir',
      danger: true,
    );
    if (!ok) return;
    try {
      await ref.read(apiProvider).delete('/v1/goals/${goal.s('id')}');
      _refresh();
      if (mounted) Toast.show(context, 'Objetivo excluído.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _assign(Json initiative, String goalId) async {
    try {
      await ref.read(apiProvider).patchMap('/v1/initiatives/${initiative.s('id')}', data: {'goalId': goalId});
      _refresh();
      if (mounted) Toast.show(context, 'Iniciativa ligada ao objetivo.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(goalsProvider);
    final session = ref.watch(sessionProvider);
    final canAssign = session?.canWrite(Feature.initiatives) ?? false;
    return RadarPage(
      title: 'Estratégia',
      subtitle: 'Para onde o esforço do time deveria ir e para onde está indo.',
      actions: [
        if (data.value?.b('canEdit') ?? false)
          PrimaryButton(label: 'Novo objetivo', icon: Icons.add_rounded, small: true, onPressed: _edit),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(goalsProvider),
        builder: (json) {
          final goals = json.list('items');
          final unmapped = json.list('unmapped');
          final canEdit = json.b('canEdit');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Objetivos', value: '${goals.length}'),
                  KpiCard(
                    label: 'Iniciativas sem objetivo',
                    value: '${unmapped.length}',
                    valueColor: unmapped.isEmpty ? null : c.danger,
                  ),
                  KpiCard(
                    label: 'Horas sem objetivo',
                    value: Fmt.hours(json.i('unmappedHours')),
                    valueColor: json.i('unmappedHours') > 0 ? c.warning : null,
                    help: 'Esforço que não aparece em nenhum objetivo estratégico.',
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Planejado × realizado',
                help: 'Planejado é a parte do esforço que a diretoria quer em cada objetivo. Realizado é a parte das horas que realmente foi para ele.',
                child: goals.isEmpty
                    ? Text('Nenhum objetivo cadastrado.', style: TextStyle(color: c.textMuted))
                    : Column(
                        children: [
                          for (final g in goals)
                            Padding(
                              padding: const EdgeInsets.symmetric(vertical: 10),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.stretch,
                                children: [
                                  Row(
                                    children: [
                                      Container(
                                        width: 10,
                                        height: 10,
                                        margin: const EdgeInsets.only(right: 8),
                                        decoration: BoxDecoration(shape: BoxShape.circle, color: parseHexColor(g.sOrNull('color'), c.accent)),
                                      ),
                                      Expanded(child: Text(g.s('name'), style: const TextStyle(fontWeight: FontWeight.w700))),
                                      Text(
                                        '${g.i('initiatives')} iniciativas · ${Fmt.number(g.i('deliveries'))} entregas · ${Fmt.hours(g.i('hours'))}',
                                        style: TextStyle(color: c.textMuted, fontSize: 12),
                                      ),
                                      if (canEdit) ...[
                                        IconButton(tooltip: 'Editar', icon: const Icon(Icons.edit_outlined, size: 18), onPressed: () => _edit(g)),
                                        IconButton(tooltip: 'Excluir', icon: const Icon(Icons.delete_outline_rounded, size: 18), onPressed: () => _delete(g)),
                                      ],
                                    ],
                                  ),
                                  if (g.s('description').isNotEmpty)
                                    Padding(
                                      padding: const EdgeInsets.only(left: 18, bottom: 4),
                                      child: Text(g.s('description'), style: TextStyle(color: c.textMuted, fontSize: 13)),
                                    ),
                                  const SizedBox(height: 6),
                                  Row(
                                    children: [
                                      SizedBox(width: 78, child: Text('Planejado', style: TextStyle(color: c.textMuted, fontSize: 12))),
                                      Expanded(child: ProgressBar(value: g.i('plannedPct') / 100, color: c.textMuted)),
                                      SizedBox(width: 48, child: Text(Fmt.percent(g.i('plannedPct')), textAlign: TextAlign.right)),
                                    ],
                                  ),
                                  const SizedBox(height: 6),
                                  Row(
                                    children: [
                                      SizedBox(width: 78, child: Text('Realizado', style: TextStyle(color: c.textMuted, fontSize: 12))),
                                      Expanded(child: ProgressBar(value: g.i('actualPct') / 100, color: parseHexColor(g.sOrNull('color'), c.accent))),
                                      SizedBox(width: 48, child: Text(Fmt.percent(g.i('actualPct')), textAlign: TextAlign.right)),
                                    ],
                                  ),
                                  const SizedBox(height: 6),
                                  Row(
                                    children: [
                                      SizedBox(width: 78, child: Text('Andamento', style: TextStyle(color: c.textMuted, fontSize: 12))),
                                      Expanded(child: ProgressBar(value: g.i('avgProgress') / 100, color: c.success)),
                                      SizedBox(width: 48, child: Text(Fmt.percent(g.i('avgProgress')), textAlign: TextAlign.right)),
                                    ],
                                  ),
                                ],
                              ),
                            ),
                        ],
                      ),
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Iniciativas sem objetivo',
                icon: Icons.link_off_rounded,
                child: unmapped.isEmpty
                    ? Text('Todas as iniciativas estão ligadas a um objetivo.', style: TextStyle(color: c.success))
                    : Column(
                        children: [
                          for (final i in unmapped)
                            Padding(
                              padding: const EdgeInsets.symmetric(vertical: 6),
                              child: Row(
                                children: [
                                  Expanded(
                                    child: InkWell(
                                      onTap: () => context.go(Paths.initiative(i.s('id'))),
                                      child: Column(
                                        crossAxisAlignment: CrossAxisAlignment.start,
                                        children: [
                                          Text(i.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                                          Text('${i.s('unitName')} · ${Fmt.hours(i.i('hours'))}', style: TextStyle(color: c.textMuted, fontSize: 12)),
                                        ],
                                      ),
                                    ),
                                  ),
                                  statusBadgeOf(i),
                                  if (canAssign) ...[
                                    const SizedBox(width: 8),
                                    FilterButton<String>(
                                      label: 'Ligar a…',
                                      options: [for (final g in goals) FilterOption(g.s('id'), g.s('name'))],
                                      onSelected: (v) => _assign(i, v),
                                    ),
                                  ],
                                ],
                              ),
                            ),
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

class _GoalDialog extends StatefulWidget {
  const _GoalDialog({this.goal});

  final Json? goal;

  @override
  State<_GoalDialog> createState() => _GoalDialogState();
}

class _GoalDialogState extends State<_GoalDialog> {
  static const _palette = ['#0AA5D3', '#5DA97A', '#F0A020', '#E07068', '#9B7BD8', '#E58AB3', '#7DB7E8', '#B0B6BC'];

  late final _name = TextEditingController(text: widget.goal?.s('name') ?? '');
  late final _description = TextEditingController(text: widget.goal?.s('description') ?? '');
  late double _planned = (widget.goal?.i('plannedPct') ?? 20).toDouble();
  late String _color = widget.goal?.s('color', _palette.first) ?? _palette.first;

  @override
  void dispose() {
    _name.dispose();
    _description.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return AlertDialog(
      title: Text(widget.goal == null ? 'Novo objetivo' : 'Editar objetivo'),
      content: SizedBox(
        width: 440,
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              TextField(controller: _name, maxLength: 80, autofocus: true, onChanged: (_) => setState(() {}), decoration: const InputDecoration(labelText: 'Nome')),
              TextField(controller: _description, maxLength: 300, maxLines: 2, decoration: const InputDecoration(labelText: 'Descrição (opcional)')),
              const SizedBox(height: 8),
              Text('Planejado: ${_planned.round()}% do esforço'),
              Slider(value: _planned, min: 0, max: 100, divisions: 20, label: '${_planned.round()}%', onChanged: (v) => setState(() => _planned = v)),
              const SizedBox(height: 4),
              Wrap(
                spacing: 8,
                children: [
                  for (final hex in _palette)
                    Semantics(
                      button: true,
                      selected: _color == hex,
                      label: 'Cor $hex',
                      child: InkWell(
                        customBorder: const CircleBorder(),
                        onTap: () => setState(() => _color = hex),
                        child: Container(
                          width: 28,
                          height: 28,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            color: parseHexColor(hex, c.accent),
                            border: Border.all(color: _color == hex ? c.textPrimary : Colors.transparent, width: 2),
                          ),
                        ),
                      ),
                    ),
                ],
              ),
            ],
          ),
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(
          label: 'Salvar',
          small: true,
          onPressed: _name.text.trim().length < 2
              ? null
              : () => Navigator.of(context).pop({
                    'name': _name.text.trim(),
                    'description': _description.text.trim(),
                    'plannedPct': _planned.round(),
                    'color': _color,
                  }),
        ),
      ],
    );
  }
}
