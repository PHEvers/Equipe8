import 'dart:async';
import 'dart:convert';

import 'package:postgres/postgres.dart';

import 'doc_store.dart';

/// Guarda os documentos em uma tabela `docs (collection, id, data jsonb)`.
///
/// Uma única conexão, com as operações em fila. Para alto volume de escrita,
/// troque por um pool.
class PostgresDocStore implements DocStore {
  PostgresDocStore(this.url, {this.sslRequired = false});

  /// postgresql://usuario:senha@host:5432/banco
  final String url;
  final bool sslRequired;

  late Connection _conn;
  Future<void> _tail = Future<void>.value();

  Future<T> _run<T>(Future<T> Function() op) {
    final next = _tail.then((_) => op());
    _tail = next.then((_) {}, onError: (Object _) {});
    return next;
  }

  @override
  Future<void> init() async {
    final uri = Uri.parse(url);
    final userInfo = uri.userInfo.split(':');
    _conn = await Connection.open(
      Endpoint(
        host: uri.host,
        port: uri.hasPort ? uri.port : 5432,
        database: uri.path.replaceFirst('/', ''),
        username: userInfo.first.isEmpty ? null : Uri.decodeComponent(userInfo.first),
        password: userInfo.length > 1
            ? Uri.decodeComponent(userInfo.sublist(1).join(':'))
            : null,
      ),
      settings: ConnectionSettings(
        sslMode: sslRequired ? SslMode.require : SslMode.disable,
      ),
    );
    await _conn.execute(
      'CREATE TABLE IF NOT EXISTS docs ('
      'collection text NOT NULL, '
      'id text NOT NULL, '
      'data jsonb NOT NULL, '
      'updated_at timestamptz NOT NULL DEFAULT now(), '
      'PRIMARY KEY (collection, id))',
    );
  }

  @override
  Future<Map<String, Map<String, DocMap>>> loadAll() {
    return _run(() async {
      final rows = await _conn.execute('SELECT collection, id, data::text FROM docs');
      final result = <String, Map<String, DocMap>>{};
      for (final row in rows) {
        final collection = row[0]! as String;
        final id = row[1]! as String;
        final data = jsonDecode(row[2]! as String);
        if (data is Map) {
          result.putIfAbsent(collection, () => <String, DocMap>{})[id] =
              data.cast<String, Object?>();
        }
      }
      return result;
    });
  }

  @override
  Future<void> put(String collection, String id, DocMap doc) {
    return _run(() async {
      // "$3::text::jsonb": o parâmetro vai como texto e o Postgres converte.
      await _conn.execute(
        Sql.named(
          'INSERT INTO docs (collection, id, data) VALUES (@c, @i, @d::text::jsonb) '
          'ON CONFLICT (collection, id) DO UPDATE '
          'SET data = EXCLUDED.data, updated_at = now()',
        ),
        parameters: {'c': collection, 'i': id, 'd': jsonEncode(doc)},
      );
    });
  }

  @override
  Future<void> delete(String collection, String id) {
    return _run(() async {
      await _conn.execute(
        Sql.named('DELETE FROM docs WHERE collection = @c AND id = @i'),
        parameters: {'c': collection, 'i': id},
      );
    });
  }

  @override
  Future<void> close() async {
    await _tail;
    await _conn.close();
  }
}
