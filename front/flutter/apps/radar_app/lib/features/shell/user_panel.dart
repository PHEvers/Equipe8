import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/router/destinations.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../auth/auth_controller.dart';

/// Conteúdo do popover do usuário: sequência, nível, conquistas e sair.
class UserPanel extends ConsumerWidget {
  const UserPanel({super.key, required this.onClose});

  final VoidCallback onClose;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final session = ref.watch(sessionProvider);
    if (session == null) return const SizedBox.shrink();
    final user = session.user;
    final g = session.gamification;

    void go(String path) {
      onClose();
      context.go(path);
    }

    return Column(
      mainAxisSize: MainAxisSize.min,
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              InitialsAvatar(initials: user.initials, size: 44),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(user.name, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15)),
                    Text(
                      '${session.role.label}${user.jobTitle.isEmpty ? '' : ' · ${user.jobTitle}'}',
                      style: TextStyle(color: c.textMuted, fontSize: 13),
                    ),
                    Text(user.email, style: TextStyle(color: c.textMuted, fontSize: 12)),
                  ],
                ),
              ),
            ],
          ),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Container(
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: c.surfaceRaised,
              borderRadius: BorderRadius.circular(10),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(Icons.local_fire_department_rounded, color: c.warning, size: 20),
                    const SizedBox(width: 6),
                    Expanded(
                      child: Text(
                        g.streak == 1 ? '1 dia seguido' : '${g.streak} dias seguidos',
                        style: const TextStyle(fontWeight: FontWeight.w600),
                      ),
                    ),
                    Text('recorde ${g.record}', style: TextStyle(color: c.textMuted, fontSize: 12)),
                  ],
                ),
                const SizedBox(height: 10),
                Text('Nível ${g.level} · ${g.levelName}', style: const TextStyle(fontSize: 13)),
                const SizedBox(height: 6),
                ProgressBar(value: g.levelProgress),
                const SizedBox(height: 4),
                Text(
                  g.pointsToNext > 0 ? 'Faltam ${g.pointsToNext} pontos para o próximo nível' : 'Nível máximo',
                  style: TextStyle(color: c.textMuted, fontSize: 12),
                ),
                const SizedBox(height: 4),
                Text('${g.earned} conquistas', style: TextStyle(color: c.textMuted, fontSize: 12)),
              ],
            ),
          ),
        ),
        const SizedBox(height: 8),
        _Item(icon: Icons.emoji_events_outlined, label: 'Minhas conquistas', onTap: () => go(Paths.achievements)),
        _Item(icon: Icons.person_outline_rounded, label: 'Meu perfil', onTap: () => go(Paths.profile)),
        _Item(icon: Icons.settings_outlined, label: 'Configurações', onTap: () => go(Paths.settings)),
        Divider(height: 1, color: c.border),
        _Item(
          icon: Icons.logout_rounded,
          label: 'Sair',
          onTap: () async {
            onClose();
            await ref.read(authProvider.notifier).logout();
          },
        ),
      ],
    );
  }
}

class _Item extends StatelessWidget {
  const _Item({required this.icon, required this.label, required this.onTap});

  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return ListTile(
      dense: true,
      leading: Icon(icon, size: 20),
      title: Text(label),
      onTap: onTap,
    );
  }
}
