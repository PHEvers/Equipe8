import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

enum BadgeTone { neutral, success, warning, danger, info }

Color toneColor(RadarColors c, BadgeTone tone) {
  switch (tone) {
    case BadgeTone.success:
      return c.success;
    case BadgeTone.warning:
      return c.warning;
    case BadgeTone.danger:
      return c.danger;
    case BadgeTone.info:
      return c.accent;
    case BadgeTone.neutral:
      return c.textMuted;
  }
}

/// Tom do selo para uma situação vinda da API (iniciativa ou projeto).
BadgeTone toneForStatus(String wire) {
  switch (wire) {
    case 'no_prazo':
    case 'concluida':
    case 'concluido':
    case 'published':
    case 'ok':
      return BadgeTone.success;
    case 'em_risco':
    case 'aguardando_aprovacao':
    case 'pending':
    case 'stale':
      return BadgeTone.warning;
    case 'atrasado':
    case 'parado':
      return BadgeTone.danger;
    case 'sobreposicao':
    case 'editing':
      return BadgeTone.info;
    default:
      return BadgeTone.neutral;
  }
}

/// Selo pequeno de situação ("No prazo", "Atrasado"...).
class RadarBadge extends StatelessWidget {
  const RadarBadge({super.key, required this.label, this.tone = BadgeTone.neutral, this.icon});

  final String label;
  final BadgeTone tone;
  final IconData? icon;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final color = toneColor(c, tone);
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.14),
        borderRadius: BorderRadius.circular(6),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          if (icon != null) ...[Icon(icon, size: 12, color: color), const SizedBox(width: 4)],
          Flexible(
            child: Text(
              label,
              overflow: TextOverflow.ellipsis,
              style: TextStyle(color: color, fontSize: 12, fontWeight: FontWeight.w600),
            ),
          ),
        ],
      ),
    );
  }
}

/// Círculo com as iniciais da pessoa.
class InitialsAvatar extends StatelessWidget {
  const InitialsAvatar({super.key, required this.initials, this.size = 32});

  final String initials;
  final double size;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Container(
      width: size,
      height: size,
      alignment: Alignment.center,
      decoration: BoxDecoration(color: c.accent.withValues(alpha: 0.18), shape: BoxShape.circle),
      child: Text(
        initials,
        style: TextStyle(color: c.accent, fontWeight: FontWeight.w700, fontSize: size * 0.38),
      ),
    );
  }
}
