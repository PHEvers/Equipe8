import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

/// Tema atual. O escuro é o padrão (como no Figma). Depois do login, o tema
/// vem da preferência salva no perfil.
class ThemeModeController extends Notifier<ThemeMode> {
  @override
  ThemeMode build() => ThemeMode.dark;

  void toggle() {
    state = state == ThemeMode.dark ? ThemeMode.light : ThemeMode.dark;
  }

  void set(ThemeMode mode) => state = mode;

  /// Aceita o texto guardado no perfil: light, dark ou system.
  void applyPreference(String value) {
    switch (value) {
      case 'light':
        state = ThemeMode.light;
      case 'system':
        state = ThemeMode.system;
      default:
        state = ThemeMode.dark;
    }
  }

  static String wire(ThemeMode mode) {
    switch (mode) {
      case ThemeMode.light:
        return 'light';
      case ThemeMode.system:
        return 'system';
      case ThemeMode.dark:
        return 'dark';
    }
  }
}

final themeModeProvider =
    NotifierProvider<ThemeModeController, ThemeMode>(ThemeModeController.new);
