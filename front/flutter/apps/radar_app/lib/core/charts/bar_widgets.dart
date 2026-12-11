import 'package:flutter/material.dart';

import '../format/format.dart';
import '../theme/radar_colors.dart';

class HBarItem {
  const HBarItem(this.label, this.value, {this.color, this.trailing});

  final String label;
  final double value;
  final Color? color;

  /// Texto à direita; se `null`, mostra o valor.
  final String? trailing;
}

/// Lista de barras horizontais ("Por que atrasa").
class HBarList extends StatelessWidget {
  const HBarList({super.key, required this.items, this.labelWidth = 170});

  final List<HBarItem> items;
  final double labelWidth;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    var max = 1.0;
    for (final i in items) {
      if (i.value > max) max = i.value;
    }
    return Column(
      children: [
        for (final i in items)
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 6),
            child: Row(
              children: [
                SizedBox(width: labelWidth, child: Text(i.label, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 13))),
                Expanded(
                  child: Semantics(
                    label: '${i.label}: ${i.trailing ?? Fmt.number(i.value)}',
                    child: ClipRRect(
                      borderRadius: BorderRadius.circular(6),
                      child: SizedBox(
                        height: 12,
                        child: Stack(
                          children: [
                            Positioned.fill(child: ColoredBox(color: c.border.withValues(alpha: 0.6))),
                            Positioned.fill(
                              child: FractionallySizedBox(
                                alignment: Alignment.centerLeft,
                                widthFactor: (i.value / max).clamp(0.0, 1.0).toDouble(),
                                heightFactor: 1,
                                child: ColoredBox(color: i.color ?? c.accent),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ),
                const SizedBox(width: 10),
                ConstrainedBox(
                  constraints: const BoxConstraints(minWidth: 44),
                  child: Text(i.trailing ?? Fmt.number(i.value), textAlign: TextAlign.right, softWrap: false, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 13)),
                ),
              ],
            ),
          ),
      ],
    );
  }
}

class StackSegment {
  const StackSegment(this.label, this.value, this.color);

  final String label;
  final double value;
  final Color color;
}

/// Barra única dividida em fatias ("Esforço por objetivo").
class StackedBar extends StatelessWidget {
  const StackedBar({super.key, required this.segments, this.height = 12});

  final List<StackSegment> segments;
  final double height;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final visible = [for (final s in segments) if (s.value > 0) s];
    if (visible.isEmpty) {
      return Container(height: height, decoration: BoxDecoration(color: c.border, borderRadius: BorderRadius.circular(height)));
    }
    return ClipRRect(
      borderRadius: BorderRadius.circular(height),
      child: SizedBox(
        height: height,
        child: Row(
          children: [
            for (final s in visible)
              Expanded(
                flex: (s.value * 1000).round().clamp(1, 1 << 30).toInt(),
                child: Tooltip(message: s.label, child: ColoredBox(color: s.color)),
              ),
          ],
        ),
      ),
    );
  }
}

/// Barrinhas por semana (evolução de entregas de uma unidade).
class MiniBars extends StatelessWidget {
  const MiniBars({super.key, required this.values, this.height = 40, this.color});

  final List<int> values;
  final double height;
  final Color? color;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    var max = 1;
    for (final v in values) {
      if (v > max) max = v;
    }
    return SizedBox(
      height: height,
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.end,
        children: [
          for (final v in values)
            Expanded(
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 1.5),
                child: Container(
                  height: (height * v / max).clamp(2.0, height).toDouble(),
                  decoration: BoxDecoration(color: color ?? c.accent, borderRadius: BorderRadius.circular(2)),
                ),
              ),
            ),
        ],
      ),
    );
  }
}
