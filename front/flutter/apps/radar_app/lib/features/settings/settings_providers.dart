import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/json.dart';
import '../../core/state/providers.dart';

class PeopleQuery {
  const PeopleQuery({this.text = '', this.role = '', this.page = 1});

  final String text;
  final String role;
  final int page;

  Map<String, dynamic> toQuery() => {
        if (text.isNotEmpty) 'q': text,
        if (role.isNotEmpty) 'role': role,
        'page': page,
        'pageSize': 10,
      };

  PeopleQuery copyWith({String? text, String? role, int? page}) =>
      PeopleQuery(text: text ?? this.text, role: role ?? this.role, page: page ?? this.page);

  @override
  bool operator ==(Object other) =>
      other is PeopleQuery && other.text == text && other.role == role && other.page == page;

  @override
  int get hashCode => Object.hash(text, role, page);
}

final peopleProvider = FutureProvider.autoDispose.family<Json, PeopleQuery>((ref, q) {
  return ref.read(apiProvider).getMap('/v1/people', query: q.toQuery());
});

final settingsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/settings');
});

final aiStatusProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/ai/status');
});

final rolesProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/roles');
});

final sessionsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/me/sessions');
});

final achievementsProvider = FutureProvider.autoDispose<Json>((ref) {
  return ref.read(apiProvider).getMap('/v1/me/achievements');
});
