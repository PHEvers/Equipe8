import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/charts/bar_widgets.dart';
import '../../core/charts/line_chart.dart';
import '../../core/format/format.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

/// Iniciativas atrasadas, paradas ou em risco, com a causa e o motivo.
class RisksPage extends ConsumerStatefulWidget {
  const RisksPage({super.key});

  @override
  ConsumerState<RisksPage> createState() => _RisksPageState();
}

class _RisksPageState extends ConsumerState<RisksPage> {
  Set<String> _units = {};

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final key = (_units.toList()..sort()).join(',');
    final data = ref.watch(risksProvider(key));
    final units = ref.watch(unitsProvider).value ?? const <Json>[];
    final counts = data.value?.obj('statusCounts');

    return RadarPage(
      title: 'Riscos e atrasos',
      subtitle: 'O que precisa de atenção agora e por quê.',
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
      ],
      header: PortfolioTabs(
        current: 'risks',
        summaryPath: Paths.dashboardDirector,
        counts: {'risks': data.value?.list('items').length ?? 0},
      ),
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(risksProvider),
        builder: (json) {
          final items = json.list('items');
          final evolution = json.obj('evolution');
          final open = evolution.ints('open');
          final resolved = evolution.ints('resolved');
          final weeks = open.length;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Atrasadas', value: '${counts?.i('atrasado') ?? 0}', valueColor: c.danger),
                  KpiCard(label: 'Paradas', value: '${counts?.i('parado') ?? 0}', valueColor: c.danger),
                  KpiCard(label: 'Em risco', value: '${counts?.i('em_risco') ?? 0}', valueColor: c.warning),
                  KpiCard(
                    label: 'Atraso médio',
                    value: '${Fmt.number(json.n('avgDelayDays'))} dias',
                    help: 'Média de dias de atraso das iniciativas que passaram do prazo.',
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [3, 2],
                children: [
                  SectionCard(
                    title: 'Evolução dos riscos',
                    help: 'Riscos abertos e resolvidos semana a semana.',
                    child: weeks == 0
                        ? Text('Sem histórico ainda.', style: TextStyle(color: c.textMuted))
                        : LineChart(
                            height: 200,
                            series: [
                              ChartSeries(values: open, color: c.danger, fill: true),
                              ChartSeries(values: resolved, color: c.success),
                            ],
                            xLabels: [for (var i = 0; i < weeks; i++) 'S${i + 1}'],
                            semanticLabel: 'Riscos abertos e resolvidos por semana',
                          ),
                  ),
                  SectionCard(
                    title: 'Motivos de atraso',
                    child: HBarList(
                      labelWidth: 140,
                      items: [
                        for (final r in json.list('delayReasons'))
                          HBarItem(r.s('reason'), r.n('count'), color: c.warning, trailing: '${r.i('count')}'),
                      ],
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Iniciativas em risco',
                padding: const EdgeInsets.fromLTRB(20, 20, 20, 8),
                child: RadarTable(
                  minWidth: 900,
                  emptyMessage: 'Nada em risco. Bom trabalho!',
                  columns: const [
                    TableColumn('Iniciativa', flex: 4),
                    TableColumn('Unidade', flex: 2),
                    TableColumn('Situação', flex: 2),
                    TableColumn('Causa', flex: 4),
                    TableColumn('Há', right: true),
                    TableColumn('Impacto', right: true, flex: 2),
                    TableColumn('Ação sugerida', flex: 3),
                  ],
                  onRowTap: (i) => context.go(Paths.initiative(items[i].s('id'))),
                  rows: [
                    for (final r in items)
                      [
                        Text(r.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                        Text(r.s('unitName')),
                        statusBadgeOf(r),
                        Text(r.mapOrNull('risk')?.s('cause') ?? '—'),
                        Text(r.mapOrNull('risk') == null ? '—' : '${r.obj('risk').i('sinceDays')} d'),
                        Text(r.mapOrNull('risk') == null ? '—' : '${r.obj('risk').i('impactDays')} d no prazo'),
                        Text(r.mapOrNull('risk')?.s('action') ?? '—'),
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
