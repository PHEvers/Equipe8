import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import '../portfolio/widgets/portfolio_widgets.dart';

/// Unidades da empresa: ver todas e, para a diretoria, criar e renomear.
class UnitsTab extends ConsumerWidget {
  const UnitsTab({super.key});

  Future<void> _edit(BuildContext context, WidgetRef ref, [Json? unit]) async {
    final result = await showDialog<Map<String, Object?>>(
      context: context,
      builder: (_) => _UnitDialog(unit: unit),
    );
    if (result == null) return;
    try {
      if (unit == null) {
        await ref.read(apiProvider).postMap('/v1/units', data: result);
      } else {
        await ref.read(apiProvider).patchMap('/v1/units/${unit.s('id')}', data: {'name': result['name']});
      }
      ref.invalidate(unitsProvider);
      if (context.mounted) Toast.show(context, unit == null ? 'Unidade criada.' : 'Unidade atualizada.');
    } on ApiException catch (e) {
      if (context.mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final c = context.radar;
    final units = ref.watch(unitsProvider);
    final isDirector = ref.watch(sessionProvider)?.role == UserRole.diretoria;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        if (isDirector)
          Align(
            alignment: Alignment.centerLeft,
            child: PrimaryButton(label: 'Nova unidade', icon: Icons.add_rounded, small: true, onPressed: () => _edit(context, ref)),
          ),
        const SizedBox(height: 16),
        SectionCard(
          padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
          child: AsyncBody<List<Json>>(
            value: units,
            onRetry: () => ref.invalidate(unitsProvider),
            builder: (items) => RadarTable(
              minWidth: 640,
              emptyMessage: 'Nenhuma unidade.',
              columns: const [
                TableColumn('Unidade', flex: 3),
                TableColumn('Fonte', flex: 2),
                TableColumn('Endereço da fonte', flex: 4),
              ],
              onRowTap: isDirector ? (i) => _edit(context, ref, items[i]) : null,
              rows: [
                for (final u in items)
                  [
                    Text(u.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                    ToolChip(tool: u.s('tool')),
                    Text(u.s('address').isEmpty ? '—' : u.s('address'), style: TextStyle(color: c.textMuted)),
                  ],
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class _UnitDialog extends StatefulWidget {
  const _UnitDialog({this.unit});

  final Json? unit;

  @override
  State<_UnitDialog> createState() => _UnitDialogState();
}

class _UnitDialogState extends State<_UnitDialog> {
  late final _name = TextEditingController(text: widget.unit?.s('name') ?? '');
  final _address = TextEditingController();
  String _tool = 'github';

  @override
  void dispose() {
    _name.dispose();
    _address.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final creating = widget.unit == null;
    return AlertDialog(
      title: Text(creating ? 'Nova unidade' : 'Renomear unidade'),
      content: SizedBox(
        width: 420,
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(controller: _name, maxLength: 80, autofocus: true, onChanged: (_) => setState(() {}), decoration: const InputDecoration(labelText: 'Nome')),
            if (creating) ...[
              const SizedBox(height: 8),
              DropdownButtonFormField<String>(
                initialValue: _tool,
                decoration: const InputDecoration(labelText: 'Fonte principal'),
                items: const [
                  DropdownMenuItem(value: 'github', child: Text('GitHub')),
                  DropdownMenuItem(value: 'jira', child: Text('Jira')),
                  DropdownMenuItem(value: 'sheet', child: Text('Planilha')),
                ],
                onChanged: (v) => setState(() => _tool = v ?? _tool),
              ),
              const SizedBox(height: 8),
              TextField(controller: _address, decoration: const InputDecoration(labelText: 'Endereço da fonte (opcional)')),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(
          label: 'Salvar',
          small: true,
          onPressed: _name.text.trim().length < 2
              ? null
              : () => Navigator.of(context).pop({
                    'name': _name.text.trim(),
                    if (creating) 'tool': _tool,
                    if (creating && _address.text.trim().isNotEmpty) 'address': _address.text.trim(),
                  }),
        ),
      ],
    );
  }
}
