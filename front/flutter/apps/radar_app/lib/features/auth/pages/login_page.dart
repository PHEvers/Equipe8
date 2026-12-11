import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../../core/config/app_config.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../auth_controller.dart';
import '../auth_providers.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/social_buttons.dart';

class LoginPage extends ConsumerStatefulWidget {
  const LoginPage({super.key, this.initialError});

  /// Mensagem vinda de um redirecionamento (ex.: login social recusado).
  final String? initialError;

  @override
  ConsumerState<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends ConsumerState<LoginPage> {
  final _login = TextEditingController();
  final _password = TextEditingController();
  bool _loading = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _error = widget.initialError ?? ref.read(authProvider).message;
  }

  @override
  void dispose() {
    _login.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (_loading) return;
    if (_login.text.trim().isEmpty || _password.text.isEmpty) {
      setState(() => _error = 'Informe usuário (ou e-mail) e senha.');
      Toast.show(context, _error!, error: true, title: 'Faltam dados');
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await ref.read(authProvider.notifier).login(_login.text, _password.text);
      // O roteador leva para a página inicial quando o login conclui.
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() => _error = e.message);
      Toast.show(context, e.message, error: true, title: 'Não foi possível entrar');
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _support() async {
    if (AppConfig.supportEmail.isEmpty) {
      Toast.show(context, 'Procure o administrador do Radar na sua empresa para recuperar o acesso.');
      return;
    }
    await launchUrl(Uri(scheme: 'mailto', path: AppConfig.supportEmail, query: 'subject=Acesso ao Radar'));
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final config = ref.watch(authConfigProvider).value;
    final openSignup = config?['openSignup'] == true;
    // Botões sociais só aparecem quando o servidor tem o provedor configurado
    // (o Figma não mostra; assim a tela padrão fica igual ao design).
    final providers = enabledSocialProviders(config);
    return AuthScaffold(
      child: AutofillGroup(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const AuthHeading(
              title: 'Bem-vindo de volta!',
              subtitle: 'Entre com suas credenciais para acessar o Radar.',
            ),
            RadarTextField(
              label: 'Login',
              caps: true,
              controller: _login,
              hint: 'seu.usuario',
              prefixIcon: Icons.person_outline_rounded,
              autofocus: true,
              textInputAction: TextInputAction.next,
              keyboardType: TextInputType.emailAddress,
              autofillHints: const [AutofillHints.username],
              enabled: !_loading,
            ),
            const SizedBox(height: 16),
            PasswordField(
              label: 'Senha',
              caps: true,
              hint: '••••••••',
              controller: _password,
              errorText: _error != null && _password.text.isNotEmpty ? '' : null,
              textInputAction: TextInputAction.done,
              onSubmitted: (_) => _submit(),
              labelTrailing: _InlineLink(label: 'Esqueci minha senha', onTap: () => context.go(Paths.forgot)),
            ),
            const SizedBox(height: 20),
            PrimaryButton(
              label: 'Entrar',
              icon: Icons.login_rounded,
              expand: true,
              loading: _loading,
              onPressed: _submit,
            ),
            const SizedBox(height: 20),
            Divider(color: c.border, height: 1),
            const SizedBox(height: 16),
            Wrap(
              alignment: WrapAlignment.center,
              crossAxisAlignment: WrapCrossAlignment.center,
              children: [
                Text('Problemas para acessar? ', style: TextStyle(fontSize: 13, color: c.textMuted)),
                _InlineLink(label: 'Fale com o suporte', onTap: _support),
              ],
            ),
            if (providers.isNotEmpty) ...[
              const SizedBox(height: 20),
              const OrDivider(),
              const SizedBox(height: 20),
              SocialButtons(providers: providers, enabled: !_loading, mock: config?['mock'] == true),
            ],
            if (openSignup) ...[
              const SizedBox(height: 12),
              Wrap(
                alignment: WrapAlignment.center,
                crossAxisAlignment: WrapCrossAlignment.center,
                children: [
                  Text('Ainda não tem acesso? ', style: TextStyle(fontSize: 13, color: c.textMuted)),
                  TextLinkButton(label: 'Criar conta', onPressed: () => context.go(Paths.register)),
                ],
              ),
            ],
          ],
        ),
      ),
    );
  }
}

/// Link de texto pequeno em ciano (sem o espaçamento de um TextButton).
class _InlineLink extends StatelessWidget {
  const _InlineLink({required this.label, required this.onTap});

  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      link: true,
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(4),
        child: Padding(
          padding: const EdgeInsets.symmetric(vertical: 2),
          child: Text(
            label,
            style: TextStyle(fontSize: 13, fontWeight: FontWeight.w600, color: context.radar.accent),
          ),
        ),
      ),
    );
  }
}
