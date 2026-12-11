import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import 'app.dart';

void main() {
  runApp(
    ProviderScope(
      // Não repete automaticamente chamadas que falharam: as telas mostram o
      // erro com o botão "Tentar de novo".
      retry: (retryCount, error) => null,
      child: const RadarApp(),
    ),
  );
}
