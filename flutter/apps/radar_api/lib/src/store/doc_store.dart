import 'dart:async';
import 'dart:convert';
import 'dart:io';

typedef DocMap = Map<String, Object?>;

/// Persistência de documentos JSON agrupados por coleção.
///
/// A API mantém tudo em memória ([Db]) e grava cada alteração aqui
/// (write-through). Para trocar de banco basta outra implementação.
abstract class DocStore {
  Future<void> init();

  /// Todas as coleções: nome → (id → documento).
  Future<Map<String, Map<String, DocMap>>> loadAll();

  Future<void> put(String collection, String id, DocMap doc);

  Future<void> delete(String collection, String id);

  Future<void> close();
}

/// Sem persistência. Usado em testes.
class MemoryDocStore implements DocStore {
  final Map<String, Map<String, DocMap>> _data = {};

  @override
  Future<void> init() async {}

  @override
  Future<Map<String, Map<String, DocMap>>> loadAll() async => _data;

  @override
  Future<void> put(String collection, String id, DocMap doc) async {
    _data.putIfAbsent(collection, () => <String, DocMap>{})[id] = doc;
  }

  @override
  Future<void> delete(String collection, String id) async {
    _data[collection]?.remove(id);
  }

  @override
  Future<void> close() async {}
}

/// Um único arquivo JSON, gravado de forma atômica (arquivo temporário +
/// renomear) e com pequeno atraso para juntar várias escritas seguidas.
class FileDocStore implements DocStore {
  FileDocStore(this.path, {this.debounce = const Duration(milliseconds: 300)});

  final String path;
  final Duration debounce;
  final Map<String, Map<String, DocMap>> _data = {};
  Timer? _timer;
  Future<void> _writing = Future<void>.value();

  @override
  Future<void> init() async {
    final file = File(path);
    await file.parent.create(recursive: true);
    if (!await file.exists()) return;
    final text = await file.readAsString();
    if (text.trim().isEmpty) return;
    final raw = jsonDecode(text);
    if (raw is! Map) throw StateError('Arquivo de dados inválido: $path');
    raw.forEach((collection, docs) {
      final bucket = <String, DocMap>{};
      if (docs is Map) {
        docs.forEach((id, doc) {
          if (doc is Map) bucket['$id'] = doc.cast<String, Object?>();
        });
      }
      _data['$collection'] = bucket;
    });
  }

  @override
  Future<Map<String, Map<String, DocMap>>> loadAll() async => _data;

  @override
  Future<void> put(String collection, String id, DocMap doc) async {
    _data.putIfAbsent(collection, () => <String, DocMap>{})[id] = doc;
    _schedule();
  }

  @override
  Future<void> delete(String collection, String id) async {
    _data[collection]?.remove(id);
    _schedule();
  }

  void _schedule() {
    _timer?.cancel();
    _timer = Timer(debounce, () {
      _writing = _writing.then((_) => _flush());
    });
  }

  Future<void> _flush() async {
    final tmp = File('$path.tmp');
    await tmp.writeAsString(jsonEncode(_data), flush: true);
    await tmp.rename(path);
  }

  @override
  Future<void> close() async {
    _timer?.cancel();
    await _writing;
    await _flush();
  }
}
