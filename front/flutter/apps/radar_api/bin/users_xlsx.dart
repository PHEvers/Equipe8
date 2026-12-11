import 'dart:convert';
import 'dart:io';

import 'package:radar_api/radar_api.dart';
import 'package:radar_core/radar_core.dart' show formatBrPhone;

/// Ferramenta local para o dono do Radar ler a planilha de usuários.
///
///   dart run bin/users_xlsx.dart decrypt [saida.csv]
///
/// Lê USERS_XLSX_PATH e USERS_XLSX_KEY do ambiente ou do `.env` e grava um
/// CSV decifrado (UTF-8 com BOM, separado por `;`, abre direto no Excel).
/// A coluna `senha_hash` fica de fora. Guarde o CSV com cuidado e apague
/// quando terminar: ele tem nome, e-mail e telefone em texto puro.
Future<void> main(List<String> args) async {
  if (args.isEmpty || args.first != 'decrypt') {
    stderr.writeln('Uso: dart run bin/users_xlsx.dart decrypt [saida.csv]');
    exit(64);
  }
  final config = AppConfig.load();
  final path = config.usersXlsxPath ?? 'data/usuarios.xlsx';
  if (!File(path).existsSync()) {
    stderr.writeln('Planilha não encontrada: $path');
    exit(66);
  }
  final List<int> key;
  try {
    key = config.usersXlsxKey;
  } on StateError catch (e) {
    stderr.writeln(e.message);
    exit(64);
  }
  if (config.usingDevUsersXlsxKey) {
    stderr.writeln('[aviso] USERS_XLSX_KEY não definido: usando a chave de desenvolvimento.');
  }

  final sheet = UsersSpreadsheet(path: path, cipher: FieldCipher(key));
  final List<Map<String, String>> rows;
  try {
    rows = await sheet.readDecrypted();
  } on FormatException {
    stderr.writeln('Não foi possível decifrar: a chave (USERS_XLSX_KEY) não é a usada na planilha.');
    exit(65);
  }

  final columns = [for (final h in UsersSpreadsheet.headers) if (h != 'senha_hash') h];
  String cell(String v) {
    // Evita que o Excel interprete o conteúdo como fórmula.
    final safe = RegExp(r'^[=+\-@]').hasMatch(v) ? "'$v" : v;
    return '"${safe.replaceAll('"', '""')}"';
  }

  final out = StringBuffer()..writeln(columns.map(cell).join(';'));
  for (final r in rows) {
    out.writeln([
      for (final c in columns)
        // Telefone legível: (47) 99999-0000 (o Excel não converte em número).
        cell(c == 'telefone' ? formatBrPhone(r[c] ?? '') : (r[c] ?? '')),
    ].join(';'));
  }
  final target = args.length > 1 ? args[1] : 'usuarios_decifrado.csv';
  await File(target).writeAsBytes([0xEF, 0xBB, 0xBF, ...utf8.encode(out.toString())]);
  stdout.writeln('${rows.length} usuário(s) gravados em $target (sem senha_hash).');
  stdout.writeln('Atenção: o CSV tem dados pessoais em texto puro. Apague quando terminar.');
}
