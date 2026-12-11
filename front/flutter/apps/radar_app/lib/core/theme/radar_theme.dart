import 'package:flutter/material.dart';

import 'radar_colors.dart';

abstract final class RadarTheme {
  static ThemeData light() => _build(RadarColors.light, Brightness.light);

  static ThemeData dark() => _build(RadarColors.dark, Brightness.dark);

  static ThemeData _build(RadarColors c, Brightness brightness) {
    final scheme = ColorScheme(
      brightness: brightness,
      primary: c.accent,
      onPrimary: c.onAccent,
      secondary: c.accent,
      onSecondary: c.onAccent,
      error: c.danger,
      onError: c.onDanger,
      surface: c.surface,
      onSurface: c.textPrimary,
      onSurfaceVariant: c.textMuted,
      outline: c.border,
      surfaceContainerHighest: c.surfaceRaised,
    );

    final base = ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      fontFamily: 'Inter',
      visualDensity: VisualDensity.compact,
    );

    return base.copyWith(
      scaffoldBackgroundColor: c.background,
      dividerColor: c.border,
      textTheme: base.textTheme.apply(
        bodyColor: c.textPrimary,
        displayColor: c.textPrimary,
      ),
      // Interruptores do Figma: trilho ciano e bolinha branca.
      switchTheme: SwitchThemeData(
        thumbColor: WidgetStateProperty.resolveWith(
          (s) => s.contains(WidgetState.selected) ? Colors.white : c.textMuted,
        ),
        trackColor: WidgetStateProperty.resolveWith(
          (s) => s.contains(WidgetState.selected) ? c.accent : c.surfaceRaised,
        ),
        trackOutlineColor: WidgetStateProperty.resolveWith(
          (s) => s.contains(WidgetState.selected) ? c.accent : c.border,
        ),
      ),
      extensions: [c],
    );
  }
}
