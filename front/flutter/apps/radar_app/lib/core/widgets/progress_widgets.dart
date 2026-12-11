import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

/// Barra de progresso fina (0 a 1).
class ProgressBar extends StatelessWidget {
  const ProgressBar({super.key, required this.value, this.color, this.height = 6, this.semanticLabel});

  final double value;
  final Color? color;
  final double height;
  final String? semanticLabel;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final double v = value.isNaN ? 0.0 : value.clamp(0.0, 1.0).toDouble();
    return Semantics(
      label: semanticLabel ?? 'Progresso',
      value: '${(v * 100).round()}%',
      child: ClipRRect(
        borderRadius: BorderRadius.circular(height),
        child: SizedBox(
          height: height,
          child: Stack(
            children: [
              Positioned.fill(child: ColoredBox(color: c.border)),
              // Positioned.fill + heightFactor: sem isso o Stack passa altura
              // "solta" e o ColoredBox sem filho colapsa para 0 (barra invisível).
              Positioned.fill(
                child: FractionallySizedBox(
                  alignment: Alignment.centerLeft,
                  widthFactor: v,
                  heightFactor: 1,
                  child: ColoredBox(color: color ?? c.accent),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Faixa com uma barrinha por etapa (verde = feita, ciano = atual).
class StageSegments extends StatelessWidget {
  const StageSegments({super.key, required this.total, required this.current, this.doneAll = false});

  final int total;

  /// Etapa atual (1 a [total]); 0 = ainda não começou.
  final int current;
  final bool doneAll;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Semantics(
      label: 'Etapa $current de $total',
      child: Row(
        children: [
          for (var i = 1; i <= total; i++) ...[
            Expanded(
              child: Container(
                height: 6,
                decoration: BoxDecoration(
                  color: doneAll || i < current ? c.success : (i == current ? c.accent : c.border),
                  borderRadius: BorderRadius.circular(3),
                ),
              ),
            ),
            if (i < total) const SizedBox(width: 3),
          ],
        ],
      ),
    );
  }
}

/// Barra com percentual ao lado (usada nas tabelas: "92%").
class PercentBar extends StatelessWidget {
  const PercentBar({super.key, required this.percent, this.good = 80, this.warn = 60});

  final int percent;
  final int good;
  final int warn;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final color = percent >= good ? c.success : (percent >= warn ? c.accent : c.danger);
    return Row(
      children: [
        Expanded(child: ProgressBar(value: percent / 100, color: color)),
        const SizedBox(width: 8),
        SizedBox(
          width: 40,
          child: Text('$percent%', textAlign: TextAlign.right, style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w600)),
        ),
      ],
    );
  }
}
