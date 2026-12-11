import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/format/format.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_tabs.dart';

/// Avisos da pessoa: `tab` = all | unread | decisions.
final notificationsProvider =
    FutureProvider.autoDispose.family<Json, String>((ref, tab) async {
  return ref.read(apiProvider).getMap('/v1/notifications', query: {'tab': tab});
});

/// Quantidade de avisos não lidos (bolinha no sino).
final unreadCountProvider = Provider.autoDispose<int>((ref) {
  return ref.watch(notificationsProvider('all')).value?.i('unreadCount') ?? 0;
});

/// Conteúdo do popover do sino.
class NotificationsPanel extends ConsumerStatefulWidget {
  const NotificationsPanel({super.key, required this.onClose});

  final VoidCallback onClose;

  @override
  ConsumerState<NotificationsPanel> createState() => _NotificationsPanelState();
}

class _NotificationsPanelState extends ConsumerState<NotificationsPanel> {
  static const _tabs = ['all', 'unread', 'decisions'];
  int _index = 0;

  Future<void> _readAll() async {
    try {
      await ref.read(apiProvider).postMap('/v1/notifications/read-all');
      ref.invalidate(notificationsProvider);
    } catch (e) {
      if (mounted) Toast.error(context, e);
    }
  }

  Future<void> _open(Json n) async {
    final link = n.sOrNull('link');
    try {
      if (!n.b('read')) {
        await ref.read(apiProvider).postMap('/v1/notifications/${n.s('id')}/read');
        ref.invalidate(notificationsProvider);
      }
    } catch (_) {
      // Marcar como lido é só uma conveniência.
    }
    if (!mounted) return;
    widget.onClose();
    if (link != null && link.startsWith('/')) context.go(link);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(notificationsProvider(_tabs[_index]));
    final all = ref.watch(notificationsProvider('all')).value;
    final unread = all?.i('unreadCount') ?? 0;
    final decisions = all?.i('decisionCount') ?? 0;
    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 14, 8, 0),
          child: Row(
            children: [
              const Expanded(
                child: Text('Notificações', style: TextStyle(fontSize: 16, fontWeight: FontWeight.w700)),
              ),
              TextButton(
                onPressed: unread == 0 ? null : _readAll,
                child: const Text('Marcar todas como lidas'),
              ),
            ],
          ),
        ),
        RadarTabBar(
          tabs: [
            const RadarTabSpec('Todas'),
            RadarTabSpec('Não lidas', count: unread),
            RadarTabSpec('Decisões', count: decisions),
          ],
          index: _index,
          onChanged: (i) => setState(() => _index = i),
        ),
        Flexible(
          child: AsyncBody<Json>(
            value: data,
            onRetry: () => ref.invalidate(notificationsProvider),
            builder: (json) {
              final items = json.list('items');
              if (items.isEmpty) {
                return const EmptyView(
                  icon: Icons.notifications_none_rounded,
                  message: 'Nada por aqui. Quando algo precisar da sua atenção, aparece neste lugar.',
                );
              }
              return ListView.separated(
                shrinkWrap: true,
                itemCount: items.length,
                separatorBuilder: (_, _) => Divider(height: 1, color: c.border),
                itemBuilder: (_, i) => _NotificationTile(item: items[i], onTap: () => _open(items[i])),
              );
            },
          ),
        ),
        Divider(height: 1, color: c.border),
        TextButton(
          onPressed: () {
            widget.onClose();
            context.go(Paths.notifications);
          },
          child: const Text('Ver todas e configurar avisos'),
        ),
      ],
    );
  }
}

class _NotificationTile extends StatelessWidget {
  const _NotificationTile({required this.item, required this.onTap});

  final Json item;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final read = item.b('read');
    final hint = item.s('hint');
    return InkWell(
      onTap: onTap,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Padding(
              padding: const EdgeInsets.only(top: 5, right: 10),
              child: Container(
                width: 8,
                height: 8,
                decoration: BoxDecoration(
                  shape: BoxShape.circle,
                  color: read ? Colors.transparent : c.accent,
                ),
              ),
            ),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    item.s('title'),
                    style: TextStyle(fontWeight: read ? FontWeight.w500 : FontWeight.w700),
                  ),
                  if (item.s('body').isNotEmpty) ...[
                    const SizedBox(height: 2),
                    Text(item.s('body'), style: TextStyle(color: c.textMuted, fontSize: 13)),
                  ],
                  if (hint.isNotEmpty) ...[
                    const SizedBox(height: 4),
                    Text(hint, style: TextStyle(color: c.accent, fontSize: 12)),
                  ],
                  const SizedBox(height: 4),
                  Text(Fmt.ago(item.s('createdAt')), style: TextStyle(color: c.textMuted, fontSize: 11)),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
