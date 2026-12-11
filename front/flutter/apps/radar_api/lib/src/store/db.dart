import 'doc_store.dart';

export 'doc_store.dart' show DocMap;

/// Acesso tipado aos campos de um documento JSON.
extension Doc on DocMap {
  String str(String key, [String fallback = '']) {
    final v = this[key];
    return v is String ? v : fallback;
  }

  String? strOrNull(String key) {
    final v = this[key];
    return v is String ? v : null;
  }

  int integer(String key, [int fallback = 0]) {
    final v = this[key];
    return v is num ? v.toInt() : fallback;
  }

  double number(String key, [double fallback = 0]) {
    final v = this[key];
    return v is num ? v.toDouble() : fallback;
  }

  bool flag(String key, [bool fallback = false]) {
    final v = this[key];
    return v is bool ? v : fallback;
  }

  List<String> strings(String key) {
    final v = this[key];
    if (v is! List) return <String>[];
    return [for (final e in v) if (e is String) e];
  }

  List<int> ints(String key) {
    final v = this[key];
    if (v is! List) return <int>[];
    return [for (final e in v) if (e is num) e.toInt()];
  }

  List<DocMap> docs(String key) {
    final v = this[key];
    if (v is! List) return <DocMap>[];
    return [for (final e in v) if (e is Map) e.cast<String, Object?>()];
  }

  /// Subdocumento. Se não existir, cria e guarda (para poder alterar).
  DocMap sub(String key) {
    final v = this[key];
    if (v is Map) return v.cast<String, Object?>();
    final created = <String, Object?>{};
    this[key] = created;
    return created;
  }

  String get id => str('id');
}

/// Avisado depois de cada escrita numa coleção. [doc] é `null` na remoção.
typedef DocListener = Future<void> Function(String id, DocMap? doc);

/// Cache em memória sobre um [DocStore]. Leituras são instantâneas; cada
/// escrita vai para a memória e para o armazenamento.
class Db {
  Db(this.store);

  final DocStore store;
  final Map<String, Map<String, DocMap>> _cache = {};
  final Map<String, List<DocListener>> _listeners = {};

  /// Registra [listener] para as escritas em [collection] (ex.: manter a
  /// planilha de usuários em dia). Erros do ouvinte não derrubam a escrita.
  void listen(String collection, DocListener listener) =>
      _listeners.putIfAbsent(collection, () => <DocListener>[]).add(listener);

  Future<void> _notify(String collection, String id, DocMap? doc) async {
    final list = _listeners[collection];
    if (list == null) return;
    for (final l in List<DocListener>.of(list)) {
      try {
        await l(id, doc);
      } catch (_) {
        // O ouvinte registra o próprio erro; a gravação principal já foi feita.
      }
    }
  }

  Future<void> init() async {
    await store.init();
    final loaded = await store.loadAll();
    _cache
      ..clear()
      ..addAll(loaded);
  }

  Future<void> close() => store.close();

  Collection col(String name) => Collection._(this, name);

  late final Collection users = col('users');
  late final Collection sessions = col('sessions');
  late final Collection resetCodes = col('resetCodes');
  late final Collection resetTokens = col('resetTokens');
  late final Collection invites = col('invites');
  late final Collection oauthCodes = col('oauthCodes');
  late final Collection units = col('units');
  late final Collection goals = col('goals');
  late final Collection initiatives = col('initiatives');
  late final Collection deliveries = col('deliveries');
  late final Collection overlaps = col('overlaps');
  late final Collection projects = col('projects');
  late final Collection tasks = col('tasks');
  late final Collection changes = col('changes');
  late final Collection acceptances = col('acceptances');
  late final Collection priorityRequests = col('priorityRequests');
  late final Collection backlog = col('backlog');
  late final Collection sources = col('sources');
  late final Collection notifications = col('notifications');
  late final Collection settings = col('settings');
  late final Collection activity = col('activity');

  Map<String, DocMap> _bucket(String name) =>
      _cache.putIfAbsent(name, () => <String, DocMap>{});
}

class Collection {
  Collection._(this._db, this.name);

  final Db _db;
  final String name;

  Iterable<DocMap> get all => _db._bucket(name).values;

  List<DocMap> list() => all.toList();

  int get length => _db._bucket(name).length;

  bool get isEmpty => _db._bucket(name).isEmpty;

  DocMap? byId(String? id) => id == null ? null : _db._bucket(name)[id];

  DocMap? firstWhere(bool Function(DocMap) test) {
    for (final d in all) {
      if (test(d)) return d;
    }
    return null;
  }

  List<DocMap> where(bool Function(DocMap) test) => all.where(test).toList();

  /// Cria ou substitui o documento (a chave é o campo `id`).
  Future<void> put(DocMap doc) async {
    final id = doc['id'];
    if (id is! String || id.isEmpty) {
      throw ArgumentError('Documento sem id em "$name".');
    }
    _db._bucket(name)[id] = doc;
    await _db.store.put(name, id, doc);
    await _db._notify(name, id, doc);
  }

  Future<void> remove(String id) async {
    _db._bucket(name).remove(id);
    await _db.store.delete(name, id);
    await _db._notify(name, id, null);
  }
}
