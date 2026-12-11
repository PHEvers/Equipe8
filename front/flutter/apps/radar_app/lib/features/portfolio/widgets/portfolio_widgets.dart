import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import '../../../core/network/json.dart';
import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/radar_badge.dart';
import '../../../core/widgets/radar_tabs.dart';

String toolLabel(String wire) {
  switch (wire) {
    case 'jira':
      return 'Jira';
    case 'sheet':
      return 'Planilha';
    default:
      return 'GitHub';
  }
}

IconData toolIcon(String wire) {
  switch (wire) {
    case 'jira':
      return Icons.view_kanban_outlined;
    case 'sheet':
      return Icons.table_chart_outlined;
    default:
      return Icons.code_rounded;
  }
}

/// Parse "#RRGGBB" vindo da API; cai para [fallback] se vier vazio ou inválido.
Color parseHexColor(String? hex, Color fallback) {
  if (hex == null) return fallback;
  var h = hex.trim().replaceAll('#', '');
  if (h.length == 6) h = 'FF$h';
  final value = int.tryParse(h, radix: 16);
  return value == null || h.length != 8 ? fallback : Color(value);
}

/// Selo com a situação da iniciativa ("No prazo", "Atrasado"...).
class StatusBadge extends StatelessWidget {
  const StatusBadge({super.key, required this.status, required this.label});

  final String status;
  final String label;

  @override
  Widget build(BuildContext context) {
    return RadarBadge(label: label, tone: toneForStatus(status));
  }
}

/// Selo de situação a partir do JSON de uma iniciativa.
StatusBadge statusBadgeOf(Json initiative) =>
    StatusBadge(status: initiative.s('status'), label: initiative.s('statusLabel'));

/// Ícone + nome da fonte (GitHub, Jira, Planilha).
class ToolChip extends StatelessWidget {
  const ToolChip({super.key, required this.tool, this.showName = true});

  final String tool;
  final bool showName;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(toolIcon(tool), size: 14, color: c.textMuted),
        if (showName) ...[
          const SizedBox(width: 4),
          Text(toolLabel(tool), style: TextStyle(color: c.textMuted, fontSize: 12)),
        ],
      ],
    );
  }
}

/// Abas do cabeçalho dos painéis: Resumo, Iniciativas, Riscos, Sobreposições, Entregas.
class PortfolioTabs extends StatelessWidget {
  const PortfolioTabs({super.key, required this.current, required this.summaryPath, this.counts = const {}});

  /// Um de: summary, initiatives, risks, overlaps, deliveries.
  final String current;
  final String summaryPath;
  final Map<String, int> counts;

  static const _order = ['summary', 'initiatives', 'risks', 'overlaps', 'deliveries'];

  String _path(String key) {
    switch (key) {
      case 'initiatives':
        return Paths.initiatives;
      case 'risks':
        return Paths.risks;
      case 'overlaps':
        return Paths.overlaps;
      case 'deliveries':
        return Paths.deliveries;
      default:
        return summaryPath;
    }
  }

  @override
  Widget build(BuildContext context) {
    const labels = {
      'summary': 'Resumo',
      'initiatives': 'Iniciativas',
      'risks': 'Riscos',
      'overlaps': 'Sobreposições',
      'deliveries': 'Entregas',
    };
    return RadarTabBar(
      tabs: [
        for (final key in _order)
          RadarTabSpec(
            labels[key]!,
            count: counts[key],
            countTone: key == 'risks' ? BadgeTone.danger : (key == 'overlaps' ? BadgeTone.warning : BadgeTone.neutral),
          ),
      ],
      index: _order.indexOf(current).clamp(0, _order.length - 1).toInt(),
      onChanged: (i) => context.go(_path(_order[i])),
    );
  }
}

/// Texto "1 entrega" / "3 entregas".
String plural(int n, String one, String many) => n == 1 ? '1 $one' : '$n $many';
