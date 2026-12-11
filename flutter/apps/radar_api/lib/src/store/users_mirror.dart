import 'db.dart';
import 'users_xlsx.dart';

/// Liga a planilha de usuários ao banco: toda gravação ou remoção em
/// `users` é repetida no .xlsx. Falhas só vão para o log — a requisição
/// segue normalmente.
class UsersXlsxMirror {
  UsersXlsxMirror(this.sheet, {void Function(String)? log}) : _log = log ?? print;

  final UsersSpreadsheet sheet;
  final void Function(String) _log;
  final Map<String, String> _fingerprints = {};

  /// Sincroniza tudo uma vez (cria o arquivo se não existir) e passa a
  /// acompanhar as escritas.
  Future<void> attach(Db db) async {
    try {
      final created = !sheet.exists;
      final users = db.users.list();
      await sheet.syncAll(users);
      for (final u in users) {
        _fingerprints[u.id] = sheet.fingerprint(u);
      }
      if (created) _log('[planilha] ${sheet.path} criada com ${users.length} usuário(s).');
    } catch (e) {
      _log('[planilha] falha ao sincronizar ${sheet.path}: $e');
    }
    db.listen('users', _onWrite);
  }

  Future<void> _onWrite(String id, DocMap? doc) async {
    try {
      if (doc == null) {
        _fingerprints.remove(id);
        await sheet.remove(id);
        return;
      }
      final fp = sheet.fingerprint(doc);
      if (_fingerprints[id] == fp) return;
      await sheet.upsert(doc);
      _fingerprints[id] = fp;
    } catch (e) {
      _log('[planilha] falha ao gravar o usuário $id: $e');
    }
  }
}
