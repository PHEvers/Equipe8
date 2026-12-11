import 'package:bcrypt/bcrypt.dart';

/// Hash de senhas com bcrypt. É o único arquivo que usa o pacote `bcrypt`.
///
/// O bcrypt só considera os primeiros 72 bytes; a API recusa senhas maiores.
class PasswordHasher {
  static const int maxLength = 72;

  String? _dummy;

  String hash(String plain) => BCrypt.hashpw(plain, BCrypt.gensalt());

  bool verify(String plain, String hash) {
    try {
      return BCrypt.checkpw(plain, hash);
    } catch (_) {
      return false;
    }
  }

  /// Gasta o mesmo tempo de uma verificação real (login de usuário que não
  /// existe não deve responder mais rápido).
  void verifyDummy(String plain) {
    _dummy ??= hash('dummy-password-for-timing');
    verify(plain, _dummy!);
  }
}
