import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';

import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/radar_button.dart';
import '../widgets/auth_scaffold.dart';

class PasswordChangedPage extends StatelessWidget {
  const PasswordChangedPage({super.key});

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AuthHeading(
            icon: Icons.check_rounded,
            color: c.success,
            title: 'Senha redefinida!',
            subtitle:
                'Pronto. Você já pode entrar com a nova senha.\nPor segurança, encerramos as outras sessões abertas.',
          ),
          PrimaryButton(
            label: 'Ir para o login',
            icon: Icons.login_rounded,
            expand: true,
            onPressed: () => context.go(Paths.login),
          ),
        ],
      ),
    );
  }
}
