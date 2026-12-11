import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:crypto/crypto.dart';

import 'package:excel/excel.dart' as xl;

import '../util/clock.dart';
import '../util/field_cipher.dart';

/// Planilha Excel (.xlsx) com o cadastro de usuários, para o dono do Radar
/// ter uma cópia legível no Excel — com os dados pessoais CIFRADOS.
///
/// - `nome`, `email` e `telefone` guardam textos cifrados ([FieldCipher]);
/// - `email_indice` é um HMAC do e-mail (permite procurar sem decifrar);
/// - `senha_hash` é o hash bcrypt que já está no banco (irreversível; vazio
///   para quem só entra com Google/Apple/Microsoft).
///
/// Cada escrita grava um arquivo temporário e renomeia (atômico), e as
/// escritas no mesmo arquivo passam por uma fila (nunca duas ao mesmo tempo).
class UsersSpreadsheet {
  UsersSpreadsheet({required this.path, required FieldCipher cipher, Clock clock = const Clock()})
      : _cipher = cipher,
        _clock = clock;

  final String path;
  final FieldCipher _cipher;
  final Clock _clock;

  static const String sheetName = 'Usuarios';

  static const List<String> headers = [
    'id',
    'usuario',
    'nome',
    'email',
    'email_indice',
    'telefone',
    'senha_hash',
    'perfil',
    'provedores',
    'criado_em',
    'atualizado_em',
  ];

  /// Colunas cifradas com [FieldCipher].
  static const Set<String> encryptedColumns = {'nome', 'email', 'telefone'};

  /// Fila por arquivo (vale também para duas instâncias no mesmo caminho).
  static final Map<String, Future<void>> _queues = {};

  Future<T> _locked<T>(Future<T> Function() action) {
    final key = File(path).absolute.path.toLowerCase();
    final previous = _queues[key] ?? Future<void>.value();
    final result = previous.then((_) => action());
    final tail = result.then<void>((_) {}, onError: (Object _) {});
    _queues[key] = tail;
    unawaited(tail.whenComplete(() {
      if (identical(_queues[key], tail)) _queues.remove(key);
    }));
    return result;
  }

  bool get exists => File(path).existsSync();

  // ------------------------------------------------------------ API
  /// Cria ou atualiza a linha da pessoa. Não regrava o arquivo se nada
  /// mudou (logins e contadores não mexem na planilha).
  Future<void> upsert(Map<String, Object?> user) => _locked(() async {
        final rows = await _load();
        if (_merge(rows, user)) await _save(rows);
      });

  /// Tira a pessoa da planilha.
  Future<void> remove(String userId) => _locked(() async {
        final rows = await _load();
        final before = rows.length;
        rows.removeWhere((r) => r['id'] == userId);
        if (rows.length != before) await _save(rows);
      });

  /// Deixa a planilha igual à lista informada (usado ao iniciar a API):
  /// cria as linhas que faltam, atualiza as diferentes e remove as de quem
  /// não existe mais. Grava no máximo uma vez.
  Future<void> syncAll(Iterable<Map<String, Object?>> users) => _locked(() async {
        final rows = await _load();
        var changed = !File(path).existsSync();
        final ids = <String>{};
        for (final u in users) {
          final id = u['id'];
          if (id is! String || id.isEmpty) continue;
          ids.add(id);
          if (_merge(rows, u)) changed = true;
        }
        final before = rows.length;
        rows.removeWhere((r) => !ids.contains(r['id']));
        if (rows.length != before) changed = true;
        if (changed) await _save(rows);
      });

  /// Linhas com nome, e-mail e telefone decifrados (as outras colunas como
  /// estão no arquivo). Lança [FormatException] se a chave não for a certa.
  Future<List<Map<String, String>>> readDecrypted() => _locked(() async {
        final rows = await _load();
        return [
          for (final r in rows)
            {
              for (final h in headers)
                h: encryptedColumns.contains(h) ? _decryptCell(r[h] ?? '') : (r[h] ?? ''),
            },
        ];
      });

  /// Resumo (SHA-256) dos campos que vão para a planilha. Igual ao anterior
  /// = nada mudou e não é preciso nem abrir o arquivo.
  String fingerprint(Map<String, Object?> user) {
    final plain = _plainRow(user);
    return sha256.convert(utf8.encode(jsonEncode([for (final h in headers) plain[h] ?? '']))).toString();
  }

  /// Bytes do arquivo como está (cifrado), ou `null` se ainda não existe.
  Future<List<int>?> readBytes() => _locked(() async {
        final file = File(path);
        return await file.exists() ? await file.readAsBytes() : null;
      });

  // ------------------------------------------------------ internos
  String _decryptCell(String value) => value.isEmpty ? '' : _cipher.decrypt(value);

  /// Atualiza [rows] com os dados de [user]. Devolve `true` se algo mudou.
  bool _merge(List<Map<String, String>> rows, Map<String, Object?> user) {
    final id = user['id'];
    if (id is! String || id.isEmpty) return false;
    final plain = _plainRow(user);
    final index = rows.indexWhere((r) => r['id'] == id);
    if (index >= 0 && _same(rows[index], plain)) return false;

    final row = <String, String>{
      for (final h in headers)
        h: encryptedColumns.contains(h) ? _cipher.encrypt(plain[h] ?? '') : (plain[h] ?? ''),
    };
    row['email_indice'] = _cipher.blindIndex(plain['email'] ?? '');
    row['atualizado_em'] = _clock.now().toUtc().toIso8601String();
    if (index >= 0) {
      rows[index] = row;
    } else {
      rows.add(row);
    }
    return true;
  }

  Map<String, String> _plainRow(Map<String, Object?> user) {
    String s(String key) {
      final v = user[key];
      return v is String ? v : '';
    }

    final providers = user['providers'];
    final hash = user['passwordHash'];
    return {
      'id': s('id'),
      'usuario': s('username'),
      'nome': s('name'),
      'email': s('email').toLowerCase(),
      'telefone': s('phone'),
      'senha_hash': hash is String ? hash : '',
      'perfil': s('role'),
      'provedores': providers is Map ? (providers.keys.map((k) => '$k').toList()..sort()).join(',') : '',
      'criado_em': s('createdAt'),
    };
  }

  /// Compara a linha gravada com os dados atuais (decifrando o necessário).
  bool _same(Map<String, String> stored, Map<String, String> plain) {
    for (final entry in plain.entries) {
      final current = stored[entry.key] ?? '';
      if (encryptedColumns.contains(entry.key)) {
        try {
          if (_decryptCell(current) != entry.value) return false;
        } on FormatException {
          return false; // chave trocada ou célula estragada: regrava.
        }
      } else if (current != entry.value) {
        return false;
      }
    }
    return (stored['email_indice'] ?? '') == _cipher.blindIndex(plain['email'] ?? '');
  }

  Future<List<Map<String, String>>> _load() async {
    final file = File(path);
    if (!await file.exists()) return <Map<String, String>>[];
    final bytes = await file.readAsBytes();
    if (bytes.isEmpty) return <Map<String, String>>[];
    final book = xl.Excel.decodeBytes(bytes);
    final sheet = book.tables[sheetName];
    if (sheet == null) return <Map<String, String>>[];
    final table = sheet.rows;
    if (table.isEmpty) return <Map<String, String>>[];
    final header = [for (final c in table.first) _text(c)];
    final rows = <Map<String, String>>[];
    for (final line in table.skip(1)) {
      final row = <String, String>{};
      for (var i = 0; i < header.length && i < line.length; i++) {
        if (header[i].isNotEmpty) row[header[i]] = _text(line[i]);
      }
      if ((row['id'] ?? '').isNotEmpty) rows.add(row);
    }
    return rows;
  }

  static String _text(xl.Data? cell) {
    final v = cell?.value;
    if (v == null) return '';
    if (v is xl.TextCellValue) return v.value.toString();
    return v.toString();
  }

  Future<void> _save(List<Map<String, String>> rows) async {
    final book = xl.Excel.createExcel();
    final first = book.getDefaultSheet() ?? 'Sheet1';
    if (first != sheetName) book.rename(first, sheetName);
    book.setDefaultSheet(sheetName);
    final sheet = book[sheetName];
    sheet.appendRow([for (final h in headers) xl.TextCellValue(h)]);
    for (final r in rows) {
      sheet.appendRow([for (final h in headers) xl.TextCellValue(r[h] ?? '')]);
    }
    final bytes = book.encode();
    if (bytes == null) throw StateError('Não foi possível gerar a planilha.');

    final file = File(path);
    await file.parent.create(recursive: true);
    final tmp = File('$path.tmp');
    await tmp.writeAsBytes(bytes, flush: true);
    await tmp.rename(path);
  }
}
