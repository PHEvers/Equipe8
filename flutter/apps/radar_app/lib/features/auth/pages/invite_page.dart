import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/network/json.dart';
import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../../../core/widgets/radar_states.dart';
import '../auth_controller.dart';
import '../auth_providers.dart';
import '../widgets/auth_scaffold.dart';

final RegExp _usernamePattern = RegExp(r'^[a-z0-9][a-z0-9._-]{2,29}$');

/// "Primeiro acesso": a pessoa convidada cria nome de usuário e senha.
class InvitePage extends ConsumerWidget {
  const InvitePage({super.key, required this.token});

  final String token;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    if (token.isEmpty) return const _InviteProblem(message: 'O link do convite está incompleto.');
    final info = ref.watch(inviteInfoProvider(token));
    return info.when(
      loading: () => const AuthScaffold(child: LoadingView()),
      error: (e, _) => _InviteProblem(message: errorMessage(e)),
      data: (data) => _InviteForm(token: token, info: data),
    );
  }
}

class _InviteProblem extends StatelessWidget {
  const _InviteProblem({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AuthHeading(title: 'Convite indisponível', subtitle: message),
          PrimaryButton(label: 'Ir para o login', expand: true, onPressed: () => context.go(Paths.login)),
        ],
      ),
    );
  }
}

class _InviteForm extends ConsumerStatefulWidget {
  const _InviteForm({required this.token, required this.info});

  final String token;
  final Json info;

  @override
  ConsumerState<_InviteForm> createState() => _InviteFormState();
}

class _InviteFormState extends ConsumerState<_InviteForm> {
  final _name = TextEditingController();
  final _username = TextEditingController();
  final _password = TextEditingController();
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _name.dispose();
    _username.dispose();
    _password.dispose();
    super.dispose();
  }

  bool get _valid =>
      _name.text.trim().length >= 2 &&
      _usernamePattern.hasMatch(_username.text.trim().toLowerCase()) &&
      PasswordPolicy.check(_password.text).isValid;

  Future<void> _submit() async {
    if (!_valid || _loading) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await ref
          .read(authProvider.notifier)
          .acceptInvite(
            token: widget.token,
            name: _name.text.trim(),
            username: _username.text.trim().toLowerCase(),
            password: _password.text,
          );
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
    final c = context.radar;
    final units = widget.info.strings('unitNames');
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AuthHeading(
            title: 'Primeiro acesso',
            subtitle:
                'Você foi convidado como ${widget.info.s('roleLabel')}${units.isEmpty ? '' : ' em ${units.join(', ')}'}. '
                'Crie seu usuário e sua senha.',
          ),
          if (_error != null) ...[InlineError(message: _error!), const SizedBox(height: 16)],
          RadarTextField(
            label: 'E-mail do convite',
            controller: TextEditingController(text: widget.info.s('email')),
            enabled: false,
            prefixIcon: Icons.mail_outline_rounded,
          ),
          const SizedBox(height: 16),
          RadarTextField(
            label: 'Nome completo',
            controller: _name,
            textInputAction: TextInputAction.next,
            autofillHints: const [AutofillHints.name],
            onChanged: (_) => setState(() {}),
          ),
          const SizedBox(height: 16),
          RadarTextField(
            label: 'Usuário',
            controller: _username,
            hint: 'nome.sobrenome',
            helper: 'De 3 a 30 letras minúsculas, números, ponto, hífen ou sublinhado.',
            textInputAction: TextInputAction.next,
            autofillHints: const [AutofillHints.newUsername],
            onChanged: (_) => setState(() {}),
          ),
          const SizedBox(height: 16),
          PasswordField(
            label: 'Senha',
            controller: _password,
            newPassword: true,
            textInputAction: TextInputAction.done,
            onChanged: (_) => setState(() {}),
            onSubmitted: (_) => _submit(),
          ),
          const SizedBox(height: 12),
          PasswordStrengthMeter(password: _password.text),
          const SizedBox(height: 24),
          PrimaryButton(label: 'Criar acesso', expand: true, loading: _loading, onPressed: _valid ? _submit : null),
          const SizedBox(height: 8),
          Center(
            child: Text('O convite vale por 7 dias.', style: TextStyle(fontSize: 12, color: c.textMuted)),
          ),
        ],
      ),
    );
  }
}
