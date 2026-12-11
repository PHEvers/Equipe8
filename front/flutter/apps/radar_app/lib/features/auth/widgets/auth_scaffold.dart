import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../../core/theme/radar_colors.dart';
import '../../../core/theme/theme_mode_controller.dart';
import '../../../core/widgets/radar_button.dart';

/// Logo + nome "NOVACODE" (NOVA em texto normal, CODE em ciano).
class BrandMark extends StatelessWidget {
  const BrandMark({super.key, this.height = 36, this.onDark = false, this.showName = true});

  final double height;

  /// Usa texto claro (sobre a sidebar escura).
  final bool onDark;
  final bool showName;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final nova = onDark ? c.onSidebar : c.textPrimary;
    return Semantics(
      label: 'NOVACODE',
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Image.asset(
            'assets/images/logo.png',
            height: height,
            filterQuality: FilterQuality.medium,
            errorBuilder: (_, __, ___) => Icon(Icons.radar_rounded, size: height, color: c.accent),
          ),
          if (showName) ...[
            SizedBox(width: height * 0.28),
            Text.rich(
              TextSpan(
                children: [
                  TextSpan(
                    text: 'NOVA',
                    style: TextStyle(color: nova),
                  ),
                  TextSpan(
                    text: 'CODE',
                    style: TextStyle(color: c.accent),
                  ),
                ],
              ),
              style: TextStyle(fontSize: height * 0.5, fontWeight: FontWeight.w800, letterSpacing: 1.2),
            ),
          ],
        ],
      ),
    );
  }
}

/// Moldura das telas de entrada: cartão centralizado e rodapé da NOVACODE.
class AuthScaffold extends StatelessWidget {
  const AuthScaffold({super.key, required this.child, this.maxWidth = 440});

  final Widget child;
  final double maxWidth;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final dark = Theme.of(context).brightness == Brightness.dark;
    return Scaffold(
      backgroundColor: c.background,
      body: CustomPaint(
        painter: _DotGridPainter(c.textMuted.withValues(alpha: dark ? 0.10 : 0.16)),
        child: SafeArea(
          child: Stack(
            children: [
              Column(
                children: [
                  Expanded(
                    child: Center(
                      child: SingleChildScrollView(
                        padding: const EdgeInsets.all(20),
                        child: ConstrainedBox(
                          constraints: BoxConstraints(maxWidth: maxWidth),
                          child: DecoratedBox(
                            decoration: BoxDecoration(
                              color: c.surface,
                              borderRadius: BorderRadius.circular(16),
                              border: Border.all(color: c.border),
                              boxShadow: [
                                BoxShadow(
                                  color: Colors.black.withValues(alpha: dark ? 0.35 : 0.08),
                                  blurRadius: 32,
                                  offset: const Offset(0, 12),
                                ),
                              ],
                            ),
                            child: Padding(
                              padding: const EdgeInsets.fromLTRB(32, 32, 32, 28),
                              child: Column(
                                mainAxisSize: MainAxisSize.min,
                                crossAxisAlignment: CrossAxisAlignment.stretch,
                                children: [
                                  const Center(child: BrandMark(height: 34)),
                                  const SizedBox(height: 24),
                                  child,
                                ],
                              ),
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                  Padding(
                    padding: const EdgeInsets.only(bottom: 16),
                    child: Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text('desenvolvido por ', style: TextStyle(fontSize: 12, color: c.textMuted)),
                        const BrandMark(height: 16),
                      ],
                    ),
                  ),
                ],
              ),
              const Positioned(top: 16, right: 16, child: ThemeToggle()),
            ],
          ),
        ),
      ),
    );
  }
}

/// Fundo pontilhado das telas de entrada (como no Figma).
class _DotGridPainter extends CustomPainter {
  _DotGridPainter(this.color);

  final Color color;

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()..color = color;
    const step = 24.0;
    for (var y = step / 2; y < size.height; y += step) {
      for (var x = step / 2; x < size.width; x += step) {
        canvas.drawCircle(Offset(x, y), 1, paint);
      }
    }
  }

  @override
  bool shouldRepaint(_DotGridPainter old) => old.color != color;
}

/// Alternador lua/sol do canto superior direito.
class ThemeToggle extends ConsumerWidget {
  const ThemeToggle({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final dark = Theme.of(context).brightness == Brightness.dark;
    Widget option(IconData icon, bool selected, String tip, ThemeMode mode) => Tooltip(
      message: tip,
      child: InkWell(
        borderRadius: BorderRadius.circular(20),
        onTap: () => ref.read(themeModeProvider.notifier).set(mode),
        child: Container(
          width: 28,
          height: 22,
          decoration: BoxDecoration(
            color: selected ? c.accent : Colors.transparent,
            borderRadius: BorderRadius.circular(20),
          ),
          child: Icon(icon, size: 14, color: selected ? Colors.white : c.textMuted),
        ),
      ),
    );
    return Semantics(
      label: 'Tema',
      child: Container(
        padding: const EdgeInsets.all(3),
        decoration: BoxDecoration(
          color: c.surface,
          borderRadius: BorderRadius.circular(20),
          border: Border.all(color: c.border),
        ),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            option(Icons.dark_mode_outlined, dark, 'Tema escuro', ThemeMode.dark),
            option(Icons.light_mode_outlined, !dark, 'Tema claro', ThemeMode.light),
          ],
        ),
      ),
    );
  }
}

/// Título e texto de apoio no topo de cada tela de entrada.
class AuthHeading extends StatelessWidget {
  const AuthHeading({super.key, required this.title, this.subtitle, this.color, this.icon});

  final String title;
  final String? subtitle;

  /// Cor do título (padrão: ciano do Figma; verde no sucesso, laranja no expirado).
  final Color? color;

  /// Ícone num círculo acima do título (ex.: envelope, check, relógio).
  final IconData? icon;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (icon != null) ...[
          Center(
            child: Container(
              width: 48,
              height: 48,
              decoration: BoxDecoration(color: (color ?? c.accent).withValues(alpha: 0.14), shape: BoxShape.circle),
              child: Icon(icon, size: 24, color: color ?? c.accent),
            ),
          ),
          const SizedBox(height: 14),
        ],
        Text(
          title,
          textAlign: TextAlign.center,
          style: TextStyle(fontSize: 22, fontWeight: FontWeight.w700, color: color ?? c.accent),
        ),
        if (subtitle != null) ...[
          const SizedBox(height: 8),
          Text(
            subtitle!,
            textAlign: TextAlign.center,
            style: TextStyle(color: c.textMuted, height: 1.4),
          ),
        ],
        const SizedBox(height: 24),
      ],
    );
  }
}

/// Faixa de erro dentro do cartão (além do toast, para leitores de tela).
class InlineError extends StatelessWidget {
  const InlineError({super.key, required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Semantics(
      liveRegion: true,
      child: Container(
        padding: const EdgeInsets.all(12),
        decoration: BoxDecoration(
          color: c.danger.withValues(alpha: 0.12),
          borderRadius: BorderRadius.circular(10),
          border: Border.all(color: c.danger.withValues(alpha: 0.4)),
        ),
        child: Row(
          children: [
            Icon(Icons.error_outline_rounded, size: 18, color: c.danger),
            const SizedBox(width: 8),
            Expanded(
              child: Text(message, style: TextStyle(color: c.danger, fontSize: 13)),
            ),
          ],
        ),
      ),
    );
  }
}

/// Tela "Código expirado" (Figma): relógio laranja e botão para pedir outro.
class CodeExpiredView extends StatelessWidget {
  const CodeExpiredView({super.key, required this.onResend, required this.onBack});

  final VoidCallback onResend;
  final VoidCallback onBack;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        AuthHeading(
          icon: Icons.schedule_rounded,
          color: c.warning,
          title: 'Código expirado',
          subtitle: 'Por segurança, o código vale por 15 minutos.\nPeça um novo para continuar.',
        ),
        AuthPrimaryAction(label: 'Enviar novo código', icon: Icons.mail_outline_rounded, onPressed: onResend),
        const SizedBox(height: 16),
        Divider(color: c.border, height: 1),
        const SizedBox(height: 8),
        AuthBackLink(onTap: onBack),
      ],
    );
  }
}

/// "‹ Voltar ao login" centralizado.
class AuthBackLink extends StatelessWidget {
  const AuthBackLink({super.key, required this.onTap, this.label = 'Voltar ao login'});

  final VoidCallback onTap;
  final String label;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Center(
      child: TextButton.icon(
        onPressed: onTap,
        icon: Icon(Icons.chevron_left_rounded, size: 18, color: c.textMuted),
        label: Text(label, style: TextStyle(color: c.textMuted, fontSize: 13)),
      ),
    );
  }
}

/// Botão principal largo das telas de entrada.
class AuthPrimaryAction extends StatelessWidget {
  const AuthPrimaryAction({super.key, required this.label, required this.onPressed, this.icon, this.loading = false});

  final String label;
  final VoidCallback? onPressed;
  final IconData? icon;
  final bool loading;

  @override
  Widget build(BuildContext context) =>
      PrimaryButton(label: label, icon: icon, expand: true, loading: loading, onPressed: onPressed);
}
