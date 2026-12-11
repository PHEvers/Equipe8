import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/format/format.dart';
import '../../core/network/json.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_tabs.dart';
import '../shell/notifications_panel.dart';
import 'notices_tab.dart';

/// Página completa de notificações + preferências de aviso.
class NotificationsPage extends ConsumerStatefulWidget {
  const NotificationsPage({super.key});

  @override
  ConsumerState<NotificationsPage> createState() => _NotificationsPageState();
}

class _NotificationsPageState extends ConsumerState<NotificationsPage> {
  static const _tabs = ['all', 'unread', 'decisions'];
  int _tab = 0;

  Future<void> _open(Json n) async {
    try {
      if (!n.b('read')) {
        await ref.read(apiProvider).postMap('/v1/notifications/${n.s('id')}/read');
        ref.invalidate(notificationsProvider);
      }
    } catch (_) {
      // Marcar como lido é só uma conveniência.
    }
    final link = n.sOrNull('link');
    if (mounted && link != null && link.startsWith('/')) context.go(link);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(notificationsProvider(_tabs[_tab]));
    final all = ref.watch(notificationsProvider('all')).value;
    return RadarPage(
      title: 'Notificações',
      actions: [
        SecondaryButton(
          label: 'Marcar todas como lidas',
          small: true,
          onPressed: (all?.i('unreadCount') ?? 0) == 0
              ? null
              : () async {
                  await ref.read(apiProvider).postMap('/v1/notifications/read-all');
                  ref.invalidate(notificationsProvider);
                },
        ),
      ],
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          RadarTabBar(
            tabs: [
              const RadarTabSpec('Todas'),
              RadarTabSpec('Não lidas', count: all?.i('unreadCount')),
              RadarTabSpec('Decisões', count: all?.i('decisionCount'), countTone: BadgeTone.warning),
            ],
            index: _tab,
            onChanged: (i) => setState(() => _tab = i),
          ),
          const SizedBox(height: 12),
          SectionCard(
            padding: const EdgeInsets.symmetric(vertical: 4),
            child: AsyncBody<Json>(
              value: data,
              onRetry: () => ref.invalidate(notificationsProvider),
              builder: (json) {
                final items = json.list('items');
                if (items.isEmpty) return const EmptyView(icon: Icons.notifications_none_rounded, message: 'Nenhuma notificação por aqui.');
                return Column(
                  children: [
                    for (final n in items)
                      ListTile(
                        leading: Icon(n.b('decision') ? Icons.gavel_rounded : Icons.notifications_none_rounded, color: n.b('read') ? c.textMuted : c.accent),
                        title: Text(n.s('title'), style: TextStyle(fontWeight: n.b('read') ? FontWeight.w500 : FontWeight.w700)),
                        subtitle: Text('${n.s('body')}${n.s('hint').isEmpty ? '' : '\n${n.s('hint')}'}'),
                        trailing: Text(Fmt.ago(n.sOrNull('createdAt')), style: TextStyle(color: c.textMuted, fontSize: 12)),
                        onTap: () => _open(n),
                      ),
                  ],
                );
              },
            ),
          ),
          const SizedBox(height: 16),
          const NoticesTab(),
        ],
      ),
    );
  }
}
