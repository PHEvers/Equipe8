import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../auth_controller.dart';
import '../auth_providers.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/social_buttons.dart';

final RegExp _usernamePattern = RegExp(r'^[a-z0-9][a-z0-9._-]{2,29}$');

/// Cadastro aberto (só funciona se o servidor tiver ALLOW_OPEN_SIGNUP=true).
///
/// Pede nome, e-mail, telefone, usuário e senha. Também oferece cadastro
/// com Google, Apple ou Microsoft (quando ligados no servidor); nesse caso o
/// telefone é pedido depois, na tela "Complete seu cadastro".
class RegisterPage extends ConsumerStatefulWidget {
  const RegisterPage({super.key});

  @override
  ConsumerState<RegisterPage> createState() => _RegisterPageState();
}

class _RegisterPageState extends ConsumerState<RegisterPage> {
  final _name = TextEditingController();
  final _email = TextEditingController();
  final _phone = TextEditingController();
  final _username = TextEditingController();
  final _password = TextEditingController();
  final _confirm = TextEditingController();
  bool _loading = false;
  String? _error;

  /// Campo com erro vindo da API (ex.: e-mail já cadastrado).
  String? _fieldErrorKey;

  @override
  void dispose() {
    _name.dispose();
    _email.dispose();
    _phone.dispose();
    _username.dispose();
    _password.dispose();
    _confirm.dispose();
    super.dispose();
  }

  bool get _phoneOk => normalizeBrPhone(_phone.text) != null;
  bool get _usernameOk => _usernamePattern.hasMatch(_username.text.trim().toLowerCase());

  bool get _valid =>
      _name.text.trim().length >= 2 &&
      isValidEmail(_email.text) &&
      _phoneOk &&
      _usernameOk &&
      PasswordPolicy.check(_password.text).isValid &&
      _password.text == _confirm.text;

  void _changed(String _) => setState(() => _fieldErrorKey = null);

  Future<void> _submit() async {
    if (_loading) return;
    if (!_valid) {
      Toast.show(context, 'Confira os campos destacados.', error: true, title: 'Faltam dados');
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
      _fieldErrorKey = null;
    });
    try {
      await ref
          .read(authProvider.notifier)
          .register(
            name: _name.text.trim(),
            username: _username.text.trim().toLowerCase(),
            email: _email.text.trim(),
            phone: normalizeBrPhone(_phone.text)!,
            password: _password.text,
          );
      // O roteador leva para a página inicial quando o cadastro conclui.
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() {
        _error = e.message;
        _fieldErrorKey = switch (e.code) {
          'email_taken' || 'invalid_email' => 'email',
          'username_taken' || 'invalid_username' => 'username',
          'invalid_phone' => 'phone',
          'weak_password' || 'password_too_long' => 'password',
          'invalid_name' => 'name',
          _ => null,
        };
      });
      Toast.show(context, e.message, error: true, title: 'Não foi possível criar a conta');
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  String? _apiError(String key) => _fieldErrorKey == key ? _error : null;

  @override
  Widget build(BuildContext context) {
    final config = ref.watch(authConfigProvider).value;
    final open = config?['openSignup'] == true;
    final providers = enabledSocialProviders(config);

    final emailBad = _email.text.trim().isNotEmpty && !isValidEmail(_email.text);
    final phoneDigits = _phone.text.replaceAll(RegExp(r'[^0-9]'), '');
    final phoneBad = phoneDigits.length >= 10 && !_phoneOk;
    final userBad = _username.text.trim().isNotEmpty && !_usernameOk;
    final mismatch = _confirm.text.isNotEmpty && _confirm.text != _password.text;

    return AuthScaffold(
      maxWidth: 480,
      child: AutofillGroup(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            AuthHeading(
              title: 'Criar conta',
              subtitle: open
                  ? 'Seu acesso começa com o menor perfil. A diretoria pode ajustar depois.'
                  : 'O cadastro aberto está desligado neste servidor. Peça um convite à diretoria.',
            ),
            if (_error != null && _fieldErrorKey == null) ...[InlineError(message: _error!), const SizedBox(height: 16)],
            if (open) ...[
              RadarTextField(
                label: 'Nome completo',
                caps: true,
                controller: _name,
                hint: 'Maria Silva',
                prefixIcon: Icons.badge_outlined,
                autofocus: true,
                textInputAction: TextInputAction.next,
                autofillHints: const [AutofillHints.name],
                enabled: !_loading,
                errorText: _apiError('name'),
                onChanged: _changed,
              ),
              const SizedBox(height: 16),
              RadarTextField(
                label: 'E-mail',
                caps: true,
                controller: _email,
                hint: 'voce@empresa.com.br',
                prefixIcon: Icons.mail_outline_rounded,
                keyboardType: TextInputType.emailAddress,
                textInputAction: TextInputAction.next,
                autofillHints: const [AutofillHints.email],
                enabled: !_loading,
                errorText: _apiError('email') ?? (emailBad ? 'Informe um e-mail válido.' : null),
                onChanged: _changed,
              ),
              const SizedBox(height: 16),
              RadarTextField(
                label: 'Telefone',
                caps: true,
                controller: _phone,
                hint: '(47) 99999-0000',
                prefixIcon: Icons.phone_outlined,
                keyboardType: TextInputType.phone,
                textInputAction: TextInputAction.next,
                autofillHints: const [AutofillHints.telephoneNumber],
                inputFormatters: const [BrPhoneInputFormatter()],
                enabled: !_loading,
                errorText: _apiError('phone') ?? (phoneBad ? 'Telefone inválido. Use DDD + número.' : null),
                onChanged: _changed,
              ),
              const SizedBox(height: 16),
              RadarTextField(
                label: 'Usuário',
                caps: true,
                controller: _username,
                hint: 'nome.sobrenome',
                prefixIcon: Icons.person_outline_rounded,
                textInputAction: TextInputAction.next,
                autofillHints: const [AutofillHints.newUsername],
                enabled: !_loading,
                errorText: _apiError('username') ??
                    (userBad ? 'Use de 3 a 30 letras minúsculas, números, ponto, hífen ou sublinhado.' : null),
                onChanged: _changed,
              ),
              const SizedBox(height: 16),
              PasswordField(
                label: 'Senha',
                caps: true,
                controller: _password,
                newPassword: true,
                textInputAction: TextInputAction.next,
                errorText: _apiError('password'),
                onChanged: _changed,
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
                onChanged: _changed,
                onSubmitted: (_) => _submit(),
              ),
              const SizedBox(height: 24),
              PrimaryButton(
                label: 'Criar conta',
                icon: Icons.person_add_alt_1_rounded,
                expand: true,
                loading: _loading,
                onPressed: _valid ? _submit : null,
              ),
              if (providers.isNotEmpty) ...[
                const SizedBox(height: 20),
                const OrDivider(),
                const SizedBox(height: 20),
                SocialButtons(
                  providers: providers,
                  verb: 'Cadastrar com',
                  enabled: !_loading,
                  mock: config?['mock'] == true,
                ),
              ],
            ],
            const SizedBox(height: 16),
            AuthBackLink(onTap: () => context.go(Paths.login)),
          ],
        ),
      ),
    );
  }
}
