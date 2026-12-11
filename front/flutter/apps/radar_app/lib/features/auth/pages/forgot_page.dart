import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/state/providers.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../widgets/auth_scaffold.dart';

/// 1º passo da recuperação: pede o e-mail e dispara o código.
class ForgotPasswordPage extends ConsumerStatefulWidget {
  const ForgotPasswordPage({super.key});

  @override
  ConsumerState<ForgotPasswordPage> createState() => _ForgotPasswordPageState();
}

class _ForgotPasswordPageState extends ConsumerState<ForgotPasswordPage> {
  final _email = TextEditingController();
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _email.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final email = _email.text.trim();
    if (!isValidEmail(email)) {
      setState(() => _error = 'Informe um e-mail válido.');
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await ref.read(apiProvider).postMap('/v1/auth/forgot', data: {'email': email});
      if (!mounted) return;
      context.go('${Paths.code}?email=${Uri.encodeQueryComponent(email)}');
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() => _error = e.message);
      Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          const AuthHeading(
            title: 'Esqueceu sua senha?',
            subtitle: 'Informe seu e-mail corporativo. Vamos enviar um código para você criar uma nova senha.',
          ),
          if (_error != null) ...[InlineError(message: _error!), const SizedBox(height: 16)],
          RadarTextField(
            label: 'E-mail',
            caps: true,
            controller: _email,
            hint: 'voce@empresa.com',
            prefixIcon: Icons.mail_outline_rounded,
            keyboardType: TextInputType.emailAddress,
            autofocus: true,
            textInputAction: TextInputAction.done,
            onSubmitted: (_) => _submit(),
            autofillHints: const [AutofillHints.email],
          ),
          const SizedBox(height: 20),
          PrimaryButton(
            label: 'Enviar código',
            icon: Icons.mail_outline_rounded,
            expand: true,
            loading: _loading,
            onPressed: _submit,
          ),
          const SizedBox(height: 16),
          Divider(color: context.radar.border, height: 1),
          const SizedBox(height: 8),
          AuthBackLink(onTap: () => context.go(Paths.login)),
        ],
      ),
    );
  }
}
