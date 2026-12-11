import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:radar_app/core/network/api_exception.dart';
import 'package:radar_app/core/router/destinations.dart';
import 'package:radar_app/core/widgets/radar_button.dart';
import 'package:radar_app/core/widgets/radar_fields.dart';

import 'helpers.dart';

const _newUserMe = {
  'user': {
    'id': 'u_nova',
    'name': 'Nova Pessoa',
    'username': 'nova.pessoa',
    'email': 'nova.pessoa@exemplo.com',
    'role': 'desenvolvedor',
    'initials': 'NP',
    'hasPassword': true,
    'phone': '+5547988887777',
    'prefs': {'theme': 'dark', 'homePage': '/entregas'},
  },
  'gamification': <String, Object?>{},
  'permissions': {
    'myDeliveries': {'access': 'full'},
  },
};

FakeHandler _server({bool microsoft = false, bool google = false, Object? Function(Object? data)? onRegister}) {
  return (method, path, data) {
    if (path == '/v1/auth/config') {
      return {...authConfigOff, 'openSignup': true, 'microsoft': microsoft, 'google': google};
    }
    if (path == '/v1/auth/register') {
      if (onRegister != null) return onRegister(data);
      return {'accessToken': 'a', 'refreshToken': 'r', 'expiresIn': 900, 'user': _newUserMe['user']};
    }
    if (path == '/v1/me') return _newUserMe;
    return <String, Object?>{'items': <Object>[]};
  };
}

/// Campo de texto pelo rótulo (o app mostra os rótulos em maiúsculas).
Finder _field(String label) {
  final byLabel = find.ancestor(
    of: find.byWidgetPredicate((w) => w is Text && (w.data == label || w.data == label.toUpperCase())),
    matching: find.byType(RadarTextField),
  );
  return find.descendant(of: byLabel.first, matching: find.byType(TextField));
}

Future<void> _fill(WidgetTester tester, String label, String text) async {
  final f = _field(label);
  await tester.ensureVisible(f);
  await tester.enterText(f, text);
  await tester.pump();
}

Future<void> _fillAll(WidgetTester tester, {String phone = '47988887777'}) async {
  await _fill(tester, 'Nome completo', 'Nova Pessoa');
  await _fill(tester, 'E-mail', 'nova.pessoa@exemplo.com');
  await _fill(tester, 'Telefone', phone);
  await _fill(tester, 'Usuário', 'Nova.Pessoa');
  await _fill(tester, 'Senha', 'Senha@Forte1');
  await _fill(tester, 'Confirmar senha', 'Senha@Forte1');
}

Future<void> _tapCreate(WidgetTester tester) async {
  final button = find.widgetWithText(PrimaryButton, 'Criar conta');
  await tester.ensureVisible(button);
  await tester.tap(button);
  await tester.pumpAndSettle();
}

void main() {
  testWidgets('cadastro mostra todos os campos', (tester) async {
    await pumpRadar(tester, handler: _server());
    await goTo(tester, Paths.register);

    for (final label in ['Nome completo', 'E-mail', 'Telefone', 'Usuário', 'Senha', 'Confirmar senha']) {
      expect(_field(label), findsOneWidget, reason: label);
    }
    expect(tester.takeException(), isNull);
  });

  testWidgets('telefone é formatado enquanto digita', (tester) async {
    await pumpRadar(tester, handler: _server());
    await goTo(tester, Paths.register);

    await _fill(tester, 'Telefone', '47999990000');
    expect(tester.widget<TextField>(_field('Telefone')).controller!.text, '(47) 99999-0000');

    await _fill(tester, 'Telefone', '4733334444');
    expect(tester.widget<TextField>(_field('Telefone')).controller!.text, '(47) 3333-4444');

    await _fill(tester, 'Telefone', '47abc9');
    final partial = tester.widget<TextField>(_field('Telefone')).controller!.text;
    expect(partial, isNot(contains('a')));
  });

  testWidgets('enviar chama /v1/auth/register com dados normalizados', (tester) async {
    final api = await pumpRadar(tester, handler: _server());
    await goTo(tester, Paths.register);

    await _fillAll(tester);
    await _tapCreate(tester);

    final body = api.bodies['POST /v1/auth/register'] as Map?;
    expect(body, isNotNull, reason: 'não chamou /v1/auth/register (${api.calls})');
    expect(body!['name'], 'Nova Pessoa');
    expect(body['email'], 'nova.pessoa@exemplo.com');
    expect(body['username'], 'nova.pessoa');
    expect(body['phone'], '+5547988887777');
    expect(body['password'], 'Senha@Forte1');
    expect(api.calls, contains('GET /v1/me'));
  });

  testWidgets('telefone inválido não envia', (tester) async {
    final api = await pumpRadar(tester, handler: _server());
    await goTo(tester, Paths.register);

    await _fillAll(tester, phone: '1234');
    await _tapCreate(tester);

    expect(api.calls.where((c) => c.contains('/register')), isEmpty);
  });

  testWidgets('e-mail já cadastrado mostra o erro do servidor', (tester) async {
    await pumpRadar(
      tester,
      handler: _server(onRegister: (_) {
        throw const ApiException(message: 'Este e-mail já tem acesso.', status: 409, code: 'email_taken');
      }),
    );
    await goTo(tester, Paths.register);

    await _fillAll(tester);
    await _tapCreate(tester);

    expect(find.text('Este e-mail já tem acesso.'), findsWidgets);
    expect(find.text('Criar conta'), findsWidgets); // continua na tela
  });

  testWidgets('botão Microsoft aparece quando config.microsoft é true', (tester) async {
    await pumpRadar(tester, handler: _server(microsoft: true));
    await goTo(tester, Paths.register);
    expect(find.textContaining('Microsoft'), findsWidgets);
    expect(find.textContaining('Google'), findsNothing);

    await goTo(tester, Paths.login);
    expect(find.textContaining('Microsoft'), findsWidgets);
  });

  testWidgets('sem Microsoft na config, o botão não aparece', (tester) async {
    await pumpRadar(tester, handler: _server(google: true));
    await goTo(tester, Paths.register);
    expect(find.textContaining('Microsoft'), findsNothing);
    expect(find.textContaining('Google'), findsWidgets);
  });

  testWidgets('cadastro em 390x844 sem estouro de layout', (tester) async {
    await pumpRadar(tester, size: const Size(390, 844), realFonts: true, handler: _server(microsoft: true, google: true));
    await goTo(tester, Paths.register);
    expect(tester.takeException(), isNull);
  });
}
