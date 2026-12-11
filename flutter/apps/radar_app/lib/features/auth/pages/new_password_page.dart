import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/state/providers.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../widgets/auth_scaffold.dart';

/// 3º passo: criar a nova senha (barra de força + 4 regras).
class NewPasswordPage extends ConsumerStatefulWidget {
  const NewPasswordPage({super.key, required this.resetToken});

  final String resetToken;

  @override
  ConsumerState<NewPasswordPage> createState() => _NewPasswordPageState();
}

class _NewPasswordPageState extends ConsumerState<NewPasswordPage> {
  final _password = TextEditingController();
  final _confirm = TextEditingController();
  bool _loading = false;
  bool _expired = false;
  String? _error;

  @override
  void dispose() {
    _password.dispose();
    _confirm.dispose();
    super.dispose();
  }

  bool get _valid => PasswordPolicy.check(_password.text).isValid && _password.text == _confirm.text;

  Future<void> _submit() async {
    if (!_valid || _loading) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await ref
          .read(apiProvider)
          .postMap('/v1/auth/reset', data: {'resetToken': widget.resetToken, 'password': _password.text});
      if (!mounted) return;
      context.go(Paths.passwordChanged);
    } on ApiException catch (e) {
      if (!mounted) return;
      if (e.code == 'code_expired') {
        setState(() => _expired = true);
        return;
      }
      setState(() => _error = e.message);
      Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final mismatch = _confirm.text.isNotEmpty && _confirm.text != _password.text;
    if (_expired) {
      return AuthScaffold(
        child: CodeExpiredView(onResend: () => context.go(Paths.forgot), onBack: () => context.go(Paths.login)),
      );
    }
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          const AuthHeading(title: 'Crie uma nova senha', subtitle: 'Ela precisa ser diferente das últimas 3 senhas.'),
          if (_error != null) ...[InlineError(message: _error!), const SizedBox(height: 16)],
          PasswordField(
            label: 'Nova senha',
            caps: true,
            controller: _password,
            newPassword: true,
            autofocus: true,
            textInputAction: TextInputAction.next,
            onChanged: (_) => setState(() {}),
          ),
          const SizedBox(height: 12),
          PasswordStrengthMeter(password: _password.text),
          const SizedBox(height: 16),
          PasswordField(
            label: 'Confirmar senha',
            caps: true,
            controller: _confirm,
            newPassword: true,
            textInputAction: TextInputAction.done,
            errorText: mismatch ? 'As senhas não são iguais.' : null,
            onChanged: (_) => setState(() {}),
            onSubmitted: (_) => _submit(),
          ),
          const SizedBox(height: 24),
          PrimaryButton(
            label: 'Redefinir senha',
            icon: Icons.key_rounded,
            expand: true,
            loading: _loading,
            onPressed: _valid ? _submit : null,
          ),
        ],
      ),
    );
  }
}
