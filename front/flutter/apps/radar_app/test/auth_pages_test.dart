import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:radar_app/core/network/api_exception.dart';
import 'package:radar_app/core/router/destinations.dart';
import 'package:radar_app/core/widgets/radar_button.dart';

import 'helpers.dart';

Object? _offline(String method, String path, Object? data) =>
    path == '/v1/auth/config' ? authConfigOff : <String, Object?>{};

void main() {
  group('login', () {
    testWidgets('mostra os textos do Figma', (tester) async {
      await pumpRadar(tester, handler: _offline);

      expect(find.text('Bem-vindo de volta!'), findsOneWidget);
      expect(find.text('LOGIN'), findsOneWidget);
      expect(find.text('SENHA'), findsOneWidget);
      expect(find.text('Esqueci minha senha'), findsOneWidget);
      expect(find.textContaining('Problemas para acessar?'), findsOneWidget);
    });

    testWidgets('sem provedores configurados, não mostra botões sociais', (tester) async {
      await pumpRadar(tester, handler: _offline);

      expect(find.textContaining('Google'), findsNothing);
      expect(find.textContaining('Apple'), findsNothing);
      expect(find.textContaining('Microsoft'), findsNothing);
      expect(find.text('Criar conta'), findsNothing);
    });

    testWidgets('com Google e Apple ligados, mostra os botões e o cadastro', (tester) async {
      await pumpRadar(tester, handler: (m, path, d) {
        if (path == '/v1/auth/config') {
          return {...authConfigOff, 'google': true, 'apple': true, 'openSignup': true};
        }
        return <String, Object?>{};
      });

      expect(find.textContaining('Google'), findsWidgets);
      expect(find.textContaining('Apple'), findsWidgets);
      expect(find.text('Criar conta'), findsOneWidget);
      expect(tester.takeException(), isNull);
    });

    testWidgets('login certo envia usuário e senha para a API', (tester) async {
      final api = await pumpRadar(tester, handler: (m, path, d) {
        if (path == '/v1/auth/config') return authConfigOff;
        if (path == '/v1/auth/login') return {'accessToken': 'a', 'refreshToken': 'r', 'expiresIn': 900};
        if (path == '/v1/me') return fixture('director_me');
        return <String, Object?>{'items': <Object>[]};
      });

      final fields = find.byType(TextField);
      await tester.enterText(fields.at(0), 'ana.lima');
      await tester.enterText(fields.at(1), 'Radar@2026!');
      await tester.tap(find.widgetWithText(PrimaryButton, 'Entrar'));
      await tester.pumpAndSettle();

      final body = api.bodies['POST /v1/auth/login']! as Map;
      expect(body['login'], 'ana.lima');
      expect(body['password'], 'Radar@2026!');
      expect(api.calls, contains('GET /v1/me'));
      expect(find.text('Bem-vindo de volta!'), findsNothing);
    });
  });

  group('recuperação de senha', () {
    testWidgets('esqueci → código: envia o e-mail e abre "Verifique seu e-mail"', (tester) async {
      final api = await pumpRadar(tester, handler: _offline);

      await tester.tap(find.text('Esqueci minha senha'));
      await tester.pumpAndSettle();
      expect(find.text('Esqueceu sua senha?'), findsOneWidget);

      await tester.enterText(find.byType(TextField).first, 'ana.lima@novacode.com.br');
      await tester.tap(find.widgetWithText(PrimaryButton, 'Enviar código'));
      await tester.pumpAndSettle();

      expect(api.calls, contains('POST /v1/auth/forgot'));
      expect((api.bodies['POST /v1/auth/forgot']! as Map)['email'], 'ana.lima@novacode.com.br');
      expect(find.text('Verifique seu e-mail'), findsOneWidget);
      expect(find.textContaining('ana.lima@novacode.com.br'), findsOneWidget);
    });

    testWidgets('e-mail inválido não chama a API', (tester) async {
      final api = await pumpRadar(tester, handler: _offline);
      await goTo(tester, Paths.forgot);

      await tester.enterText(find.byType(TextField).first, 'nao-e-email');
      await tester.tap(find.widgetWithText(PrimaryButton, 'Enviar código'));
      await tester.pumpAndSettle();

      expect(find.text('Informe um e-mail válido.'), findsOneWidget);
      expect(api.calls.where((c) => c.contains('/forgot')), isEmpty);
    });

    testWidgets('código expirado mostra a tela "Código expirado"', (tester) async {
      await pumpRadar(tester, handler: (m, path, d) {
        if (path == '/v1/auth/verify-code') {
          throw const ApiException(message: 'Código expirado. Peça um novo.', status: 410, code: 'code_expired');
        }
        return _offline(m, path, d);
      });
      await goTo(tester, '${Paths.code}?email=ana.lima%40novacode.com.br');
      expect(find.text('Verifique seu e-mail'), findsOneWidget);

      await tester.enterText(find.byType(TextField).first, '123456');
      await tester.pumpAndSettle();

      expect(find.text('Código expirado'), findsOneWidget);
      expect(find.text('Enviar novo código'), findsOneWidget);
    });

    testWidgets('código errado mostra a mensagem e continua na tela', (tester) async {
      await pumpRadar(tester, handler: (m, path, d) {
        if (path == '/v1/auth/verify-code') {
          throw const ApiException(message: 'Código incorreto. Confira e tente de novo.', status: 400, code: 'invalid_code');
        }
        return _offline(m, path, d);
      });
      await goTo(tester, '${Paths.code}?email=ana.lima%40novacode.com.br');

      await tester.enterText(find.byType(TextField).first, '000000');
      await tester.pumpAndSettle();

      expect(find.text('Código incorreto. Confira e tente de novo.'), findsWidgets);
      expect(find.text('Verifique seu e-mail'), findsOneWidget);
    });

    testWidgets('código certo leva para "Crie uma nova senha"', (tester) async {
      await pumpRadar(tester, handler: (m, path, d) {
        if (path == '/v1/auth/verify-code') return {'resetToken': 'tok'};
        return _offline(m, path, d);
      });
      await goTo(tester, '${Paths.code}?email=ana.lima%40novacode.com.br');

      await tester.enterText(find.byType(TextField).first, '123456');
      await tester.pumpAndSettle();

      expect(find.text('Crie uma nova senha'), findsOneWidget);
    });

    testWidgets('nova senha mostra o medidor de força', (tester) async {
      await pumpRadar(tester, handler: _offline);
      await goTo(tester, Paths.newPassword, extra: 'tok');

      expect(find.text('Crie uma nova senha'), findsOneWidget);
      expect(find.text('Pelo menos 8 caracteres'), findsOneWidget);
      expect(find.text('Uma letra maiúscula'), findsOneWidget);
      expect(find.text('Um número'), findsOneWidget);
      expect(find.text('Um caractere especial'), findsOneWidget);

      final password = find.byType(TextField).first;
      await tester.enterText(password, 'abc');
      await tester.pump();
      expect(find.text('Fraca'), findsOneWidget);

      await tester.enterText(password, 'Senha12!');
      await tester.pump();
      expect(find.text('Média'), findsOneWidget);

      await tester.enterText(password, 'Senha1234!');
      await tester.pump();
      expect(find.text('Forte'), findsOneWidget);
    });

    testWidgets('senhas diferentes mantêm o botão desligado', (tester) async {
      await pumpRadar(tester, handler: _offline);
      await goTo(tester, Paths.newPassword, extra: 'tok');

      final fields = find.byType(TextField);
      await tester.enterText(fields.at(0), 'Senha1234!');
      await tester.enterText(fields.at(1), 'Senha1234?');
      await tester.pump();

      expect(find.text('As senhas não são iguais.'), findsOneWidget);
      final button = tester.widget<PrimaryButton>(find.widgetWithText(PrimaryButton, 'Redefinir senha'));
      expect(button.onPressed, isNull);
    });

    testWidgets('nova senha sem token volta para o início da recuperação', (tester) async {
      await pumpRadar(tester, handler: _offline);
      await goTo(tester, Paths.newPassword);
      expect(find.text('Esqueceu sua senha?'), findsOneWidget);
    });
  });

  group('tema', () {
    testWidgets('o alternador troca entre escuro e claro', (tester) async {
      await pumpRadar(tester, handler: _offline);

      ThemeMode mode() => tester.widget<MaterialApp>(find.byType(MaterialApp)).themeMode!;
      Brightness brightness() => Theme.of(tester.element(find.text('Bem-vindo de volta!'))).brightness;

      expect(mode(), ThemeMode.dark);
      expect(brightness(), Brightness.dark);

      await tester.tap(find.byTooltip('Tema claro'));
      await tester.pumpAndSettle();
      expect(mode(), ThemeMode.light);
      expect(brightness(), Brightness.light);

      await tester.tap(find.byTooltip('Tema escuro'));
      await tester.pumpAndSettle();
      expect(mode(), ThemeMode.dark);
    });
  });
}
