import 'package:flutter/foundation.dart' show kIsWeb;
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:url_launcher/url_launcher.dart';

import '../../../core/config/app_config.dart';
import '../../../core/network/api_exception.dart';
import '../../../core/network/json.dart';
import '../../../core/theme/radar_colors.dart';
import '../../../core/widgets/dialogs.dart';
import '../auth_providers.dart';

/// Provedores de login social, na ordem em que aparecem.
enum SocialProvider {
  google('google', 'Google'),
  apple('apple', 'Apple'),
  microsoft('microsoft', 'Microsoft'),
  cognito('cognito', 'AWS Cognito');

  const SocialProvider(this.id, this.label);

  final String id;
  final String label;
}

/// Provedores ligados no servidor (segundo /v1/auth/config).
List<SocialProvider> enabledSocialProviders(Json? config) => [
      for (final p in SocialProvider.values)
        if (config?[p.id] == true && (p != SocialProvider.cognito || kIsWeb)) p,
    ];

/// Abre o login social no servidor (a API cuida do provedor e devolve o
/// app em /auth/callback com um código de uso único).
Future<void> startSocialLogin(BuildContext context, WidgetRef ref, SocialProvider provider) async {
  try {
    final config = await ref.read(authConfigProvider.future);
    if (config[provider.id] != true) {
      if (!context.mounted) return;
      Toast.show(
        context,
        'O login com ${provider.label} não está configurado neste servidor. Veja o README (seção "Login social").',
        error: true,
        title: 'Indisponível',
      );
      return;
    }
    await launchUrl(Uri.parse('${AppConfig.apiUrl}/v1/auth/${provider.id}/start'), webOnlyWindowName: '_self');
  } on ApiException catch (e) {
    if (context.mounted) Toast.show(context, e.message, error: true, title: 'Não foi possível continuar');
  }
}

/// "ou" entre o formulário e os botões sociais.
class OrDivider extends StatelessWidget {
  const OrDivider({super.key});

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Row(
      children: [
        Expanded(child: Divider(color: c.border)),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Text('ou', style: TextStyle(color: c.textMuted)),
        ),
        Expanded(child: Divider(color: c.border)),
      ],
    );
  }
}

/// Botões empilhados "Entrar com Google / Apple / Microsoft" (ou
/// "Cadastrar com ..."). Só mostra os provedores ligados no servidor.
class SocialButtons extends ConsumerWidget {
  const SocialButtons({super.key, required this.providers, this.verb = 'Entrar com', this.enabled = true, this.mock = false});

  final List<SocialProvider> providers;
  final String verb;
  final bool enabled;

  /// Servidor em modo de teste (SOCIAL_MOCK): mostra um aviso discreto.
  final bool mock;

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        for (var i = 0; i < providers.length; i++) ...[
          if (i > 0) const SizedBox(height: 10),
          _SocialButton(
            provider: providers[i],
            label: '$verb ${providers[i].label}',
            onPressed: enabled ? () => startSocialLogin(context, ref, providers[i]) : null,
          ),
        ],
        if (mock) ...[
          const SizedBox(height: 8),
          Text(
            'Servidor em modo de teste: o login social é simulado.',
            textAlign: TextAlign.center,
            style: TextStyle(fontSize: 12, color: c.warning),
          ),
        ],
      ],
    );
  }
}

class _SocialButton extends StatelessWidget {
  const _SocialButton({required this.provider, required this.label, required this.onPressed});

  final SocialProvider provider;
  final String label;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return OutlinedButton(
      onPressed: onPressed,
      style: OutlinedButton.styleFrom(
        foregroundColor: c.textPrimary,
        side: BorderSide(color: c.border),
        minimumSize: const Size(44, 44),
        padding: const EdgeInsets.symmetric(horizontal: 20),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
      ),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          ExcludeSemantics(child: SocialGlyph(provider: provider)),
          const SizedBox(width: 10),
          Flexible(
            child: Text(
              label,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 14),
            ),
          ),
        ],
      ),
    );
  }
}

/// Marca simplificada de cada provedor, desenhada sem pacotes de ícones.
class SocialGlyph extends StatelessWidget {
  const SocialGlyph({super.key, required this.provider, this.size = 18});

  final SocialProvider provider;
  final double size;

  @override
  Widget build(BuildContext context) {
    switch (provider) {
      case SocialProvider.cognito:
        return Icon(Icons.lock_outline, size: size, color: context.radar.textPrimary);
      case SocialProvider.google:
        return SizedBox.square(dimension: size, child: CustomPaint(painter: _GooglePainter()));
      case SocialProvider.apple:
        return Icon(Icons.apple_rounded, size: size + 2, color: context.radar.textPrimary);
      case SocialProvider.microsoft:
        final cell = (size - 2) / 2;
        Widget square(Color color) => SizedBox.square(dimension: cell, child: ColoredBox(color: color));
        return SizedBox.square(
          dimension: size,
          child: Column(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [square(const Color(0xFFF25022)), square(const Color(0xFF7FBA00))],
              ),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [square(const Color(0xFF00A4EF)), square(const Color(0xFFFFB900))],
              ),
            ],
          ),
        );
    }
  }
}

/// "G" em quatro cores (arcos + barra), aproximando a marca do Google.
class _GooglePainter extends CustomPainter {
  @override
  void paint(Canvas canvas, Size size) {
    final stroke = size.width * 0.2;
    final rect = Rect.fromLTWH(stroke / 2, stroke / 2, size.width - stroke, size.height - stroke);
    Paint arc(Color color) => Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = stroke;
    const deg = 3.1415926535 / 180;
    canvas.drawArc(rect, -40 * deg, -100 * deg, false, arc(const Color(0xFFEA4335))); // vermelho (topo)
    canvas.drawArc(rect, -140 * deg, -90 * deg, false, arc(const Color(0xFFFBBC05))); // amarelo (esquerda)
    canvas.drawArc(rect, 130 * deg, -90 * deg, false, arc(const Color(0xFF34A853))); // verde (base)
    canvas.drawArc(rect, 40 * deg, -40 * deg, false, arc(const Color(0xFF4285F4))); // azul (direita)
    final bar = Paint()..color = const Color(0xFF4285F4);
    canvas.drawRect(
      Rect.fromLTWH(size.width / 2, size.height / 2 - stroke / 2, size.width / 2 - stroke / 4, stroke),
      bar,
    );
  }

  @override
  bool shouldRepaint(_GooglePainter oldDelegate) => false;
}
