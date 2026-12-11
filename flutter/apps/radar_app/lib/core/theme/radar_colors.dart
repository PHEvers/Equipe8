import 'package:flutter/material.dart';

/// Cores do Radar, extraídas do Figma (valores aproximados de bordas e textos
/// são ajustes nossos, marcados abaixo).
@immutable
class RadarColors extends ThemeExtension<RadarColors> {
  const RadarColors({
    required this.background,
    required this.surface,
    required this.surfaceRaised,
    required this.border,
    required this.textPrimary,
    required this.textMuted,
    required this.accent,
    required this.onAccent,
    required this.success,
    required this.warning,
    required this.danger,
    required this.onDanger,
    required this.sidebar,
    required this.onSidebar,
  });

  final Color background;
  final Color surface;
  final Color surfaceRaised;
  final Color border;
  final Color textPrimary;
  final Color textMuted;
  final Color accent;

  /// Texto sobre o destaque. O Figma não define; usamos escuro para manter
  /// contraste de leitura sobre o ciano (branco daria cerca de 2,9:1).
  final Color onAccent;
  final Color success;
  final Color warning;
  final Color danger;
  final Color onDanger;
  final Color sidebar;
  final Color onSidebar;

  static const dark = RadarColors(
    background: Color(0xFF141517),
    surface: Color(0xFF1E2023),
    surfaceRaised: Color(0xFF27292D),
    border: Color(0xFF2F3236), // ajuste nosso
    textPrimary: Color(0xFFECEEF0), // ajuste nosso
    textMuted: Color(0xFF9AA0A6), // ajuste nosso
    accent: Color(0xFF0AA5D3),
    onAccent: Color(0xFF04141A),
    success: Color(0xFF5DA97A),
    warning: Color(0xFFF0A020),
    danger: Color(0xFFE07068),
    onDanger: Color(0xFF1A0705),
    sidebar: Color(0xFF454849),
    onSidebar: Color(0xFFF1F2F3),
  );

  static const light = RadarColors(
    background: Color(0xFFF6F5F2),
    surface: Color(0xFFFFFFFF),
    surfaceRaised: Color(0xFFF1F0EC),
    border: Color(0xFFE2E0DA), // ajuste nosso
    textPrimary: Color(0xFF1A1C1E), // ajuste nosso
    textMuted: Color(0xFF5F6368), // ajuste nosso
    accent: Color(0xFF0AA5D3),
    onAccent: Color(0xFF04141A),
    success: Color(0xFF187848),
    warning: Color(0xFFB26A00), // ajuste nosso
    danger: Color(0xFFB02018),
    onDanger: Color(0xFFFFFFFF),
    sidebar: Color(0xFF454849),
    onSidebar: Color(0xFFF1F2F3),
  );

  @override
  RadarColors copyWith({
    Color? background,
    Color? surface,
    Color? surfaceRaised,
    Color? border,
    Color? textPrimary,
    Color? textMuted,
    Color? accent,
    Color? onAccent,
    Color? success,
    Color? warning,
    Color? danger,
    Color? onDanger,
    Color? sidebar,
    Color? onSidebar,
  }) {
    return RadarColors(
      background: background ?? this.background,
      surface: surface ?? this.surface,
      surfaceRaised: surfaceRaised ?? this.surfaceRaised,
      border: border ?? this.border,
      textPrimary: textPrimary ?? this.textPrimary,
      textMuted: textMuted ?? this.textMuted,
      accent: accent ?? this.accent,
      onAccent: onAccent ?? this.onAccent,
      success: success ?? this.success,
      warning: warning ?? this.warning,
      danger: danger ?? this.danger,
      onDanger: onDanger ?? this.onDanger,
      sidebar: sidebar ?? this.sidebar,
      onSidebar: onSidebar ?? this.onSidebar,
    );
  }

  @override
  RadarColors lerp(ThemeExtension<RadarColors>? other, double t) {
    if (other is! RadarColors) return this;
    return RadarColors(
      background: Color.lerp(background, other.background, t)!,
      surface: Color.lerp(surface, other.surface, t)!,
      surfaceRaised: Color.lerp(surfaceRaised, other.surfaceRaised, t)!,
      border: Color.lerp(border, other.border, t)!,
      textPrimary: Color.lerp(textPrimary, other.textPrimary, t)!,
      textMuted: Color.lerp(textMuted, other.textMuted, t)!,
      accent: Color.lerp(accent, other.accent, t)!,
      onAccent: Color.lerp(onAccent, other.onAccent, t)!,
      success: Color.lerp(success, other.success, t)!,
      warning: Color.lerp(warning, other.warning, t)!,
      danger: Color.lerp(danger, other.danger, t)!,
      onDanger: Color.lerp(onDanger, other.onDanger, t)!,
      sidebar: Color.lerp(sidebar, other.sidebar, t)!,
      onSidebar: Color.lerp(onSidebar, other.onSidebar, t)!,
    );
  }
}

extension RadarColorsContext on BuildContext {
  RadarColors get radar => Theme.of(this).extension<RadarColors>()!;
}
