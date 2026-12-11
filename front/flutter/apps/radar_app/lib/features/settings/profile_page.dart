import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/theme/theme_mode_controller.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_fields.dart';
import '../../core/widgets/radar_states.dart';
import '../auth/auth_controller.dart';
import 'settings_providers.dart';

/// Meu perfil: dados, preferências, senha e sessões abertas.
class ProfilePage extends ConsumerStatefulWidget {
  const ProfilePage({super.key});

  @override
  ConsumerState<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends ConsumerState<ProfilePage> {
  late final TextEditingController _name;
  late final TextEditingController _phone;
  late final TextEditingController _job;
  late final TextEditingController _github;
  final _current = TextEditingController();
  final _next = TextEditingController();
  bool _savingProfile = false;
  bool _savingPassword = false;
  String? _passwordError;

  @override
  void initState() {
    super.initState();
    final user = ref.read(sessionProvider)!.user;
    _name = TextEditingController(text: user.name);
    _phone = TextEditingController(text: user.phone.isEmpty ? '' : formatBrPhone(user.phone));
    _job = TextEditingController(text: user.jobTitle);
    _github = TextEditingController(text: user.githubLogin);
  }

  @override
  void dispose() {
    _name.dispose();
    _phone.dispose();
    _job.dispose();
    _github.dispose();
    _current.dispose();
    _next.dispose();
    super.dispose();
  }

  /// Telefone vazio é permitido no perfil; preenchido precisa ser válido.
  bool get _phoneInvalid => _phone.text.trim().isNotEmpty && normalizeBrPhone(_phone.text) == null;

  Future<void> _saveProfile() async {
    if (_phoneInvalid) {
      Toast.show(context, 'Informe um telefone válido com DDD, ex.: (47) 99999-0000.',
          error: true, title: 'Telefone inválido');
      return;
    }
    setState(() => _savingProfile = true);
    try {
      final phone = _phone.text.trim();
      await ref.read(authProvider.notifier).saveProfile(
            name: _name.text.trim(),
            phone: phone.isEmpty ? '' : normalizeBrPhone(phone)!,
            jobTitle: _job.text.trim(),
            githubLogin: _github.text.trim(),
          );
      if (mounted) Toast.show(context, 'Perfil salvo.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true, title: 'Não foi possível salvar');
    } finally {
      if (mounted) setState(() => _savingProfile = false);
    }
  }

  Future<void> _savePref(Json prefs) async {
    try {
      await ref.read(authProvider.notifier).savePrefs(prefs);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _changePassword() async {
    setState(() {
      _savingPassword = true;
      _passwordError = null;
    });
    try {
      await ref.read(apiProvider).postMap('/v1/me/password', data: {'current': _current.text, 'next': _next.text});
      _current.clear();
      _next.clear();
      ref.invalidate(sessionsProvider);
      if (mounted) Toast.show(context, 'Senha alterada. As outras sessões foram encerradas.');
    } on ApiException catch (e) {
      if (mounted) setState(() => _passwordError = e.message);
    } finally {
      if (mounted) setState(() => _savingPassword = false);
    }
  }

  Future<void> _revoke(String id) async {
    try {
      await ref.read(apiProvider).delete('/v1/me/sessions/$id');
      ref.invalidate(sessionsProvider);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _revokeOthers() async {
    final ok = await confirmDialog(
      context,
      title: 'Sair dos outros aparelhos',
      message: 'Você continuará conectado só neste aparelho.',
      confirmLabel: 'Sair dos outros',
    );
    if (!ok) return;
    try {
      await ref.read(apiProvider).postMap('/v1/me/sessions/revoke-others');
      ref.invalidate(sessionsProvider);
      if (mounted) Toast.show(context, 'Pronto. Os outros aparelhos foram desconectados.');
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final session = ref.watch(sessionProvider);
    if (session == null) return const SizedBox.shrink();
    final user = session.user;
    final sessions = ref.watch(sessionsProvider);
    final theme = ref.watch(themeModeProvider);
    final passwordOk = PasswordPolicy.check(_next.text).isValid && _current.text.isNotEmpty;

    return RadarPage(
      title: 'Meu perfil',
      maxWidth: 980,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          SectionCard(
            title: 'Dados pessoais',
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    InitialsAvatar(initials: user.initials, size: 52),
                    const SizedBox(width: 14),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(user.email),
                          Text('@${user.username} · ${session.role.label}${user.allUnits ? ' · todas as unidades' : (user.unitNames.isEmpty ? '' : ' · ${user.unitNames.join(', ')}')}',
                              style: TextStyle(color: c.textMuted, fontSize: 13)),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                ResponsiveGrid(
                  minItemWidth: 280,
                  maxColumns: 2,
                  children: [
                    RadarTextField(label: 'Nome', controller: _name),
                    RadarTextField(label: 'Cargo', controller: _job),
                    RadarTextField(
                      label: 'Telefone',
                      controller: _phone,
                      hint: '(47) 99999-0000',
                      keyboardType: TextInputType.phone,
                      inputFormatters: const [BrPhoneInputFormatter()],
                      errorText: _phoneInvalid && _phone.text.replaceAll(RegExp(r'[^0-9]'), '').length >= 10
                          ? 'Telefone inválido. Use DDD + número.'
                          : null,
                      onChanged: (_) => setState(() {}),
                    ),
                    RadarTextField(
                      label: 'Usuário no GitHub',
                      controller: _github,
                      helper: 'O Radar usa para reconhecer os seus commits e PRs.',
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                Align(
                  alignment: Alignment.centerLeft,
                  child: PrimaryButton(label: 'Salvar dados', loading: _savingProfile, onPressed: _saveProfile),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          SectionCard(
            title: 'Preferências',
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                const Text('Tema'),
                const SizedBox(height: 6),
                SegmentedButton<ThemeMode>(
                  segments: const [
                    ButtonSegment(value: ThemeMode.light, label: Text('Claro'), icon: Icon(Icons.light_mode_outlined)),
                    ButtonSegment(value: ThemeMode.dark, label: Text('Escuro'), icon: Icon(Icons.dark_mode_outlined)),
                    ButtonSegment(value: ThemeMode.system, label: Text('Do aparelho'), icon: Icon(Icons.settings_suggest_outlined)),
                  ],
                  selected: {theme},
                  onSelectionChanged: (v) {
                    ref.read(themeModeProvider.notifier).set(v.first);
                    _savePref({'theme': ThemeModeController.wire(v.first)});
                  },
                ),
                const SizedBox(height: 16),
                DropdownButtonFormField<String>(
                  initialValue: RadarNav.homeOf(session),
                  isExpanded: true,
                  decoration: const InputDecoration(labelText: 'Página inicial', helperText: 'A tela que abre logo depois do login.'),
                  items: [
                    for (final d in RadarNav.homeChoices(session)) DropdownMenuItem(value: d.path, child: Text(d.label)),
                  ],
                  onChanged: (v) {
                    if (v != null) _savePref({'homePage': v});
                  },
                ),
                const SizedBox(height: 16),
                const Text('Densidade'),
                const SizedBox(height: 6),
                SegmentedButton<String>(
                  segments: const [
                    ButtonSegment(value: 'comfortable', label: Text('Confortável')),
                    ButtonSegment(value: 'compact', label: Text('Compacta')),
                  ],
                  selected: {user.prefs.density},
                  onSelectionChanged: (v) => _savePref({'density': v.first}),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          SectionCard(
            title: 'Senha',
            child: !user.hasPassword
                ? Text(
                    'Sua conta entra com ${user.providers.isEmpty ? 'login social' : user.providers.join(' e ')} e não tem senha própria. '
                    'Para criar uma, use "Esqueci minha senha" na tela de login.',
                    style: TextStyle(color: c.textMuted),
                  )
                : Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      if (_passwordError != null) Padding(padding: const EdgeInsets.only(bottom: 12), child: Text(_passwordError!, style: TextStyle(color: c.danger))),
                      PasswordField(label: 'Senha atual', controller: _current, onChanged: (_) => setState(() {})),
                      const SizedBox(height: 12),
                      PasswordField(label: 'Nova senha', controller: _next, newPassword: true, onChanged: (_) => setState(() {})),
                      const SizedBox(height: 12),
                      PasswordStrengthMeter(password: _next.text),
                      const SizedBox(height: 16),
                      Align(
                        alignment: Alignment.centerLeft,
                        child: PrimaryButton(label: 'Alterar senha', loading: _savingPassword, onPressed: passwordOk ? _changePassword : null),
                      ),
                    ],
                  ),
          ),
          const SizedBox(height: 16),
          SectionCard(
            title: 'Aparelhos conectados',
            trailing: TextLinkButton(label: 'Sair dos outros', onPressed: _revokeOthers),
            child: AsyncBody<Json>(
              value: sessions,
              onRetry: () => ref.invalidate(sessionsProvider),
              builder: (json) {
                final items = json.list('items');
                return Column(
                  children: [
                    for (final s in items)
                      ListTile(
                        dense: true,
                        contentPadding: EdgeInsets.zero,
                        leading: Icon(s.b('current') ? Icons.computer_rounded : Icons.devices_other_rounded),
                        title: Text(s.s('device', 'Aparelho')),
                        subtitle: Text('Último uso ${Fmt.ago(s.sOrNull('lastUsedAt'))}'),
                        trailing: s.b('current')
                            ? const RadarBadge(label: 'Este aparelho', tone: BadgeTone.success)
                            : TextLinkButton(label: 'Desconectar', color: c.danger, onPressed: () => _revoke(s.s('id'))),
                      ),
                  ],
                );
              },
            ),
          ),
          const SizedBox(height: 16),
          SecondaryButton(
            label: 'Sair da conta',
            icon: Icons.logout_rounded,
            danger: true,
            onPressed: () => ref.read(authProvider.notifier).logout(),
          ),
        ],
      ),
    );
  }
}
