import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/router/destinations.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_tabs.dart';
import '../auth/auth_controller.dart';
import 'ai_tab.dart';
import 'notices_tab.dart';
import 'people_tab.dart';
import 'units_tab.dart';

/// Configurações: Pessoas e acessos, Unidades, Inteligência artificial e Avisos.
class SettingsPage extends ConsumerStatefulWidget {
  const SettingsPage({super.key});

  @override
  ConsumerState<SettingsPage> createState() => _SettingsPageState();
}

class _SettingsPageState extends ConsumerState<SettingsPage> {
  int _tab = 0;

  @override
  Widget build(BuildContext context) {
    final session = ref.watch(sessionProvider);
    final tabs = <(String, Widget)>[
      if (session?.canRead(Feature.people) ?? false) ('Pessoas e acessos', const PeopleTab()),
      ('Unidades', const UnitsTab()),
      ('Inteligência artificial', const AiTab()),
      ('Avisos', const NoticesTab()),
    ];
    final index = _tab.clamp(0, tabs.length - 1).toInt();
    return RadarPage(
      title: 'Configurações',
      actions: [
        SecondaryButton(label: 'Meu perfil', icon: Icons.person_outline_rounded, small: true, onPressed: () => context.go(Paths.profile)),
        SecondaryButton(label: 'Perfis e permissões', icon: Icons.admin_panel_settings_outlined, small: true, onPressed: () => context.go(Paths.permissions)),
      ],
      header: RadarTabBar(
        tabs: [for (final t in tabs) RadarTabSpec(t.$1)],
        index: index,
        onChanged: (i) => setState(() => _tab = i),
      ),
      child: tabs[index].$2,
    );
  }
}
