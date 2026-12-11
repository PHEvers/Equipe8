import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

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
import '../../core/widgets/radar_tabs.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import '../portfolio/widgets/portfolio_widgets.dart';
import 'deliveries_providers.dart';
import 'package:radar_core/radar_core.dart';

/// "Minhas entregas" para quem desenvolve; "Entregas dos devs" para os demais perfis.
class DeliveriesPage extends ConsumerWidget {
  const DeliveriesPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final session = ref.watch(sessionProvider);
    if (session != null && session.role == UserRole.desenvolvedor && session.canRead(Feature.myDeliveries)) {
      return const _MyDeliveries();
    }
    return const _FeedView();
  }
}

class _MyDeliveries extends ConsumerStatefulWidget {
  const _MyDeliveries();

  @override
  ConsumerState<_MyDeliveries> createState() => _MyDeliveriesState();
}

class _MyDeliveriesState extends ConsumerState<_MyDeliveries> {
  static const _tabs = ['review', 'published', 'all'];
  int _tab = 0;

  void _refresh() {
    ref.invalidate(myDeliveriesProvider);
    ref.invalidate(feedProvider);
  }

  Future<void> _publish(Json d, {String? text}) async {
    try {
      await ref.read(apiProvider).postMap('/v1/deliveries/${d.s('id')}/publish', data: {'text': ?text});
      _refresh();
      if (mounted) Toast.show(context, 'Publicada. A diretoria já pode ver.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _hide(Json d) async {
    try {
      await ref.read(apiProvider).postMap('/v1/deliveries/${d.s('id')}/hide');
      _refresh();
      if (mounted) Toast.show(context, 'Esta entrega não vai aparecer para a diretoria.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _edit(Json d) async {
    final result = await showDialog<_EditResult>(
      context: context,
      builder: (_) => _EditDialog(delivery: d),
    );
    if (result == null) return;
    try {
      if (result.publish) {
        await _publish(d, text: result.text);
      } else {
        await ref.read(apiProvider).patchMap('/v1/deliveries/${d.s('id')}', data: {'text': result.text});
        _refresh();
        if (mounted) Toast.show(context, 'Frase salva.');
      }
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(myDeliveriesProvider(_tabs[_tab]));
    final conn = ref.watch(myConnectionsProvider).value;
    final counts = data.value?.obj('counts');
    final k = data.value?.obj('kpis');

    return RadarPage(
      title: 'Minhas entregas',
      subtitle: 'Revise as frases que a diretoria vai ler. Você decide o que publicar.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (k != null)
            ResponsiveGrid(
              minItemWidth: 190,
              children: [
                KpiCard(label: 'Esta semana', value: '${k.i('week')}'),
                KpiCard(label: 'Publicadas', value: '${k.i('published')}', valueColor: c.success),
                KpiCard(label: 'Para revisar', value: '${k.i('pending')}', valueColor: k.i('pending') > 0 ? c.warning : null),
                KpiCard(
                  label: 'Tempo poupado pela IA',
                  value: '${Fmt.number(k.n('savedHoursPerWeek'))} h',
                  caption: 'por semana (estimativa)',
                  help: 'Estimamos 15 minutos poupados por frase sugerida pela IA e aprovada por você.',
                ),
              ],
            ),
          const SizedBox(height: 16),
          SplitRow(
            flexes: const [3, 1],
            children: [
              Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  RadarTabBar(
                    tabs: [
                      RadarTabSpec('Para revisar', count: counts?.i('review'), countTone: BadgeTone.warning),
                      RadarTabSpec('Publicadas', count: counts?.i('published')),
                      RadarTabSpec('Todas', count: counts?.i('all')),
                    ],
                    index: _tab,
                    onChanged: (i) => setState(() => _tab = i),
                  ),
                  const SizedBox(height: 12),
                  AsyncBody<Json>(
                    value: data,
                    onRetry: () => ref.invalidate(myDeliveriesProvider),
                    builder: (json) {
                      final items = json.list('items');
                      if (items.isEmpty) {
                        return const EmptyView(
                          icon: Icons.rocket_launch_outlined,
                          message: 'Nada para mostrar aqui.',
                        );
                      }
                      return Column(
                        children: [
                          for (final d in items)
                            Padding(
                              padding: const EdgeInsets.only(bottom: 12),
                              child: _DeliveryCard(
                                delivery: d,
                                onPublish: () => _publish(d),
                                onEdit: () => _edit(d),
                                onHide: () => _hide(d),
                              ),
                            ),
                        ],
                      );
                    },
                  ),
                ],
              ),
              Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  SectionCard(
                    title: 'Como funciona',
                    child: Text(
                      'O Radar lê seus commits e PRs e escreve uma frase simples para a diretoria. '
                      'Você revisa, edita se quiser e publica. Entregas de manutenção ficam escondidas '
                      'e, se você não revisar, publicamos sozinhos depois do prazo configurado.',
                      style: TextStyle(color: c.textMuted, height: 1.45),
                    ),
                  ),
                  const SizedBox(height: 16),
                  SectionCard(
                    title: 'Conexões',
                    child: conn == null
                        ? const LoadingView()
                        : Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              for (final t in conn.list('items'))
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 4),
                                  child: Row(
                                    children: [
                                      ToolChip(tool: t.s('tool')),
                                      const Spacer(),
                                      RadarBadge(
                                        label: t.b('connected') ? 'Conectado' : 'Não conectado',
                                        tone: t.b('connected') ? BadgeTone.success : BadgeTone.neutral,
                                      ),
                                    ],
                                  ),
                                ),
                              const SizedBox(height: 8),
                              Text(
                                conn.s('githubLogin').isEmpty
                                    ? 'Informe seu usuário do GitHub no perfil para o Radar reconhecer seus commits.'
                                    : 'Usuário no GitHub: ${conn.s('githubLogin')}',
                                style: TextStyle(color: c.textMuted, fontSize: 13),
                              ),
                              TextLinkButton(label: 'Abrir meu perfil', onPressed: () => context.go(Paths.profile)),
                            ],
                          ),
                  ),
                ],
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _DeliveryCard extends StatefulWidget {
  const _DeliveryCard({required this.delivery, required this.onPublish, required this.onEdit, required this.onHide});

  final Json delivery;
  final VoidCallback onPublish;
  final VoidCallback onEdit;
  final VoidCallback onHide;

  @override
  State<_DeliveryCard> createState() => _DeliveryCardState();
}

class _DeliveryCardState extends State<_DeliveryCard> {
  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final d = widget.delivery;
    final state = d.s('state');
    final open = state == 'pending' || state == 'editing';
    final pr = d['pr'];
    return SectionCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              Expanded(child: Text(d.s('text'), style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15))),
              RadarBadge(label: d.s('stateLabel'), tone: toneForStatus(state)),
            ],
          ),
          const SizedBox(height: 6),
          if (d.s('commit').isNotEmpty)
            Text('commit: ${d.s('commit')}', style: TextStyle(color: c.textMuted, fontSize: 12, fontFamily: 'monospace')),
          const SizedBox(height: 4),
          Wrap(
            spacing: 12,
            runSpacing: 4,
            children: [
              if (pr != null) Text('PR #$pr', style: TextStyle(color: c.textMuted, fontSize: 12)),
              if (d['files'] != null) Text('${d['files']} arquivos', style: TextStyle(color: c.textMuted, fontSize: 12)),
              if (d['additions'] != null) Text('+${d['additions']}', style: TextStyle(color: c.success, fontSize: 12)),
              if (d['deletions'] != null) Text('-${d['deletions']}', style: TextStyle(color: c.danger, fontSize: 12)),
              if (d.s('initiativeName').isNotEmpty) Text(d.s('initiativeName'), style: TextStyle(color: c.textMuted, fontSize: 12)),
              Text(Fmt.ago(d.sOrNull('createdAt')), style: TextStyle(color: c.textMuted, fontSize: 12)),
              if (d.b('aiSuggested')) const RadarBadge(label: 'Frase sugerida pela IA', tone: BadgeTone.info, icon: Icons.auto_awesome_rounded),
              if (d.b('maintenance')) const RadarBadge(label: 'Manutenção'),
            ],
          ),
          if (open) ...[
            const SizedBox(height: 12),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                PrimaryButton(label: 'Publicar', small: true, icon: Icons.check_rounded, onPressed: widget.onPublish),
                SecondaryButton(label: 'Editar', small: true, icon: Icons.edit_outlined, onPressed: widget.onEdit),
                SecondaryButton(label: 'Não publicar', small: true, onPressed: widget.onHide),
              ],
            ),
          ],
        ],
      ),
    );
  }
}

class _EditResult {
  const _EditResult(this.text, {required this.publish});

  final String text;
  final bool publish;
}

class _EditDialog extends ConsumerStatefulWidget {
  const _EditDialog({required this.delivery});

  final Json delivery;

  @override
  ConsumerState<_EditDialog> createState() => _EditDialogState();
}

class _EditDialogState extends ConsumerState<_EditDialog> {
  late final TextEditingController _text = TextEditingController(text: widget.delivery.s('text'));
  bool _suggesting = false;
  String? _note;

  @override
  void dispose() {
    _text.dispose();
    super.dispose();
  }

  Future<void> _suggest() async {
    setState(() => _suggesting = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/deliveries/${widget.delivery.s('id')}/suggest');
      final text = json.s('text');
      if (text.isNotEmpty) setState(() => _text.text = text);
      setState(() => _note = json.b('fallback') ? 'Sugestão do motor local (a IA externa não respondeu).' : 'Sugestão gerada. Revise antes de publicar.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _suggesting = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final valid = _text.text.trim().length >= 5;
    return AlertDialog(
      title: const Text('Editar a frase'),
      content: SizedBox(
        width: 480,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Escreva do ponto de vista de quem usa, sem termos técnicos.', style: TextStyle(color: context.radar.textMuted)),
            const SizedBox(height: 12),
            TextField(controller: _text, maxLines: 3, maxLength: 400, autofocus: true, onChanged: (_) => setState(() {})),
            Align(
              alignment: Alignment.centerLeft,
              child: SecondaryButton(label: 'Sugerir com IA', icon: Icons.auto_awesome_rounded, small: true, loading: _suggesting, onPressed: _suggest),
            ),
            if (_note != null) ...[
              const SizedBox(height: 8),
              Text(_note!, style: TextStyle(color: context.radar.textMuted, fontSize: 12)),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        SecondaryButton(label: 'Salvar', small: true, onPressed: valid ? () => Navigator.of(context).pop(_EditResult(_text.text.trim(), publish: false)) : null),
        PrimaryButton(label: 'Salvar e publicar', small: true, onPressed: valid ? () => Navigator.of(context).pop(_EditResult(_text.text.trim(), publish: true)) : null),
      ],
    );
  }
}

/// Entregas publicadas, para quem não desenvolve.
class _FeedView extends ConsumerWidget {
  const _FeedView();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final data = ref.watch(feedProvider);
    final session = ref.watch(sessionProvider);
    final showTabs = session?.canRead(Feature.dashboard) ?? false;
    return RadarPage(
      title: 'Entregas dos devs',
      subtitle: 'O que o time publicou, em linguagem de negócio.',
      header: showTabs ? PortfolioTabs(current: 'deliveries', summaryPath: RadarNav.homeFor(session!.role)) : null,
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(feedProvider),
        builder: (json) {
          final items = json.list('items');
          if (items.isEmpty) return const EmptyView(icon: Icons.rocket_launch_outlined, message: 'Ainda não há entregas publicadas.');
          return SectionCard(
            child: Column(
              children: [
                for (final d in items)
                  ListTile(
                    contentPadding: EdgeInsets.zero,
                    leading: ToolChip(tool: d.s('tool'), showName: false),
                    title: Text(d.s('text')),
                    subtitle: Text('${d.s('unitName')} · ${d.s('initiativeName')} · ${Fmt.ago(d.sOrNull('at'))}',
                        style: TextStyle(color: c.textMuted)),
                    onTap: null,
                  ),
              ],
            ),
          );
        },
      ),
    );
  }
}
