import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/filter_widgets.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import '../../core/widgets/radar_table.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import 'settings_providers.dart';

/// "Pessoas e acessos": lista, convite, mudança de perfil e unidades, desativar.
class PeopleTab extends ConsumerStatefulWidget {
  const PeopleTab({super.key});

  @override
  ConsumerState<PeopleTab> createState() => _PeopleTabState();
}

class _PeopleTabState extends ConsumerState<PeopleTab> {
  PeopleQuery _query = const PeopleQuery();

  void _refresh() => ref.invalidate(peopleProvider);

  Future<void> _invite() async {
    final units = ref.read(unitsProvider).value ?? const <Json>[];
    final sent = await showDialog<Json>(
      context: context,
      builder: (_) => _InviteDialog(units: units),
    );
    if (sent == null) return;
    _refresh();
    if (!mounted) return;
    final ok = sent.strings('sent').length;
    final skipped = sent.list('skipped');
    Toast.show(
      context,
      '$ok convite(s) enviado(s)${skipped.isEmpty ? '' : '. Ignorados: ${skipped.map((s) => '${s.s('email')} (${s.s('reason')})').join(', ')}'}',
    );
  }

  Future<void> _edit(Json person) async {
    final units = ref.read(unitsProvider).value ?? const <Json>[];
    final me = ref.read(sessionProvider);
    final changed = await showDialog<bool>(
      context: context,
      builder: (_) => _EditPersonDialog(person: person, units: units, isMe: me?.user.id == person.s('id'), isDirector: me?.role == UserRole.diretoria),
    );
    if (changed == true) _refresh();
  }

  Future<void> _revoke(Json invite) async {
    final ok = await confirmDialog(
      context,
      title: 'Cancelar convite',
      message: 'O link enviado para ${invite.s('email')} deixa de funcionar.',
      confirmLabel: 'Cancelar convite',
      danger: true,
    );
    if (!ok) return;
    try {
      await ref.read(apiProvider).delete('/v1/invites/${invite.s('id')}');
      _refresh();
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(peopleProvider(_query));
    final canEdit = data.value?.b('canEdit') ?? false;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Wrap(
          spacing: 10,
          runSpacing: 10,
          crossAxisAlignment: WrapCrossAlignment.center,
          children: [
            SearchField(hint: 'Buscar por nome ou e-mail', onChanged: (v) => setState(() => _query = _query.copyWith(text: v.trim(), page: 1))),
            FilterButton<String>(
              label: 'Perfil',
              icon: Icons.badge_outlined,
              value: _query.role,
              options: [
                const FilterOption('', 'Todos os perfis'),
                for (final r in UserRole.values) FilterOption(r.name, r.label),
              ],
              onSelected: (v) => setState(() => _query = _query.copyWith(role: v, page: 1)),
            ),
            if (canEdit) PrimaryButton(label: 'Convidar pessoas', icon: Icons.person_add_alt_1_rounded, small: true, onPressed: _invite),
          ],
        ),
        const SizedBox(height: 16),
        AsyncBody<Json>(
          value: data,
          onRetry: _refresh,
          builder: (json) {
            final items = json.list('items');
            final invites = json.list('invites');
            final total = json.i('total');
            final page = json.i('page', 1);
            final pageSize = json.i('pageSize', 10);
            final pages = total == 0 ? 1 : ((total + pageSize - 1) / pageSize).floor();
            return Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                SectionCard(
                  padding: const EdgeInsets.fromLTRB(20, 12, 20, 12),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      RadarTable(
                        minWidth: 900,
                        emptyMessage: 'Ninguém encontrado.',
                        columns: const [
                          TableColumn('Pessoa', flex: 4),
                          TableColumn('Perfil', flex: 2),
                          TableColumn('Unidades', flex: 3),
                          TableColumn('Último acesso', flex: 2),
                          TableColumn('Situação', flex: 2),
                        ],
                        onRowTap: canEdit ? (i) => _edit(items[i]) : null,
                        rows: [
                          for (final p in items)
                            [
                              Row(
                                children: [
                                  InitialsAvatar(initials: p.s('initials'), size: 30),
                                  const SizedBox(width: 10),
                                  Expanded(
                                    child: Column(
                                      crossAxisAlignment: CrossAxisAlignment.start,
                                      children: [
                                        Text(p.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                                        Text(p.s('email'), style: TextStyle(color: c.textMuted, fontSize: 12)),
                                      ],
                                    ),
                                  ),
                                ],
                              ),
                              Text(p.s('roleLabel')),
                              Text(p.b('allUnits') ? 'Todas' : p.strings('unitNames').join(', ')),
                              Text(Fmt.ago(p.sOrNull('lastAccessAt'))),
                              RadarBadge(label: p.b('active') ? 'Ativo' : 'Inativo', tone: p.b('active') ? BadgeTone.success : BadgeTone.neutral),
                            ],
                        ],
                      ),
                      const SizedBox(height: 8),
                      Row(
                        children: [
                          Text('$total pessoas', style: TextStyle(color: c.textMuted, fontSize: 12)),
                          const Spacer(),
                          IconButton(
                            tooltip: 'Página anterior',
                            icon: const Icon(Icons.chevron_left_rounded),
                            onPressed: page > 1 ? () => setState(() => _query = _query.copyWith(page: page - 1)) : null,
                          ),
                          Text('$page de $pages'),
                          IconButton(
                            tooltip: 'Próxima página',
                            icon: const Icon(Icons.chevron_right_rounded),
                            onPressed: page < pages ? () => setState(() => _query = _query.copyWith(page: page + 1)) : null,
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
                if (invites.isNotEmpty) ...[
                  const SizedBox(height: 16),
                  SectionCard(
                    title: 'Convites pendentes',
                    child: Column(
                      children: [
                        for (final i in invites)
                          ListTile(
                            dense: true,
                            contentPadding: EdgeInsets.zero,
                            title: Text(i.s('email')),
                            subtitle: Text('${i.s('role')} · ${i.strings('unitNames').join(', ')} · vale até ${Fmt.date(i.sOrNull('expiresAt'))}'),
                            trailing: canEdit ? TextLinkButton(label: 'Cancelar', color: c.danger, onPressed: () => _revoke(i)) : null,
                          ),
                      ],
                    ),
                  ),
                ],
              ],
            );
          },
        ),
      ],
    );
  }
}

class _InviteDialog extends ConsumerStatefulWidget {
  const _InviteDialog({required this.units});

  final List<Json> units;

  @override
  ConsumerState<_InviteDialog> createState() => _InviteDialogState();
}

class _InviteDialogState extends ConsumerState<_InviteDialog> {
  final _emails = TextEditingController();
  UserRole _role = UserRole.desenvolvedor;
  final Set<String> _units = {};
  bool _busy = false;

  @override
  void dispose() {
    _emails.dispose();
    super.dispose();
  }

  List<String> get _list => _emails.text.split(RegExp(r'[\s,;]+')).where((e) => e.isNotEmpty).toList();

  Future<void> _send() async {
    setState(() => _busy = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/people/invite', data: {
        'emails': _list,
        'role': _role.name,
        'unitIds': _units.toList(),
      });
      if (mounted) Navigator.of(context).pop(json);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final me = ref.watch(sessionProvider);
    final roles = [
      for (final r in UserRole.values)
        if (r != UserRole.diretoria || me?.role == UserRole.diretoria) r,
    ];
    final valid = _list.isNotEmpty && (_role == UserRole.diretoria || _units.isNotEmpty);
    return AlertDialog(
      title: const Text('Convidar pessoas'),
      content: SizedBox(
        width: 460,
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              TextField(
                controller: _emails,
                maxLines: 3,
                onChanged: (_) => setState(() {}),
                decoration: const InputDecoration(labelText: 'E-mails', helperText: 'Separe por vírgula, espaço ou linha. Até 50 por vez.'),
              ),
              const SizedBox(height: 12),
              DropdownButtonFormField<UserRole>(
                initialValue: _role,
                decoration: const InputDecoration(labelText: 'Perfil'),
                items: [for (final r in roles) DropdownMenuItem(value: r, child: Text(r.label))],
                onChanged: (v) => setState(() => _role = v ?? _role),
              ),
              if (_role != UserRole.diretoria) ...[
                const SizedBox(height: 12),
                const Text('Unidades'),
                Wrap(
                  spacing: 8,
                  children: [
                    for (final u in widget.units)
                      FilterChip(
                        label: Text(u.s('name')),
                        selected: _units.contains(u.s('id')),
                        onSelected: (v) => setState(() => v ? _units.add(u.s('id')) : _units.remove(u.s('id'))),
                      ),
                  ],
                ),
              ],
            ],
          ),
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(label: 'Enviar convites', small: true, loading: _busy, onPressed: valid ? _send : null),
      ],
    );
  }
}

class _EditPersonDialog extends ConsumerStatefulWidget {
  const _EditPersonDialog({required this.person, required this.units, required this.isMe, required this.isDirector});

  final Json person;
  final List<Json> units;
  final bool isMe;
  final bool isDirector;

  @override
  ConsumerState<_EditPersonDialog> createState() => _EditPersonDialogState();
}

class _EditPersonDialogState extends ConsumerState<_EditPersonDialog> {
  late UserRole _role = UserRole.tryParse(widget.person.sOrNull('role')) ?? UserRole.desenvolvedor;
  late final Set<String> _units = {...widget.person.strings('unitIds')};
  late bool _active = widget.person.b('active', true);
  bool _busy = false;

  Future<void> _save() async {
    setState(() => _busy = true);
    try {
      await ref.read(apiProvider).patchMap('/v1/people/${widget.person.s('id')}', data: {
        if (!widget.isMe) 'role': _role.name,
        if (_role != UserRole.diretoria) 'unitIds': _units.toList(),
        if (!widget.isMe) 'active': _active,
      });
      if (mounted) {
        Toast.show(context, 'Alterações salvas.');
        Navigator.of(context).pop(true);
      }
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return AlertDialog(
      title: Text(widget.person.s('name')),
      content: SizedBox(
        width: 460,
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(widget.person.s('email'), style: TextStyle(color: c.textMuted)),
              const SizedBox(height: 12),
              DropdownButtonFormField<UserRole>(
                initialValue: _role,
                decoration: InputDecoration(labelText: 'Perfil', helperText: widget.isMe ? 'Você não pode mudar o seu próprio perfil.' : null),
                items: [
                  for (final r in UserRole.values)
                    if (widget.isDirector || (r != UserRole.diretoria && r != UserRole.gestao) || r == _role)
                      DropdownMenuItem(value: r, child: Text(r.label)),
                ],
                onChanged: widget.isMe ? null : (v) => setState(() => _role = v ?? _role),
              ),
              if (_role != UserRole.diretoria) ...[
                const SizedBox(height: 12),
                const Text('Unidades'),
                Wrap(
                  spacing: 8,
                  children: [
                    for (final u in widget.units)
                      FilterChip(
                        label: Text(u.s('name')),
                        selected: _units.contains(u.s('id')),
                        onSelected: (v) => setState(() => v ? _units.add(u.s('id')) : _units.remove(u.s('id'))),
                      ),
                  ],
                ),
              ],
              const SizedBox(height: 8),
              SwitchListTile(
                contentPadding: EdgeInsets.zero,
                title: const Text('Acesso ativo'),
                subtitle: const Text('Desativar encerra as sessões da pessoa.'),
                value: _active,
                onChanged: widget.isMe ? null : (v) => setState(() => _active = v),
              ),
            ],
          ),
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(false), child: const Text('Cancelar')),
        PrimaryButton(label: 'Salvar', small: true, loading: _busy, onPressed: _save),
      ],
    );
  }
}
