import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/kpi_card.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/progress_widgets.dart';
import '../../core/widgets/radar_badge.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_states.dart';
import 'projects_providers.dart';

/// "Meus projetos" do PO: aceites, alterações, capacidade e backlog.
class PoPage extends ConsumerStatefulWidget {
  const PoPage({super.key});

  @override
  ConsumerState<PoPage> createState() => _PoPageState();
}

class _PoPageState extends ConsumerState<PoPage> {
  Future<void> _call(Future<Object?> Function() action, String done) async {
    try {
      await action();
      invalidateProjects(ref);
      if (mounted) Toast.show(context, done);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    }
  }

  Future<void> _return(String id) async {
    final controller = TextEditingController();
    final note = await showDialog<String>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Devolver etapa'),
        content: TextField(controller: controller, autofocus: true, maxLines: 3, maxLength: 300, decoration: const InputDecoration(labelText: 'O que precisa ser ajustado?')),
        actions: [
          TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
          PrimaryButton(label: 'Devolver', small: true, onPressed: () => Navigator.of(context).pop(controller.text.trim())),
        ],
      ),
    );
    controller.dispose();
    if (note == null) return;
    await _call(() => ref.read(apiProvider).postMap('/v1/acceptances/$id/return', data: {'note': note}), 'Etapa devolvida para a equipe.');
  }

  Future<void> _newBacklog(List<Json> projects) async {
    final result = await showDialog<Map<String, Object?>>(
      context: context,
      builder: (_) => _BacklogDialog(projects: projects),
    );
    if (result == null) return;
    await _call(() => ref.read(apiProvider).postMap('/v1/backlog', data: result), 'Item adicionado ao backlog.');
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(poOverviewProvider);
    return RadarPage(
      title: 'Meus projetos',
      subtitle: 'O que precisa da sua decisão e o que a equipe está carregando.',
      actions: [
        SecondaryButton(label: 'Todos os projetos', small: true, icon: Icons.folder_open_rounded, onPressed: () => context.go(Paths.projects)),
        PrimaryButton(
          label: 'Novo projeto',
          small: true,
          icon: Icons.add_rounded,
          onPressed: () => context.go(Paths.projectNew),
        ),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(poOverviewProvider),
        builder: (json) {
          final projects = json.list('projects');
          final acceptances = json.list('acceptances');
          final changes = json.list('changes');
          final backlog = json.list('backlog');
          final capacity = json.list('capacity');
          final used = json.i('capacityUsed');
          final total = json.i('capacityTotal');
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 160,
                children: [
                  KpiCard(label: 'Meus projetos', value: '${projects.length}'),
                  KpiCard(label: 'No prazo', value: '${json.i('onTime')}', valueColor: c.success),
                  KpiCard(label: 'Decisões pendentes', value: '${json.i('decisions')}', valueColor: json.i('decisions') > 0 ? c.warning : null),
                  KpiCard(label: 'Sprint atual', value: '${json.i('sprint')}'),
                  KpiCard(
                    label: 'Capacidade',
                    value: total == 0 ? '—' : Fmt.percent(used * 100 / total),
                    caption: total == 0 ? '' : '${Fmt.hours(used)} de ${Fmt.hours(total)}',
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [1, 1],
                children: [
                  SectionCard(
                    title: 'Aceites pendentes',
                    icon: Icons.fact_check_outlined,
                    child: acceptances.isEmpty
                        ? Text('Nenhum aceite esperando você.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final a in acceptances)
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 8),
                                  child: Row(
                                    children: [
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment: CrossAxisAlignment.start,
                                          children: [
                                            Text(a.s('projectName'), style: const TextStyle(fontWeight: FontWeight.w700)),
                                            Text('Etapa ${a.i('stage')} · ${a.s('stageName')}', style: TextStyle(color: c.textMuted, fontSize: 13)),
                                            Text(a.s('text'), style: const TextStyle(fontSize: 13)),
                                          ],
                                        ),
                                      ),
                                      SecondaryButton(label: 'Devolver', small: true, onPressed: () => _return(a.s('id'))),
                                      const SizedBox(width: 8),
                                      PrimaryButton(
                                        label: 'Aceitar',
                                        small: true,
                                        onPressed: () => _call(
                                          () => ref.read(apiProvider).postMap('/v1/acceptances/${a.s('id')}/accept'),
                                          'Etapa aceita. O projeto avançou.',
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                  ),
                  SectionCard(
                    title: 'Alterações a priorizar',
                    icon: Icons.edit_note_rounded,
                    child: changes.isEmpty
                        ? Text('Nenhuma alteração pedida.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final ch in changes)
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 8),
                                  child: Row(
                                    children: [
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment: CrossAxisAlignment.start,
                                          children: [
                                            Text(ch.s('title'), style: const TextStyle(fontWeight: FontWeight.w600)),
                                            Text('${ch.s('kind')}${ch.s('when').isEmpty ? '' : ' · ${ch.s('when')}'}',
                                                style: TextStyle(color: c.textMuted, fontSize: 12)),
                                          ],
                                        ),
                                      ),
                                      SecondaryButton(
                                        label: 'Recusar',
                                        small: true,
                                        onPressed: () => _call(
                                          () => ref.read(apiProvider).postMap('/v1/changes/${ch.s('id')}/status', data: {'status': 'Recusada'}),
                                          'Alteração recusada.',
                                        ),
                                      ),
                                      const SizedBox(width: 8),
                                      PrimaryButton(
                                        label: 'Aprovar',
                                        small: true,
                                        onPressed: () => _call(
                                          () => ref.read(apiProvider).postMap('/v1/changes/${ch.s('id')}/status', data: {'status': 'Aprovada'}),
                                          'Alteração aprovada.',
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [2, 3],
                children: [
                  SectionCard(
                    title: 'Capacidade da sprint',
                    help: 'Horas já planejadas para cada pessoa em relação ao que ela pode entregar na sprint.',
                    child: capacity.isEmpty
                        ? Text('Sem dados de capacidade.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final p in capacity)
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 6),
                                  child: Row(
                                    children: [
                                      SizedBox(width: 130, child: Text(p.s('name'), overflow: TextOverflow.ellipsis)),
                                      Expanded(
                                        child: ProgressBar(
                                          value: p.i('capacity') == 0 ? 0 : p.i('used') / p.i('capacity'),
                                          color: p.i('used') > p.i('capacity') ? c.danger : c.accent,
                                        ),
                                      ),
                                      const SizedBox(width: 10),
                                      Text('${p.i('used')}/${p.i('capacity')} h', style: TextStyle(color: c.textMuted, fontSize: 12)),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                  ),
                  SectionCard(
                    title: 'Backlog',
                    icon: Icons.inventory_2_outlined,
                    trailing: TextLinkButton(label: 'Novo item', onPressed: () => _newBacklog(projects)),
                    child: backlog.isEmpty
                        ? Text('Backlog vazio.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final b in backlog)
                                Padding(
                                  padding: const EdgeInsets.symmetric(vertical: 8),
                                  child: Row(
                                    children: [
                                      Expanded(
                                        child: Column(
                                          crossAxisAlignment: CrossAxisAlignment.start,
                                          children: [
                                            Text(b.s('title'), style: const TextStyle(fontWeight: FontWeight.w600)),
                                            Text('${b.s('projectName')} · ${b.s('origin')}', style: TextStyle(color: c.textMuted, fontSize: 12)),
                                          ],
                                        ),
                                      ),
                                      RadarBadge(label: 'Valor ${b.s('value')}', tone: b.s('value') == 'Alto' ? BadgeTone.success : BadgeTone.neutral),
                                      const SizedBox(width: 6),
                                      RadarBadge(label: 'Urgência ${b.s('urgency')}', tone: b.s('urgency') == 'Alta' ? BadgeTone.danger : BadgeTone.neutral),
                                      const SizedBox(width: 6),
                                      Text('${b.i('effort')} h', style: TextStyle(color: c.textMuted, fontSize: 12)),
                                      const SizedBox(width: 8),
                                      SecondaryButton(
                                        label: 'Mover para sprint',
                                        small: true,
                                        onPressed: () => _call(
                                          () => ref.read(apiProvider).postMap('/v1/backlog/${b.s('id')}/to-sprint'),
                                          'Item movido para a sprint.',
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              SectionCard(
                title: 'Projetos sob minha responsabilidade',
                child: projects.isEmpty
                    ? Text('Você ainda não é PO de nenhum projeto em andamento.', style: TextStyle(color: c.textMuted))
                    : Column(
                        children: [
                          for (final p in projects)
                            ListTile(
                              dense: true,
                              contentPadding: EdgeInsets.zero,
                              title: Text(p.s('name'), style: const TextStyle(fontWeight: FontWeight.w600)),
                              subtitle: Text('${p.s('unitName')} · etapa ${p.i('stage')} · entrega ${Fmt.date(p.sOrNull('dueDate'))}'),
                              trailing: RadarBadge(label: p.s('statusLabel'), tone: toneForStatus(p.s('status'))),
                              onTap: () => context.go(Paths.project(p.s('id'))),
                            ),
                        ],
                      ),
              ),
            ],
          );
        },
      ),
    );
  }
}

class _BacklogDialog extends StatefulWidget {
  const _BacklogDialog({required this.projects});

  final List<Json> projects;

  @override
  State<_BacklogDialog> createState() => _BacklogDialogState();
}

class _BacklogDialogState extends State<_BacklogDialog> {
  final _title = TextEditingController();
  final _effort = TextEditingController(text: '8');
  String? _project;
  String _value = 'Médio';
  String _urgency = 'Média';

  @override
  void dispose() {
    _title.dispose();
    _effort.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Novo item de backlog'),
      content: SizedBox(
        width: 440,
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              DropdownButtonFormField<String>(
                initialValue: _project,
                isExpanded: true,
                decoration: const InputDecoration(labelText: 'Projeto'),
                items: [for (final p in widget.projects) DropdownMenuItem(value: p.s('id'), child: Text(p.s('name')))],
                onChanged: (v) => setState(() => _project = v),
              ),
              const SizedBox(height: 8),
              TextField(controller: _title, maxLength: 160, onChanged: (_) => setState(() {}), decoration: const InputDecoration(labelText: 'O que precisa ser feito')),
              Row(
                children: [
                  Expanded(
                    child: DropdownButtonFormField<String>(
                      initialValue: _value,
                      decoration: const InputDecoration(labelText: 'Valor'),
                      items: [for (final v in ['Alto', 'Médio', 'Baixo']) DropdownMenuItem(value: v, child: Text(v))],
                      onChanged: (v) => setState(() => _value = v ?? _value),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: DropdownButtonFormField<String>(
                      initialValue: _urgency,
                      decoration: const InputDecoration(labelText: 'Urgência'),
                      items: [for (final v in ['Alta', 'Média', 'Baixa']) DropdownMenuItem(value: v, child: Text(v))],
                      onChanged: (v) => setState(() => _urgency = v ?? _urgency),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),
              TextField(controller: _effort, keyboardType: TextInputType.number, decoration: const InputDecoration(labelText: 'Esforço (horas)')),
            ],
          ),
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
        PrimaryButton(
          label: 'Adicionar',
          small: true,
          onPressed: _project == null || _title.text.trim().length < 3
              ? null
              : () => Navigator.of(context).pop({
                    'projectId': _project,
                    'title': _title.text.trim(),
                    'value': _value,
                    'urgency': _urgency,
                    'effort': int.tryParse(_effort.text) ?? 1,
                  }),
        ),
      ],
    );
  }
}
