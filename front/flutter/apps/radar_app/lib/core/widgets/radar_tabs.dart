import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';
import 'radar_badge.dart';

class RadarTabSpec {
  const RadarTabSpec(this.label, {this.count, this.icon, this.countTone = BadgeTone.neutral});

  final String label;
  final int? count;
  final IconData? icon;
  final BadgeTone countTone;
}

/// Abas com sublinhado (como as do Figma: "Em andamento 12", "Fila 5"...).
class RadarTabBar extends StatelessWidget {
  const RadarTabBar({super.key, required this.tabs, required this.index, required this.onChanged});

  final List<RadarTabSpec> tabs;
  final int index;
  final ValueChanged<int> onChanged;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: Row(
        children: [
          for (var i = 0; i < tabs.length; i++)
            Semantics(
              button: true,
              selected: i == index,
              label: tabs[i].label,
              child: InkWell(
                onTap: () => onChanged(i),
                child: Container(
                  padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
                  decoration: BoxDecoration(
                    border: Border(
                      bottom: BorderSide(
                        color: i == index ? c.accent : Colors.transparent,
                        width: 2,
                      ),
                    ),
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      if (tabs[i].icon != null) ...[
                        Icon(tabs[i].icon, size: 16, color: i == index ? c.textPrimary : c.textMuted),
                        const SizedBox(width: 6),
                      ],
                      Text(
                        tabs[i].label,
                        style: TextStyle(
                          fontWeight: i == index ? FontWeight.w700 : FontWeight.w500,
                          color: i == index ? c.textPrimary : c.textMuted,
                        ),
                      ),
                      if (tabs[i].count != null) ...[
                        const SizedBox(width: 6),
                        RadarBadge(label: '${tabs[i].count}', tone: tabs[i].countTone),
                      ],
                    ],
                  ),
                ),
              ),
            ),
        ],
      ),
    );
  }
}
