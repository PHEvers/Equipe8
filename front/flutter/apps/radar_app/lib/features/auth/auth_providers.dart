import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/state/providers.dart';

/// O que o servidor tem ligado (Google, Apple, cadastro aberto, IA).
final authConfigProvider = FutureProvider<Json>((ref) async {
  return ref.read(apiProvider).getMap('/v1/auth/config');
});

/// Dados do convite (e-mail, perfil, unidades) a partir do token do link.
final inviteInfoProvider = FutureProvider.family<Json, String>((ref, token) async {
  return ref.read(apiProvider).getMap('/v1/auth/invite/$token');
});
