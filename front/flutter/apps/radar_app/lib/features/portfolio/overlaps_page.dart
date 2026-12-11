import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_tabs.dart';
import 'portfolio_providers.dart';
import 'widgets/portfolio_widgets.dart';

BadgeTone _overlapTone(String status) {
  switch (status) {
    case 'decided':
      return BadgeTone.success;
    case 'tracking':
      return BadgeTone.info;
    default:
      return BadgeTone.warning;
  }
}

String _overlapLabel(Json o) {
  switch (o.s('status')) {
    case 'decided':
      return o.sOrNull('decisionLabel') ?? 'Decidida';
    case 'tracking':
      return 'Acompanhando';
    default:
      return 'Aguardando decisão';
  }
}

/// Pares de iniciativas parecidas em unidades diferentes.
class OverlapsPage extends ConsumerStatefulWidget {
  const OverlapsPage({super.key});

  @override
  ConsumerState<OverlapsPage> createState() => _OverlapsPageState();
}

class _OverlapsPageState extends ConsumerState<OverlapsPage> {
  static const _filters = ['open', 'tracking', 'decided', ''];
  int _tab = 0;
  bool _detecting = false;

  Future<void> _detect() async {
    setState(() => _detecting = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/overlaps/detect');
      ref.invalidate(overlapsProvider);
      ref.invalidate(dashboardProvider);
      final created = json.i('created');
      if (mounted) {
        Toast.show(context, created == 0 ? 'Nenhuma sobreposição nova encontrada.' : 'Encontramos $created nova(s) sobreposição(ões).');
      }
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _detecting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(overlapsProvider);
    final all = data.value?.list('items') ?? const <Json>[];
    int count(String s) => all.where((o) => o.s('status') == s).length;
    final canDecide = data.value?.b('canDecide') ?? false;

    return RadarPage(
      title: 'Sobreposições',
      subtitle: 'Iniciativas de unidades diferentes que parecem estar fazendo a mesma coisa.',
      actions: [
        if (canDecide)
          SecondaryButton(
            label: 'Procurar novas',
            icon: Icons.auto_awesome_rounded,
            small: true,
            loading: _detecting,
            onPressed: _detect,
          ),
      ],
      header: PortfolioTabs(current: 'overlaps', summaryPath: Paths.dashboardDirector, counts: {'overlaps': count('open')}),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          RadarTabBar(
            tabs: [
              RadarTabSpec('Abertas', count: count('open')),
              RadarTabSpec('Acompanhando', count: count('tracking')),
              RadarTabSpec('Decididas', count: count('decided')),
              RadarTabSpec('Todas', count: all.length),
            ],
            index: _tab,
            onChanged: (i) => setState(() => _tab = i),
          ),
          const SizedBox(height: 16),
          AsyncBody<Json>(
            value: data,
            onRetry: () => ref.invalidate(overlapsProvider),
            builder: (json) {
              final filter = _filters[_tab];
              final items = [for (final o in json.list('items')) if (filter.isEmpty || o.s('status') == filter) o];
              if (items.isEmpty) {
                return const EmptyView(icon: Icons.join_inner_rounded, message: 'Nenhuma sobreposição nesta lista.');
              }
              return Column(
                children: [
                  for (final o in items)
                    Padding(
                      padding: const EdgeInsets.only(bottom: 12),
                      child: SectionCard(
                        child: InkWell(
                          onTap: () => context.go(Paths.overlap(o.s('id'))),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              Row(
                                children: [
                                  Expanded(
                                    child: Text(
                                      '${o.obj('a').s('name')}  ×  ${o.obj('b').s('name')}',
                                      style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15),
                                    ),
                                  ),
                                  RadarBadge(label: _overlapLabel(o), tone: _overlapTone(o.s('status'))),
                                ],
                              ),
                              const SizedBox(height: 4),
                              Text('${o.obj('a').s('unitName')} e ${o.obj('b').s('unitName')}',
                                  style: TextStyle(color: c.textMuted)),
                              const SizedBox(height: 12),
                              Row(
                                children: [
                                  SizedBox(width: 160, child: PercentBar(percent: o.i('similarity'), good: 101, warn: 101)),
                                  const SizedBox(width: 12),
                                  Text('${o.i('shared')} de ${o.i('total')} itens em comum',
                                      style: TextStyle(color: c.textMuted, fontSize: 12)),
                                  const Spacer(),
                                  if (o.i('savingsHours') > 0)
                                    Text('economia estimada: ${o.i('savingsHours')} h',
                                        style: TextStyle(color: c.success, fontSize: 12)),
                                ],
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                ],
              );
            },
          ),
        ],
      ),
    );
  }
}

/// Comparação lado a lado dos escopos e decisão.
class OverlapDetailPage extends ConsumerStatefulWidget {
  const OverlapDetailPage({super.key, required this.id});

  final String id;

  @override
  ConsumerState<OverlapDetailPage> createState() => _OverlapDetailPageState();
}

class _OverlapDetailPageState extends ConsumerState<OverlapDetailPage> {
  String _decision = 'unify';
  String? _pausedId;
  final _note = TextEditingController();
  bool _saving = false;

  @override
  void dispose() {
    _note.dispose();
    super.dispose();
  }

  void _refresh() {
    ref.invalidate(overlapProvider(widget.id));
    ref.invalidate(overlapsProvider);
    ref.invalidate(dashboardProvider);
    ref.invalidate(initiativesProvider);
  }

  Future<void> _decide(Json o) async {
    if (_decision == 'pause' && _pausedId == null) {
      Toast.show(context, 'Escolha qual iniciativa será pausada.', error: true);
      return;
    }
    setState(() => _saving = true);
    try {
      await ref.read(apiProvider).postMap('/v1/overlaps/${widget.id}/decision', data: {
        'decision': _decision,
        if (_decision == 'pause') 'pausedId': _pausedId,
        if (_note.text.trim().isNotEmpty) 'note': _note.text.trim(),
      });
      _refresh();
      if (mounted) Toast.show(context, 'Decisão registrada.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  Future<void> _track() async {
    setState(() => _saving = true);
    try {
      await ref.read(apiProvider).postMap('/v1/overlaps/${widget.id}/track');
      _refresh();
      if (mounted) Toast.show(context, 'Vamos acompanhar. Nenhuma decisão foi tomada.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(overlapProvider(widget.id));
    return RadarPage(
      title: 'Comparar escopos',
      leading: IconButton(
        tooltip: 'Voltar',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.canPop() ? context.pop() : context.go(Paths.overlaps),
      ),
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(overlapProvider(widget.id)),
        builder: (o) {
          final a = o.obj('a');
          final b = o.obj('b');
          final decided = o.s('status') == 'decided';
          final canDecide = o.b('canDecide');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              SectionCard(
                child: Row(
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text('${o.i('similarity')}% de semelhança',
                              style: const TextStyle(fontSize: 20, fontWeight: FontWeight.w800)),
                          const SizedBox(height: 4),
                          Text(o.s('sharedText'), style: TextStyle(color: c.textMuted)),
                          if (o.s('explanation').isNotEmpty) ...[
                            const SizedBox(height: 8),
                            Text(o.s('explanation')),
                          ],
                        ],
                      ),
                    ),
                    RadarBadge(label: _overlapLabel(o), tone: _overlapTone(o.s('status'))),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [1, 1],
                children: [
                  _SideCard(side: a, other: b, highlight: true),
                  _SideCard(side: b, other: a, highlight: true),
                ],
              ),
              const SizedBox(height: 16),
              if (o.i('savingsHours') > 0 || o.s('leader').isNotEmpty)
                SectionCard(
                  title: 'Se unificar',
                  child: Text(
                    [
                      if (o.i('savingsHours') > 0) 'Economia estimada de ${o.i('savingsHours')} horas.',
                      if (o.s('leader').isNotEmpty) 'Sugestão de liderança: ${o.s('leader')}.',
                    ].join(' '),
                  ),
                ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Decisão',
                child: decided
                    ? Text(
                        'Decidido: ${o.sOrNull('decisionLabel') ?? ''}${o.sOrNull('decidedAt') == null ? '' : ' em ${o.s('decidedAt').substring(0, 10)}'}.',
                      )
                    : !canDecide
                        ? Text('Só a diretoria e a gestão podem decidir. Você pode acompanhar por aqui.',
                            style: TextStyle(color: c.textMuted))
                        : Column(
                            crossAxisAlignment: CrossAxisAlignment.stretch,
                            children: [
                              SegmentedButton<String>(
                                segments: const [
                                  ButtonSegment(value: 'unify', label: Text('Unificar')),
                                  ButtonSegment(value: 'keep', label: Text('Manter as duas')),
                                  ButtonSegment(value: 'pause', label: Text('Pausar uma')),
                                ],
                                selected: {_decision},
                                onSelectionChanged: (v) => setState(() => _decision = v.first),
                              ),
                              if (_decision == 'pause') ...[
                                const SizedBox(height: 12),
                                RadioGroupLike(
                                  value: _pausedId,
                                  options: {a.s('id'): a.s('name'), b.s('id'): b.s('name')},
                                  onChanged: (v) => setState(() => _pausedId = v),
                                ),
                              ],
                              const SizedBox(height: 12),
                              TextField(
                                controller: _note,
                                maxLines: 2,
                                maxLength: 500,
                                decoration: const InputDecoration(labelText: 'Observação (opcional)'),
                              ),
                              const SizedBox(height: 8),
                              Wrap(
                                spacing: 12,
                                runSpacing: 8,
                                children: [
                                  PrimaryButton(label: 'Registrar decisão', loading: _saving, onPressed: () => _decide(o)),
                                  if (o.s('status') == 'open')
                                    SecondaryButton(label: 'Só acompanhar', onPressed: _saving ? null : _track),
                                ],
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

/// Escolha de uma opção entre poucas (sem depender do RadioGroup do Flutter).
class RadioGroupLike extends StatelessWidget {
  const RadioGroupLike({super.key, required this.value, required this.options, required this.onChanged});

  final String? value;
  final Map<String, String> options;
  final ValueChanged<String> onChanged;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (final e in options.entries)
          Semantics(
            inMutuallyExclusiveGroup: true,
            checked: value == e.key,
            child: InkWell(
              onTap: () => onChanged(e.key),
              child: Padding(
                padding: const EdgeInsets.symmetric(vertical: 8),
                child: Row(
                  children: [
                    Icon(
                      value == e.key ? Icons.radio_button_checked_rounded : Icons.radio_button_unchecked_rounded,
                      size: 20,
                      color: value == e.key ? c.accent : c.textMuted,
                    ),
                    const SizedBox(width: 10),
                    Expanded(child: Text(e.value)),
                  ],
                ),
              ),
            ),
          ),
      ],
    );
  }
}

class _SideCard extends StatelessWidget {
  const _SideCard({required this.side, required this.other, required this.highlight});

  final Json side;
  final Json other;
  final bool highlight;

  bool _shared(String item) {
    for (final o in other.strings('scope')) {
      if (_similar(item, o)) return true;
    }
    return false;
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SectionCard(
      title: side.s('name'),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('${side.s('unitName')} · equipe ${side.s('team')}', style: TextStyle(color: c.textMuted)),
          const SizedBox(height: 4),
          Text('${side.i('progress')}% concluído · ${side.i('hours')} h', style: TextStyle(color: c.textMuted)),
          const SizedBox(height: 12),
          for (final item in side.strings('scope'))
            Container(
              margin: const EdgeInsets.only(bottom: 6),
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
              decoration: BoxDecoration(
                color: highlight && _shared(item) ? c.warning.withValues(alpha: 0.16) : c.surfaceRaised,
                borderRadius: BorderRadius.circular(8),
              ),
              child: Row(
                children: [
                  Expanded(child: Text(item)),
                  if (highlight && _shared(item)) Icon(Icons.join_inner_rounded, size: 16, color: c.warning),
                ],
              ),
            ),
        ],
      ),
    );
  }
}

/// Mesma regra do servidor para marcar itens de escopo parecidos.
bool _similar(String a, String b) => TextSimilarity.percent(a, b) >= 60;
