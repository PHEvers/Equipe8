import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/theme/radar_colors.dart';
import '../../core/theme/theme_mode_controller.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/radar_badge.dart';
import '../auth/auth_controller.dart';
import 'ask_radar_dialog.dart';
import 'notifications_panel.dart';
import 'panels.dart';
import 'user_panel.dart';

/// Barra superior: menu, trilha, busca, IA, tema, avisos e usuário.
class RadarTopBar extends ConsumerWidget {
  const RadarTopBar({
    super.key,
    required this.breadcrumb,
    required this.onSearch,
    required this.onToggleSidebar,
  });

  final List<String> breadcrumb;
  final VoidCallback onSearch;
  final VoidCallback onToggleSidebar;

  Future<void> _toggleTheme(BuildContext context, WidgetRef ref) async {
    final themeController = ref.read(themeModeProvider.notifier);
    themeController.toggle();
    try {
      await ref.read(authProvider.notifier).savePrefs({'theme': ThemeModeController.wire(ref.read(themeModeProvider))});
    } catch (_) {
      if (context.mounted) Toast.show(context, 'O tema mudou, mas não conseguimos salvar sua preferência.', error: true);
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final isDark = Theme.of(context).brightness == Brightness.dark;
    final unread = ref.watch(unreadCountProvider);
    final user = ref.watch(sessionProvider)?.user;
    final narrow = MediaQuery.sizeOf(context).width < 720;

    return DecoratedBox(
      decoration: BoxDecoration(
        color: c.background,
        border: Border(bottom: BorderSide(color: c.border)),
      ),
      child: SizedBox(
        height: 56,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Row(
            children: [
              IconButton(
                tooltip: 'Abrir ou fechar o menu',
                icon: const Icon(Icons.menu_rounded),
                onPressed: onToggleSidebar,
              ),
              Expanded(
                child: Text(
                  breadcrumb.join('  /  '),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: Theme.of(context).textTheme.bodyMedium,
                ),
              ),
              IconButton(tooltip: 'Buscar', icon: const Icon(Icons.search_rounded), onPressed: onSearch),
              IconButton(
                tooltip: 'Pergunte ao Radar',
                icon: Icon(Icons.auto_awesome_rounded, color: c.accent),
                onPressed: () => AskRadarDialog.show(context),
              ),
              IconButton(
                tooltip: 'Alternar tema',
                icon: Icon(isDark ? Icons.light_mode_outlined : Icons.dark_mode_outlined),
                onPressed: () => _toggleTheme(context, ref),
              ),
              Builder(
                builder: (bellContext) => IconButton(
                  tooltip: unread > 0 ? 'Notificações ($unread não lidas)' : 'Notificações',
                  icon: Badge(
                    isLabelVisible: unread > 0,
                    label: Text('$unread'),
                    child: const Icon(Icons.notifications_none_rounded),
                  ),
                  onPressed: () => showTopRightPanel<void>(
                    bellContext,
                    label: 'Notificações',
                    builder: (panelContext) => NotificationsPanel(onClose: () => Navigator.of(panelContext).pop()),
                  ),
                ),
              ),
              if (user != null)
                Builder(
                  builder: (userContext) => Semantics(
                    button: true,
                    label: 'Menu de ${user.name}',
                    child: InkWell(
                      borderRadius: BorderRadius.circular(24),
                      onTap: () => showTopRightPanel<void>(
                        userContext,
                        label: 'Menu do usuário',
                        width: 340,
                        builder: (panelContext) => UserPanel(onClose: () => Navigator.of(panelContext).pop()),
                      ),
                      child: Padding(
                        padding: const EdgeInsets.all(4),
                        child: Row(
                          children: [
                            InitialsAvatar(initials: user.initials, size: 32),
                            if (!narrow) ...[
                              const SizedBox(width: 8),
                              Text(user.firstName, style: const TextStyle(fontWeight: FontWeight.w600)),
                              const Icon(Icons.expand_more_rounded, size: 18),
                            ],
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}
