import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_fields.dart';
import '../portfolio/portfolio_providers.dart';
import 'sources_page.dart';

/// Conectar fonte em 3 passos: escolher, conferir o que foi encontrado, ligar a iniciativas.
class SourceWizardPage extends ConsumerStatefulWidget {
  const SourceWizardPage({super.key});

  @override
  ConsumerState<SourceWizardPage> createState() => _SourceWizardPageState();
}

class _SourceWizardPageState extends ConsumerState<SourceWizardPage> {
  int _step = 0;
  String _tool = 'github';
  String? _unitId;
  final _address = TextEditingController();
  bool _busy = false;
  Json? _preview;
  final Map<String, String?> _mapping = {};

  @override
  void dispose() {
    _address.dispose();
    super.dispose();
  }

  String get _addressLabel {
    switch (_tool) {
      case 'jira':
        return 'Endereço do Jira ou chave do projeto';
      case 'sheet':
        return 'Endereço da planilha';
      default:
        return 'Repositório (dono/nome)';
    }
  }

  Future<void> _check() async {
    setState(() => _busy = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/sources/preview', data: {
        'tool': _tool,
        'unitId': _unitId,
        'address': _address.text.trim(),
      });
      if (!mounted) return;
      setState(() {
        _preview = json;
        _mapping.clear();
        _step = 1;
      });
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _save() async {
    setState(() => _busy = true);
    try {
      await ref.read(apiProvider).postMap('/v1/sources', data: {
        'tool': _tool,
        'unitId': _unitId,
        'address': _address.text.trim(),
        'mapping': [
          for (final e in _mapping.entries)
            if (e.value != null) {'key': e.key, 'initiativeId': e.value},
        ],
      });
      ref.invalidate(sourcesProvider);
      if (!mounted) return;
      Toast.show(context, 'Fonte conectada.');
      context.go(Paths.sources);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final units = ref.watch(unitsProvider).value ?? const <Json>[];
    final valid = _unitId != null && _address.text.trim().length >= 3;

    Widget body;
    if (_step == 0) {
      body = Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          SegmentedButton<String>(
            segments: const [
              ButtonSegment(value: 'github', label: Text('GitHub'), icon: Icon(Icons.code_rounded)),
              ButtonSegment(value: 'jira', label: Text('Jira'), icon: Icon(Icons.view_kanban_outlined)),
              ButtonSegment(value: 'sheet', label: Text('Planilha'), icon: Icon(Icons.table_chart_outlined)),
            ],
            selected: {_tool},
            onSelectionChanged: (v) => setState(() => _tool = v.first),
          ),
          const SizedBox(height: 16),
          DropdownButtonFormField<String>(
            initialValue: _unitId,
            isExpanded: true,
            decoration: const InputDecoration(labelText: 'Unidade'),
            items: [for (final u in units) DropdownMenuItem(value: u.s('id'), child: Text(u.s('name')))],
            onChanged: (v) => setState(() => _unitId = v),
          ),
          const SizedBox(height: 16),
          RadarTextField(label: _addressLabel, controller: _address, onChanged: (_) => setState(() {})),
        ],
      );
    } else {
      final p = _preview ?? const <String, dynamic>{};
      final keys = p.list('keys');
      final targets = p.list('targets');
      body = Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text(p.s('message')),
          if (p.b('demo'))
            Padding(
              padding: const EdgeInsets.only(top: 8),
              child: Text('A fonte será criada em modo demonstração.', style: TextStyle(color: c.warning)),
            ),
          const SizedBox(height: 16),
          if (keys.isEmpty)
            Text('Nenhuma etiqueta para ligar agora. Você pode ligar depois.', style: TextStyle(color: c.textMuted))
          else ...[
            Text('Ligue cada etiqueta a uma iniciativa', style: Theme.of(context).textTheme.titleSmall),
            const SizedBox(height: 8),
            for (final k in keys)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 6),
                child: Row(
                  children: [
                    Expanded(child: Text('${k.s('key')} (${k.i('count')} PRs)')),
                    SizedBox(
                      width: 280,
                      child: DropdownButtonFormField<String>(
                        initialValue: _mapping[k.s('key')],
                        isExpanded: true,
                        decoration: const InputDecoration(isDense: true, hintText: 'Não ligar'),
                        items: [for (final t in targets) DropdownMenuItem(value: t.s('id'), child: Text(t.s('name'), overflow: TextOverflow.ellipsis))],
                        onChanged: (v) => setState(() => _mapping[k.s('key')] = v),
                      ),
                    ),
                  ],
                ),
              ),
          ],
        ],
      );
    }

    return RadarPage(
      title: 'Conectar fonte',
      maxWidth: 760,
      leading: IconButton(
        tooltip: 'Voltar',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.go(Paths.sources),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          SectionCard(title: _step == 0 ? '1. Escolha a fonte' : '2. Confira e ligue às iniciativas', child: body),
          const SizedBox(height: 16),
          Row(
            children: [
              if (_step == 1) SecondaryButton(label: 'Voltar', onPressed: _busy ? null : () => setState(() => _step = 0)),
              const Spacer(),
              if (_step == 0)
                PrimaryButton(label: 'Verificar', loading: _busy, onPressed: valid ? _check : null)
              else
                PrimaryButton(label: 'Conectar', loading: _busy, onPressed: _save),
            ],
          ),
        ],
      ),
    );
  }
}
