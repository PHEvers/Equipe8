import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_states.dart';
import 'settings_providers.dart';

/// Pontos, nível, sequência de dias e conquistas.
class AchievementsPage extends ConsumerWidget {
  const AchievementsPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final data = ref.watch(achievementsProvider);
    return RadarPage(
      title: 'Minhas conquistas',
      subtitle: 'Você ganha pontos por usar o Radar e por decisões e revisões em dia.',
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(achievementsProvider),
        builder: (g) {
          final badges = g.list('badges');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Pontos', value: '${g.i('points')}'),
                  KpiCard(label: 'Nível', value: '${g.i('level')}', caption: g.s('levelName')),
                  KpiCard(label: 'Sequência', value: '${g.i('streak')} ${g.i('streak') == 1 ? 'dia' : 'dias'}', caption: 'recorde ${g.i('record')}'),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Próximo nível',
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    ProgressBar(value: g.n('levelProgress')),
                    const SizedBox(height: 6),
                    Text('Faltam ${g.i('pointsToNext')} pontos', style: TextStyle(color: c.textMuted)),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Conquistas',
                child: ResponsiveGrid(
                  minItemWidth: 240,
                  children: [
                    for (final b in badges)
                      Container(
                        padding: const EdgeInsets.all(14),
                        decoration: BoxDecoration(
                          color: c.surfaceRaised,
                          borderRadius: BorderRadius.circular(10),
                          border: Border.all(color: b.b('earned') ? c.accent : c.border),
                        ),
                        child: Row(
                          children: [
                            Icon(
                              b.b('earned') ? Icons.emoji_events_rounded : Icons.lock_outline_rounded,
                              color: b.b('earned') ? c.warning : c.textMuted,
                            ),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(b.s('label'), style: const TextStyle(fontWeight: FontWeight.w700)),
                                  Text(b.s('description'), style: TextStyle(color: c.textMuted, fontSize: 12)),
                                ],
                              ),
                            ),
                            if (b.b('earned')) const RadarBadge(label: 'Conquistada', tone: BadgeTone.success),
                          ],
                        ),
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
