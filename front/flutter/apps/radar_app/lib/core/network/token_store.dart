import 'package:shared_preferences/shared_preferences.dart';

/// Onde os tokens da sessão ficam guardados.
///
/// Na web o navegador guarda em `localStorage`. Em apps de celular, troque
/// por uma implementação com `flutter_secure_storage` (Keychain/Keystore).
abstract class TokenStore {
  Future<String?> readRefresh();
  Future<String?> readAccess();
  Future<void> save({required String access, required String refresh});
  Future<void> clear();
}

class SharedPrefsTokenStore implements TokenStore {
  static const _accessKey = 'radar.access';
  static const _refreshKey = 'radar.refresh';

  Future<SharedPreferences> get _prefs => SharedPreferences.getInstance();

  @override
  Future<String?> readAccess() async => (await _prefs).getString(_accessKey);

  @override
  Future<String?> readRefresh() async => (await _prefs).getString(_refreshKey);

  @override
  Future<void> save({required String access, required String refresh}) async {
    final prefs = await _prefs;
    await prefs.setString(_accessKey, access);
    await prefs.setString(_refreshKey, refresh);
  }

  @override
  Future<void> clear() async {
    final prefs = await _prefs;
    await prefs.remove(_accessKey);
    await prefs.remove(_refreshKey);
  }
}

/// Em memória: usado nos testes.
class MemoryTokenStore implements TokenStore {
  String? _access;
  String? _refresh;

  @override
  Future<String?> readAccess() async => _access;

  @override
  Future<String?> readRefresh() async => _refresh;

  @override
  Future<void> save({required String access, required String refresh}) async {
    _access = access;
    _refresh = refresh;
  }

  @override
  Future<void> clear() async {
    _access = null;
    _refresh = null;
  }
}
