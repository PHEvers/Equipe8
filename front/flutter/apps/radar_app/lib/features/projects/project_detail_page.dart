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
import '../auth/auth_controller.dart';
import 'projects_providers.dart';

class ProjectDetailPage extends ConsumerStatefulWidget {
  const ProjectDetailPage({super.key, required this.id});

  final String id;

  @override
  ConsumerState<ProjectDetailPage> createState() => _ProjectDetailPageState();
}

class _ProjectDetailPageState extends ConsumerState<ProjectDetailPage> {
  bool _busy = false;

  Future<void> _run(Future<void> Function() action, String done) async {
    setState(() => _busy = true);
    try {
      await action();
      invalidateProjects(ref);
      if (mounted) Toast.show(context, done);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _requestAcceptance() => _run(
        () => ref.read(apiProvider).postMap('/v1/projects/${widget.id}/request-acceptance'),
        'Pedido de aceite enviado ao PO.',
      );

  Future<void> _accept(String id) => _run(
        () => ref.read(apiProvider).postMap('/v1/acceptances/$id/accept'),
        'Etapa aceita. O projeto avançou.',
      );

  Future<void> _return(String id) async {
    final note = await _askText('Devolver etapa', 'O que precisa ser ajustado?');
    if (note == null) return;
    await _run(
      () => ref.read(apiProvider).postMap('/v1/acceptances/$id/return', data: {'note': note}),
      'Etapa devolvida para a equipe.',
    );
  }

  Future<void> _approve(bool approve) async {
    final note = await _askText(approve ? 'Aprovar etapa final' : 'Devolver projeto', 'Observação (opcional)', required: false);
    if (note == null) return;
    await _run(
      () => ref.read(apiProvider).postMap('/v1/projects/${widget.id}/approve', data: {'approve': approve, if (note.isNotEmpty) 'note': note}),
      approve ? 'Projeto aprovado.' : 'Projeto devolvido.',
    );
  }

  Future<String?> _askText(String title, String label, {bool required = true}) {
    final controller = TextEditingController();
    return showDialog<String>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setState) => AlertDialog(
          title: Text(title),
          content: TextField(
            controller: controller,
            autofocus: true,
            maxLines: 3,
            maxLength: 300,
            onChanged: (_) => setState(() {}),
            decoration: InputDecoration(labelText: label),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('Cancelar')),
            PrimaryButton(
              label: 'Confirmar',
              small: true,
              onPressed: !required || controller.text.trim().isNotEmpty ? () => Navigator.of(context).pop(controller.text.trim()) : null,
            ),
          ],
        ),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final data = ref.watch(projectDetailProvider(widget.id));
    final session = ref.watch(sessionProvider);
    return RadarPage(
      title: data.value?.s('name') ?? 'Projeto',
      leading: IconButton(
        tooltip: 'Voltar',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.canPop() ? context.pop() : context.go(Paths.projects),
      ),
      titleSuffix: data.value == null
          ? null
          : RadarBadge(label: data.value!.s('statusLabel'), tone: toneForStatus(data.value!.s('status'))),
      subtitle: data.value == null ? null : '${data.value!.s('unitName')} · PO ${data.value!.s('poName')}',
      actions: [
        SecondaryButton(
          label: 'Tarefas',
          icon: Icons.view_kanban_outlined,
          small: true,
          onPressed: () => context.go(Paths.projectTasks(widget.id)),
        ),
      ],
      child: AsyncBody<Json>(
        value: data,
        onRetry: () => ref.invalidate(projectDetailProvider(widget.id)),
        builder: (p) {
          final stages = p.list('stages');
          final pending = p.list('pendingAcceptances');
          final team = p.list('team');
          final changes = p.list('changes');
          final backlog = p.list('backlog');
          final days = p.i('daysToDue');
          final canRequest = session != null &&
              p.s('status') != 'concluido' &&
              p.s('status') != 'fila' &&
              (p.s('poId') == session.user.id || team.any((t) => t.s('id') == session.user.id)) &&
              pending.isEmpty;
          return Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              ResponsiveGrid(
                minItemWidth: 200,
                children: [
                  KpiCard(label: 'Progresso', value: Fmt.percent(p.i('progressPct')), caption: p.i('stage') == 0 ? 'na fila' : 'etapa ${p.i('stage')} de ${p.i('stageCount')}'),
                  KpiCard(
                    label: 'Entrega prevista',
                    value: Fmt.date(p.sOrNull('dueDate')),
                    caption: Fmt.dueIn(days),
                    valueColor: days < 0 && p.s('status') != 'concluido' ? c.danger : null,
                  ),
                  KpiCard(label: 'Horas', value: Fmt.number(p.i('hoursSpent')), caption: 'de ${Fmt.hours(p.i('hoursEstimated'))}'),
                  KpiCard(label: 'Objetivo', value: p.sOrNull('goalName') ?? 'Sem objetivo'),
                ],
              ),
              const SizedBox(height: 16),
              if (pending.isNotEmpty) ...[
                SectionCard(
                  title: 'Aceite pendente',
                  icon: Icons.fact_check_outlined,
                  child: Column(
                    children: [
                      for (final a in pending)
                        Row(
                          children: [
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text('Etapa ${a.i('stage')} · ${a.s('stageName')}', style: const TextStyle(fontWeight: FontWeight.w700)),
                                  Text(a.s('text'), style: TextStyle(color: c.textMuted)),
                                ],
                              ),
                            ),
                            if (p.b('canAccept')) ...[
                              SecondaryButton(label: 'Devolver', small: true, onPressed: _busy ? null : () => _return(a.s('id'))),
                              const SizedBox(width: 8),
                              PrimaryButton(label: 'Aceitar', small: true, loading: _busy, onPressed: () => _accept(a.s('id'))),
                            ],
                          ],
                        ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
              ],
              if (p.s('status') == 'aguardando_aprovacao' && p.b('canApprove')) ...[
                SectionCard(
                  title: 'Aprovação final da diretoria',
                  icon: Icons.verified_outlined,
                  child: Row(
                    children: [
                      const Expanded(child: Text('O projeto chegou à aprovação final. Aprove para seguir ou devolva para ajustes.')),
                      SecondaryButton(label: 'Devolver', small: true, onPressed: _busy ? null : () => _approve(false)),
                      const SizedBox(width: 8),
                      PrimaryButton(label: 'Aprovar', small: true, loading: _busy, onPressed: () => _approve(true)),
                    ],
                  ),
                ),
                const SizedBox(height: 16),
              ],
              SectionCard(
                title: 'Etapas',
                trailing: canRequest
                    ? SecondaryButton(
                        label: 'Pedir aceite da etapa atual',
                        small: true,
                        loading: _busy,
                        onPressed: _requestAcceptance,
                      )
                    : null,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    StageSegments(total: stages.length, current: p.i('stage'), doneAll: p.s('status') == 'concluido'),
                    const SizedBox(height: 12),
                    for (final s in stages)
                      Padding(
                        padding: const EdgeInsets.symmetric(vertical: 5),
                        child: Row(
                          children: [
                            Icon(
                              s.s('state') == 'done'
                                  ? Icons.check_circle_rounded
                                  : (s.s('state') == 'current' ? Icons.play_circle_fill_rounded : Icons.radio_button_unchecked_rounded),
                              size: 18,
                              color: s.s('state') == 'done' ? c.success : (s.s('state') == 'current' ? c.accent : c.textMuted),
                            ),
                            const SizedBox(width: 8),
                            SizedBox(width: 26, child: Text('${s.i('number')}.')),
                            Expanded(
                              child: Text(
                                s.s('name'),
                                style: TextStyle(fontWeight: s.s('state') == 'current' ? FontWeight.w700 : FontWeight.w500),
                              ),
                            ),
                            SizedBox(width: 80, child: Text(s.s('owner'), style: TextStyle(color: c.textMuted, fontSize: 12))),
                            SizedBox(width: 60, child: Text(Fmt.hours(s.i('hours')), textAlign: TextAlign.right)),
                            SizedBox(
                              width: 130,
                              child: Text(
                                '${Fmt.dayMonth(s.sOrNull('start'))} → ${Fmt.dayMonth(s.sOrNull('end'))}',
                                textAlign: TextAlign.right,
                                style: TextStyle(color: c.textMuted, fontSize: 12),
                              ),
                            ),
                          ],
                        ),
                      ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
              SplitRow(
                flexes: const [1, 1, 1],
                children: [
                  SectionCard(
                    title: 'Equipe',
                    child: team.isEmpty
                        ? Text('Equipe ainda não definida.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final t in team)
                                ListTile(
                                  dense: true,
                                  contentPadding: EdgeInsets.zero,
                                  leading: InitialsAvatar(initials: t.s('initials'), size: 30),
                                  title: Text(t.s('name')),
                                ),
                            ],
                          ),
                  ),
                  SectionCard(
                    title: 'Alterações pedidas',
                    child: changes.isEmpty
                        ? Text('Nenhuma alteração.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final ch in changes)
                                ListTile(
                                  dense: true,
                                  contentPadding: EdgeInsets.zero,
                                  title: Text(ch.s('title')),
                                  subtitle: Text('${ch.s('kind')}${ch.s('when').isEmpty ? '' : ' · ${ch.s('when')}'}'),
                                  trailing: RadarBadge(label: ch.s('status')),
                                ),
                            ],
                          ),
                  ),
                  SectionCard(
                    title: 'Backlog',
                    child: backlog.isEmpty
                        ? Text('Backlog vazio.', style: TextStyle(color: c.textMuted))
                        : Column(
                            children: [
                              for (final b in backlog)
                                ListTile(
                                  dense: true,
                                  contentPadding: EdgeInsets.zero,
                                  title: Text(b.s('title')),
                                  subtitle: Text('${b.s('origin')} · valor ${b.s('value')} · urgência ${b.s('urgency')}'),
                                  trailing: Text('${b.i('effort')} h'),
                                ),
                            ],
                          ),
                  ),
                ],
              ),
            ],
          );
        },
      ),
    );
  }
}
