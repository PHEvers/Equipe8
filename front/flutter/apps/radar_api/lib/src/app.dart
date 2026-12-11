import 'package:http/http.dart' as http;
import 'package:shelf/shelf.dart';
import 'package:shelf_router/shelf_router.dart';

import 'ai/ai_service.dart';
import 'auth/auth_service.dart';
import 'auth/guard.dart';
import 'auth/mailer.dart';
import 'auth/oauth.dart';
import 'auth/password_hasher.dart';
import 'auth/token_service.dart';
import 'config.dart';
import 'context.dart';
import 'domain/gamification.dart';
import 'domain/notifier.dart';
import 'jobs.dart';
import 'reports/report_service.dart';
import 'routes/admin_routes.dart';
import 'routes/ai_routes.dart';
import 'routes/auth_routes.dart';
import 'routes/deliveries_routes.dart';
import 'routes/me_routes.dart';
import 'routes/portfolio_routes.dart';
import 'routes/projects_routes.dart';
import 'routes/report_routes.dart';
import 'routes/sources_routes.dart';
import 'routes/workspace_routes.dart';
import 'seed/seeder.dart';
import 'store/db.dart';
import 'store/doc_store.dart';
import 'store/postgres_doc_store.dart';
import 'store/users_mirror.dart';
import 'store/users_xlsx.dart';
import 'util/clock.dart';
import 'util/field_cipher.dart';
import 'util/http.dart';

/// A API pronta para rodar (ou para ser testada sem abrir porta).
class Runtime {
  Runtime({required this.handler, required this.ctx, required this.jobs, required this.ai});

  final Handler handler;
  final ApiContext ctx;
  final Jobs jobs;
  final AiService ai;

  Future<void> close() async {
    jobs.stop();
    await ctx.db.close();
  }
}

DocStore createStore(AppConfig config) {
  final url = config.databaseUrl;
  if (url != null) {
    return PostgresDocStore(url, sslRequired: config.databaseSsl == 'require');
  }
  return FileDocStore(config.dataFile);
}

/// Monta banco, serviços e rotas. [store], [mailer] e [client] existem para
/// os testes trocarem as partes que falam com o mundo de fora.
Future<Runtime> createRuntime(
  AppConfig config, {
  DocStore? store,
  Mailer? mailer,
  http.Client? client,
  Clock clock = const Clock(),
  void Function(String)? log,
}) async {
  final db = Db(store ?? createStore(config));
  await db.init();

  final hasher = PasswordHasher();
  final theMailer = mailer ?? createMailer(config);
  final tokens = TokenService(secret: config.jwtSecret, ttl: config.accessTtl, clock: clock);
  final auth = AuthService(
    db: db,
    config: config,
    hasher: hasher,
    tokens: tokens,
    mailer: theMailer,
    clock: clock,
  );
  final social = SocialAuth(config: config, auth: auth, db: db, client: client, clock: clock);
  final xlsxPath = config.usersXlsxPath;
  final usersSheet = xlsxPath == null
      ? null
      : UsersSpreadsheet(path: xlsxPath, cipher: FieldCipher(config.usersXlsxKey), clock: clock);
  final notifier = Notifier(db: db, mailer: theMailer, appUrl: config.appUrl, clock: clock);
  final ctx = ApiContext(
    config: config,
    db: db,
    auth: auth,
    social: social,
    mailer: theMailer,
    notifier: notifier,
    gamification: Gamification(db, clock),
    clock: clock,
    usersSheet: usersSheet,
  );
  await Seeder(db: db, config: config, hasher: hasher, clock: clock).run();
  // Depois do seed: sincroniza a planilha uma vez e acompanha as mudanças.
  if (usersSheet != null) await UsersXlsxMirror(usersSheet, log: log).attach(db);

  final ai = AiService(config: config, db: db, client: client);
  final reports = ReportService(db: db, clock: clock);

  final protected = Cascade(statusCodes: [404])
      .add(MeRoutes(ctx).router.call)
      .add(PortfolioRoutes(ctx).router.call)
      .add(ProjectsRoutes(ctx).router.call)
      .add(DeliveriesRoutes(ctx).router.call)
      .add(SourcesRoutes(ctx, client: client).router.call)
      .add(WorkspaceRoutes(ctx).router.call)
      .add(ReportRoutes(ctx, reports).router.call)
      .add(AiRoutes(ctx, ai).router.call)
      .add(AdminRoutes(ctx).router.call)
      .add((Request r) => jsonError(ApiError.notFound('Rota não encontrada.')))
      .handler;

  final root = Router(
    notFoundHandler: (Request r) => jsonError(ApiError.notFound('Rota não encontrada.')),
  );
  root.get('/health', (Request r) => jsonOk({'status': 'ok'}));
  root.mount('/v1/auth/', AuthRoutes(auth: auth, social: social, config: config).router.call);
  root.mount('/v1/ingest/', SourcesRoutes(ctx, client: client).ingestRouter.call);
  root.mount('/v1/exports/', ReportRoutes(ctx, reports).downloadRouter.call);
  root.mount('/v1/', const Pipeline().addMiddleware(requireAuth(auth)).addHandler(protected));

  final limiter = RateLimiter(perMinute: config.authRateLimitPerMinute, trustProxy: config.trustProxy);
  final handler = const Pipeline()
      .addMiddleware(errorMiddleware(onError: (e, st) => (log ?? print)('[erro] ${e.runtimeType}: $e')))
      .addMiddleware(securityHeaders())
      .addMiddleware(corsMiddleware(allowedOrigins: config.corsOrigins, isProduction: config.isProduction))
      .addMiddleware(_bodyLimit(1024 * 1024))
      .addMiddleware(limiter.middleware())
      .addMiddleware(accessLog(log ?? print))
      .addHandler(root.call);

  return Runtime(handler: handler, ctx: ctx, jobs: Jobs(ctx), ai: ai);
}

Middleware _bodyLimit(int maxBytes) {
  return (Handler inner) {
    return (Request request) {
      final length = request.contentLength;
      if (length != null && length > maxBytes) {
        return jsonError(ApiError(413, 'too_large', 'O envio é grande demais.'));
      }
      return inner(request);
    };
  };
}
