import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/state/providers.dart';
import '../../core/theme/theme_mode_controller.dart';
import 'session.dart';

enum AuthStatus { loading, signedOut, signedIn }

class AuthState {
  const AuthState({required this.status, this.session, this.message});

  final AuthStatus status;
  final Session? session;

  /// Aviso para mostrar na tela de login (ex.: sessão expirada).
  final String? message;

  const AuthState.loading() : this(status: AuthStatus.loading);

  bool get isSignedIn => status == AuthStatus.signedIn && session != null;
}

/// Estado de login do app: restaura a sessão ao abrir, entra, sai e expira.
class AuthController extends Notifier<AuthState> {
  @override
  AuthState build() {
    Future<void>.microtask(_restore);
    return const AuthState.loading();
  }

  Future<void> _restore() async {
    final tokens = ref.read(tokenStoreProvider);
    final refresh = await tokens.readRefresh();
    if (refresh == null) {
      state = const AuthState(status: AuthStatus.signedOut);
      return;
    }
    try {
      await _loadSession();
    } on ApiException catch (e) {
      // Sem rede: não apaga a sessão, mas o app não tem o que mostrar.
      state = AuthState(status: AuthStatus.signedOut, message: e.isNetwork ? e.message : null);
    }
  }

  Future<void> _loadSession() async {
    final json = await ref.read(apiProvider).getMap('/v1/me');
    final session = Session.fromJson(json);
    state = AuthState(status: AuthStatus.signedIn, session: session);
    ref.read(themeModeProvider.notifier).applyPreference(session.user.prefs.theme);
  }

  /// Guarda os tokens recebidos (login, convite, troca social) e carrega o perfil.
  Future<void> _accept(Json auth) async {
    await ref.read(tokenStoreProvider).save(access: auth.s('accessToken'), refresh: auth.s('refreshToken'));
    await _loadSession();
  }

  Future<void> login(String login, String password) async {
    final json = await ref
        .read(apiProvider)
        .postMap('/v1/auth/login', data: {'login': login.trim(), 'password': password});
    await _accept(json);
  }

  Future<void> acceptInvite({
    required String token,
    required String name,
    required String username,
    required String password,
  }) async {
    final json = await ref
        .read(apiProvider)
        .postMap(
          '/v1/auth/accept-invite',
          data: {'token': token, 'name': name, 'username': username, 'password': password},
        );
    await _accept(json);
  }

  Future<void> register({
    required String name,
    required String username,
    required String email,
    required String phone,
    required String password,
  }) async {
    final json = await ref.read(apiProvider).postMap(
      '/v1/auth/register',
      data: {'name': name, 'username': username, 'email': email, 'phone': phone, 'password': password},
    );
    await _accept(json);
  }

  /// Troca o código de uso único do login social por tokens.
  Future<void> exchange(String code) async {
    final json = await ref.read(apiProvider).postMap('/v1/auth/exchange', data: {'code': code});
    await _accept(json);
  }

  Future<void> reload() async {
    try {
      await _loadSession();
    } on ApiException {
      // Mantém o que já está na tela.
    }
  }

  /// Sai do app (e encerra a sessão no servidor).
  Future<void> logout() async {
    try {
      await ref.read(apiProvider).postMap('/v1/auth/logout');
    } on ApiException {
      // Mesmo sem conseguir avisar o servidor, a sessão local é apagada.
    }
    await ref.read(tokenStoreProvider).clear();
    state = const AuthState(status: AuthStatus.signedOut);
  }

  /// Chamado quando o servidor recusa a renovação da sessão.
  void expire() {
    if (state.status == AuthStatus.signedOut) return;
    state = const AuthState(status: AuthStatus.signedOut, message: 'Sua sessão expirou. Entre de novo.');
  }

  /// Salva preferências no perfil e atualiza a sessão local.
  Future<void> savePrefs(Json prefs) async {
    final json = await ref.read(apiProvider).patchMap('/v1/me', data: {'prefs': prefs});
    final current = state.session;
    if (current == null) return;
    state = AuthState(
      status: AuthStatus.signedIn,
      session: Session(
        user: CurrentUser.fromJson(json.obj('user')),
        gamification: current.gamification,
        permissions: current.permissions,
      ),
    );
  }

  Future<void> saveProfile({String? name, String? phone, String? jobTitle, String? githubLogin}) async {
    final data = <String, dynamic>{
      if (name != null) 'name': name,
      if (phone != null) 'phone': phone,
      if (jobTitle != null) 'jobTitle': jobTitle,
      if (githubLogin != null) 'githubLogin': githubLogin,
    };
    final json = await ref.read(apiProvider).patchMap('/v1/me', data: data);
    final current = state.session;
    if (current == null) return;
    state = AuthState(
      status: AuthStatus.signedIn,
      session: Session(
        user: CurrentUser.fromJson(json.obj('user')),
        gamification: current.gamification,
        permissions: current.permissions,
      ),
    );
  }
}

final authProvider = NotifierProvider<AuthController, AuthState>(AuthController.new);

/// Sessão atual; `null` fora do app logado.
final sessionProvider = Provider<Session?>((ref) => ref.watch(authProvider).session);
