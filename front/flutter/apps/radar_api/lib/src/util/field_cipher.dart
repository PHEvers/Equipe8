import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:crypto/crypto.dart' as crypto;
import 'package:pointycastle/export.dart';

/// Criptografia de campos (AES-256-GCM) para dados pessoais guardados fora
/// do banco — por exemplo, na planilha de usuários.
///
/// Formato do texto cifrado: `v1:<nonce base64url>:<cifrado+tag base64url>`.
/// Cada chamada de [encrypt] usa um nonce aleatório de 12 bytes, então o
/// mesmo valor cifrado duas vezes gera textos diferentes. Para procurar por
/// e-mail sem decifrar, use [blindIndex] (HMAC determinístico).
class FieldCipher {
  FieldCipher(List<int> key) : _key = Uint8List.fromList(key) {
    if (key.length != 32) {
      throw ArgumentError('A chave precisa ter exatamente 32 bytes (AES-256).');
    }
    // Chave separada para o índice cego: nunca reutilizar a chave do AES.
    _indexKey = crypto.Hmac(crypto.sha256, _key).convert(utf8.encode('blind-index')).bytes;
  }

  static const String _version = 'v1';
  static const int _nonceLength = 12;
  static const int _tagBits = 128;

  final Uint8List _key;
  late final List<int> _indexKey;
  static final Random _rng = Random.secure();

  GCMBlockCipher _gcm(bool forEncryption, Uint8List nonce) {
    return GCMBlockCipher(AESEngine())
      ..init(forEncryption, AEADParameters(KeyParameter(_key), _tagBits, nonce, Uint8List(0)));
  }

  String encrypt(String plain) {
    final nonce = Uint8List.fromList(List<int>.generate(_nonceLength, (_) => _rng.nextInt(256)));
    final sealed = _gcm(true, nonce).process(Uint8List.fromList(utf8.encode(plain)));
    return '$_version:${_b64(nonce)}:${_b64(sealed)}';
  }

  /// Decifra um texto gerado por [encrypt]. Lança [FormatException] se o
  /// texto foi alterado, está malformado ou a chave é outra.
  String decrypt(String token) {
    final parts = token.split(':');
    if (parts.length != 3 || parts[0] != _version) {
      throw const FormatException('Texto cifrado em formato desconhecido.');
    }
    final Uint8List nonce;
    final Uint8List sealed;
    try {
      nonce = _unb64(parts[1]);
      sealed = _unb64(parts[2]);
    } on FormatException {
      throw const FormatException('Texto cifrado malformado.');
    }
    if (nonce.length != _nonceLength || sealed.length < _tagBits ~/ 8) {
      throw const FormatException('Texto cifrado malformado.');
    }
    try {
      final plain = _gcm(false, nonce).process(sealed);
      return utf8.decode(plain);
    } catch (_) {
      throw const FormatException('Não foi possível decifrar (texto alterado ou chave errada).');
    }
  }

  /// HMAC-SHA256 (hex) do valor em minúsculas e sem espaços nas pontas.
  /// Serve para localizar um registro (ex.: por e-mail) sem decifrar nada.
  String blindIndex(String value) => crypto.Hmac(crypto.sha256, _indexKey)
      .convert(utf8.encode(value.trim().toLowerCase()))
      .toString();

  static String _b64(List<int> bytes) => base64UrlEncode(bytes).replaceAll('=', '');

  static Uint8List _unb64(String value) => base64Url.decode(base64Url.normalize(value));
}
