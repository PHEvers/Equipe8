import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

/// Contêiner padrão de conteúdo: superfície, borda fina e cantos de 12 px.
class RadarCard extends StatelessWidget {
  const RadarCard({
    super.key,
    required this.child,
    this.padding = const EdgeInsets.all(20),
  });

  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return DecoratedBox(
      decoration: BoxDecoration(
        color: c.surface,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: c.border),
      ),
      child: Padding(padding: padding, child: child),
    );
  }
}
