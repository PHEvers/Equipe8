import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../features/auth/auth_controller.dart';
import '../config/app_config.dart';
import '../network/api_client.dart';
import '../network/token_store.dart';

final tokenStoreProvider = Provider<TokenStore>((ref) => SharedPrefsTokenStore());

/// Cliente da API. Quando a sessão não pode mais ser renovada, avisa o
/// controle de login para voltar à tela de entrada.
final apiProvider = Provider<ApiClient>((ref) {
  return ApiClient(
    baseUrl: AppConfig.apiUrl,
    tokens: ref.watch(tokenStoreProvider),
    onSessionExpired: () => ref.read(authProvider.notifier).expire(),
  );
});
