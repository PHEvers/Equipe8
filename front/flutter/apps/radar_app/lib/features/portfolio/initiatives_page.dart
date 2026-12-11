import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/format/format.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

/// Lista de iniciativas com filtros, busca, ordenação e páginas.
class InitiativesPage extends ConsumerStatefulWidget {
  const InitiativesPage({super.key});

  @override
  ConsumerState<InitiativesPage> createState() => _InitiativesPageState();
}

class _InitiativesPageState extends ConsumerState<InitiativesPage> {
  InitiativeQuery _query = const InitiativeQuery();
  Set<String> _units = {};

  void _update(InitiativeQuery q) => setState(() => _query = q);

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(initiativesProvider(_query));
    final goals = ref.watch(goalsProvider).value?.list('items') ?? const <Json>[];
    final units = ref.watch(unitsProvider).value ?? const <Json>[];
    final counts = data.value?.obj('statusCounts');

    return RadarPage(
      title: 'Iniciativas',
      subtitle: 'Tudo o que as unidades estão construindo, com situação, progresso e prazo.',
      actions: [
        SecondaryButton(
          label: 'Relatório',
          icon: Icons.table_chart_outlined,
          small: true,
          onPressed: () => context.go(Paths.report),
        ),
      ],
      header: PortfolioTabs(
        current: 'initiatives',
        summaryPath: Paths.dashboardDirector,
        counts: {'initiatives': data.value?.i('total') ?? 0},
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            spacing: 10,
            runSpacing: 10,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              SearchField(
                hint: 'Buscar iniciativa',
                onChanged: (v) => _update(_query.copyWith(text: v.trim(), page: 1)),
              ),
              FilterButton<String>(
                label: 'Situação',
                icon: Icons.flag_outlined,
                value: _query.status,
                options: [
                  const FilterOption('', 'Todas as situações'),
                  for (final s in InitiativeStatus.values)
                    FilterOption(s.wire, '${s.label}${counts == null ? '' : ' (${counts.i(s.wire)})'}'),
                ],
                onSelected: (v) => _update(_query.copyWith(status: v, page: 1)),
              ),
              FilterButton<String>(
                label: 'Objetivo',
                icon: Icons.track_changes_rounded,
                value: _query.goal,
                options: [
                  const FilterOption('', 'Todos os objetivos'),
                  for (final g in goals) FilterOption(g.s('id'), g.s('name')),
                  const FilterOption('none', 'Sem objetivo definido'),
                ],
                onSelected: (v) => _update(_query.copyWith(goal: v, page: 1)),
              ),
              if (units.length > 1)
                MultiSelectButton(
                  label: 'Unidades',
                  title: 'Escolha as unidades',
                  icon: Icons.apartment_rounded,
                  options: {for (final u in units) u.s('id'): u.s('name')},
                  selected: _units,
                  onChanged: (v) {
                    _units = v;
                    _update(_query.copyWith(units: (v.toList()..sort()).join(','), page: 1));
                  },
                ),
              FilterButton<String>(
                label: 'Ordenar',
                icon: Icons.sort_rounded,
                value: _query.sort,
                options: const [
                  FilterOption('due', 'Prazo'),
                  FilterOption('progress', 'Progresso'),
                  FilterOption('hours', 'Horas'),
                  FilterOption('name', 'Nome'),
                ],
                onSelected: (v) => _update(_query.copyWith(sort: v, page: 1)),
              ),
            ],
          ),
          const SizedBox(height: 16),
          SectionCard(
            padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
            child: AsyncBody<Json>(
              value: data,
              onRetry: () => ref.invalidate(initiativesProvider),
              builder: (json) {
                final items = json.list('items');
                final total = json.i('total');
                final pageSize = json.i('pageSize', 20);
                final page = json.i('page', 1);
                final pages = total == 0 ? 1 : ((total + pageSize - 1) / pageSize).floor();
                return Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    RadarTable(
                      minWidth: 980,
                      emptyMessage: 'Nenhuma iniciativa com esses filtros.',
                      columns: const [
                        TableColumn('Iniciativa', flex: 5),
                        TableColumn('Unidade', flex: 2),
                        TableColumn('Objetivo', flex: 3),
                        TableColumn('Situação', flex: 2),
                        TableColumn('Progresso', flex: 3),
                        TableColumn('Entregas', right: true),
                        TableColumn('Horas', right: true),
                        TableColumn('Prazo', flex: 2),
                      ],
                      onRowTap: (i) => context.go(Paths.initiative(items[i].s('id'))),
                      rows: [
                        for (final i in items)
                          [
                            Text(i.s('name'), maxLines: 2, overflow: TextOverflow.ellipsis,
                                style: const TextStyle(fontWeight: FontWeight.w600)),
                            Text(i.s('unitName')),
                            Row(
                              children: [
                                Container(
                                  width: 8,
                                  height: 8,
                                  margin: const EdgeInsets.only(right: 6),
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    color: parseHexColor(i.sOrNull('goalColor'), c.danger),
                                  ),
                                ),
                                Expanded(
                                  child: Text(i.sOrNull('goalName') ?? 'Sem objetivo',
                                      overflow: TextOverflow.ellipsis,
                                      style: TextStyle(color: i.sOrNull('goalId') == null ? c.danger : null)),
                                ),
                              ],
                            ),
                            statusBadgeOf(i),
                            PercentBar(percent: i.i('progress')),
                            Text(Fmt.number(i.i('deliveries'))),
                            Text(Fmt.number(i.i('hours'))),
                            Text(Fmt.dayMonth(i.sOrNull('dueDate'))),
                          ],
                      ],
                    ),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        Text('$total iniciativas', style: TextStyle(color: c.textMuted, fontSize: 12)),
                        const Spacer(),
                        IconButton(
                          tooltip: 'Página anterior',
                          icon: const Icon(Icons.chevron_left_rounded),
                          onPressed: page > 1 ? () => _update(_query.copyWith(page: page - 1)) : null,
                        ),
                        Text('$page de $pages'),
                        IconButton(
                          tooltip: 'Próxima página',
                          icon: const Icon(Icons.chevron_right_rounded),
                          onPressed: page < pages ? () => _update(_query.copyWith(page: page + 1)) : null,
                        ),
                      ],
                    ),
                  ],
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
