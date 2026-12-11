import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/state/providers.dart';

class ProjectsQuery {
  const ProjectsQuery({this.tab = 'andamento', this.units = '', this.mine = false});

  final String tab;
  final String units;
  final bool mine;

  Map<String, dynamic> toQuery() => {
        'tab': tab,
        if (units.isNotEmpty) 'units': units,
        if (mine) 'mine': 'true',
      };

  @override
  bool operator ==(Object other) =>
      other is ProjectsQuery && other.tab == tab && other.units == units && other.mine == mine;

  @override
  int get hashCode => Object.hash(tab, units, mine);
}

final projectsProvider = FutureProvider.autoDispose.family<Json, ProjectsQuery>((ref, q) {
  return ref.read(apiProvider).getMap('/v1/projects', query: q.toQuery());
});

final projectDetailProvider = FutureProvider.autoDispose.family<Json, String>((ref, id) {
  return ref.read(apiProvider).getMap('/v1/projects/$id');
});

final projectTasksProvider = FutureProvider.autoDispose.family<Json, String>((ref, id) {
  return ref.read(apiProvider).getMap('/v1/projects/$id/tasks');
});

final poOverviewProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/po/overview');
});

/// Pessoas de um perfil (para escolher PO e equipe no cadastro de projeto).
final peopleByRoleProvider = FutureProvider.autoDispose.family<List<Json>, String>((ref, role) async {
  final json = await ref.read(apiProvider).getMap('/v1/people', query: {'role': role, 'pageSize': 100});
  return json.list('items');
});

/// Atualiza tudo o que depende de projetos depois de uma mudança.
void invalidateProjects(WidgetRef ref) {
  ref.invalidate(projectsProvider);
  ref.invalidate(projectDetailProvider);
  ref.invalidate(projectTasksProvider);
  ref.invalidate(poOverviewProvider);
}
