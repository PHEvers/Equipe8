import 'auth/auth_service.dart';
import 'auth/mailer.dart';
import 'auth/oauth.dart';
import 'config.dart';
import 'domain/gamification.dart';
import 'domain/notifier.dart';
import 'store/db.dart';
import 'store/users_xlsx.dart';
import 'util/clock.dart';

/// Tudo que as rotas precisam, montado uma vez no início.
class ApiContext {
  ApiContext({
    required this.config,
    required this.db,
    required this.auth,
    required this.social,
    required this.mailer,
    required this.notifier,
    required this.gamification,
    this.clock = const Clock(),
    this.usersSheet,
  });

  final AppConfig config;
  final Db db;
  final AuthService auth;
  final SocialAuth social;
  final Mailer mailer;
  final Notifier notifier;
  final Gamification gamification;
  final Clock clock;

  /// Planilha criptografada de usuários (`null` se USERS_XLSX_PATH=off).
  final UsersSpreadsheet? usersSheet;
}
