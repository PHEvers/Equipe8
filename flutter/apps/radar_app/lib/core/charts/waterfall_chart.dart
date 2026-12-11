import 'dart:math' as math;

import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

/// Uma barra da cascata: vai de [from] até [to] (valores absolutos).
class WaterfallBar {
  const WaterfallBar({
    required this.label,
    required this.from,
    required this.to,
    required this.color,
    required this.topLabel,
    this.subLabel,
  });

  final String label;
  final double from;
  final double to;
  final Color color;
  final String topLabel;
  final String? subLabel;
}

/// "Do planejado ao entregue": cascata feita com CustomPainter.
class WaterfallChart extends StatelessWidget {
  const WaterfallChart({super.key, required this.bars, this.height = 220, this.semanticLabel = 'Gráfico em cascata'});

  final List<WaterfallBar> bars;
  final double height;
  final String semanticLabel;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Semantics(
      label: semanticLabel,
      image: true,
      child: SizedBox(
        height: height,
        child: LayoutBuilder(
          builder: (context, constraints) => CustomPaint(
            size: Size(constraints.maxWidth, height),
            painter: _WaterfallPainter(bars: bars, muted: c.textMuted, text: c.textPrimary, line: c.border),
          ),
        ),
      ),
    );
  }
}

class _WaterfallPainter extends CustomPainter {
  _WaterfallPainter({required this.bars, required this.muted, required this.text, required this.line});

  final List<WaterfallBar> bars;
  final Color muted;
  final Color text;
  final Color line;

  void _label(Canvas canvas, String s, Offset center, {Color? color, double size = 11, bool bold = false}) {
    final tp = TextPainter(
      text: TextSpan(
        text: s,
        style: TextStyle(color: color ?? muted, fontSize: size, fontWeight: bold ? FontWeight.w700 : FontWeight.w400),
      ),
      textDirection: TextDirection.ltr,
      textAlign: TextAlign.center,
    )..layout(maxWidth: 110);
    tp.paint(canvas, Offset(center.dx - tp.width / 2, center.dy));
  }

  @override
  void paint(Canvas canvas, Size size) {
    if (bars.isEmpty) return;
    const topPad = 34.0;
    const bottomPad = 22.0;
    final plotH = size.height - topPad - bottomPad;
    if (plotH <= 0) return;
    var maxV = 1.0;
    for (final b in bars) {
      maxV = math.max(maxV, math.max(b.from, b.to));
    }
    final slot = size.width / bars.length;
    final barW = math.min(46.0, slot * 0.55);
    double yAt(double v) => topPad + plotH * (1 - v / maxV);

    double? previousEnd;
    Offset? previousRight;
    for (var i = 0; i < bars.length; i++) {
      final b = bars[i];
      final cx = slot * i + slot / 2;
      final top = yAt(math.max(b.from, b.to));
      final bottom = yAt(math.min(b.from, b.to));
      final rect = Rect.fromLTRB(cx - barW / 2, top, cx + barW / 2, math.max(bottom, top + 2));
      canvas.drawRRect(RRect.fromRectAndRadius(rect, const Radius.circular(3)), Paint()..color = b.color);

      if (previousRight != null && previousEnd != null) {
        final y = yAt(previousEnd);
        canvas.drawLine(
          Offset(previousRight.dx, y),
          Offset(rect.left, y),
          Paint()
            ..color = line
            ..strokeWidth = 1,
        );
      }
      previousEnd = b.to;
      previousRight = Offset(rect.right, rect.center.dy);

      _label(canvas, b.topLabel, Offset(cx, top - (b.subLabel == null ? 16 : 30)), color: b.color, bold: true, size: 12);
      if (b.subLabel != null) _label(canvas, b.subLabel!, Offset(cx, top - 15), size: 10);
      _label(canvas, b.label, Offset(cx, size.height - 16), color: text, size: 11);
    }
  }

  @override
  bool shouldRepaint(covariant _WaterfallPainter old) => old.bars != bars || old.muted != muted;
}
