import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import 'settings_providers.dart';

/// Matriz "Perfis e permissões": o que cada perfil pode ver e fazer.
class PermissionsPage extends ConsumerWidget {
  const PermissionsPage({super.key});

  BadgeTone _tone(String access) {
    switch (access) {
      case 'full':
        return BadgeTone.success;
      case 'none':
        return BadgeTone.neutral;
      case 'request':
        return BadgeTone.warning;
      default:
        return BadgeTone.info;
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final data = ref.watch(rolesProvider);
    return RadarPage(
      title: 'Perfis e permissões',
      subtitle: 'A API aplica estas regras. O app só esconde o que a pessoa não pode usar.',
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(rolesProvider),
        builder: (json) {
          final roles = json.list('roles');
          final features = json.list('features');
          return SectionCard(
            padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
            child: RadarTable(
              minWidth: 820,
              columns: [
                const TableColumn('Recurso', flex: 4),
                for (final r in roles) TableColumn(r.s('label'), flex: 2),
              ],
              rows: [
                for (final f in features)
                  [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(f.s('label'), style: const TextStyle(fontWeight: FontWeight.w600)),
                        Text(f.s('description'), style: TextStyle(color: c.textMuted, fontSize: 12)),
                      ],
                    ),
                    for (final a in f.list('access')) RadarBadge(label: a.s('label'), tone: _tone(a.s('access'))),
                  ],
              ],
            ),
          );
        },
      ),
    );
  }
}
