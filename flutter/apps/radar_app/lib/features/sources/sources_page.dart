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
import '../../core/widgets/radar_table.dart';
import '../portfolio/widgets/portfolio_widgets.dart';

final sourcesProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/sources');
});

/// Fontes de dados: GitHub, Jira e planilhas ligadas a cada unidade.
class SourcesPage extends ConsumerStatefulWidget {
  const SourcesPage({super.key});

  @override
  ConsumerState<SourcesPage> createState() => _SourcesPageState();
}

class _SourcesPageState extends ConsumerState<SourcesPage> {
  String? _busy;

  Future<void> _sync(Json s) async {
    setState(() => _busy = s.s('id'));
    try {
      final json = await ref.read(apiProvider).postMap('/v1/sources/${s.s('id')}/sync');
      ref.invalidate(sourcesProvider);
      if (mounted) Toast.show(context, json.s('message'));
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = null);
    }
  }

  Future<void> _alert(Json s) async {
    try {
      final json = await ref.read(apiProvider).postMap('/v1/sources/${s.s('id')}/alert');
      if (mounted) Toast.show(context, 'Aviso enviado para ${json.i('notified')} pessoa(s) da unidade.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _toggle(String key, bool value) async {
    try {
      await ref.read(apiProvider).patchMap('/v1/settings', data: {key: value});
      ref.invalidate(sourcesProvider);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(sourcesProvider);
    return RadarPage(
      title: 'Fontes de dados',
      subtitle: 'De onde o Radar lê o trabalho de cada unidade.',
      actions: [
        if (data.value?.b('canEdit') ?? false)
          PrimaryButton(label: 'Conectar fonte', icon: Icons.add_rounded, small: true, onPressed: () => context.go(Paths.sourceNew)),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(sourcesProvider),
        builder: (json) {
          final k = json.obj('kpis');
          final ai = json.obj('ai');
          final items = json.list('items');
          final canEdit = json.b('canEdit');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 160,
                children: [
                  KpiCard(label: 'Fontes conectadas', value: '${k.i('connected')}'),
                  KpiCard(label: 'Sincronizadas agora', value: '${k.i('syncedNow')}', valueColor: c.success),
                  KpiCard(label: 'Atrasadas', value: '${k.i('late')}', valueColor: k.i('late') > 0 ? c.warning : null),
                  KpiCard(label: 'Eventos hoje', value: Fmt.number(k.i('eventsToday'))),
                  KpiCard(label: 'Resumos escritos hoje', value: Fmt.number(k.i('summariesToday'))),
                ],
              ),
              const SizedBox(height: 16),
              if (!json.b('githubConfigured'))
                Padding(
                  padding: const EdgeInsets.only(bottom: 16),
                  child: SectionCard(
                    child: Row(
                      children: [
                        Icon(Icons.info_outline_rounded, color: c.accent),
                        const SizedBox(width: 10),
                        const Expanded(
                          child: Text(
                            'Modo demonstração: o servidor não tem GITHUB_TOKEN, então "Sincronizar" só atualiza a hora. '
                            'Veja no README como criar o token.',
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              SectionCard(
                title: 'Fontes por unidade',
                padding: const EdgeInsets.fromLTRB(20, 20, 20, 8),
                child: RadarTable(
                  minWidth: 980,
                  emptyMessage: 'Nenhuma fonte conectada ainda.',
                  columns: const [
                    TableColumn('Unidade', flex: 2),
                    TableColumn('Fonte', flex: 2),
                    TableColumn('Endereço', flex: 3),
                    TableColumn('O que lemos', flex: 3),
                    TableColumn('Última leitura', flex: 2),
                    TableColumn('Situação', flex: 2),
                    TableColumn('Ações', flex: 3),
                  ],
                  rows: [
                    for (final s in items)
                      [
                        Text(s.s('unitName'), style: const TextStyle(fontWeight: FontWeight.w600)),
                        ToolChip(tool: s.s('tool')),
                        Text(s.s('address'), overflow: TextOverflow.ellipsis),
                        Text(s.s('reads')),
                        Text(s.sOrNull('lastSyncAt') == null ? 'nunca' : Fmt.ago(s.sOrNull('lastSyncAt'))),
                        Row(
                          children: [
                            RadarBadge(
                              label: s.s('health') == 'ok' ? 'Em dia' : (s.s('health') == 'never' ? 'Nunca leu' : 'Atrasada'),
                              tone: s.s('health') == 'ok' ? BadgeTone.success : BadgeTone.warning,
                            ),
                            if (s.b('demo')) ...[const SizedBox(width: 6), const RadarBadge(label: 'Demo')],
                          ],
                        ),
                        canEdit
                            ? Wrap(
                                spacing: 4,
                                children: [
                                  SecondaryButton(
                                    label: 'Sincronizar',
                                    small: true,
                                    loading: _busy == s.s('id'),
                                    onPressed: () => _sync(s),
                                  ),
                                  if (s.s('health') != 'ok') SecondaryButton(label: 'Avisar unidade', small: true, onPressed: () => _alert(s)),
                                ],
                              )
                            : const SizedBox.shrink(),
                      ],
                  ],
                ),
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [1, 1],
                children: [
                  SectionCard(
                    title: 'Inteligência artificial',
                    help: 'Estes ajustes valem para o sistema inteiro e só a diretoria muda.',
                    child: Column(
                      children: [
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('Escrever resumos das entregas'),
                          subtitle: const Text('Transforma commits em frases simples.'),
                          value: ai.b('aiSummaries'),
                          onChanged: canEdit ? (v) => _toggle('aiSummaries', v) : null,
                        ),
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('Detectar sobreposições'),
                          subtitle: const Text('Compara escopos entre unidades.'),
                          value: ai.b('aiOverlaps'),
                          onChanged: canEdit ? (v) => _toggle('aiOverlaps', v) : null,
                        ),
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('Publicar sozinho se ninguém revisar'),
                          subtitle: Text('Depois de ${ai.i('autoPublishHours', 24)} horas.'),
                          value: ai.b('autoPublish'),
                          onChanged: canEdit ? (v) => _toggle('autoPublish', v) : null,
                        ),
                        SwitchListTile(
                          contentPadding: EdgeInsets.zero,
                          title: const Text('Esconder manutenção'),
                          subtitle: const Text('Atualização de dependências, formatação e similares.'),
                          value: ai.b('hideMaintenance'),
                          onChanged: canEdit ? (v) => _toggle('hideMaintenance', v) : null,
                        ),
                      ],
                    ),
                  ),
                  SectionCard(
                    title: 'Como cada fonte vira iniciativa',
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        _Rule(icon: Icons.code_rounded, title: 'GitHub', text: 'Cada PR mesclado com uma etiqueta ligada a uma iniciativa vira uma entrega dela.'),
                        _Rule(icon: Icons.view_kanban_outlined, title: 'Jira', text: 'Tickets concluídos entram pela rota de ingestão, apontando a iniciativa pelo nome ou id.'),
                        _Rule(icon: Icons.table_chart_outlined, title: 'Planilha', text: 'Cada linha nova entra pela rota de ingestão (um script ou automação envia as linhas).'),
                      ],
                    ),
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

class _Rule extends StatelessWidget {
  const _Rule({required this.icon, required this.title, required this.text});

  final IconData icon;
  final String title;
  final String text;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(icon, size: 20, color: c.accent),
          const SizedBox(width: 10),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(title, style: const TextStyle(fontWeight: FontWeight.w700)),
                Text(text, style: TextStyle(color: c.textMuted, height: 1.4)),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
