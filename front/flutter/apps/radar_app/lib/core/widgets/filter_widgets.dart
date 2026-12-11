import 'package:flutter/material.dart';

import '../theme/radar_colors.dart';
import 'radar_button.dart';

class FilterOption<T> {
  const FilterOption(this.value, this.label);

  final T value;
  final String label;
}

/// Botão com menu para escolher um valor ("Todas as unidades ▾").
class FilterButton<T> extends StatelessWidget {
  const FilterButton({
    super.key,
    required this.label,
    required this.options,
    required this.onSelected,
    this.value,
    this.icon,
  });

  final String label;
  final List<FilterOption<T>> options;
  final T? value;
  final ValueChanged<T> onSelected;
  final IconData? icon;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    String shown = label;
    for (final o in options) {
      if (o.value == value) shown = o.label;
    }
    return PopupMenuButton<T>(
      tooltip: label,
      onSelected: onSelected,
      itemBuilder: (_) => [
        for (final o in options)
          PopupMenuItem<T>(
            value: o.value,
            child: Row(
              children: [
                SizedBox(
                  width: 22,
                  child: o.value == value ? Icon(Icons.check_rounded, size: 16, color: c.accent) : null,
                ),
                Flexible(child: Text(o.label)),
              ],
            ),
          ),
      ],
      child: _FilterShell(icon: icon, text: shown),
    );
  }
}

class _FilterShell extends StatelessWidget {
  const _FilterShell({required this.text, this.icon});

  final String text;
  final IconData? icon;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Container(
      constraints: const BoxConstraints(minHeight: 40),
      padding: const EdgeInsets.symmetric(horizontal: 12),
      decoration: BoxDecoration(
        color: c.surface,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: c.border),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          if (icon != null) ...[Icon(icon, size: 16, color: c.textMuted), const SizedBox(width: 8)],
          Flexible(child: Text(text, overflow: TextOverflow.ellipsis, style: const TextStyle(fontWeight: FontWeight.w600, fontSize: 13))),
          const SizedBox(width: 6),
          Icon(Icons.keyboard_arrow_down_rounded, size: 18, color: c.textMuted),
        ],
      ),
    );
  }
}

/// Botão que abre uma janela com caixas de seleção (várias opções).
class MultiSelectButton extends StatelessWidget {
  const MultiSelectButton({
    super.key,
    required this.label,
    required this.title,
    required this.options,
    required this.selected,
    required this.onChanged,
    this.icon,
  });

  /// Texto quando nada está escolhido ("Todas as unidades").
  final String label;
  final String title;

  /// id -> nome.
  final Map<String, String> options;
  final Set<String> selected;
  final ValueChanged<Set<String>> onChanged;
  final IconData? icon;

  @override
  Widget build(BuildContext context) {
    String shown = label;
    if (selected.isNotEmpty) {
      final names = [for (final id in selected) if (options.containsKey(id)) options[id]!];
      shown = names.length <= 2 ? names.join(', ') : '${names.length} selecionados';
    }
    return Semantics(
      button: true,
      label: title,
      child: InkWell(
        borderRadius: BorderRadius.circular(10),
        onTap: () async {
          final result = await showMultiSelect(
            context,
            title: title,
            options: options,
            selected: selected,
          );
          if (result != null) onChanged(result);
        },
        child: _FilterShell(icon: icon, text: shown),
      ),
    );
  }
}

/// Janela de escolha múltipla. Devolve os ids marcados (vazio = todos).
Future<Set<String>?> showMultiSelect(
  BuildContext context, {
  required String title,
  required Map<String, String> options,
  required Set<String> selected,
}) {
  return showDialog<Set<String>>(
    context: context,
    builder: (context) {
      final current = {...selected};
      return StatefulBuilder(
        builder: (context, setState) => AlertDialog(
          title: Text(title),
          content: SizedBox(
            width: 360,
            child: ListView(
              shrinkWrap: true,
              children: [
                for (final e in options.entries)
                  CheckboxListTile(
                    dense: true,
                    value: current.contains(e.key),
                    title: Text(e.value),
                    onChanged: (v) => setState(() {
                      if (v == true) {
                        current.add(e.key);
                      } else {
                        current.remove(e.key);
                      }
                    }),
                  ),
              ],
            ),
          ),
          actions: [
            TextLinkButton(label: 'Limpar', onPressed: () => setState(current.clear)),
            TextLinkButton(
              label: 'Cancelar',
              color: context.radar.textMuted,
              onPressed: () => Navigator.of(context).pop(),
            ),
            PrimaryButton(label: 'Aplicar', small: true, onPressed: () => Navigator.of(context).pop(current)),
          ],
        ),
      );
    },
  );
}

/// Campo de busca com ícone (filtrar listas).
class SearchField extends StatelessWidget {
  const SearchField({super.key, required this.hint, required this.onChanged, this.controller, this.width = 280});

  final String hint;
  final ValueChanged<String> onChanged;
  final TextEditingController? controller;
  final double width;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return SizedBox(
      width: width,
      child: TextField(
        controller: controller,
        onChanged: onChanged,
        decoration: InputDecoration(
          hintText: hint,
          isDense: true,
          filled: true,
          fillColor: c.surface,
          prefixIcon: const Icon(Icons.search_rounded, size: 18),
          contentPadding: const EdgeInsets.symmetric(vertical: 12),
          border: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide(color: c.border)),
          enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide(color: c.border)),
          focusedBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide(color: c.accent)),
        ),
      ),
    );
  }
}
