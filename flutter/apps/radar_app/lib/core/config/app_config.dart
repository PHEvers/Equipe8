/// Configuração pública do app. NÃO coloque segredos aqui: tudo que está no
/// app pode ser lido por qualquer pessoa. Chaves ficam só na API.
abstract final class AppConfig {
  /// Endereço da API. Troque ao compilar:
  /// `flutter run --dart-define=API_URL=https://api.seudominio.com`
  static const String apiUrl = String.fromEnvironment(
    'API_URL',
    defaultValue: 'http://localhost:8080',
  );

  /// E-mail do link "Fale com o suporte" nas telas de entrada.
  /// `--dart-define=SUPPORT_EMAIL=suporte@suaempresa.com.br`. Vazio = mostra um aviso.
  static const String supportEmail = String.fromEnvironment('SUPPORT_EMAIL');
}
