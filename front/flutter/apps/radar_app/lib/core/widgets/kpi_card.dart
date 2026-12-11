import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';
import 'page_layout.dart';
import 'radar_card.dart';

/// Indicador grande (Entregas 148 ▲ 18,4%).
class KpiCard extends StatelessWidget {
  const KpiCard({
    super.key,
    required this.label,
    required this.value,
    this.delta,
    this.deltaGood,
    this.valueColor,
    this.caption,
    this.help,
  });

  final String label;
  final String value;

  /// Texto da variação ("▲ 18,4%").
  final String? delta;

  /// `true` = verde, `false` = vermelho, `null` = neutro.
  final bool? deltaGood;
  final Color? valueColor;
  final String? caption;
  final String? help;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final deltaColor = deltaGood == null ? c.textMuted : (deltaGood! ? c.success : c.danger);
    return RadarCard(
      padding: const EdgeInsets.all(16),
      child: Semantics(
        label: '$label: $value${delta == null ? '' : ', $delta'}',
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Expanded(
                  child: Text(
                    label,
                    overflow: TextOverflow.ellipsis,
                    style: Theme.of(context).textTheme.bodySmall?.copyWith(color: c.textMuted),
                  ),
                ),
                if (delta != null)
                  Text(delta!, style: TextStyle(fontSize: 12, fontWeight: FontWeight.w700, color: deltaColor)),
              ],
            ),
            const SizedBox(height: 6),
            Row(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Expanded(
                  child: FittedBox(
                    fit: BoxFit.scaleDown,
                    alignment: Alignment.centerLeft,
                    child: Text(
                      value,
                      style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                            fontWeight: FontWeight.w700,
                            color: valueColor,
                          ),
                    ),
                  ),
                ),
                if (help != null) HelpDot(message: help!),
              ],
            ),
            if (caption != null)
              Padding(
                padding: const EdgeInsets.only(top: 2),
                child: Text(caption!, style: TextStyle(fontSize: 12, color: c.textMuted)),
              ),
          ],
        ),
      ),
    );
  }
}
