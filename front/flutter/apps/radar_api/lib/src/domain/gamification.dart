import '../store/db.dart';
import '../util/clock.dart';

class Badge {
  const Badge(this.id, this.label, this.description, this.test);

  final String id;
  final String label;
  final String description;
  final bool Function(DocMap g) test;
}

int _counter(DocMap g, String key) => g.sub('counters').integer(key);

final List<Badge> allBadges = [
  Badge('first', 'Primeiro acesso', 'Entrou no Radar pela primeira vez.', (g) => g.integer('points') >= 1),
  Badge('streak3', 'Constância', 'Acessou 3 dias seguidos.', (g) => g.integer('record') >= 3),
  Badge('streak7', 'Semana cheia', 'Acessou 7 dias seguidos.', (g) => g.integer('record') >= 7),
  Badge('decider', 'Decisor', 'Decidiu 3 sobreposições ou pedidos.', (g) => _counter(g, 'decisions') >= 3),
  Badge('deliverer', 'Entregador', 'Publicou 5 entregas.', (g) => _counter(g, 'published') >= 5),
  Badge('closer', 'Fechador', 'Concluiu 5 etapas de projetos.', (g) => _counter(g, 'stages') >= 5),
  Badge('inviter', 'Anfitrião', 'Convidou 3 pessoas.', (g) => _counter(g, 'invited') >= 3),
  Badge('veteran', 'Veterano', 'Acessou em 30 dias diferentes.', (g) => g.strings('activeDays').length >= 30),
];

const List<String> levelNames = ['Iniciante', 'Explorador', 'Estrategista', 'Mestre', 'Lenda'];
const int pointsPerLevel = 100;

/// Pontos, sequência de dias e conquistas. Tudo é guardado no próprio usuário.
class Gamification {
  Gamification(this.db, [this.clock = const Clock()]);

  final Db db;
  final Clock clock;

  String _day(DateTime d) => isoUtc(dayStart(d)).substring(0, 10);

  /// Marca o acesso do dia (+5 pontos) e atualiza a sequência.
  Future<void> touch(DocMap user) async {
    final g = user.sub('gamification');
    final today = _day(clock.now());
    if (g.str('lastActiveDay') == today) return;
    final yesterday = _day(clock.now().subtract(const Duration(days: 1)));
    final streak = g.str('lastActiveDay') == yesterday ? g.integer('streak') + 1 : 1;
    g['streak'] = streak;
    if (streak > g.integer('record')) g['record'] = streak;
    g['lastActiveDay'] = today;
    final days = <String>[...g.strings('activeDays'), today];
    g['activeDays'] = days.length > 90 ? days.sublist(days.length - 90) : days;
    g['points'] = g.integer('points') + 5;
    await db.users.put(user);
  }

  /// Soma pontos por uma ação e conta para as conquistas.
  Future<void> award(DocMap user, String counter, int points) async {
    final g = user.sub('gamification');
    final counters = g.sub('counters');
    counters[counter] = counters.integer(counter) + 1;
    g['points'] = g.integer('points') + points;
    await db.users.put(user);
  }

  DocMap summary(DocMap user) {
    final g = user.sub('gamification');
    final points = g.integer('points');
    final level = points ~/ pointsPerLevel;
    final idx = level < levelNames.length ? level : levelNames.length - 1;
    return <String, Object?>{
      'points': points,
      'level': level + 1,
      'levelName': levelNames[idx],
      'pointsToNext': pointsPerLevel - (points % pointsPerLevel),
      'levelProgress': (points % pointsPerLevel) / pointsPerLevel,
      'streak': g.integer('streak'),
      'record': g.integer('record'),
      'badges': [
        for (final b in allBadges)
          {'id': b.id, 'label': b.label, 'description': b.description, 'earned': b.test(g)},
      ],
    };
  }
}
