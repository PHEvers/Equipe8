import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';
import 'radar_card.dart';

/// Largura máxima do conteúdo das telas (evita linhas longas demais).
const double kPageMaxWidth = 1320;

/// Cabeçalho + corpo rolável de uma tela do app.
class RadarPage extends StatelessWidget {
  const RadarPage({
    super.key,
    required this.title,
    required this.child,
    this.subtitle,
    this.actions = const [],
    this.leading,
    this.titleSuffix,
    this.maxWidth = kPageMaxWidth,
    this.header,
  });

  final String title;
  final String? subtitle;
  final List<Widget> actions;
  final Widget? leading;
  final Widget? titleSuffix;
  final Widget child;
  final double maxWidth;

  /// Conteúdo extra no cabeçalho (por exemplo, abas).
  final Widget? header;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final text = Theme.of(context).textTheme;
    final narrow = MediaQuery.sizeOf(context).width < 720;
    final titleBlock = Row(
      children: [
        if (leading != null) ...[leading!, const SizedBox(width: 12)],
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Flexible(
                    child: Text(
                      title,
                      overflow: TextOverflow.ellipsis,
                      style: text.titleLarge?.copyWith(fontWeight: FontWeight.w700),
                    ),
                  ),
                  if (titleSuffix != null) ...[const SizedBox(width: 8), titleSuffix!],
                ],
              ),
              if (subtitle != null)
                Padding(
                  padding: const EdgeInsets.only(top: 2),
                  child: Text(subtitle!, style: text.bodySmall?.copyWith(color: c.textMuted)),
                ),
            ],
          ),
        ),
      ],
    );
    return SingleChildScrollView(
      padding: EdgeInsets.all(narrow ? 12 : 24),
      child: Align(
        alignment: Alignment.topCenter,
        child: ConstrainedBox(
          constraints: BoxConstraints(maxWidth: maxWidth),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              RadarCard(
                padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (narrow || actions.isEmpty)
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          titleBlock,
                          if (actions.isNotEmpty) ...[
                            const SizedBox(height: 12),
                            Wrap(spacing: 8, runSpacing: 8, children: actions),
                          ],
                        ],
                      )
                    else
                      Row(
                        children: [
                          Expanded(child: titleBlock),
                          const SizedBox(width: 16),
                          Wrap(spacing: 8, runSpacing: 8, children: actions),
                        ],
                      ),
                    if (header != null) ...[const SizedBox(height: 8), header!],
                  ],
                ),
              ),
              const SizedBox(height: 16),
              child,
            ],
          ),
        ),
      ),
    );
  }
}

/// Cartão com título, ajuda opcional e ação à direita.
class SectionCard extends StatelessWidget {
  const SectionCard({
    super.key,
    required this.child,
    this.title,
    this.icon,
    this.help,
    this.trailing,
    this.padding = const EdgeInsets.all(20),
  });

  final String? title;
  final IconData? icon;
  final String? help;
  final Widget? trailing;
  final Widget child;
  final EdgeInsetsGeometry padding;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return RadarCard(
      padding: padding,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          if (title != null) ...[
            Row(
              children: [
                if (icon != null) ...[Icon(icon, size: 18, color: c.accent), const SizedBox(width: 8)],
                Flexible(
                  child: Text(
                    title!,
                    overflow: TextOverflow.ellipsis,
                    style: Theme.of(context).textTheme.titleSmall?.copyWith(fontWeight: FontWeight.w700),
                  ),
                ),
                if (help != null) ...[const SizedBox(width: 6), HelpDot(message: help!)],
                if (trailing != null) ...[const Spacer(), trailing!] else const Spacer(),
              ],
            ),
            const SizedBox(height: 14),
          ],
          child,
        ],
      ),
    );
  }
}

/// Bolinha "?" com explicação ao passar o mouse ou tocar.
class HelpDot extends StatelessWidget {
  const HelpDot({super.key, required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Tooltip(
      message: message,
      triggerMode: TooltipTriggerMode.tap,
      showDuration: const Duration(seconds: 6),
      child: Container(
        width: 16,
        height: 16,
        alignment: Alignment.center,
        decoration: BoxDecoration(shape: BoxShape.circle, border: Border.all(color: c.textMuted)),
        child: Text('?', style: TextStyle(fontSize: 10, color: c.textMuted, fontWeight: FontWeight.w700)),
      ),
    );
  }
}

/// Distribui [children] em colunas iguais, quebrando quando falta largura.
class ResponsiveGrid extends StatelessWidget {
  const ResponsiveGrid({
    super.key,
    required this.children,
    this.minItemWidth = 280,
    this.spacing = 16,
    this.maxColumns = 6,
  });

  final List<Widget> children;
  final double minItemWidth;
  final double spacing;
  final int maxColumns;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth;
        var columns = ((width + spacing) / (minItemWidth + spacing)).floor();
        if (columns < 1) columns = 1;
        if (columns > maxColumns) columns = maxColumns;
        if (columns > children.length && children.isNotEmpty) columns = children.length;
        final itemWidth = (width - spacing * (columns - 1)) / columns;
        return Wrap(
          spacing: spacing,
          runSpacing: spacing,
          children: [for (final child in children) SizedBox(width: itemWidth, child: child)],
        );
      },
    );
  }
}

/// Duas colunas com proporção [flexes]; empilha em telas estreitas.
class SplitRow extends StatelessWidget {
  const SplitRow({super.key, required this.children, this.flexes, this.breakpoint = 900, this.spacing = 16});

  final List<Widget> children;
  final List<int>? flexes;
  final double breakpoint;
  final double spacing;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth < breakpoint) {
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              for (var i = 0; i < children.length; i++) ...[
                if (i > 0) SizedBox(height: spacing),
                children[i],
              ],
            ],
          );
        }
        return Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            for (var i = 0; i < children.length; i++) ...[
              if (i > 0) SizedBox(width: spacing),
              Expanded(flex: flexes != null && i < flexes!.length ? flexes![i] : 1, child: children[i]),
            ],
          ],
        );
      },
    );
  }
}
