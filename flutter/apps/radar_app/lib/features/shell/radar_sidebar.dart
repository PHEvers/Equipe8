import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';

import '../../core/router/destinations.dart';
import '../../core/theme/radar_colors.dart';
import '../auth/widgets/auth_scaffold.dart';

/// Menu lateral fixo (desktop) ou gaveta (telas estreitas).
/// Os itens vêm da permissão da pessoa (RadarNav.sectionsFor).
class RadarSidebar extends StatelessWidget {
  const RadarSidebar({
    super.key,
    required this.sections,
    required this.location,
    required this.onNavigate,
    required this.onSearch,
  });

  static const double width = 232;

  final List<RadarNavSection> sections;
  final String location;
  final ValueChanged<String> onNavigate;
  final VoidCallback onSearch;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final text = Theme.of(context).textTheme;
    final active = RadarNav.match(sections, location);
    final shortcut = defaultTargetPlatform == TargetPlatform.macOS ? '⌘ K' : 'Ctrl K';

    final entries = <Widget>[];
    for (final section in sections) {
      if (section.isGroup) {
        entries.add(_GroupLabel(section: section));
        for (final item in section.items) {
          entries.add(_NavTile(destination: item, selected: item == active, onTap: onNavigate, indent: true));
        }
      } else {
        final item = section.items.first;
        entries.add(_NavTile(destination: item, selected: item == active, onTap: onNavigate));
      }
    }

    return Material(
      color: c.sidebar,
      child: SizedBox(
        width: width,
        child: SafeArea(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const Padding(
                padding: EdgeInsets.fromLTRB(20, 20, 20, 12),
                child: Align(alignment: Alignment.centerLeft, child: BrandMark(height: 28, onDark: true)),
              ),
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 12),
                child: OutlinedButton.icon(
                  onPressed: onSearch,
                  icon: const Icon(Icons.search_rounded, size: 18),
                  label: Row(
                    children: [
                      const Expanded(child: Text('Buscar tela')),
                      Text(shortcut, style: text.labelSmall),
                    ],
                  ),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: c.onSidebar,
                    side: BorderSide(color: c.onSidebar.withValues(alpha: 0.35)),
                    alignment: Alignment.centerLeft,
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
                  ),
                ),
              ),
              const SizedBox(height: 12),
              Expanded(
                child: ListView(padding: const EdgeInsets.symmetric(horizontal: 8), children: entries),
              ),
              Padding(
                padding: const EdgeInsets.all(16),
                child: FittedBox(
                  fit: BoxFit.scaleDown,
                  alignment: Alignment.centerLeft,
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        'desenvolvido por ',
                        style: text.labelSmall?.copyWith(color: c.onSidebar.withValues(alpha: 0.7)),
                      ),
                      const BrandMark(height: 14, onDark: true),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _GroupLabel extends StatelessWidget {
  const _GroupLabel({required this.section});

  final RadarNavSection section;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Padding(
      padding: const EdgeInsets.fromLTRB(16, 12, 16, 6),
      child: Row(
        children: [
          Icon(section.icon, size: 20, color: c.onSidebar),
          const SizedBox(width: 12),
          Text(
            section.label,
            style: Theme.of(context).textTheme.labelLarge?.copyWith(color: c.onSidebar, fontWeight: FontWeight.w700),
          ),
        ],
      ),
    );
  }
}

class _NavTile extends StatelessWidget {
  const _NavTile({required this.destination, required this.selected, required this.onTap, this.indent = false});

  final RadarDestination destination;
  final bool selected;
  final ValueChanged<String> onTap;
  final bool indent;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Padding(
      padding: EdgeInsets.only(left: indent ? 16 : 0, bottom: 2),
      child: ListTile(
        dense: true,
        selected: selected,
        selectedTileColor: c.accent.withValues(alpha: 0.28),
        selectedColor: c.onSidebar,
        iconColor: c.onSidebar.withValues(alpha: 0.85),
        textColor: c.onSidebar,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
        leading: Icon(destination.icon, size: 20),
        title: Text(destination.label),
        onTap: () => onTap(destination.path),
      ),
    );
  }
}
