import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../features/auth/auth_controller.dart';
import '../../features/auth/pages/callback_page.dart';
import '../../features/auth/pages/code_page.dart';
import '../../features/auth/pages/complete_profile_page.dart';
import '../../features/auth/pages/forgot_page.dart';
import '../../features/auth/pages/invite_page.dart';
import '../../features/auth/pages/login_page.dart';
import '../../features/auth/pages/new_password_page.dart';
import '../../features/auth/pages/password_changed_page.dart';
import '../../features/auth/pages/register_page.dart';
import '../../features/auth/pages/splash_page.dart';
import '../../features/auth/session.dart';
import '../../features/deliveries/deliveries_page.dart';
import '../../features/portfolio/dashboard_page.dart';
import '../../features/portfolio/initiative_detail_page.dart';
import '../../features/portfolio/initiatives_page.dart';
import '../../features/portfolio/overlaps_page.dart';
import '../../features/portfolio/report_page.dart';
import '../../features/portfolio/risks_page.dart';
import '../../features/projects/po_page.dart';
import '../../features/projects/project_detail_page.dart';
import '../../features/projects/project_tasks_page.dart';
import '../../features/projects/project_wizard_page.dart';
import '../../features/projects/projects_page.dart';
import '../../features/settings/achievements_page.dart';
import '../../features/settings/notifications_page.dart';
import '../../features/settings/permissions_page.dart';
import '../../features/settings/profile_page.dart';
import '../../features/settings/settings_page.dart';
import '../../features/shell/app_shell.dart';
import '../../features/sources/source_wizard_page.dart';
import '../../features/sources/sources_page.dart';
import '../../features/strategy/strategy_page.dart';
import 'destinations.dart';

/// Avisa o roteador quando o estado de login muda (entrar, sair, sessão expirada).
class _AuthRefresh extends ChangeNotifier {
  _AuthRefresh(Ref ref) {
    ref.listen<AuthState>(authProvider, (_, __) => notifyListeners());
  }
}

const Set<String> _publicPaths = {
  Paths.login,
  Paths.forgot,
  Paths.code,
  Paths.newPassword,
  Paths.passwordChanged,
  Paths.invite,
  Paths.register,
  Paths.authCallback,
};

/// Quem pode abrir cada área. A API também confere; aqui só evitamos telas vazias.
bool _allowed(Session s, String path) {
  bool starts(String prefix) => path == prefix || path.startsWith('$prefix/');
  if (starts(Paths.dashboardDirector) || starts(Paths.dashboardManager) || starts(Paths.dashboardUnit)) {
    return s.canRead(Feature.dashboard);
  }
  if (starts(Paths.initiatives) || starts(Paths.report)) return s.canRead(Feature.initiatives);
  if (starts(Paths.overlaps)) return s.canRead(Feature.overlaps);
  if (starts(Paths.risks)) return s.canRead(Feature.risks);
  if (starts(Paths.projectNew)) return s.canWrite(Feature.projectRegistry);
  if (starts(Paths.projectsMine)) return s.role == UserRole.po || s.role == UserRole.diretoria;
  if (starts(Paths.projects)) return s.canRead(Feature.projectRegistry) || s.canRead(Feature.projectTasks);
  if (starts(Paths.sources)) return s.canRead(Feature.sources);
  if (starts(Paths.strategy)) return s.canRead(Feature.goals);
  return true;
}

final routerProvider = Provider<GoRouter>((ref) {
  final refresh = _AuthRefresh(ref);

  String? redirect(BuildContext context, GoRouterState state) {
    final auth = ref.read(authProvider);
    final path = state.uri.path;
    final isPublic = _publicPaths.contains(path);

    if (auth.status == AuthStatus.loading) {
      if (isPublic || path == Paths.splash) return null;
      return '${Paths.splash}?from=${Uri.encodeQueryComponent(state.uri.toString())}';
    }

    if (auth.status == AuthStatus.signedOut) {
      if (isPublic) return null;
      return Paths.login;
    }

    final session = auth.session!;
    final home = RadarNav.homeOf(session);
    // Conta sem telefone (ex.: criada pelo login social): completa o cadastro
    // antes de entrar no app.
    if (session.user.phone.trim().isEmpty) {
      return path == Paths.completeProfile ? null : Paths.completeProfile;
    }
    if (path == Paths.completeProfile) return home;
    if (path == '/' || isPublic) return home;
    if (path == Paths.splash) {
      final from = state.uri.queryParameters['from'];
      return from != null && from.startsWith('/') ? from : home;
    }
    if (!_allowed(session, path)) return home;
    return null;
  }

  Page<void> page(GoRouterState state, Widget child) => NoTransitionPage<void>(key: state.pageKey, child: child);

  final router = GoRouter(
    initialLocation: Paths.splash,
    refreshListenable: refresh,
    redirect: redirect,
    routes: [
      GoRoute(path: '/', builder: (_, __) => const SplashPage()),
      GoRoute(path: Paths.splash, builder: (_, __) => const SplashPage()),
      GoRoute(
        path: Paths.login,
        builder: (_, state) => LoginPage(initialError: state.uri.queryParameters['error']),
      ),
      GoRoute(path: Paths.forgot, builder: (_, __) => const ForgotPasswordPage()),
      GoRoute(
        path: Paths.code,
        redirect: (_, state) => (state.uri.queryParameters['email'] ?? '').isEmpty ? Paths.forgot : null,
        builder: (_, state) => CodePage(email: state.uri.queryParameters['email'] ?? ''),
      ),
      GoRoute(
        path: Paths.newPassword,
        // Sem o código validado (ex.: página recarregada) a pessoa recomeça.
        redirect: (_, state) => state.extra is String ? null : Paths.forgot,
        builder: (_, state) => NewPasswordPage(resetToken: state.extra! as String),
      ),
      GoRoute(path: Paths.passwordChanged, builder: (_, __) => const PasswordChangedPage()),
      GoRoute(
        path: Paths.invite,
        builder: (_, state) => InvitePage(token: state.uri.queryParameters['token'] ?? ''),
      ),
      GoRoute(path: Paths.register, builder: (_, __) => const RegisterPage()),
      GoRoute(path: Paths.completeProfile, builder: (_, __) => const CompleteProfilePage()),
      GoRoute(
        path: Paths.authCallback,
        builder: (_, state) => AuthCallbackPage(code: state.uri.queryParameters['code']),
      ),
      ShellRoute(
        builder: (context, state, child) => AppShell(location: state.uri.path, child: child),
        routes: [
          GoRoute(path: Paths.dashboardDirector, pageBuilder: (_, s) => page(s, const DashboardPage(kind: DashboardKind.director))),
          GoRoute(path: Paths.dashboardManager, pageBuilder: (_, s) => page(s, const DashboardPage(kind: DashboardKind.manager))),
          GoRoute(path: Paths.dashboardUnit, pageBuilder: (_, s) => page(s, const DashboardPage(kind: DashboardKind.unit))),
          GoRoute(path: Paths.initiatives, pageBuilder: (_, s) => page(s, const InitiativesPage())),
          GoRoute(
            path: '${Paths.initiatives}/:id',
            pageBuilder: (_, s) => page(s, InitiativeDetailPage(id: s.pathParameters['id']!)),
          ),
          GoRoute(path: Paths.overlaps, pageBuilder: (_, s) => page(s, const OverlapsPage())),
          GoRoute(
            path: '${Paths.overlaps}/:id',
            pageBuilder: (_, s) => page(s, OverlapDetailPage(id: s.pathParameters['id']!)),
          ),
          GoRoute(path: Paths.risks, pageBuilder: (_, s) => page(s, const RisksPage())),
          GoRoute(path: Paths.report, pageBuilder: (_, s) => page(s, const ReportPage())),
          GoRoute(path: Paths.projects, pageBuilder: (_, s) => page(s, const ProjectsPage())),
          GoRoute(path: Paths.projectNew, pageBuilder: (_, s) => page(s, const ProjectWizardPage())),
          GoRoute(path: Paths.projectsMine, pageBuilder: (_, s) => page(s, const PoPage())),
          GoRoute(
            path: '${Paths.projects}/:id',
            pageBuilder: (_, s) => page(s, ProjectDetailPage(id: s.pathParameters['id']!)),
          ),
          GoRoute(
            path: '${Paths.projects}/:id/tarefas',
            pageBuilder: (_, s) => page(s, ProjectTasksPage(id: s.pathParameters['id']!)),
          ),
          GoRoute(path: Paths.sources, pageBuilder: (_, s) => page(s, const SourcesPage())),
          GoRoute(path: Paths.sourceNew, pageBuilder: (_, s) => page(s, const SourceWizardPage())),
          GoRoute(path: Paths.deliveries, pageBuilder: (_, s) => page(s, const DeliveriesPage())),
          GoRoute(path: Paths.strategy, pageBuilder: (_, s) => page(s, const StrategyPage())),
          GoRoute(path: Paths.settings, pageBuilder: (_, s) => page(s, const SettingsPage())),
          GoRoute(path: Paths.profile, pageBuilder: (_, s) => page(s, const ProfilePage())),
          GoRoute(path: Paths.achievements, pageBuilder: (_, s) => page(s, const AchievementsPage())),
          GoRoute(path: Paths.permissions, pageBuilder: (_, s) => page(s, const PermissionsPage())),
          GoRoute(path: Paths.notifications, pageBuilder: (_, s) => page(s, const NotificationsPage())),
        ],
      ),
    ],
  );

  ref.onDispose(() {
    router.dispose();
    refresh.dispose();
  });
  return router;
});
