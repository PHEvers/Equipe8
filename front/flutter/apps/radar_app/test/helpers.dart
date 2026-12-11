import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_app/app.dart';
import 'package:radar_app/core/network/api_client.dart';
import 'package:radar_app/core/network/token_store.dart';
import 'package:radar_app/core/router/app_router.dart';
import 'package:radar_app/core/state/providers.dart';

typedef FakeHandler = Object? Function(String method, String path, Object? data);

/// API de mentira: responde com o que o teste combinar, sem rede.
/// Guarda as chamadas (e os corpos enviados) para conferência.
class FakeApi extends ApiClient {
  FakeApi(TokenStore tokens, this.handler) : super(baseUrl: 'http://fake', tokens: tokens);

  final FakeHandler handler;
  final calls = <String>[];
  final bodies = <String, Object?>{};

  @override
  Future<Object?> request(String method, String path, {Object? data, Map<String, dynamic>? query}) async {
    calls.add('$method $path');
    bodies['$method $path'] = data;
    return handler(method, path, data);
  }
}

/// Lê um JSON gravado em test/fixtures (respostas reais da API de demonstração).
Map<String, Object?> fixture(String name) =>
    (jsonDecode(File('test/fixtures/$name.json').readAsStringSync()) as Map).cast<String, Object?>();

/// Configuração de login (/v1/auth/config) com tudo desligado.
const Map<String, Object?> authConfigOff = {
  'google': false,
  'apple': false,
  'microsoft': false,
  'openSignup': false,
  'mock': false,
  'ai': 'local',
};

bool _fontsLoaded = false;

/// Carrega a fonte Inter de verdade (o padrão dos testes é uma fonte de
/// blocos, bem mais larga, que gera falsos estouros de layout).
Future<void> loadAppFonts() async {
  if (_fontsLoaded) return;
  final loader = FontLoader('Inter');
  for (final w in ['Regular', 'Medium', 'SemiBold', 'Bold', 'ExtraBold']) {
    final bytes = File('assets/fonts/Inter-$w.ttf').readAsBytesSync();
    loader.addFont(Future.value(ByteData.sublistView(bytes)));
  }
  await loader.load();
  _fontsLoaded = true;
}

Future<FakeApi> pumpRadar(
  WidgetTester tester, {
  required FakeHandler handler,
  bool signedIn = false,
  Size size = const Size(1440, 900),
  bool realFonts = false,
}) async {
  if (realFonts) await tester.runAsync(loadAppFonts);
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

ProviderContainer containerOf(WidgetTester tester) =>
    ProviderScope.containerOf(tester.element(find.byType(RadarApp)));

/// Navega direto para uma rota do app.
Future<void> goTo(WidgetTester tester, String location, {Object? extra}) async {
  final GoRouter router = containerOf(tester).read(routerProvider);
  router.go(location, extra: extra);
  await tester.pumpAndSettle();
}
