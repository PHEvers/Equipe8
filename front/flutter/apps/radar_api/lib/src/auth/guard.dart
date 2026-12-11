import 'package:radar_core/radar_core.dart';
import 'package:shelf/shelf.dart';

import '../util/http.dart';
import 'auth_service.dart';

const String _key = 'radar.principal';

/// Exige token de acesso válido e guarda quem é a pessoa na requisição.
Middleware requireAuth(AuthService auth) {
  return (Handler inner) {
    return (Request request) {
      final header = request.headers['authorization'];
      String? token;
      if (header != null && header.toLowerCase().startsWith('bearer ')) {
        token = header.substring(7).trim();
      }
      final principal = auth.authenticate(token);
      if (principal == null) {
        return jsonError(ApiError.unauthorized('Sua sessão expirou. Entre de novo.'));
      }
      return inner(request.change(context: {_key: principal}));
    };
  };
}

/// Quem fez a requisição (só dentro de rotas protegidas por [requireAuth]).
Principal principalOf(Request request) {
  final p = request.context[_key];
  if (p is! Principal) throw ApiError.unauthorized();
  return p;
}

/// Garante leitura da funcionalidade para o perfil da pessoa.
Principal requireRead(Request request, Feature feature) {
  final p = principalOf(request);
  if (!Permissions.canRead(p.role, feature)) throw ApiError.forbidden();
  return p;
}

/// Garante escrita (ou pedido) na funcionalidade.
Principal requireWrite(Request request, Feature feature) {
  final p = principalOf(request);
  if (!Permissions.canWrite(p.role, feature)) throw ApiError.forbidden();
  return p;
}
