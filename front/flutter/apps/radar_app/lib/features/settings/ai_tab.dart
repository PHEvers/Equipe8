import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_states.dart';
import 'settings_providers.dart';

/// "Inteligência artificial": liga/desliga recursos e mostra o provedor ativo.
/// As chaves ficam só no servidor (variáveis de ambiente); o app nunca as vê.
class AiTab extends ConsumerWidget {
  const AiTab({super.key});

  Future<void> _toggle(BuildContext context, WidgetRef ref, String key, bool value) async {
    try {
      await ref.read(apiProvider).patchMap('/v1/settings', data: {key: value});
      ref.invalidate(settingsProvider);
    } on ApiException catch (e) {
      if (context.mounted) Toast.show(context, e.message, error: true);
    }
  }

  String _providerLabel(String p) {
    switch (p) {
      case 'gemini':
        return 'Google Gemini';
      case 'openai':
        return 'API compatível com OpenAI (Groq, OpenRouter, Ollama…)';
      default:
        return 'Motor local do Radar (sem IA externa)';
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final settings = ref.watch(settingsProvider);
    final status = ref.watch(aiStatusProvider);
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        SectionCard(
          title: 'Provedor',
          child: AsyncBody<Json>(
            value: status,
            onRetry: () => ref.invalidate(aiStatusProvider),
            builder: (s) => Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Expanded(child: Text(_providerLabel(s.s('provider')), style: const TextStyle(fontWeight: FontWeight.w700))),
                    RadarBadge(
                      label: s.b('enabled') ? 'Ligada' : 'Desligada',
                      tone: s.b('enabled') ? BadgeTone.success : BadgeTone.neutral,
                    ),
                  ],
                ),
                const SizedBox(height: 6),
                if (s.s('provider') != 'local')
                  Text(
                    s.b('remoteConfigured')
                        ? 'Modelo: ${s.s('model')}. A chave está configurada no servidor.'
                        : 'O servidor ainda não tem a chave deste provedor. Enquanto isso o Radar usa o motor local.',
                    style: TextStyle(color: c.textMuted),
                  )
                else
                  Text(
                    'Para usar uma IA de verdade, configure AI_PROVIDER e a chave no servidor (arquivo .env). '
                    'Veja o README. A chave nunca fica no app.',
                    style: TextStyle(color: c.textMuted),
                  ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),
        SectionCard(
          title: 'Recursos',
          help: 'Só a diretoria altera. Desligar não apaga nada: o Radar volta a usar regras simples.',
          child: AsyncBody<Json>(
            value: settings,
            onRetry: () => ref.invalidate(settingsProvider),
            builder: (s) {
              final canEdit = s.b('canEdit');
              Widget row(String key, String title, String subtitle) => SwitchListTile(
                    contentPadding: EdgeInsets.zero,
                    title: Text(title),
                    subtitle: Text(subtitle),
                    value: s.b(key),
                    onChanged: canEdit ? (v) => _toggle(context, ref, key, v) : null,
                  );
              return Column(
                children: [
                  row('aiEnabled', 'Usar IA', 'Chave geral. Desligada, nenhum texto sai do servidor.'),
                  row('aiSummaries', 'Resumos das entregas', 'Escreve a frase que a diretoria lê a partir do commit.'),
                  row('aiOverlaps', 'Detecção de sobreposições', 'Encontra iniciativas parecidas entre unidades.'),
                  row('aiRiskSuggestions', 'Sugestões para riscos', 'Propõe a próxima ação para o que está em risco.'),
                  row('autoPublish', 'Publicar sozinho', 'Publica entregas que ninguém revisou depois de ${s.i('autoPublishHours', 24)} h.'),
                  row('hideMaintenance', 'Esconder manutenção', 'Dependências, formatação e ajustes sem efeito para o negócio.'),
                  if (!canEdit)
                    Padding(
                      padding: const EdgeInsets.only(top: 8),
                      child: Text('Só a diretoria altera estes ajustes.', style: TextStyle(color: c.textMuted, fontSize: 12)),
                    ),
                ],
              );
            },
          ),
        ),
        const SizedBox(height: 16),
        SectionCard(
          title: 'O que sai do servidor',
          child: Text(
            'Quando um provedor externo está ligado, o servidor envia só o texto do commit ou a pergunta, mais os números, '
            'os nomes de iniciativas e de unidades que a pessoa pode ver. Nomes e e-mails de pessoas não são enviados. '
            'Nos planos gratuitos, alguns provedores podem usar esses textos para melhorar seus modelos: confira os termos do provedor escolhido.',
            style: TextStyle(color: c.textMuted, height: 1.45),
          ),
        ),
      ],
    );
  }
}
