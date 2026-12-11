import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../auth/auth_controller.dart';

class _Hit {
  const _Hit(this.title, this.subtitle, this.path, this.icon);

  final String title;
  final String subtitle;
  final String path;
  final IconData icon;
}

/// Busca (Ctrl K / ⌘K): telas do menu, iniciativas e projetos.
/// Fecha devolvendo o caminho escolhido.
class CommandPalette extends ConsumerStatefulWidget {
  const CommandPalette({super.key});

  static Future<String?> show(BuildContext context) {
    return showDialog<String>(context: context, builder: (_) => const CommandPalette());
  }

  @override
  ConsumerState<CommandPalette> createState() => _CommandPaletteState();
}

class _CommandPaletteState extends ConsumerState<CommandPalette> {
  String _query = '';
  List<_Hit> _remote = const [];
  Timer? _debounce;
  int _requestId = 0;

  @override
  void dispose() {
    _debounce?.cancel();
    super.dispose();
  }

  List<_Hit> _pages() {
    final session = ref.read(sessionProvider);
    if (session == null) return const [];
    final q = _query.trim().toLowerCase();
    return [
      for (final d in RadarNav.homeChoices(session))
        if (q.isEmpty || d.label.toLowerCase().contains(q)) _Hit(d.label, 'Tela', d.path, d.icon),
      for (final extra in _extraPages)
        if (q.isNotEmpty && extra.title.toLowerCase().contains(q)) extra,
    ];
  }

  static const _extraPages = [
    _Hit('Sobreposições', 'Painéis', Paths.overlaps, Icons.join_inner_rounded),
    _Hit('Riscos', 'Painéis', Paths.risks, Icons.warning_amber_rounded),
    _Hit('Relatório de iniciativas', 'Painéis', Paths.report, Icons.table_chart_outlined),
    _Hit('Meu perfil', 'Configurações', Paths.profile, Icons.person_outline_rounded),
    _Hit('Minhas conquistas', 'Configurações', Paths.achievements, Icons.emoji_events_outlined),
    _Hit('Notificações', 'Avisos', Paths.notifications, Icons.notifications_none_rounded),
  ];

  void _onChanged(String value) {
    setState(() => _query = value);
    _debounce?.cancel();
    if (value.trim().length < 2) {
      setState(() => _remote = const []);
      return;
    }
    _debounce = Timer(const Duration(milliseconds: 250), _search);
  }

  Future<void> _search() async {
    final id = ++_requestId;
    try {
      final json = await ref.read(apiProvider).getMap('/v1/search', query: {'q': _query.trim()});
      if (!mounted || id != _requestId) return;
      setState(() {
        _remote = [
          for (final i in json.list('initiatives'))
            _Hit(i.s('name'), 'Iniciativa · ${i.s('unitName')} · ${i.s('statusLabel')}', Paths.initiative(i.s('id')),
                Icons.layers_outlined),
          for (final p in json.list('projects'))
            _Hit(p.s('name'), 'Projeto · ${p.s('unitName')} · ${p.s('statusLabel')}', Paths.project(p.s('id')),
                Icons.folder_open_rounded),
        ];
      });
    } catch (_) {
      // A busca de telas continua funcionando sem a de dados.
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final results = [..._pages(), ..._remote];
    return Dialog(
      backgroundColor: c.surface,
      insetPadding: const EdgeInsets.all(24),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(12),
        side: BorderSide(color: c.border),
      ),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 560, maxHeight: 480),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Padding(
              padding: const EdgeInsets.all(12),
              child: TextField(
                autofocus: true,
                onChanged: _onChanged,
                onSubmitted: (_) {
                  if (results.isNotEmpty) Navigator.of(context).pop(results.first.path);
                },
                decoration: const InputDecoration(
                  hintText: 'Buscar telas, iniciativas e projetos',
                  prefixIcon: Icon(Icons.search_rounded),
                ),
              ),
            ),
            Divider(height: 1, color: c.border),
            Flexible(
              child: results.isEmpty
                  ? Padding(
                      padding: const EdgeInsets.all(24),
                      child: Text('Nada encontrado.', style: TextStyle(color: c.textMuted)),
                    )
                  : ListView.builder(
                      shrinkWrap: true,
                      itemCount: results.length,
                      itemBuilder: (_, i) {
                        final r = results[i];
                        return ListTile(
                          dense: true,
                          leading: Icon(r.icon, size: 20),
                          title: Text(r.title),
                          subtitle: Text(r.subtitle, style: TextStyle(color: c.textMuted)),
                          onTap: () => Navigator.of(context).pop(r.path),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
    );
  }
}
