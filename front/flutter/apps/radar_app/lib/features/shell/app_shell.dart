import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/router/destinations.dart';
import '../auth/auth_controller.dart';
import 'command_palette.dart';
import 'notifications_panel.dart';
import 'radar_sidebar.dart';
import 'radar_top_bar.dart';

/// Estrutura comum das telas autenticadas: sidebar + barra superior + conteúdo.
class AppShell extends ConsumerStatefulWidget {
  const AppShell({super.key, required this.location, required this.child});

  /// Caminho atual, usado para marcar o item ativo e montar a trilha.
  final String location;
  final Widget child;

  static const double wideBreakpoint = 960;

  @override
  ConsumerState<AppShell> createState() => _AppShellState();
}

class _AppShellState extends ConsumerState<AppShell> {
  final _scaffoldKey = GlobalKey<ScaffoldState>();
  bool _sidebarOpen = true;

  @override
  void didUpdateWidget(AppShell oldWidget) {
    super.didUpdateWidget(oldWidget);
    // Atualiza o sino a cada troca de tela, sem timers em segundo plano.
    if (oldWidget.location != widget.location) ref.invalidate(notificationsProvider);
  }

  Future<void> _openSearch() async {
    final path = await CommandPalette.show(context);
    if (path != null && mounted) context.go(path);
  }

  List<String> _breadcrumb(List<RadarNavSection> sections) {
    final destination = RadarNav.match(sections, widget.location);
    final leaf = RadarNav.leafLabel(widget.location);
    if (destination == null) return ['Início', if (leaf.isNotEmpty) leaf];
    final section = RadarNav.sectionOf(sections, destination);
    return [
      'Início',
      if (section != null && section.isGroup) section.label,
      destination.label,
      if (leaf.isNotEmpty && leaf != destination.label) leaf,
    ];
  }

  @override
  Widget build(BuildContext context) {
    final session = ref.watch(sessionProvider);
    if (session == null) return const SizedBox.shrink();
    final sections = RadarNav.sectionsFor(session);
    final wide = MediaQuery.sizeOf(context).width >= AppShell.wideBreakpoint;

    return CallbackShortcuts(
      bindings: {
        const SingleActivator(LogicalKeyboardKey.keyK, control: true): _openSearch,
        const SingleActivator(LogicalKeyboardKey.keyK, meta: true): _openSearch,
      },
      child: Focus(
        autofocus: true,
        child: Scaffold(
          key: _scaffoldKey,
          drawer: wide
              ? null
              : Drawer(
                  width: RadarSidebar.width,
                  child: Builder(
                    builder: (drawerContext) => RadarSidebar(
                      sections: sections,
                      location: widget.location,
                      onNavigate: (path) {
                        Navigator.of(drawerContext).pop();
                        context.go(path);
                      },
                      onSearch: () {
                        Navigator.of(drawerContext).pop();
                        _openSearch();
                      },
                    ),
                  ),
                ),
          body: Row(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              if (wide && _sidebarOpen)
                RadarSidebar(
                  sections: sections,
                  location: widget.location,
                  onNavigate: context.go,
                  onSearch: _openSearch,
                ),
              Expanded(
                child: Column(
                  children: [
                    RadarTopBar(
                      breadcrumb: _breadcrumb(sections),
                      onSearch: _openSearch,
                      onToggleSidebar: () {
                        if (wide) {
                          setState(() => _sidebarOpen = !_sidebarOpen);
                        } else {
                          _scaffoldKey.currentState?.openDrawer();
                        }
                      },
                    ),
                    Expanded(child: widget.child),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
