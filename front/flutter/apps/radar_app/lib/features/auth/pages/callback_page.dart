import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/radar_states.dart';
import '../auth_controller.dart';
import '../widgets/auth_scaffold.dart';

/// Volta do login com Google/Apple: troca o código de uso único por tokens.
class AuthCallbackPage extends ConsumerStatefulWidget {
  const AuthCallbackPage({super.key, required this.code});

  final String? code;

  @override
  ConsumerState<AuthCallbackPage> createState() => _AuthCallbackPageState();
}

class _AuthCallbackPageState extends ConsumerState<AuthCallbackPage> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _run());
  }

  Future<void> _run() async {
    final code = widget.code;
    if (code == null || code.isEmpty) {
      _fail('Não recebemos o código de login. Tente de novo.');
      return;
    }
    try {
      await ref.read(authProvider.notifier).exchange(code);
      // O roteador leva para a página inicial.
    } on ApiException catch (e) {
      _fail(e.message);
    }
  }

  void _fail(String message) {
    if (!mounted) return;
    context.go('${Paths.login}?error=${Uri.encodeQueryComponent(message)}');
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return AuthScaffold(
      child: Column(
        children: [
          const LoadingView(),
          Text('Concluindo o login…', style: TextStyle(color: c.textMuted)),
        ],
      ),
    );
  }
}
