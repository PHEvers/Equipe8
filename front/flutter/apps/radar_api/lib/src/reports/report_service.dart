import 'dart:convert';
import 'dart:typed_data';

import 'package:pdf/pdf.dart';
import 'package:pdf/widgets.dart' as pw;
import 'package:radar_core/radar_core.dart';

import '../domain/metrics.dart';
import '../store/db.dart';
import '../util/clock.dart';
import '../util/ids.dart';

class ReportColumn {
  const ReportColumn(this.key, this.label, this.type);

  final String key;
  final String label;

  /// text | number | date
  final String type;
}

const List<ReportColumn> reportColumns = [
  ReportColumn('unit', 'Unidade', 'text'),
  ReportColumn('initiative', 'Iniciativa', 'text'),
  ReportColumn('goal', 'Objetivo', 'text'),
  ReportColumn('status', 'Situação', 'text'),
  ReportColumn('progress', 'Progresso (%)', 'number'),
  ReportColumn('deliveries', 'Entregas', 'number'),
  ReportColumn('hours', 'Horas', 'number'),
  ReportColumn('due', 'Prazo', 'date'),
];

/// Filtros do relatório de iniciativas.
class ReportFilter {
  ReportFilter({
    this.unitIds,
    this.statuses = const {},
    this.goalId,
    this.groupBy = 'unit',
    this.text = '',
  });

  final Set<String>? unitIds;
  final Set<String> statuses;
  final String? goalId;
  final String groupBy;
  final String text;

  factory ReportFilter.fromMap(Map<String, Object?> m) {
    Set<String> set(Object? v) {
      if (v is List) return {for (final e in v) if (e is String && e.isNotEmpty) e};
      if (v is String && v.isNotEmpty) return v.split(',').map((e) => e.trim()).where((e) => e.isNotEmpty).toSet();
      return <String>{};
    }

    final units = set(m['units']);
    final group = m['groupBy'];
    return ReportFilter(
      unitIds: units.isEmpty ? null : units,
      statuses: set(m['status']),
      goalId: m['goal'] is String && (m['goal'] as String).isNotEmpty ? m['goal'] as String : null,
      groupBy: group is String && const {'unit', 'goal', 'status'}.contains(group) ? group : 'unit',
      text: m['q'] is String ? (m['q'] as String).trim().toLowerCase() : '',
    );
  }
}

class ReportData {
  ReportData(this.rows, this.generatedAt);

  final List<Map<String, Object?>> rows;
  final DateTime generatedAt;

  int get totalHours => rows.fold<int>(0, (a, r) => a + (r['hours']! as int));
}

String brDate(String? iso) {
  final d = parseIso(iso);
  if (d == null) return '';
  String two(int n) => n.toString().padLeft(2, '0');
  return '${two(d.day)}/${two(d.month)}/${d.year}';
}

class ReportService {
  ReportService({required this.db, this.clock = const Clock()});

  final Db db;
  final Clock clock;
  final Map<String, _Export> _exports = {};

  ReportData build(ReportFilter f, Set<String> visibleUnits) {
    final scope = f.unitIds == null ? visibleUnits : f.unitIds!.intersection(visibleUnits);
    var items = initiativesIn(db, scope);
    if (f.statuses.isNotEmpty) items = items.where((i) => f.statuses.contains(i.str('status'))).toList();
    if (f.goalId != null) {
      items = items.where((i) => (i.strOrNull('goalId') ?? 'none') == f.goalId).toList();
    }
    if (f.text.isNotEmpty) {
      items = items.where((i) => i.str('name').toLowerCase().contains(f.text)).toList();
    }
    final rows = <Map<String, Object?>>[
      for (final i in items)
        {
          'id': i.id,
          'unit': db.units.byId(i.strOrNull('unitId'))?.str('name') ?? '',
          'initiative': i.str('name'),
          'goal': db.goals.byId(i.strOrNull('goalId'))?.str('name'),
          'status': InitiativeStatus.parse(i.strOrNull('status')).label,
          'statusWire': i.str('status'),
          'progress': i.integer('progress'),
          'deliveries': i.integer('deliveries'),
          'hours': i.integer('hours'),
          'due': i.str('dueDate'),
        },
    ];
    String key(Map<String, Object?> r) {
      switch (f.groupBy) {
        case 'goal':
          return '${r['goal'] ?? '~'}';
        case 'status':
          return '${r['status']}';
        default:
          return '${r['unit']}';
      }
    }

    rows.sort((a, b) {
      final c = key(a).compareTo(key(b));
      return c != 0 ? c : (b['deliveries']! as int).compareTo(a['deliveries']! as int);
    });
    return ReportData(rows, clock.now());
  }

  // ------------------------------------------------------------- formatos
  String _cell(ReportColumn c, Map<String, Object?> r) {
    final v = r[c.key];
    if (c.type == 'date') return brDate(v as String?);
    return v == null ? '' : '$v';
  }

  /// CSV com `;` e BOM: abre direto no Excel em português.
  String toCsv(ReportData data) {
    String esc(String s) {
      final safe = RegExp(r'^[=+\-@]').hasMatch(s) ? "'$s" : s;
      return safe.contains(RegExp(r'[;"\n\r]')) ? '"${safe.replaceAll('"', '""')}"' : safe;
    }

    final b = StringBuffer('﻿');
    b.writeln(reportColumns.map((c) => esc(c.label)).join(';'));
    for (final r in data.rows) {
      b.writeln(reportColumns.map((c) => esc(_cell(c, r))).join(';'));
    }
    return b.toString();
  }

  /// Texto separado por tabulação (para colar no Excel).
  String toTsv(ReportData data) {
    final b = StringBuffer();
    b.writeln(reportColumns.map((c) => c.label).join('\t'));
    for (final r in data.rows) {
      b.writeln(reportColumns.map((c) => _cell(c, r).replaceAll(RegExp(r'[\t\n\r]'), ' ')).join('\t'));
    }
    return b.toString();
  }

  Future<Uint8List> toPdf(ReportData data, {required String scopeLabel}) async {
    final doc = pw.Document();
    final headerStyle = pw.TextStyle(fontSize: 8, fontWeight: pw.FontWeight.bold);
    const cellStyle = pw.TextStyle(fontSize: 8);
    pw.Widget cell(String t, {bool header = false}) => pw.Padding(
          padding: const pw.EdgeInsets.symmetric(horizontal: 4, vertical: 3),
          child: pw.Text(t, style: header ? headerStyle : cellStyle),
        );
    final generated = brDate(isoUtc(data.generatedAt));
    doc.addPage(
      pw.MultiPage(
        pageFormat: PdfPageFormat.a4.landscape,
        margin: const pw.EdgeInsets.all(28),
        build: (pw.Context context) => <pw.Widget>[
          pw.Text('Relatorio de iniciativas', style: pw.TextStyle(fontSize: 16, fontWeight: pw.FontWeight.bold)),
          pw.SizedBox(height: 4),
          pw.Text('$scopeLabel - gerado em $generated - ${data.rows.length} linhas', style: const pw.TextStyle(fontSize: 9)),
          pw.SizedBox(height: 10),
          pw.Table(
            border: pw.TableBorder.all(color: PdfColors.grey500, width: 0.4),
            columnWidths: const {
              0: pw.FlexColumnWidth(1.2),
              1: pw.FlexColumnWidth(2.6),
              2: pw.FlexColumnWidth(2),
              3: pw.FlexColumnWidth(1.2),
              4: pw.FlexColumnWidth(1),
              5: pw.FlexColumnWidth(1),
              6: pw.FlexColumnWidth(0.9),
              7: pw.FlexColumnWidth(1.1),
            },
            children: [
              pw.TableRow(
                decoration: const pw.BoxDecoration(color: PdfColors.grey300),
                children: [for (final c in reportColumns) cell(c.label, header: true)],
              ),
              for (final r in data.rows)
                pw.TableRow(children: [for (final c in reportColumns) cell(_cell(c, r))]),
            ],
          ),
          pw.SizedBox(height: 8),
          pw.Text('Total de horas: ${data.totalHours}', style: headerStyle),
        ],
      ),
    );
    return Uint8List.fromList(await doc.save());
  }

  // ------------------------------------------------ links de download
  /// Guarda o arquivo por 5 minutos e devolve um código de uso único.
  String store(Uint8List bytes, {required String filename, required String contentType}) {
    final now = clock.now();
    _exports.removeWhere((_, e) => e.expires.isBefore(now));
    final token = randomToken();
    _exports[token] = _Export(bytes, filename, contentType, now.add(const Duration(minutes: 5)));
    return token;
  }

  /// Entrega e apaga (só funciona uma vez).
  ExportFile? take(String token) {
    final e = _exports.remove(token);
    if (e == null || e.expires.isBefore(clock.now())) return null;
    return ExportFile(e.bytes, e.filename, e.contentType);
  }

  Uint8List csvBytes(ReportData data) => Uint8List.fromList(utf8.encode(toCsv(data)));
}

class ExportFile {
  ExportFile(this.bytes, this.filename, this.contentType);

  final Uint8List bytes;
  final String filename;
  final String contentType;
}

class _Export {
  _Export(this.bytes, this.filename, this.contentType, this.expires);

  final Uint8List bytes;
  final String filename;
  final String contentType;
  final DateTime expires;
}
