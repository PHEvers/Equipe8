import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/state/providers.dart';

/// Entregas do próprio desenvolvedor. [tab] = review | published | all.
final myDeliveriesProvider = FutureProvider.autoDispose.family<Json, String>((ref, tab) {
  return ref.read(apiProvider).getMap('/v1/deliveries', query: {'tab': tab});
});

/// Ferramentas conectadas da pessoa (GitHub, Jira) e o usuário no GitHub.
final myConnectionsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/me/connections');
});
