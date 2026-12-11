import 'dart:convert';

import '../util/clock.dart';
import '../util/ids.dart';
import 'package:crypto/crypto.dart';

/// Dados confiáveis de um token de acesso já validado.
class AccessClaims {
  AccessClaims({required this.userId, required this.sessionId, required this.role});

  final String userId;
  final String sessionId;
  final String role;
}

/// Token de acesso: JWT HS256 de vida curta (15 min por padrão).
///
/// Implementado com `package:crypto` para não depender de outra biblioteca.
/// O token só prova quem é a pessoa; a sessão e o perfil são conferidos no
/// banco a cada requisição, então logout e troca de perfil valem na hora.
class TokenService {
  TokenService({required this.secret, required this.ttl, Clock clock = const Clock()})
      : _clock = clock;

  final String secret;
  final Duration ttl;
  final Clock _clock;

  static const String _header = '{"alg":"HS256","typ":"JWT"}';

  String _sign(String input) =>
      base64UrlNoPad(Hmac(sha256, utf8.encode(secret)).convert(utf8.encode(input)).bytes);

  String issue({required String userId, required String sessionId, required String role}) {
    final now = _clock.now();
    final payload = jsonEncode({
      'sub': userId,
      'sid': sessionId,
      'role': role,
      'iat': now.millisecondsSinceEpoch ~/ 1000,
      'exp': now.add(ttl).millisecondsSinceEpoch ~/ 1000,
    });
    final unsigned =
        '${base64UrlNoPad(utf8.encode(_header))}.${base64UrlNoPad(utf8.encode(payload))}';
    return '$unsigned.${_sign(unsigned)}';
  }

  /// Devolve as claims se a assinatura e a validade estiverem corretas.
  AccessClaims? verify(String token) {
    final parts = token.split('.');
    if (parts.length != 3) return null;
    final unsigned = '${parts[0]}.${parts[1]}';
    if (!constantTimeEquals(_sign(unsigned), parts[2])) return null;
    try {
      final header = jsonDecode(utf8.decode(base64UrlDecodeLoose(parts[0])));
      if (header is! Map || header['alg'] != 'HS256') return null;
      final payload = jsonDecode(utf8.decode(base64UrlDecodeLoose(parts[1])));
      if (payload is! Map) return null;
      final exp = payload['exp'];
      if (exp is! num) return null;
      if (_clock.now().millisecondsSinceEpoch ~/ 1000 >= exp.toInt()) return null;
      final sub = payload['sub'];
      final sid = payload['sid'];
      if (sub is! String || sid is! String) return null;
      return AccessClaims(userId: sub, sessionId: sid, role: '${payload['role']}');
    } catch (_) {
      return null;
    }
  }

  /// Lê o payload de um JWT de terceiros SEM validar a assinatura. Só use para
  /// tokens recebidos diretamente do provedor, por HTTPS, no fluxo de código.
  static Map<String, Object?>? unsafePayload(String jwt) {
    final parts = jwt.split('.');
    if (parts.length < 2) return null;
    try {
      final decoded = jsonDecode(utf8.decode(base64UrlDecodeLoose(parts[1])));
      return decoded is Map ? decoded.cast<String, Object?>() : null;
    } catch (_) {
      return null;
    }
  }
}
