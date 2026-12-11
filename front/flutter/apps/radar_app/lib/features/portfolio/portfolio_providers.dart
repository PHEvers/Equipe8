import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/state/providers.dart';

/// Unidades que a pessoa pode ver (id, name, tool, address).
final unitsProvider = FutureProvider<List<Json>>((ref) async {
  final json = await ref.read(apiProvider).getMap('/v1/units');
  return json.list('items');
});

/// Painel principal. [units] = ids separados por vírgula ('' = todas as visíveis).
final dashboardProvider = FutureProvider.autoDispose.family<Json, String>((ref, units) {
  return ref.read(apiProvider).getMap('/v1/dashboard', query: units.isEmpty ? null : {'units': units});
});

/// Filtros da lista de iniciativas (igualdade por valor, para o cache do Riverpod).
class InitiativeQuery {
  const InitiativeQuery({
    this.units = '',
    this.status = '',
    this.goal = '',
    this.text = '',
    this.sort = 'due',
    this.page = 1,
    this.pageSize = 20,
  });

  final String units;
  final String status;
  final String goal;
  final String text;
  final String sort;
  final int page;
  final int pageSize;

  InitiativeQuery copyWith({
    String? units,
    String? status,
    String? goal,
    String? text,
    String? sort,
    int? page,
  }) {
    return InitiativeQuery(
      units: units ?? this.units,
      status: status ?? this.status,
      goal: goal ?? this.goal,
      text: text ?? this.text,
      sort: sort ?? this.sort,
      page: page ?? this.page,
      pageSize: pageSize,
    );
  }

  Map<String, dynamic> toQuery() => {
        if (units.isNotEmpty) 'units': units,
        if (status.isNotEmpty) 'status': status,
        if (goal.isNotEmpty) 'goal': goal,
        if (text.isNotEmpty) 'q': text,
        'sort': sort,
        'page': page,
        'pageSize': pageSize,
      };

  @override
  bool operator ==(Object other) =>
      other is InitiativeQuery &&
      other.units == units &&
      other.status == status &&
      other.goal == goal &&
      other.text == text &&
      other.sort == sort &&
      other.page == page &&
      other.pageSize == pageSize;

  @override
  int get hashCode => Object.hash(units, status, goal, text, sort, page, pageSize);
}

final initiativesProvider = FutureProvider.autoDispose.family<Json, InitiativeQuery>((ref, query) {
  return ref.read(apiProvider).getMap('/v1/initiatives', query: query.toQuery());
});

final initiativeProvider = FutureProvider.autoDispose.family<Json, String>((ref, id) {
  return ref.read(apiProvider).getMap('/v1/initiatives/$id');
});

/// Objetivos estratégicos (para filtros e para a tela de Estratégia).
final goalsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/goals');
});

final overlapsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/overlaps');
});

final overlapProvider = FutureProvider.autoDispose.family<Json, String>((ref, id) {
  return ref.read(apiProvider).getMap('/v1/overlaps/$id');
});

final risksProvider = FutureProvider.autoDispose.family<Json, String>((ref, units) {
  return ref.read(apiProvider).getMap('/v1/risks', query: units.isEmpty ? null : {'units': units});
});

/// Entregas já publicadas (visão para quem não é desenvolvedor).
final feedProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/feed');
});
