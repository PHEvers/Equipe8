import 'dart:math' as math;

import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';

class TableColumn {
  const TableColumn(this.label, {this.flex = 1, this.right = false, this.highlight = false});

  final String label;
  final int flex;
  final bool right;

  /// Coluna ordenada (fundo levemente destacado no cabeçalho).
  final bool highlight;
}

/// Tabela simples com cabeçalho, linhas clicáveis e rodapé opcional.
/// Em telas estreitas ganha rolagem horizontal.
class RadarTable extends StatelessWidget {
  const RadarTable({
    super.key,
    required this.columns,
    required this.rows,
    this.onRowTap,
    this.minWidth = 720,
    this.footer,
    this.emptyMessage = 'Nada por aqui.',
  });

  final List<TableColumn> columns;

  /// Uma lista de células por linha, na ordem das colunas.
  final List<List<Widget>> rows;
  final void Function(int index)? onRowTap;
  final double minWidth;
  final List<Widget>? footer;
  final String emptyMessage;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    Widget line(List<Widget> cells, {bool header = false, int? index, bool footerRow = false}) {
      final row = Row(
        children: [
          for (var i = 0; i < columns.length; i++)
            Expanded(
              flex: columns[i].flex,
              child: Padding(
                padding: const EdgeInsets.symmetric(horizontal: 8),
                child: Align(
                  alignment: columns[i].right ? Alignment.centerRight : Alignment.centerLeft,
                  child: i < cells.length ? cells[i] : const SizedBox.shrink(),
                ),
              ),
            ),
        ],
      );
      final padded = Padding(padding: EdgeInsets.symmetric(vertical: header ? 8 : 10), child: row);
      final decorated = DecoratedBox(
        decoration: BoxDecoration(
          color: footerRow ? c.surfaceRaised : null,
          border: Border(bottom: BorderSide(color: c.border)),
        ),
        child: padded,
      );
      if (index != null && onRowTap != null) {
        return InkWell(onTap: () => onRowTap!(index), child: decorated);
      }
      return decorated;
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final width = math.max(minWidth, constraints.maxWidth.isFinite ? constraints.maxWidth : minWidth);
        return SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: SizedBox(
            width: width,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                line(
                  [
                    for (final col in columns)
                      Text(
                        col.label.toUpperCase(),
                        style: TextStyle(fontSize: 11, fontWeight: FontWeight.w700, color: c.textMuted, letterSpacing: 0.4),
                      ),
                  ],
                  header: true,
                ),
                if (rows.isEmpty)
                  Padding(
                    padding: const EdgeInsets.all(24),
                    child: Center(child: Text(emptyMessage, style: TextStyle(color: c.textMuted))),
                  ),
                for (var i = 0; i < rows.length; i++) line(rows[i], index: i),
                if (footer != null) line(footer!, footerRow: true),
              ],
            ),
          ),
        );
      },
    );
  }
}
