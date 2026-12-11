import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import '../auth/guard.dart';
import '../context.dart';
import '../util/http.dart';

/// Rotas só da diretoria (montadas em /v1/admin).
class AdminRoutes {
  AdminRoutes(this.ctx);

  final ApiContext ctx;

  Router get router {
    final r = Router();
    r.get('/admin/users.xlsx', _usersXlsx);
    return r;
  }

  /// Baixa a planilha de usuários como está no disco (dados pessoais
  /// cifrados). Para ler, use `dart run bin/users_xlsx.dart decrypt`.
  Future<Response> _usersXlsx(Request request) async {
    final p = principalOf(request);
    if (p.role != UserRole.diretoria) {
      throw ApiError.forbidden('Só a diretoria baixa a planilha de usuários.');
    }
    final sheet = ctx.usersSheet;
    if (sheet == null) {
      throw ApiError(404, 'users_xlsx_disabled', 'A planilha de usuários está desligada (USERS_XLSX_PATH=off).');
    }
    var bytes = await sheet.readBytes();
    if (bytes == null) {
      await sheet.syncAll(ctx.db.users.list());
      bytes = await sheet.readBytes();
    }
    if (bytes == null) throw ApiError.notFound('A planilha ainda não foi gerada.');
    return Response.ok(bytes, headers: {
      'content-type': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      'content-disposition': 'attachment; filename="usuarios.xlsx"',
      'content-length': '${bytes.length}',
      'cache-control': 'no-store',
    });
  }
}
