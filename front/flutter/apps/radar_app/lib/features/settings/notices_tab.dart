import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../auth/auth_controller.dart';
import 'settings_providers.dart';

/// "Avisos": para cada tipo de evento, escolher se quer aviso no app e/ou por e-mail.
class NoticesTab extends ConsumerWidget {
  const NoticesTab({super.key});

  Future<void> _set(BuildContext context, WidgetRef ref, String event, String channel, bool value) async {
    try {
      await ref.read(authProvider.notifier).savePrefs({
        'notify': {
          event: {channel: value},
        },
      });
    } on ApiException catch (e) {
      if (context.mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final session = ref.watch(sessionProvider);
    final settings = ref.watch(settingsProvider);
    final events = settings.value?.list('notifyEvents') ?? const <Json>[];
    final notify = session?.user.prefs.notify ?? const <String, Map<String, bool>>{};
    return SectionCard(
      title: 'Como você quer ser avisado',
      help: 'Vale só para você. "No app" aparece no sino; "E-mail" chega na sua caixa de entrada.',
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              const Expanded(child: SizedBox.shrink()),
              SizedBox(width: 80, child: Text('No app', textAlign: TextAlign.center, style: TextStyle(color: c.textMuted, fontSize: 12))),
              SizedBox(width: 80, child: Text('E-mail', textAlign: TextAlign.center, style: TextStyle(color: c.textMuted, fontSize: 12))),
            ],
          ),
          if (events.isEmpty) Text('Carregando…', style: TextStyle(color: c.textMuted)),
          for (final e in events)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 4),
              child: Row(
                children: [
                  Expanded(child: Text(e.s('label'))),
                  SizedBox(
                    width: 80,
                    child: Switch(
                      value: notify[e.s('id')]?['app'] ?? true,
                      onChanged: (v) => _set(context, ref, e.s('id'), 'app', v),
                    ),
                  ),
                  SizedBox(
                    width: 80,
                    child: Switch(
                      value: notify[e.s('id')]?['email'] ?? false,
                      onChanged: (v) => _set(context, ref, e.s('id'), 'email', v),
                    ),
                  ),
                ],
              ),
            ),
          const SizedBox(height: 8),
          Text(
            'Os e-mails só saem se o servidor tiver o envio configurado (SMTP). Sem isso, o aviso aparece apenas no app.',
            style: TextStyle(color: c.textMuted, fontSize: 12),
          ),
        ],
      ),
    );
  }
}
