import 'dart:convert';
import 'dart:io';

import 'package:crypto/crypto.dart';

/// Configuração lida de variáveis de ambiente (e de um arquivo `.env` local).
///
/// Variáveis de ambiente do sistema têm prioridade sobre o `.env`.
/// Nenhum segredo fica no código nem no app Flutter.
class AppConfig {
  AppConfig._(this._values);

  /// Usado nos testes: configuração só com os valores informados.
  AppConfig.fromMap(Map<String, String> values) : _values = Map.of(values);

  final Map<String, String> _values;

  static const String _devJwtSecret =
      'dev-only-secret-change-me-before-production-0123456789';

  static AppConfig load({String envFile = '.env'}) {
    final values = <String, String>{};
    final file = File(envFile);
    if (file.existsSync()) {
      for (final raw in file.readAsLinesSync()) {
        final line = raw.trim();
        if (line.isEmpty || line.startsWith('#')) continue;
        final eq = line.indexOf('=');
        if (eq <= 0) continue;
        final key = line.substring(0, eq).trim();
        var value = line.substring(eq + 1).trim();
        final quoted = value.length >= 2 &&
            ((value.startsWith('"') && value.endsWith('"')) ||
                (value.startsWith("'") && value.endsWith("'")));
        if (quoted) value = value.substring(1, value.length - 1);
        // Chaves PEM cabem em uma linha usando \n literal.
        if (key.endsWith('_PRIVATE_KEY')) value = value.replaceAll(r'\n', '\n');
        values[key] = value;
      }
    }
    values.addAll(Platform.environment);
    return AppConfig._(values);
  }

  String? _get(String key) {
    final v = _values[key];
    return (v == null || v.trim().isEmpty) ? null : v.trim();
  }

  String _str(String key, String fallback) => _get(key) ?? fallback;

  int _int(String key, int fallback) => int.tryParse(_get(key) ?? '') ?? fallback;

  bool _flag(String key, bool fallback) {
    final v = _get(key)?.toLowerCase();
    if (v == null) return fallback;
    return v == 'true' || v == '1' || v == 'yes' || v == 'sim';
  }

  // ---- ambiente
  String get environment => _str('APP_ENV', 'development');
  bool get isProduction => environment == 'production';
  String get host => _str('HOST', '0.0.0.0');
  int get port => _int('PORT', 8080);

  /// Origem onde o app Flutter web é servido (usada em links de e-mail e no
  /// retorno do login social).
  String get appUrl => _str('APP_URL', 'http://localhost:3000');

  /// URL pública desta API (usada nos redirecionamentos OAuth).
  String get apiUrl => _str('API_URL', 'http://localhost:$port');

  List<String> get corsOrigins => (_get('CORS_ORIGINS') ?? appUrl)
      .split(',')
      .map((e) => e.trim())
      .where((e) => e.isNotEmpty)
      .toList();

  bool get trustProxy => _flag('TRUST_PROXY', false);

  // ---- segurança
  String get jwtSecret => _get('JWT_SECRET') ?? _devJwtSecret;
  bool get usingDevSecret => _get('JWT_SECRET') == null;
  Duration get accessTtl => Duration(minutes: _int('ACCESS_TTL_MINUTES', 15));
  Duration get refreshTtl => Duration(days: _int('REFRESH_TTL_DAYS', 30));
  bool get allowOpenSignup => _flag('ALLOW_OPEN_SIGNUP', false);
  int get authRateLimitPerMinute => _int('AUTH_RATE_LIMIT_PER_MINUTE', 30);

  // ---- armazenamento
  String get dataFile => _str('DATA_FILE', 'data/radar.json');
  String? get databaseUrl => _get('DATABASE_URL');
  String get databaseSsl => _str('DATABASE_SSL', 'disable');

  // ---- dados iniciais
  bool get seedDemo => _flag('SEED_DEMO', !isProduction);
  String get demoPassword => _str('DEMO_PASSWORD', 'Radar@2026!');
  String? get bootstrapAdminEmail => _get('BOOTSTRAP_ADMIN_EMAIL');
  String? get bootstrapAdminUsername => _get('BOOTSTRAP_ADMIN_USERNAME');
  String? get bootstrapAdminPassword => _get('BOOTSTRAP_ADMIN_PASSWORD');

  // ---- login social
  String? get cognitoDomain => _get('COGNITO_DOMAIN');
  String? get cognitoClientId => _get('COGNITO_CLIENT_ID');
  String? get cognitoUsers => _get('COGNITO_USERS');
  bool get cognitoEnabled => cognitoDomain != null && cognitoClientId != null && cognitoUsers != null;

  String? get googleClientId => _get('GOOGLE_CLIENT_ID');
  String? get googleClientSecret => _get('GOOGLE_CLIENT_SECRET');
  bool get googleEnabled => googleClientId != null && googleClientSecret != null;

  String? get appleServiceId => _get('APPLE_SERVICE_ID');
  String? get appleTeamId => _get('APPLE_TEAM_ID');
  String? get appleKeyId => _get('APPLE_KEY_ID');
  String? get applePrivateKey => _get('APPLE_PRIVATE_KEY');
  bool get appleEnabled =>
      appleServiceId != null &&
      appleTeamId != null &&
      appleKeyId != null &&
      applePrivateKey != null;

  String? get microsoftClientId => _get('MICROSOFT_CLIENT_ID');
  String? get microsoftClientSecret => _get('MICROSOFT_CLIENT_SECRET');

  /// `common` (qualquer conta Microsoft), `organizations`, `consumers` ou o
  /// ID/domínio do seu diretório (só contas da sua empresa).
  String get microsoftTenant => _str('MICROSOFT_TENANT', 'common');
  bool get microsoftEnabled => microsoftClientId != null && microsoftClientSecret != null;

  /// Login social de mentira, só para testar sem credenciais reais. Nunca
  /// vale em produção (e a API se recusa a subir se estiver ligado lá).
  bool get socialMockRequested => _flag('SOCIAL_MOCK', false);
  bool get socialMock => socialMockRequested && !isProduction;

  // ---- planilha de usuários (cópia criptografada)
  /// Caminho do .xlsx. `off` desliga. Nos testes automatizados (APP_ENV=test)
  /// fica desligada, a não ser que o caminho seja informado.
  String? get usersXlsxPath {
    final v = _get('USERS_XLSX_PATH');
    if (v == null) return environment == 'test' ? null : 'data/usuarios.xlsx';
    if (v.toLowerCase() == 'off') return null;
    return v;
  }

  bool get usingDevUsersXlsxKey => _get('USERS_XLSX_KEY') == null;

  /// Chave AES-256 da planilha (32 bytes). Sem USERS_XLSX_KEY, fora de
  /// produção, deriva uma chave fixa do JWT_SECRET (só para desenvolvimento).
  List<int> get usersXlsxKey {
    final raw = _get('USERS_XLSX_KEY');
    if (raw == null) {
      return sha256.convert(utf8.encode('radar-users-xlsx:$jwtSecret')).bytes;
    }
    final key = _decodeKey(raw);
    if (key == null || key.length != 32) {
      throw StateError('USERS_XLSX_KEY precisa ser base64 de 32 bytes (openssl rand -base64 32).');
    }
    return key;
  }

  static List<int>? _decodeKey(String raw) {
    try {
      return base64.decode(base64.normalize(raw.replaceAll('-', '+').replaceAll('_', '/')));
    } on FormatException {
      return null;
    }
  }

  // ---- e-mail
  String? get smtpHost => _get('SMTP_HOST');
  int get smtpPort => _int('SMTP_PORT', 587);
  String? get smtpUser => _get('SMTP_USER');
  String? get smtpPassword => _get('SMTP_PASSWORD');
  bool get smtpSecure => _flag('SMTP_SECURE', false);
  String get mailFrom => _str('MAIL_FROM', 'radar@localhost');

  // ---- IA
  /// local | gemini | openai
  String get aiProvider => _str('AI_PROVIDER', 'local').toLowerCase();
  String? get geminiApiKey => _get('GEMINI_API_KEY');
  String get geminiModel => _str('GEMINI_MODEL', 'gemini-flash-latest');
  String get openaiBaseUrl => _str('OPENAI_BASE_URL', 'https://api.groq.com/openai/v1');
  String? get openaiApiKey => _get('OPENAI_API_KEY');
  String get openaiModel => _str('OPENAI_MODEL', 'llama-3.3-70b-versatile');

  // ---- conectores
  String? get githubToken => _get('GITHUB_TOKEN');
  String? get ingestApiKey => _get('INGEST_API_KEY');

  /// Falhas de configuração que impedem rodar em produção.
  List<String> productionProblems() {
    final problems = <String>[];
    if (usingDevSecret || jwtSecret.length < 32) {
      problems.add('JWT_SECRET precisa ter pelo menos 32 caracteres.');
    }
    if (_get('APP_URL') == null) problems.add('Defina APP_URL.');
    if (_get('API_URL') == null) problems.add('Defina API_URL.');
    if (seedDemo) {
      problems.add('SEED_DEMO deve ser false em produção (senha de demonstração conhecida).');
    }
    if (socialMockRequested) {
      problems.add('SOCIAL_MOCK deve ficar desligado em produção (login de teste sem senha).');
    }
    if (usersXlsxPath != null) {
      final raw = _get('USERS_XLSX_KEY');
      final key = raw == null ? null : _decodeKey(raw);
      if (key == null || key.length != 32) {
        problems.add('Defina USERS_XLSX_KEY (base64 de 32 bytes: openssl rand -base64 32) '
            'ou USERS_XLSX_PATH=off.');
      }
    }
    return problems;
  }
}
