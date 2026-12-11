import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../context.dart';
import '../domain/users.dart';
import '../reports/report_service.dart';
import '../util/http.dart';

/// Relatório de iniciativas: grade, texto para copiar e exportação.
class ReportRoutes {
  ReportRoutes(this.ctx, this.reports);

  final ApiContext ctx;
  final ReportService reports;

  Router get router {
    final r = Router();
    r.get('/report', _grid);
    r.post('/report/export', _export);
    return r;
  }

  /// Download por link de uso único (aberto no navegador, sem cabeçalho de login).
  Router get downloadRouter {
    final r = Router();
    r.get('/<token>', _download);
    return r;
  }

  Response _grid(Request request) {
    final p = requireRead(request, Feature.initiatives);
    final filter = ReportFilter.fromMap(request.url.queryParameters);
    final data = reports.build(filter, visibleUnitIds(ctx.db, p.user));
    return jsonOk({
      'columns': [
        for (final c in reportColumns) {'key': c.key, 'label': c.label, 'type': c.type},
      ],
      'rows': data.rows,
      'total': data.rows.length,
      'totalHours': data.totalHours,
      'generatedAt': data.generatedAt.toUtc().toIso8601String(),
      'tsv': reports.toTsv(data),
    });
  }

  Future<Response> _export(Request request) async {
    final p = requireRead(request, Feature.initiatives);
    final body = await readJson(request);
    final format = body.optString('format', max: 10) ?? 'csv';
    if (format != 'csv' && format != 'pdf') {
      throw ApiError.unprocessable('Formato inválido. Use csv ou pdf.', 'invalid_format');
    }
    final filter = ReportFilter.fromMap(body);
    final visible = visibleUnitIds(ctx.db, p.user);
    final data = reports.build(filter, visible);
    final scope = visible.length == ctx.db.units.length && filter.unitIds == null
        ? 'todas as unidades'
        : '${(filter.unitIds ?? visible).length} unidade(s)';
    final stamp = data.generatedAt.toUtc().toIso8601String().substring(0, 10);
    final token = format == 'csv'
        ? reports.store(reports.csvBytes(data),
            filename: 'relatorio-iniciativas-$stamp.csv', contentType: 'text/csv; charset=utf-8')
        : reports.store(await reports.toPdf(data, scopeLabel: scope),
            filename: 'relatorio-iniciativas-$stamp.pdf', contentType: 'application/pdf');
    final base = ctx.config.apiUrl.endsWith('/')
        ? ctx.config.apiUrl.substring(0, ctx.config.apiUrl.length - 1)
        : ctx.config.apiUrl;
    return jsonOk({'url': '$base/v1/exports/$token', 'expiresInSeconds': 300});
  }

  Response _download(Request request, String token) {
    final file = reports.take(token);
    if (file == null) throw ApiError(410, 'export_expired', 'Este link expirou. Gere o relatório de novo.');
    return Response.ok(
      file.bytes,
      headers: {
        'content-type': file.contentType,
        'content-disposition': 'attachment; filename="${file.filename}"',
        'cache-control': 'no-store',
      },
    );
  }
}
