import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/charts/bar_widgets.dart';
import '../../core/charts/line_chart.dart';
import '../../core/charts/waterfall_chart.dart';
import '../../core/format/format.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import '../auth/auth_controller.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

enum DashboardKind { director, manager, unit }

/// Painéis: Diretoria (todas as unidades), Gestão (as da pessoa) e Por unidade.
class DashboardPage extends ConsumerStatefulWidget {
  const DashboardPage({super.key, required this.kind});

  final DashboardKind kind;

  @override
  ConsumerState<DashboardPage> createState() => _DashboardPageState();
}

class _DashboardPageState extends ConsumerState<DashboardPage> {
  Set<String> _selected = {};
  String? _unitId;

  String get _title {
    switch (widget.kind) {
      case DashboardKind.director:
        return 'Painel da diretoria';
      case DashboardKind.manager:
        final role = ref.read(sessionProvider)?.role;
        return role?.name == 'diretoria' ? 'Painel de gestão' : 'Painel das minhas unidades';
      case DashboardKind.unit:
        return 'Painel por unidade';
    }
  }

  String get _path {
    switch (widget.kind) {
      case DashboardKind.director:
        return Paths.dashboardDirector;
      case DashboardKind.manager:
        return Paths.dashboardManager;
      case DashboardKind.unit:
        return Paths.dashboardUnit;
    }
  }

  @override
  Widget build(BuildContext context) {
    final units = ref.watch(unitsProvider);
    final unitList = units.value ?? const <Json>[];
    final names = {for (final u in unitList) u.s('id'): u.s('name')};

    String key;
    if (widget.kind == DashboardKind.unit) {
      _unitId ??= unitList.isEmpty ? null : unitList.first.s('id');
      key = _unitId ?? '';
    } else {
      key = (_selected.toList()..sort()).join(',');
    }
    final waitingUnit = widget.kind == DashboardKind.unit && key.isEmpty;
    final data = waitingUnit ? null : ref.watch(dashboardProvider(key));

    final actions = <Widget>[
      if (widget.kind == DashboardKind.unit)
        FilterButton<String>(
          label: 'Unidade',
          icon: Icons.apartment_rounded,
          value: _unitId,
          options: [for (final e in names.entries) FilterOption(e.key, e.value)],
          onSelected: (v) => setState(() => _unitId = v),
        )
      else if (names.length > 1)
        MultiSelectButton(
          label: 'Unidades',
          title: 'Escolha as unidades',
          icon: Icons.apartment_rounded,
          options: names,
          selected: _selected,
          onChanged: (v) => setState(() => _selected = v),
        ),
      SecondaryButton(
        label: 'Relatório',
        icon: Icons.table_chart_outlined,
        small: true,
        onPressed: () => context.go(Paths.report),
      ),
      SecondaryButton(
        label: 'Atualizar',
        icon: Icons.refresh_rounded,
        small: true,
        onPressed: () => ref.invalidate(dashboardProvider),
      ),
    ];

    final kpis = data?.value?.obj('kpis');
    return RadarPage(
      title: _title,
      subtitle: data?.value == null
          ? null
          : '${data!.value!.i('unitCount')} unidades · ${data.value!.i('initiativeCount')} iniciativas · atualizado ${Fmt.ago(data.value!.sOrNull('updatedAt'))}',
      actions: actions,
      header: PortfolioTabs(
        current: 'summary',
        summaryPath: _path,
        counts: {
          if (kpis != null) 'risks': kpis.i('atRisk'),
          if (kpis != null) 'overlaps': kpis.i('overlaps'),
        },
      ),
      child: data == null
          ? const EmptyView(message: 'Nenhuma unidade disponível para você ainda.')
          : AsyncBody<Json>(
              value: data,
              onRetry: () => ref.invalidate(dashboardProvider),
              builder: (json) => _DashboardBody(json: json),
            ),
    );
  }
}

class _DashboardBody extends StatelessWidget {
  const _DashboardBody({required this.json});

  final Json json;

  @override
  Widget build(BuildContext context) {
    final k = json.obj('kpis');
    final all = json.b('allUnits');
    final deliveriesDelta = k.nOrNull('deliveriesDeltaPct');
    final alignDelta = k.iOrNull('alignmentDelta');
    final onTimeDelta = k.iOrNull('onTimeDelta');
    final riskDelta = k.iOrNull('atRiskDelta');
    final hoursDelta = k.nOrNull('hoursDeltaPct');

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        ResponsiveGrid(
          minItemWidth: 160,
          maxColumns: 6,
          children: [
            KpiCard(
              label: 'Entregas',
              value: Fmt.number(k.i('deliveries')),
              delta: deliveriesDelta == null ? null : Fmt.delta(deliveriesDelta),
              deltaGood: deliveriesDelta == null ? null : deliveriesDelta >= 0,
              caption: 'vs. período anterior',
              help: 'Entregas publicadas pelos devs nas últimas semanas, somando as unidades escolhidas.',
            ),
            KpiCard(
              label: 'Alinhamento',
              value: Fmt.percent(k.i('alignmentPct')),
              delta: alignDelta == null ? null : Fmt.delta(alignDelta, suffix: ' pts', decimals: 0),
              deltaGood: alignDelta == null ? null : alignDelta >= 0,
              caption: 'iniciativas ligadas a um objetivo',
              help: 'Parte das iniciativas que estão ligadas a um objetivo estratégico.',
            ),
            KpiCard(
              label: 'No prazo',
              value: Fmt.percent(k.i('onTimePct')),
              delta: onTimeDelta == null ? null : Fmt.delta(onTimeDelta, suffix: ' pts', decimals: 0),
              deltaGood: onTimeDelta == null ? null : onTimeDelta >= 0,
              caption: 'iniciativas sem atraso ou risco',
            ),
            KpiCard(
              label: 'Em risco',
              value: '${k.i('atRisk')}',
              valueColor: k.i('atRisk') > 0 ? context.radar.danger : null,
              delta: riskDelta == null ? null : Fmt.delta(riskDelta, suffix: '', decimals: 0),
              deltaGood: riskDelta == null ? null : riskDelta <= 0,
              caption: 'atrasadas, paradas ou em risco',
            ),
            KpiCard(
              label: 'Sobreposições',
              value: '${k.i('overlaps')}',
              caption: 'aguardando decisão',
              help: 'Iniciativas de unidades diferentes com escopo muito parecido.',
            ),
            KpiCard(
              label: 'Horas investidas',
              value: Fmt.hours(k.i('hours')),
              delta: hoursDelta == null ? null : Fmt.delta(hoursDelta),
              deltaGood: hoursDelta == null ? null : hoursDelta >= 0,
              caption: all ? 'todas as unidades' : 'unidades escolhidas',
            ),
          ],
        ),
        const SizedBox(height: 16),
        SplitRow(
          flexes: const [3, 2],
          children: [
            _ProjectionCard(projection: json.obj('projection')),
            _EffortCard(effort: json.list('effort'), noGoal: json.obj('effortNoGoal')),
          ],
        ),
        const SizedBox(height: 16),
        _UnitsCard(units: json.list('units')),
        const SizedBox(height: 16),
        SplitRow(
          flexes: const [1, 1, 1],
          children: [
            _OverlapsCard(items: json.list('overlaps')),
            _RisksCard(items: json.list('risks')),
            _FeedCard(items: json.list('feed')),
          ],
        ),
        const SizedBox(height: 16),
        SplitRow(
          flexes: const [3, 2],
          children: [
            _WaterfallCard(data: json.obj('waterfall')),
            _DelayCard(reasons: json.list('delayReasons'), avgDays: json.n('avgDelayDays')),
          ],
        ),
      ],
    );
  }
}

class _ProjectionCard extends StatelessWidget {
  const _ProjectionCard({required this.projection});

  final Json projection;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final starts = projection.strings('weekStarts');
    final realized = projection.ints('realizedCum');
    final future = projection.ints('projectionCum');
    final prev = projection.ints('prevCum');
    final plan = projection.i('plan');
    final total = starts.length;
    final today = realized.isEmpty ? 0 : realized.length - 1;

    List<num?> padded(List<int> values, {int offset = 0}) {
      return [
        for (var i = 0; i < total; i++)
          (i - offset >= 0 && i - offset < values.length) ? values[i - offset] : null,
      ];
    }

    final pct = projection.i('plannedPct');
    final vsPrev = projection.nOrNull('vsPrevPct');
    return SectionCard(
      title: 'Projeção do trimestre',
      help: 'Linha cheia: entregas acumuladas. Tracejada: projeção mantendo o ritmo das últimas 3 semanas. Cinza: trimestre anterior.',
      trailing: RadarBadge(
        label: 'Projeção $pct% do plano',
        tone: pct >= 100 ? BadgeTone.success : (pct >= 80 ? BadgeTone.warning : BadgeTone.danger),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          LineChart(
            series: [
              ChartSeries(values: padded(prev), color: c.textMuted.withValues(alpha: 0.6), dashed: true, width: 1.5),
              ChartSeries(values: padded(realized), color: c.accent, fill: true),
              ChartSeries(
                values: [
                  for (var i = 0; i < total; i++)
                    i == today ? (realized.isEmpty ? null : realized.last) : (i > today && i - today - 1 < future.length ? future[i - today - 1] : null),
                ],
                color: c.accent,
                dashed: true,
                endLabel: Fmt.number(projection.i('projected')),
              ),
            ],
            xLabels: [for (final s in starts) Fmt.dayMonth(s)],
            referenceValue: plan.toDouble(),
            referenceLabel: 'Plano ${Fmt.number(plan)}',
            markerIndex: realized.isEmpty ? null : today,
            markerLabel: 'Hoje',
            semanticLabel: 'Entregas acumuladas no trimestre, realizado e projeção',
          ),
          const SizedBox(height: 8),
          Wrap(
            spacing: 16,
            runSpacing: 4,
            children: [
              Text('Realizado ${Fmt.number(projection.i('realized'))}', style: TextStyle(color: c.textMuted, fontSize: 12)),
              Text('Projetado ${Fmt.number(projection.i('projected'))}', style: TextStyle(color: c.textMuted, fontSize: 12)),
              if (vsPrev != null)
                Text('vs. trimestre anterior ${Fmt.delta(vsPrev)}', style: TextStyle(color: c.textMuted, fontSize: 12)),
              Text(projection.i('delayedInitiatives') == 1 ? '1 iniciativa pede atenção' : '${projection.i('delayedInitiatives')} iniciativas pedem atenção',
                  style: TextStyle(color: c.textMuted, fontSize: 12)),
            ],
          ),
        ],
      ),
    );
  }
}

class _EffortCard extends StatelessWidget {
  const _EffortCard({required this.effort, required this.noGoal});

  final List<Json> effort;
  final Json noGoal;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final segments = [
      for (final g in effort) StackSegment(g.s('name'), g.n('hours'), parseHexColor(g.sOrNull('color'), c.accent)),
      StackSegment('Sem objetivo', noGoal.n('hours'), c.danger),
    ];
    final items = [
      for (final g in effort)
        HBarItem(
          g.s('name'),
          g.n('pct'),
          color: parseHexColor(g.sOrNull('color'), c.accent),
          trailing: '${Fmt.percent(g.n('pct'))} · ${Fmt.hours(g.i('hours'))}',
        ),
      HBarItem('Sem objetivo definido', noGoal.n('pct'),
          color: c.danger, trailing: '${Fmt.percent(noGoal.n('pct'))} · ${Fmt.hours(noGoal.i('hours'))}'),
    ];
    return SectionCard(
      title: 'Esforço por objetivo',
      help: 'Onde as horas do time estão indo. "Sem objetivo" é trabalho que não aparece em nenhum objetivo estratégico.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          StackedBar(segments: segments),
          const SizedBox(height: 16),
          HBarList(items: items, labelWidth: 150),
        ],
      ),
    );
  }
}

class _UnitsCard extends StatelessWidget {
  const _UnitsCard({required this.units});

  final List<Json> units;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: 'Unidades',
      padding: const EdgeInsets.fromLTRB(20, 20, 20, 8),
      child: RadarTable(
        minWidth: 860,
        columns: const [
          TableColumn('Unidade', flex: 3),
          TableColumn('Fonte', flex: 2),
          TableColumn('Entregas', right: true),
          TableColumn('vs. anterior', right: true, flex: 2),
          TableColumn('Iniciativas', right: true, flex: 2),
          TableColumn('Alinhamento', flex: 3),
          TableColumn('No prazo', flex: 3),
          TableColumn('Em risco', right: true, flex: 2),
        ],
        rows: [
          for (final u in units)
            [
              Text(u.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
              ToolChip(tool: u.s('tool')),
              Text(Fmt.number(u.i('deliveries'))),
              Builder(builder: (_) {
                final d = u.nOrNull('vsPrevPct');
                if (d == null) return Text('—', style: TextStyle(color: c.textMuted));
                return Text(Fmt.delta(d), style: TextStyle(color: d >= 0 ? c.success : c.danger));
              }),
              Text('${u.i('initiatives')}'),
              PercentBar(percent: u.i('alignmentPct')),
              PercentBar(percent: u.i('onTimePct')),
              Text('${u.i('atRisk')}', style: TextStyle(color: u.i('atRisk') > 0 ? c.danger : c.textMuted)),
            ],
        ],
      ),
    );
  }
}

class _OverlapsCard extends StatelessWidget {
  const _OverlapsCard({required this.items});

  final List<Json> items;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: 'Sobreposições',
      trailing: TextLinkButton(label: 'Ver todas', onPressed: () => context.go(Paths.overlaps)),
      child: items.isEmpty
          ? Text('Nenhuma sobreposição aberta.', style: TextStyle(color: c.textMuted))
          : Column(
              children: [
                for (final o in items.take(3))
                  InkWell(
                    onTap: () => context.go(Paths.overlap(o.s('id'))),
                    child: Padding(
                      padding: const EdgeInsets.symmetric(vertical: 8),
                      child: Row(
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text('${o.obj('a').s('name')} × ${o.obj('b').s('name')}',
                                    maxLines: 2, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w600)),
                                Text('${o.obj('a').s('unitName')} · ${o.obj('b').s('unitName')}',
                                    style: TextStyle(color: c.textMuted, fontSize: 12)),
                              ],
                            ),
                          ),
                          const SizedBox(width: 8),
                          RadarBadge(label: '${o.i('similarity')}%', tone: BadgeTone.warning),
                        ],
                      ),
                    ),
                  ),
              ],
            ),
    );
  }
}

class _RisksCard extends StatelessWidget {
  const _RisksCard({required this.items});

  final List<Json> items;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: 'Riscos e atrasos',
      trailing: TextLinkButton(label: 'Ver todos', onPressed: () => context.go(Paths.risks)),
      child: items.isEmpty
          ? Text('Nada em risco agora.', style: TextStyle(color: c.textMuted))
          : Column(
              children: [
                for (final r in items.take(4))
                  InkWell(
                    onTap: () => context.go(Paths.initiative(r.s('id'))),
                    child: Padding(
                      padding: const EdgeInsets.symmetric(vertical: 8),
                      child: Row(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(r.s('name'), maxLines: 1, overflow: TextOverflow.ellipsis,
                                    style: const TextStyle(fontWeight: FontWeight.w600)),
                                Text(r.s('line').isEmpty ? r.s('unitName') : r.s('line'),
                                    maxLines: 2, overflow: TextOverflow.ellipsis,
                                    style: TextStyle(color: c.textMuted, fontSize: 12)),
                              ],
                            ),
                          ),
                          const SizedBox(width: 8),
                          statusBadgeOf(r),
                        ],
                      ),
                    ),
                  ),
              ],
            ),
    );
  }
}

class _FeedCard extends StatelessWidget {
  const _FeedCard({required this.items});

  final List<Json> items;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: 'Últimas entregas',
      trailing: TextLinkButton(label: 'Ver todas', onPressed: () => context.go(Paths.deliveries)),
      child: items.isEmpty
          ? Text('Ainda não há entregas publicadas.', style: TextStyle(color: c.textMuted))
          : Column(
              children: [
                for (final d in items.take(5))
                  Padding(
                    padding: const EdgeInsets.symmetric(vertical: 7),
                    child: Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Padding(
                          padding: const EdgeInsets.only(top: 2, right: 8),
                          child: ToolChip(tool: d.s('tool'), showName: false),
                        ),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(d.s('text'), maxLines: 2, overflow: TextOverflow.ellipsis),
                              Text('${d.s('unitName')} · ${Fmt.ago(d.sOrNull('at'))}',
                                  style: TextStyle(color: c.textMuted, fontSize: 12)),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ),
              ],
            ),
    );
  }
}

class _WaterfallCard extends StatelessWidget {
  const _WaterfallCard({required this.data});

  final Json data;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final planned = data.n('planned');
    final cancelled = data.n('cancelled');
    final duplicated = data.n('duplicated');
    final delivered = data.n('delivered');
    final afterCancel = planned - cancelled;
    final afterDup = afterCancel - duplicated;
    return SectionCard(
      title: 'Do plano à entrega',
      help: 'Do que foi planejado no trimestre, quanto foi cancelado, duplicado, está em andamento e já foi entregue.',
      child: WaterfallChart(
        semanticLabel: 'Do plano à entrega: planejado, cancelado, duplicado, em andamento e entregue',
        bars: [
          WaterfallBar(label: 'Planejado', from: 0, to: planned, color: c.accent, topLabel: Fmt.number(planned)),
          WaterfallBar(label: 'Cancelado', from: planned, to: afterCancel, color: c.danger, topLabel: '-${Fmt.number(cancelled)}'),
          WaterfallBar(label: 'Duplicado', from: afterCancel, to: afterDup, color: c.warning, topLabel: '-${Fmt.number(duplicated)}'),
          WaterfallBar(
            label: 'Em andamento',
            from: afterDup,
            to: delivered,
            color: c.textMuted,
            topLabel: Fmt.number(data.n('inProgress')),
          ),
          WaterfallBar(label: 'Entregue', from: 0, to: delivered, color: c.success, topLabel: Fmt.number(delivered)),
        ],
      ),
    );
  }
}

class _DelayCard extends StatelessWidget {
  const _DelayCard({required this.reasons, required this.avgDays});

  final List<Json> reasons;
  final double avgDays;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: 'Motivos de atraso',
      trailing: Text('média ${Fmt.number(avgDays)} dias', style: TextStyle(color: c.textMuted, fontSize: 12)),
      child: HBarList(
        labelWidth: 150,
        items: [
          for (final r in reasons)
            HBarItem(r.s('reason'), r.n('count'), color: c.warning, trailing: '${r.i('count')}'),
        ],
      ),
    );
  }
}
