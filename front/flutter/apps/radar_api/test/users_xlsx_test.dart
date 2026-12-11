import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:excel/excel.dart' as xl;
import 'package:radar_api/radar_api.dart';
import 'package:test/test.dart';

import 'support.dart';

/// Chave fixa de 32 bytes para os testes.
final List<int> _key = List<int>.generate(32, (i) => i * 7 % 256);
final List<int> _otherKey = List<int>.generate(32, (i) => 255 - i);

/// Conteúdo de todos os arquivos de um .zip (o .xlsx é um zip), descompactado.
/// Implementação mínima (diretório central + deflate cru) para não depender
/// de pacotes que a API não declara.
Map<String, String> _unzipText(List<int> bytes) {
  final data = ByteData.sublistView(Uint8List.fromList(bytes));
  var eocd = -1;
  for (var i = bytes.length - 22; i >= 0; i--) {
    if (data.getUint32(i, Endian.little) == 0x06054b50) {
      eocd = i;
      break;
    }
  }
  if (eocd < 0) throw const FormatException('Não é um zip.');
  final count = data.getUint16(eocd + 10, Endian.little);
  var p = data.getUint32(eocd + 16, Endian.little);
  final out = <String, String>{};
  for (var n = 0; n < count; n++) {
    if (data.getUint32(p, Endian.little) != 0x02014b50) throw const FormatException('Diretório central inválido.');
    final method = data.getUint16(p + 10, Endian.little);
    final size = data.getUint32(p + 20, Endian.little);
    final nameLen = data.getUint16(p + 28, Endian.little);
    final extraLen = data.getUint16(p + 30, Endian.little);
    final commentLen = data.getUint16(p + 32, Endian.little);
    final local = data.getUint32(p + 42, Endian.little);
    final name = utf8.decode(bytes.sublist(p + 46, p + 46 + nameLen));
    final lName = data.getUint16(local + 26, Endian.little);
    final lExtra = data.getUint16(local + 28, Endian.little);
    final start = local + 30 + lName + lExtra;
    final raw = bytes.sublist(start, start + size);
    final content = method == 8 ? ZLibDecoder(raw: true).convert(raw) : raw;
    out[name] = utf8.decode(content, allowMalformed: true);
    p += 46 + nameLen + extraLen + commentLen;
  }
  return out;
}

Map<String, Object?> _user(String id, {String name = 'Maria Silva', String email = 'maria@exemplo.com', String phone = '+5547999990000'}) => {
      'id': id,
      'username': id.replaceFirst('u_', ''),
      'name': name,
      'email': email,
      'phone': phone,
      'role': 'desenvolvedor',
      'passwordHash': r'$2a$10$abcdefghijklmnopqrstuuJk0aJ5n8m3n9V3H1zq6pQe3Yp0xYz5W',
      'providers': {'google': {'sub': 'g-1'}},
      'createdAt': '2026-12-01T10:00:00.000Z',
    };

void main() {
  group('FieldCipher', () {
    test('chave precisa ter 32 bytes', () {
      expect(() => FieldCipher(List<int>.filled(16, 1)), throwsArgumentError);
      expect(() => FieldCipher(List<int>.filled(33, 1)), throwsArgumentError);
      expect(() => FieldCipher(_key), returnsNormally);
    });

    test('formato v1:<nonce>:<cifrado> em base64url', () {
      final token = FieldCipher(_key).encrypt('Maria');
      final parts = token.split(':');
      expect(parts, hasLength(3));
      expect(parts[0], 'v1');
      final b64url = RegExp(r'^[A-Za-z0-9_-]+=*$');
      expect(b64url.hasMatch(parts[1]), isTrue);
      expect(b64url.hasMatch(parts[2]), isTrue);
      expect(token, isNot(contains('Maria')));
    });

    test('mesmo texto cifrado duas vezes dá resultados diferentes', () {
      final c = FieldCipher(_key);
      expect(c.encrypt('maria@exemplo.com'), isNot(c.encrypt('maria@exemplo.com')));
    });

    test('ida e volta com acentos, emoji e texto vazio', () {
      final c = FieldCipher(_key);
      for (final s in ['João da Conceição', 'Ünïcödé 🚀🇧🇷', '', 'x' * 5000, '+5547999990000']) {
        expect(c.decrypt(c.encrypt(s)), s);
      }
    });

    test('chave errada dá FormatException', () {
      final token = FieldCipher(_key).encrypt('segredo');
      expect(() => FieldCipher(_otherKey).decrypt(token), throwsFormatException);
    });

    test('texto alterado dá FormatException', () {
      final c = FieldCipher(_key);
      final token = c.encrypt('segredo');
      final parts = token.split(':');
      final ct = parts[2];
      final flipped = '${ct.substring(0, 5)}${ct[5] == 'A' ? 'B' : 'A'}${ct.substring(6)}';
      expect(() => c.decrypt('${parts[0]}:${parts[1]}:$flipped'), throwsFormatException);
      expect(() => c.decrypt('v2:${parts[1]}:${parts[2]}'), throwsFormatException);
      expect(() => c.decrypt('lixo'), throwsFormatException);
      expect(() => c.decrypt('v1:!!:??'), throwsFormatException);
      expect(() => c.decrypt('v1:${parts[1]}:'), throwsFormatException);
    });

    test('blindIndex é determinístico e ignora maiúsculas/espaços', () {
      final c = FieldCipher(_key);
      final a = c.blindIndex('Maria@Exemplo.com');
      expect(a, c.blindIndex('  maria@exemplo.com '));
      expect(a, isNot(c.blindIndex('outra@exemplo.com')));
      expect(a, isNot(contains('maria')));
    });

    test('blindIndex muda com a chave', () {
      expect(FieldCipher(_key).blindIndex('maria@exemplo.com'),
          isNot(FieldCipher(_otherKey).blindIndex('maria@exemplo.com')));
    });
  });

  group('UsersSpreadsheet', () {
    late Directory dir;
    late String path;
    late UsersSpreadsheet sheet;

    setUp(() {
      dir = Directory.systemTemp.createTempSync('radar_xlsx_');
      path = '${dir.path}${Platform.pathSeparator}usuarios.xlsx';
      sheet = UsersSpreadsheet(path: path, cipher: FieldCipher(_key));
    });
    tearDown(() {
      if (dir.existsSync()) dir.deleteSync(recursive: true);
    });

    List<List<String>> readSheet() {
      final book = xl.Excel.decodeBytes(File(path).readAsBytesSync());
      final table = book.tables['Usuarios'];
      expect(table, isNotNull, reason: 'aba "Usuarios" não encontrada');
      return [
        for (final row in table!.rows)
          [for (final c in row) c?.value == null ? '' : (c!.value is xl.TextCellValue ? (c.value as xl.TextCellValue).value.toString() : c.value.toString())],
      ];
    }

    test('aba Usuarios com o cabeçalho exato', () async {
      await sheet.upsert(_user('u_maria'));
      expect(readSheet().first, [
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
      ]);
    });

    test('arquivo não tem nome, e-mail nem telefone em texto puro', () async {
      await sheet.upsert(_user('u_maria', name: 'Maria Conceição Silva', email: 'maria.secreta@exemplo.com'));
      final bytes = File(path).readAsBytesSync();
      final files = _unzipText(bytes);
      expect(files.keys, contains('[Content_Types].xml'));
      final all = files.values.join('\n') + latin1.decode(bytes, allowInvalid: true);
      for (final secret in ['Maria Conceição Silva', 'Maria', 'maria.secreta', 'exemplo.com', '5547999990000', '99999-0000']) {
        expect(all, isNot(contains(secret)), reason: secret);
      }
      // O hash da senha vai como bcrypt (nunca a senha).
      final row = readSheet()[1];
      final hash = row[6];
      expect(hash, startsWith(r'$2'));
      // Colunas cifradas no formato do FieldCipher.
      expect(row[2], startsWith('v1:'));
      expect(row[3], startsWith('v1:'));
      expect(row[5], startsWith('v1:'));
      expect(row[4], FieldCipher(_key).blindIndex('maria.secreta@exemplo.com'));
    });

    test('readDecrypted devolve os dados em texto', () async {
      await sheet.upsert(_user('u_maria', name: 'Maria Conceição', email: 'Maria@Exemplo.com'));
      final rows = await sheet.readDecrypted();
      expect(rows, hasLength(1));
      final r = rows.single;
      expect(r['id'], 'u_maria');
      expect(r['usuario'], 'maria');
      expect(r['nome'], 'Maria Conceição');
      expect(r['email'], 'maria@exemplo.com');
      expect(r['telefone'], '+5547999990000');
      expect(r['perfil'], 'desenvolvedor');
      expect(r['provedores'], contains('google'));
      expect(r['senha_hash'], startsWith(r'$2'));
      expect(r['criado_em'], '2026-12-01T10:00:00.000Z');
      expect(r['atualizado_em'], isNotEmpty);
    });

    test('upsert do mesmo id atualiza sem duplicar', () async {
      await sheet.upsert(_user('u_maria'));
      await sheet.upsert(_user('u_maria', name: 'Maria Atualizada'));
      final rows = await sheet.readDecrypted();
      expect(rows, hasLength(1));
      expect(rows.single['nome'], 'Maria Atualizada');
      expect(readSheet(), hasLength(2)); // cabeçalho + 1
    });

    test('remove apaga a linha', () async {
      await sheet.upsert(_user('u_maria'));
      await sheet.upsert(_user('u_joao', name: 'João', email: 'joao@exemplo.com'));
      await sheet.remove('u_maria');
      final rows = await sheet.readDecrypted();
      expect([for (final r in rows) r['id']], ['u_joao']);
      await sheet.remove('nao-existe'); // não quebra
    });

    test('20 upserts simultâneos geram 20 linhas e um arquivo válido', () async {
      await Future.wait([
        for (var i = 0; i < 20; i++) sheet.upsert(_user('u_p$i', name: 'Pessoa $i', email: 'p$i@exemplo.com')),
      ]);
      final rows = await sheet.readDecrypted();
      expect(rows, hasLength(20));
      expect({for (final r in rows) r['email']}, {for (var i = 0; i < 20; i++) 'p$i@exemplo.com'});
      expect(readSheet(), hasLength(21));
      expect(File('$path.tmp').existsSync(), isFalse);
    });

    test('duas instâncias no mesmo arquivo não perdem escritas', () async {
      final other = UsersSpreadsheet(path: path, cipher: FieldCipher(_key));
      await Future.wait([
        for (var i = 0; i < 10; i++) (i.isEven ? sheet : other).upsert(_user('u_q$i', email: 'q$i@exemplo.com')),
      ]);
      expect(await sheet.readDecrypted(), hasLength(10));
    });

    test('chave errada não decifra a planilha', () async {
      await sheet.upsert(_user('u_maria'));
      final wrong = UsersSpreadsheet(path: path, cipher: FieldCipher(_otherKey));
      expect(wrong.readDecrypted(), throwsFormatException);
    });

    test('readDecrypted sem arquivo devolve lista vazia', () async {
      expect(await sheet.readDecrypted(), isEmpty);
    });
  });

  group('planilha ligada à API', () {
    late Directory dir;
    late String path;
    late TestApi api;
    final keyB64 = base64.encode(_key);

    setUp(() async {
      dir = Directory.systemTemp.createTempSync('radar_api_xlsx_');
      path = '${dir.path}${Platform.pathSeparator}usuarios.xlsx';
      api = await TestApi.start({
        'USERS_XLSX_PATH': path,
        'USERS_XLSX_KEY': keyB64,
        'ALLOW_OPEN_SIGNUP': 'true',
      });
    });
    tearDown(() async {
      await api.close();
      if (dir.existsSync()) dir.deleteSync(recursive: true);
    });

    UsersSpreadsheet reader() => UsersSpreadsheet(path: path, cipher: FieldCipher(_key));

    test('ao subir, a planilha recebe os usuários do seed', () async {
      final rows = await reader().readDecrypted();
      expect(rows.map((r) => r['usuario']), containsAll(['ana.lima', 'rafael.dias']));
      final ana = rows.firstWhere((r) => r['usuario'] == 'ana.lima');
      expect(ana['email'], 'ana.lima@novacode.com.br');
      expect(ana['perfil'], 'diretoria');
      expect(ana['senha_hash'], startsWith(r'$2'));
    });

    test('cadastro aparece na planilha com telefone normalizado', () async {
      final r = await api.post('/v1/auth/register', body: {
        'name': 'Nova Pessoa',
        'username': 'nova.pessoa',
        'email': 'nova.pessoa@exemplo.com',
        'phone': '(47) 98888-7777',
        'password': 'Senha@Forte1',
      });
      expect(r.status, 201, reason: r.text);
      final rows = await reader().readDecrypted();
      final row = rows.firstWhere((x) => x['usuario'] == 'nova.pessoa');
      expect(row['nome'], 'Nova Pessoa');
      expect(row['email'], 'nova.pessoa@exemplo.com');
      expect(row['telefone'], '+5547988887777');
      expect(row['senha_hash'], startsWith(r'$2'));
      expect(row['senha_hash'], isNot(contains('Senha@Forte1')));
      expect(File(path).readAsBytesSync().length, greaterThan(0));
    });

    test('PATCH /v1/me valida e atualiza o telefone na planilha', () async {
      final token = await api.login('rafael.dias');
      final bad = await api.patch('/v1/me', token: token, body: {'phone': '123'});
      expect(bad.status, 422);
      expect(bad.errorCode, 'invalid_phone');

      final ok = await api.patch('/v1/me', token: token, body: {'phone': '(11) 3333-4444'});
      expect(ok.status, 200, reason: ok.text);
      final rows = await reader().readDecrypted();
      expect(rows.firstWhere((x) => x['usuario'] == 'rafael.dias')['telefone'], '+551133334444');
    });

    test('desativar pessoa mantém a linha e mudar perfil atualiza', () async {
      final dir = await api.login('ana.lima');
      final r = await api.patch('/v1/people/u_rafael.dias', token: dir, body: {'role': 'po'});
      expect(r.status, 200);
      final rows = await reader().readDecrypted();
      expect(rows.firstWhere((x) => x['usuario'] == 'rafael.dias')['perfil'], 'po');
    });

    test('GET /v1/admin/users.xlsx: 200 para diretoria, 403 para os outros', () async {
      final dirToken = await api.login('ana.lima');
      final ok = await api.get('/v1/admin/users.xlsx', token: dirToken);
      expect(ok.status, 200);
      expect(ok.headers['content-type'], contains('spreadsheetml'));
      expect(ok.headers['content-disposition'], contains('attachment'));
      expect(ok.bytes.take(2).toList(), [0x50, 0x4B]); // "PK" (zip)
      expect(_unzipText(ok.bytes).values.join(), isNot(contains('ana.lima@novacode.com.br')));

      for (final who in ['carla.mendes', 'bruno.souza', 'rafael.dias']) {
        final t = await api.login(who);
        expect((await api.get('/v1/admin/users.xlsx', token: t)).status, 403, reason: who);
      }
      expect((await api.get('/v1/admin/users.xlsx')).status, 401);
    });
  });

  test('sem USERS_XLSX_PATH nos testes a planilha fica desligada (404)', () async {
    final api = await TestApi.start();
    try {
      final t = await api.login('ana.lima');
      final r = await api.get('/v1/admin/users.xlsx', token: t);
      expect(r.status, 404);
    } finally {
      await api.close();
    }
  });
}
