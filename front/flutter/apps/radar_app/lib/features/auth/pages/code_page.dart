import 'dart:async';

import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/router/destinations.dart';
import '../../../core/state/providers.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/dialogs.dart';
import '../../../core/widgets/radar_button.dart';
import '../../../core/widgets/radar_fields.dart';
import '../widgets/auth_scaffold.dart';

/// 2º passo: digitar o código de 6 dígitos recebido por e-mail.
class CodePage extends ConsumerStatefulWidget {
  const CodePage({super.key, required this.email});

  final String email;

  @override
  ConsumerState<CodePage> createState() => _CodePageState();
}

class _CodePageState extends ConsumerState<CodePage> {
  static const int _cooldown = 60;

  String _code = '';
  bool _loading = false;
  bool _wrong = false;
  bool _expired = false;
  String? _error;
  int _seconds = _cooldown;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _startTimer();
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  void _startTimer([int from = _cooldown]) {
    _timer?.cancel();
    setState(() => _seconds = from);
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted) return;
      setState(() => _seconds = _seconds > 0 ? _seconds - 1 : 0);
      if (_seconds == 0) t.cancel();
    });
  }

  Future<void> _verify() async {
    if (_code.length != 6 || _loading) return;
    setState(() {
      _loading = true;
      _error = null;
      _wrong = false;
    });
    try {
      final json = await ref
          .read(apiProvider)
          .postMap('/v1/auth/verify-code', data: {'email': widget.email, 'code': _code});
      final token = json['resetToken'];
      if (!mounted) return;
      context.go(Paths.newPassword, extra: token is String ? token : null);
    } on ApiException catch (e) {
      if (!mounted) return;
      if (e.code == 'code_expired') {
        setState(() => _expired = true);
        return;
      }
      setState(() {
        _error = e.message;
        _wrong = true;
      });
      Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _resend() async {
    try {
      await ref.read(apiProvider).postMap('/v1/auth/forgot', data: {'email': widget.email});
      if (!mounted) return;
      _startTimer();
      Toast.show(context, 'Enviamos um novo código.');
    } on ApiException catch (e) {
      if (!mounted) return;
      final wait = e.extra['retryAfterSeconds'];
      if (wait is num) _startTimer(wait.toInt());
      Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    if (_expired) {
      return AuthScaffold(
        child: CodeExpiredView(
          onResend: () {
            setState(() => _expired = false);
            _resend();
          },
          onBack: () => context.go(Paths.login),
        ),
      );
    }
    return AuthScaffold(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          AuthHeading(
            icon: Icons.mail_outline_rounded,
            title: 'Verifique seu e-mail',
            subtitle: 'Enviamos um código de 6 dígitos para\n${widget.email}',
          ),
          if (_error != null) ...[InlineError(message: _error!), const SizedBox(height: 16)],
          CodeInput(
            hasError: _wrong,
            enabled: !_loading,
            onChanged: (v) => setState(() {
              _code = v;
              _wrong = false;
            }),
            onCompleted: (_) => _verify(),
          ),
          const SizedBox(height: 24),
          PrimaryButton(
            label: 'Confirmar código',
            icon: Icons.check_rounded,
            expand: true,
            loading: _loading,
            onPressed: _code.length == 6 ? _verify : null,
          ),
          const SizedBox(height: 12),
          Center(
            child: _seconds > 0
                ? Text('Reenviar código em ${_seconds}s', style: TextStyle(color: c.textMuted))
                : TextLinkButton(label: 'Reenviar código', onPressed: _resend),
          ),
          Center(
            child: TextLinkButton(label: 'Usar outro e-mail', onPressed: () => context.go(Paths.forgot)),
          ),
        ],
      ),
    );
  }
}
