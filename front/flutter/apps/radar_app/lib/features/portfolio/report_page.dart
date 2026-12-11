import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

/// Filtros do relatório (igualdade por valor para o cache).
class ReportQuery {
  const ReportQuery({
    this.units = '',
    this.status = '',
    this.goal = '',
    this.groupBy = 'unit',
    this.text = '',
  });

  final String units;
  final String status;
  final String goal;
  final String groupBy;
  final String text;

  Map<String, dynamic> toMap() => {
        if (units.isNotEmpty) 'units': units,
        if (status.isNotEmpty) 'status': status,
        if (goal.isNotEmpty) 'goal': goal,
        'groupBy': groupBy,
        if (text.isNotEmpty) 'q': text,
      };

  @override
  bool operator ==(Object other) =>
      other is ReportQuery &&
      other.units == units &&
      other.status == status &&
      other.goal == goal &&
      other.groupBy == groupBy &&
      other.text == text;

  @override
  int get hashCode => Object.hash(units, status, goal, groupBy, text);
}

final reportProvider = FutureProvider.autoDispose.family<Json, ReportQuery>((ref, q) {
  return ref.read(apiProvider).getMap('/v1/report', query: q.toMap());
});

/// Relatório de iniciativas: grade ou texto, copiar e exportar.
class ReportPage extends ConsumerStatefulWidget {
  const ReportPage({super.key});

  @override
  ConsumerState<ReportPage> createState() => _ReportPageState();
}

class _ReportPageState extends ConsumerState<ReportPage> {
  ReportQuery _query = const ReportQuery();
  Set<String> _units = {};
  Set<String> _statuses = {};
  bool _grid = true;
  String? _exporting;

  void _set(ReportQuery q) => setState(() => _query = q);

  Future<void> _export(String format) async {
    setState(() => _exporting = format);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/report/export', data: {..._query.toMap(), 'format': format});
      final url = json.s('url');
      final ok = await launchUrl(Uri.parse(url), webOnlyWindowName: '_blank');
      if (!ok && mounted) Toast.show(context, 'Não foi possível abrir o download.', error: true);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _exporting = null);
    }
  }

  Future<void> _copy(String tsv) async {
    await Clipboard.setData(ClipboardData(text: tsv));
    if (mounted) Toast.show(context, 'Copiado. Cole direto no Excel ou no Google Planilhas.');
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(reportProvider(_query));
    final goals = ref.watch(goalsProvider).value?.list('items') ?? const <Json>[];
    final units = ref.watch(unitsProvider).value ?? const <Json>[];

    return RadarPage(
      title: 'Relatório de iniciativas',
      subtitle: 'Escolha os filtros, confira na tela e copie ou exporte.',
      leading: IconButton(
        tooltip: 'Voltar',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.canPop() ? context.pop() : context.go(Paths.dashboardDirector),
      ),
      actions: [
        SecondaryButton(
          label: 'Copiar',
          icon: Icons.copy_rounded,
          small: true,
          onPressed: data.value == null ? null : () => _copy(data.value!.s('tsv')),
        ),
        SecondaryButton(
          label: 'Excel (CSV)',
          icon: Icons.grid_on_rounded,
          small: true,
          loading: _exporting == 'csv',
          onPressed: () => _export('csv'),
        ),
        SecondaryButton(
          label: 'PDF',
          icon: Icons.picture_as_pdf_outlined,
          small: true,
          loading: _exporting == 'pdf',
          onPressed: () => _export('pdf'),
        ),
      ],
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Wrap(
            spacing: 10,
            runSpacing: 10,
            crossAxisAlignment: WrapCrossAlignment.center,
            children: [
              SearchField(hint: 'Buscar iniciativa', onChanged: (v) => _set(ReportQuery(
                    units: _query.units, status: _query.status, goal: _query.goal, groupBy: _query.groupBy, text: v.trim()))),
              if (units.length > 1)
                MultiSelectButton(
                  label: 'Unidades',
                  title: 'Escolha as unidades',
                  icon: Icons.apartment_rounded,
                  options: {for (final u in units) u.s('id'): u.s('name')},
                  selected: _units,
                  onChanged: (v) {
                    _units = v;
                    _set(ReportQuery(
                        units: (v.toList()..sort()).join(','), status: _query.status, goal: _query.goal, groupBy: _query.groupBy, text: _query.text));
                  },
                ),
              MultiSelectButton(
                label: 'Situação',
                title: 'Escolha as situações',
                icon: Icons.flag_outlined,
                options: {for (final s in InitiativeStatus.values) s.wire: s.label},
                selected: _statuses,
                onChanged: (v) {
                  _statuses = v;
                  _set(ReportQuery(
                      units: _query.units, status: (v.toList()..sort()).join(','), goal: _query.goal, groupBy: _query.groupBy, text: _query.text));
                },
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
                onSelected: (v) => _set(ReportQuery(
                    units: _query.units, status: _query.status, goal: v, groupBy: _query.groupBy, text: _query.text)),
              ),
              FilterButton<String>(
                label: 'Agrupar por',
                icon: Icons.account_tree_outlined,
                value: _query.groupBy,
                options: const [
                  FilterOption('unit', 'Unidade'),
                  FilterOption('goal', 'Objetivo'),
                  FilterOption('status', 'Situação'),
                ],
                onSelected: (v) => _set(ReportQuery(
                    units: _query.units, status: _query.status, goal: _query.goal, groupBy: v, text: _query.text)),
              ),
              SegmentedButton<bool>(
                segments: const [
                  ButtonSegment(value: true, label: Text('Grade'), icon: Icon(Icons.table_rows_outlined)),
                  ButtonSegment(value: false, label: Text('Texto'), icon: Icon(Icons.notes_rounded)),
                ],
                selected: {_grid},
                onSelectionChanged: (v) => setState(() => _grid = v.first),
              ),
            ],
          ),
          const SizedBox(height: 16),
          SectionCard(
            padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
            child: AsyncBody<Json>(
              value: data,
              onRetry: () => ref.invalidate(reportProvider),
              builder: (json) {
                final rows = json.list('rows');
                if (!_grid) {
                  return SelectableText(
                    json.s('tsv').replaceAll('\t', '   '),
                    style: const TextStyle(fontFamily: 'monospace', fontSize: 12, height: 1.5),
                  );
                }
                return Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    RadarTable(
                      minWidth: 1000,
                      emptyMessage: 'Nenhuma iniciativa com esses filtros.',
                      columns: const [
                        TableColumn('Unidade', flex: 2),
                        TableColumn('Iniciativa', flex: 5),
                        TableColumn('Objetivo', flex: 3),
                        TableColumn('Situação', flex: 2),
                        TableColumn('Progresso', flex: 3),
                        TableColumn('Entregas', right: true),
                        TableColumn('Horas', right: true),
                        TableColumn('Prazo', flex: 2),
                      ],
                      onRowTap: (i) => context.go(Paths.initiative(rows[i].s('id'))),
                      rows: [
                        for (final r in rows)
                          [
                            Text(r.s('unit')),
                            Text(r.s('initiative'), style: const TextStyle(fontWeight: FontWeight.w600)),
                            Text(r.sOrNull('goal') ?? 'Sem objetivo',
                                style: TextStyle(color: r.sOrNull('goal') == null ? c.danger : null)),
                            StatusBadge(status: r.s('statusWire'), label: r.s('status')),
                            PercentBar(percent: r.i('progress')),
                            Text(Fmt.number(r.i('deliveries'))),
                            Text(Fmt.number(r.i('hours'))),
                            Text(Fmt.dayMonth(r.sOrNull('due'))),
                          ],
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text(
                      '${json.i('total')} iniciativas · ${Fmt.hours(json.i('totalHours'))} no total',
                      style: TextStyle(color: c.textMuted, fontSize: 12),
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
