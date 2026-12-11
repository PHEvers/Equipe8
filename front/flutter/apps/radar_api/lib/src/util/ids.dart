import 'dart:convert';
import 'dart:math';

import 'package:crypto/crypto.dart';

final Random _rng = Random.secure();

List<int> randomBytes(int n) => List<int>.generate(n, (_) => _rng.nextInt(256));

String randomHex(int bytes) =>
    randomBytes(bytes).map((b) => b.toRadixString(16).padLeft(2, '0')).join();

/// Identificador curto e aleatório, com prefixo opcional.
String newId([String prefix = '']) => '$prefix${randomHex(8)}';

/// Token opaco (URL-safe) com 256 bits.
String randomToken() => base64UrlEncode(randomBytes(32)).replaceAll('=', '');

/// Código numérico de 6 dígitos (100000–999999).
String randomCode6() => (100000 + _rng.nextInt(900000)).toString();

String sha256Hex(String value) => sha256.convert(utf8.encode(value)).toString();

String hmacSha256Hex(String secret, String message) =>
    Hmac(sha256, utf8.encode(secret)).convert(utf8.encode(message)).toString();

/// Comparação em tempo constante (evita vazar o ponto da diferença).
bool constantTimeEquals(String a, String b) {
  final x = utf8.encode(a);
  final y = utf8.encode(b);
  var diff = x.length ^ y.length;
  final n = x.length < y.length ? x.length : y.length;
  for (var i = 0; i < n; i++) {
    diff |= x[i] ^ y[i];
  }
  return diff == 0;
}

String base64UrlNoPad(List<int> bytes) =>
    base64UrlEncode(bytes).replaceAll('=', '');

List<int> base64UrlDecodeLoose(String value) =>
    base64Url.decode(base64Url.normalize(value));
