import 'dart:async';
import 'dart:io';

import 'package:radar_api/radar_api.dart';
import 'package:shelf/shelf_io.dart' as io;

Future<void> main() async {
  final config = AppConfig.load();

  if (config.isProduction) {
    final problems = config.productionProblems();
    if (problems.isNotEmpty) {
      stderr.writeln('Configuração insegura para produção:');
      for (final p in problems) {
        stderr.writeln(' - $p');
      }
      exit(64);
    }
  } else {
    if (config.usingDevSecret) {
      stdout.writeln('[aviso] JWT_SECRET não definido: usando chave de desenvolvimento.');
    }
    if (config.usersXlsxPath != null && config.usingDevUsersXlsxKey) {
      stdout.writeln('[aviso] USERS_XLSX_KEY não definido: a planilha de usuários usa uma chave '
          'de desenvolvimento derivada do JWT_SECRET. Gere uma com: openssl rand -base64 32');
    }
    if (config.socialMock) {
      stdout.writeln('[aviso] SOCIAL_MOCK ligado: provedores sem credenciais usam a página de '
          'login de TESTE (nunca use em produção).');
    }
  }
  try {
    config.usersXlsxKey;
  } on StateError catch (e) {
    stderr.writeln(e.message);
    exit(64);
  }

  final runtime = await createRuntime(config);
  runtime.jobs.start();
  final server = await io.serve(runtime.handler, config.host, config.port);
  stdout.writeln('Radar API em http://${server.address.host}:${server.port} '
      '(${config.environment}, IA: ${runtime.ai.providerName}, '
      'armazenamento: ${config.databaseUrl != null ? 'Postgres' : config.dataFile}, '
      'planilha: ${config.usersXlsxPath ?? 'desligada'})');
  if (config.seedDemo) {
    stdout.writeln('Dados de demonstração ligados. Senha dos usuários: ${config.demoPassword}');
  }

  Future<void> shutdown(ProcessSignal signal) async {
    stdout.writeln('Encerrando ($signal)...');
    await server.close(force: false);
    await runtime.close();
    exit(0);
  }

  ProcessSignal.sigint.watch().listen(shutdown);
  if (!Platform.isWindows) ProcessSignal.sigterm.watch().listen(shutdown);
}
