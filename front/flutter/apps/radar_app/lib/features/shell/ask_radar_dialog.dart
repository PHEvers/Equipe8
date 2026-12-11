import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

import '../../core/network/api_exception.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_fields.dart';

/// "Pergunte ao Radar": pergunta em linguagem natural respondida pela IA
/// (ou pelo motor local, se nenhuma chave estiver configurada no servidor).
class AskRadarDialog extends ConsumerStatefulWidget {
  const AskRadarDialog({super.key});

  static Future<void> show(BuildContext context) {
    return showDialog<void>(context: context, builder: (_) => const AskRadarDialog());
  }

  @override
  ConsumerState<AskRadarDialog> createState() => _AskRadarDialogState();
}

class _AskRadarDialogState extends ConsumerState<AskRadarDialog> {
  static const _examples = [
    'Quais iniciativas estão em risco?',
    'Como foi a entrega da última semana?',
    'Existe sobreposição entre unidades?',
  ];

  final _question = TextEditingController();
  bool _loading = false;
  String? _answer;
  String? _provider;
  bool _fallback = false;
  String? _error;

  @override
  void dispose() {
    _question.dispose();
    super.dispose();
  }

  Future<void> _ask([String? text]) async {
    if (text != null) _question.text = text;
    final q = _question.text.trim();
    if (q.length < 3 || _loading) return;
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final json = await ref.read(apiProvider).postMap('/v1/ai/ask', data: {'question': q});
      if (!mounted) return;
      setState(() {
        _answer = json['text'] is String ? json['text'] as String : '';
        _provider = json['provider'] is String ? json['provider'] as String : null;
        _fallback = json['fallback'] == true;
      });
    } on ApiException catch (e) {
      if (mounted) setState(() => _error = e.message);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Dialog(
      backgroundColor: c.surface,
      insetPadding: const EdgeInsets.all(24),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(14),
        side: BorderSide(color: c.border),
      ),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 560, maxHeight: 560),
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  children: [
                    Icon(Icons.auto_awesome_rounded, color: c.accent),
                    const SizedBox(width: 8),
                    const Expanded(
                      child: Text('Pergunte ao Radar', style: TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                    ),
                    IconButton(
                      tooltip: 'Fechar',
                      icon: const Icon(Icons.close_rounded),
                      onPressed: () => Navigator.of(context).pop(),
                    ),
                  ],
                ),
                const SizedBox(height: 4),
                Text(
                  'Pergunte sobre iniciativas, riscos e entregas. A resposta usa só os dados das unidades que você pode ver.',
                  style: TextStyle(color: c.textMuted, fontSize: 13),
                ),
                const SizedBox(height: 16),
                RadarTextField(
                  label: 'Sua pergunta',
                  controller: _question,
                  autofocus: true,
                  maxLength: 400,
                  textInputAction: TextInputAction.send,
                  onSubmitted: (_) => _ask(),
                ),
                const SizedBox(height: 8),
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    for (final e in _examples)
                      ActionChip(label: Text(e), onPressed: _loading ? null : () => _ask(e)),
                  ],
                ),
                const SizedBox(height: 16),
                PrimaryButton(label: 'Perguntar', icon: Icons.send_rounded, loading: _loading, onPressed: _ask),
                if (_error != null) ...[
                  const SizedBox(height: 14),
                  Text(_error!, style: TextStyle(color: c.danger)),
                ],
                if (_answer != null) ...[
                  const SizedBox(height: 16),
                  Container(
                    padding: const EdgeInsets.all(14),
                    decoration: BoxDecoration(
                      color: c.surfaceRaised,
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        SelectableText(_answer!, style: const TextStyle(height: 1.45)),
                        const SizedBox(height: 10),
                        Text(
                          _fallback
                              ? 'Resposta gerada pelo motor local (a IA externa não respondeu).'
                              : _provider == 'local'
                                  ? 'Resposta gerada pelo motor local do Radar.'
                                  : 'Resposta gerada por IA ($_provider). Confira os números nas telas.',
                          style: TextStyle(color: c.textMuted, fontSize: 12),
                        ),
                      ],
                    ),
                  ),
                ],
              ],
            ),
          ),
        ),
      ),
    );
  }
}
