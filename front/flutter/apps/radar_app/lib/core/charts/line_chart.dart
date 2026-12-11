import 'dart:math' as math;

import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

class ChartSeries {
  const ChartSeries({
    required this.values,
    required this.color,
    this.dashed = false,
    this.fill = false,
    this.width = 2.5,
    this.endLabel,
  });

  /// Um valor por posição do eixo X; `null` = sem ponto (a linha é cortada).
  final List<num?> values;
  final Color color;
  final bool dashed;
  final bool fill;
  final double width;

  /// Texto junto ao último ponto (ex.: "186").
  final String? endLabel;
}

double niceMax(double v) {
  if (v <= 0) return 1;
  final magnitude = math.pow(10, (math.log(v) / math.ln10).floor()).toDouble();
  const steps = [1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 6.0, 8.0, 10.0];
  for (final s in steps) {
    if (s * magnitude >= v) return s * magnitude;
  }
  return 10 * magnitude;
}

/// Gráfico de linhas simples (sem pacote externo): projeção de entregas,
/// evolução de riscos.
class LineChart extends StatelessWidget {
  const LineChart({
    super.key,
    required this.series,
    required this.xLabels,
    this.height = 220,
    this.referenceValue,
    this.referenceLabel,
    this.markerIndex,
    this.markerLabel,
    this.maxY,
    this.semanticLabel = 'Gráfico de linhas',
  });

  final List<ChartSeries> series;
  final List<String> xLabels;
  final double height;
  final double? referenceValue;
  final String? referenceLabel;

  /// Posição do traço vertical ("hoje").
  final int? markerIndex;
  final String? markerLabel;
  final double? maxY;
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
            painter: _LineChartPainter(
              series: series,
              xLabels: xLabels,
              referenceValue: referenceValue,
              referenceLabel: referenceLabel,
              markerIndex: markerIndex,
              markerLabel: markerLabel,
              maxY: maxY,
              grid: c.border,
              muted: c.textMuted,
              text: c.textPrimary,
              success: c.success,
            ),
          ),
        ),
      ),
    );
  }
}

class _LineChartPainter extends CustomPainter {
  _LineChartPainter({
    required this.series,
    required this.xLabels,
    required this.referenceValue,
    required this.referenceLabel,
    required this.markerIndex,
    required this.markerLabel,
    required this.maxY,
    required this.grid,
    required this.muted,
    required this.text,
    required this.success,
  });

  final List<ChartSeries> series;
  final List<String> xLabels;
  final double? referenceValue;
  final String? referenceLabel;
  final int? markerIndex;
  final String? markerLabel;
  final double? maxY;
  final Color grid;
  final Color muted;
  final Color text;
  final Color success;

  static const double _left = 38;
  static const double _right = 14;
  static const double _top = 16;
  static const double _bottom = 24;

  void _label(Canvas canvas, String s, Offset at, {Color? color, double size = 11, bool bold = false, TextAlign align = TextAlign.left}) {
    final tp = TextPainter(
      text: TextSpan(
        text: s,
        style: TextStyle(color: color ?? muted, fontSize: size, fontWeight: bold ? FontWeight.w700 : FontWeight.w400),
      ),
      textDirection: TextDirection.ltr,
    )..layout();
    var dx = at.dx;
    if (align == TextAlign.right) dx -= tp.width;
    if (align == TextAlign.center) dx -= tp.width / 2;
    tp.paint(canvas, Offset(dx, at.dy - tp.height / 2));
  }

  void _dashed(Canvas canvas, Path path, Paint paint, {double dash = 6, double gap = 4}) {
    for (final metric in path.computeMetrics()) {
      var d = 0.0;
      while (d < metric.length) {
        final end = math.min(d + dash, metric.length);
        canvas.drawPath(metric.extractPath(d, end), paint);
        d += dash + gap;
      }
    }
  }

  @override
  void paint(Canvas canvas, Size size) {
    final plotW = size.width - _left - _right;
    final plotH = size.height - _top - _bottom;
    if (plotW <= 0 || plotH <= 0) return;

    var n = xLabels.length;
    for (final s in series) {
      if (s.values.length > n) n = s.values.length;
    }
    if (n < 2) n = 2;

    var peak = referenceValue ?? 0;
    for (final s in series) {
      for (final v in s.values) {
        if (v != null && v > peak) peak = v.toDouble();
      }
    }
    final top = maxY ?? niceMax(peak);
    double xAt(int i) => _left + plotW * i / (n - 1);
    double yAt(num v) => _top + plotH * (1 - (v / top).clamp(0, 1.2).toDouble());

    final gridPaint = Paint()
      ..color = grid
      ..strokeWidth = 1;
    for (var k = 0; k <= 4; k++) {
      final y = _top + plotH * k / 4;
      canvas.drawLine(Offset(_left, y), Offset(size.width - _right, y), gridPaint);
      _label(canvas, '${(top * (4 - k) / 4).round()}', Offset(_left - 6, y), align: TextAlign.right);
    }

    final step = math.max(1, (xLabels.length / 7).ceil());
    for (var i = 0; i < xLabels.length; i += step) {
      _label(canvas, xLabels[i], Offset(xAt(i), size.height - 8), align: TextAlign.center);
    }

    if (referenceValue != null) {
      final p = Paint()
        ..color = success
        ..strokeWidth = 1.2
        ..style = PaintingStyle.stroke;
      final path = Path()
        ..moveTo(_left, yAt(referenceValue!))
        ..lineTo(size.width - _right, yAt(referenceValue!));
      _dashed(canvas, path, p, dash: 2, gap: 3);
      if (referenceLabel != null) {
        _label(canvas, referenceLabel!, Offset(size.width - _right - 2, yAt(referenceValue!) - 8), color: success, align: TextAlign.right, size: 10);
      }
    }

    if (markerIndex != null) {
      final x = xAt(markerIndex!);
      final p = Paint()
        ..color = muted
        ..strokeWidth = 1
        ..style = PaintingStyle.stroke;
      _dashed(canvas, Path()..moveTo(x, _top)..lineTo(x, _top + plotH), p, dash: 2, gap: 3);
      if (markerLabel != null) _label(canvas, markerLabel!, Offset(x, _top - 6), align: TextAlign.center, size: 10);
    }

    for (final s in series) {
      final segments = <List<Offset>>[];
      var current = <Offset>[];
      for (var i = 0; i < s.values.length; i++) {
        final v = s.values[i];
        if (v == null) {
          if (current.isNotEmpty) segments.add(current);
          current = <Offset>[];
        } else {
          current.add(Offset(xAt(i), yAt(v)));
        }
      }
      if (current.isNotEmpty) segments.add(current);

      final line = Paint()
        ..color = s.color
        ..strokeWidth = s.width
        ..style = PaintingStyle.stroke
        ..strokeJoin = StrokeJoin.round
        ..strokeCap = StrokeCap.round;
      for (final seg in segments) {
        if (seg.length < 2) continue;
        final path = Path()..moveTo(seg.first.dx, seg.first.dy);
        for (final pt in seg.skip(1)) {
          path.lineTo(pt.dx, pt.dy);
        }
        if (s.fill) {
          final area = Path.from(path)
            ..lineTo(seg.last.dx, _top + plotH)
            ..lineTo(seg.first.dx, _top + plotH)
            ..close();
          canvas.drawPath(area, Paint()..color = s.color.withValues(alpha: 0.14));
        }
        if (s.dashed) {
          _dashed(canvas, path, line);
        } else {
          canvas.drawPath(path, line);
        }
      }
      if (s.endLabel != null && segments.isNotEmpty) {
        final last = segments.last.last;
        _label(canvas, s.endLabel!, Offset(last.dx + 4, last.dy - 10), color: s.color, bold: true);
      }
    }
  }

  @override
  bool shouldRepaint(covariant _LineChartPainter old) =>
      old.series != series ||
      old.xLabels != xLabels ||
      old.referenceValue != referenceValue ||
      old.markerIndex != markerIndex ||
      old.grid != grid ||
      old.muted != muted;
}
