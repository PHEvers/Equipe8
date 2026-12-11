import 'package:flutter/material.dart';

import '../../../core/theme/radar_colors.dart';
import '../widgets/auth_scaffold.dart';

/// Tela mostrada enquanto o app confere se já existe uma sessão salva.
class SplashPage extends StatelessWidget {
  const SplashPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: context.radar.background,
      body: const Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            BrandMark(height: 48),
            SizedBox(height: 24),
            SizedBox(
              width: 28,
              height: 28,
              child: CircularProgressIndicator(strokeWidth: 3, semanticsLabel: 'Carregando'),
            ),
          ],
        ),
      ),
    );
  }
}
