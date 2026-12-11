import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:radar_core/radar_core.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../auth_controller.dart';
import '../widgets/auth_scaffold.dart';

/// "Complete seu cadastro": aparece logo após o login quando a conta ainda
/// não tem telefone (ex.: criada pelo Google, Apple ou Microsoft).
class CompleteProfilePage extends ConsumerStatefulWidget {
  const CompleteProfilePage({super.key});

  @override
  ConsumerState<CompleteProfilePage> createState() => _CompleteProfilePageState();
}

class _CompleteProfilePageState extends ConsumerState<CompleteProfilePage> {
  final _phone = TextEditingController();
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _phone.dispose();
    super.dispose();
  }

  bool get _valid => normalizeBrPhone(_phone.text) != null;

  Future<void> _submit() async {
    if (_loading) return;
    final phone = normalizeBrPhone(_phone.text);
    if (phone == null) {
      setState(() => _error = 'Informe um telefone válido com DDD, ex.: (47) 99999-0000.');
      Toast.show(context, _error!, error: true, title: 'Telefone inválido');
      return;
    }
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await ref.read(authProvider.notifier).saveProfile(phone: phone);
      // Com o telefone salvo, o roteador leva para a página inicial.
    } on ApiException catch (e) {
      if (!mounted) return;
      setState(() => _error = e.message);
      Toast.show(context, e.message, error: true, title: 'Não foi possível salvar');
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final user = ref.watch(sessionProvider)?.user;
    final digits = _phone.text.replaceAll(RegExp(r'[^0-9]'), '');
    final showBad = digits.length >= 10 && !_valid;
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AuthHeading(
            icon: Icons.phone_iphone_rounded,
            title: 'Complete seu cadastro',
            subtitle: user == null
                ? 'Falta só o seu telefone para terminar.'
                : 'Olá, ${user.firstName}! Falta só o seu telefone para terminar.',
          ),
          if (user != null) ...[
            Text(
              user.email,
              textAlign: TextAlign.center,
              style: TextStyle(color: c.textMuted, fontSize: 13),
            ),
            const SizedBox(height: 16),
          ],
          RadarTextField(
            label: 'Telefone',
            caps: true,
            controller: _phone,
            hint: '(47) 99999-0000',
            prefixIcon: Icons.phone_outlined,
            autofocus: true,
            keyboardType: TextInputType.phone,
            textInputAction: TextInputAction.done,
            autofillHints: const [AutofillHints.telephoneNumber],
            inputFormatters: const [BrPhoneInputFormatter()],
            enabled: !_loading,
            errorText: _error ?? (showBad ? 'Telefone inválido. Use DDD + número.' : null),
            onChanged: (_) => setState(() => _error = null),
            onSubmitted: (_) => _submit(),
          ),
          const SizedBox(height: 24),
          PrimaryButton(
            label: 'Salvar e continuar',
            icon: Icons.check_rounded,
            expand: true,
            loading: _loading,
            onPressed: _valid ? _submit : null,
          ),
          const SizedBox(height: 16),
          AuthBackLink(
            label: 'Sair',
            onTap: () => ref.read(authProvider.notifier).logout(),
          ),
        ],
      ),
    );
  }
}
