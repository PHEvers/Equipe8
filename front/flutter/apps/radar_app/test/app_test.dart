import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:radar_app/app.dart';
import 'package:radar_app/core/network/api_client.dart';
import 'package:radar_app/core/network/api_exception.dart';
import 'package:radar_app/core/network/token_store.dart';
import 'package:radar_app/core/state/providers.dart';
import 'package:radar_app/core/widgets/radar_button.dart';

/// API de mentira: responde com o que o teste combinar, sem rede.
class FakeApi extends ApiClient {
  FakeApi(TokenStore tokens, this.handler) : super(baseUrl: 'http://fake', tokens: tokens);

  final Object? Function(String method, String path, Object? data) handler;
  final calls = <String>[];

  @override
  Future<Object?> request(String method, String path, {Object? data, Map<String, dynamic>? query}) async {
    calls.add('$method $path');
    return handler(method, path, data);
  }
}

const _developerMe = {
  'user': {
    'id': 'u1',
    'name': 'Rafael Dias',
    'username': 'rafael.dias',
    'email': 'rafael.dias@novacode.com.br',
    'role': 'desenvolvedor',
    'initials': 'RD',
    'hasPassword': true,
    'prefs': {'theme': 'dark', 'homePage': '/entregas'},
  },
  'gamification': <String, Object?>{},
  'permissions': {
    'myDeliveries': {'access': 'full'},
  },
};

Future<FakeApi> _pumpApp(
  WidgetTester tester, {
  required Object? Function(String method, String path, Object? data) handler,
  bool signedIn = false,
  Size size = const Size(1440, 900),
}) async {
  tester.view.physicalSize = size;
  tester.view.devicePixelRatio = 1;
  addTearDown(tester.view.reset);

  final tokens = MemoryTokenStore();
  if (signedIn) await tokens.save(access: 'a', refresh: 'r');
  final api = FakeApi(tokens, handler);

  await tester.pumpWidget(
    ProviderScope(
      retry: (retryCount, error) => null,
      overrides: [
        tokenStoreProvider.overrideWithValue(tokens),
        apiProvider.overrideWithValue(api),
      ],
      child: const RadarApp(),
    ),
  );
  await tester.pumpAndSettle();
  return api;
}

void main() {
  testWidgets('sem sessão abre a tela de login', (tester) async {
    await _pumpApp(tester, handler: (_, _, _) => <String, Object?>{});

    expect(find.text('Esqueci minha senha'), findsOneWidget);
    expect(find.text('Entrar'), findsWidgets);
  });

  testWidgets('login com campos vazios mostra aviso e não chama a API', (tester) async {
    final api = await _pumpApp(tester, handler: (_, _, _) => <String, Object?>{});

    await tester.tap(find.widgetWithText(PrimaryButton, 'Entrar'));
    await tester.pumpAndSettle();

    expect(find.textContaining('Informe usuário'), findsOneWidget);
    expect(api.calls.where((c) => c.contains('/v1/auth/login')), isEmpty);
  });

  testWidgets('login com senha errada mostra a mensagem do servidor', (tester) async {
    await _pumpApp(tester, handler: (method, path, _) {
      if (path == '/v1/auth/login') {
        throw const ApiException(message: 'Usuário ou senha incorretos.', status: 401, code: 'invalid_credentials');
      }
      return <String, Object?>{};
    });

    final fields = find.byType(TextField);
    await tester.enterText(fields.at(0), 'ana.lima');
    await tester.enterText(fields.at(1), 'errada');
    await tester.tap(find.widgetWithText(PrimaryButton, 'Entrar'));
    await tester.pumpAndSettle();

    expect(find.text('Usuário ou senha incorretos.'), findsWidgets); // toast + faixa inline
  });

  testWidgets('esqueci minha senha leva para a recuperação', (tester) async {
    await _pumpApp(tester, handler: (_, _, _) => <String, Object?>{});

    await tester.tap(find.text('Esqueci minha senha'));
    await tester.pumpAndSettle();

    expect(find.text('Esqueci minha senha'), findsNothing);
    expect(find.byType(TextField), findsWidgets);
  });

  testWidgets('com sessão salva vai direto para a página inicial', (tester) async {
    final api = await _pumpApp(
      tester,
      signedIn: true,
      handler: (method, path, _) => path == '/v1/me' ? _developerMe : <String, Object?>{},
    );

    expect(api.calls, contains('GET /v1/me'));
    expect(find.text('Esqueci minha senha'), findsNothing);
  });

  testWidgets('em tela estreita o app abre sem estourar o layout', (tester) async {
    await _pumpApp(
      tester,
      size: const Size(420, 800),
      handler: (_, _, _) => <String, Object?>{},
    );

    expect(tester.takeException(), isNull);
    expect(find.text('Esqueci minha senha'), findsOneWidget);
  });
}
