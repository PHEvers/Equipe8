import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:radar_core/radar_core.dart';

import '../../core/format/format.dart';
import '../../core/network/api_exception.dart';
import '../../core/network/json.dart';
import '../../core/router/destinations.dart';
import '../../core/state/providers.dart';
import '../../core/theme/radar_colors.dart';
import '../../core/widgets/dialogs.dart';
import '../../core/widgets/page_layout.dart';
import '../../core/widgets/radar_button.dart';
import '../../core/widgets/radar_fields.dart';
import '../auth/auth_controller.dart';
import '../portfolio/portfolio_providers.dart';
import 'projects_providers.dart';

/// Cadastro de projeto em 5 passos: básico, equipe, etapas e prazos, fonte e revisão.
class ProjectWizardPage extends ConsumerStatefulWidget {
  const ProjectWizardPage({super.key});

  @override
  ConsumerState<ProjectWizardPage> createState() => _ProjectWizardPageState();
}

class _ProjectWizardPageState extends ConsumerState<ProjectWizardPage> {
  static const _steps = ['Básico', 'Equipe', 'Etapas e prazos', 'Fonte de dados', 'Revisão'];

  int _step = 0;
  bool _saving = false;
  bool _loadingPreview = false;

  final _name = TextEditingController();
  final _gain = TextEditingController();
  final _address = TextEditingController();
  String? _unitId;
  String? _goalId;
  String? _poId;
  final Set<String> _team = {};
  DateTime _start = DateTime.now();
  late final List<int> _hours = ProjectStages.defaultHours;
  String? _tool;
  Json? _preview;

  @override
  void dispose() {
    _name.dispose();
    _gain.dispose();
    _address.dispose();
    super.dispose();
  }

  bool get _basicOk => _name.text.trim().length >= 3 && _unitId != null;
  bool get _teamOk => _poId != null;

  bool _stepOk(int step) {
    switch (step) {
      case 0:
        return _basicOk;
      case 1:
        return _teamOk;
      case 3:
        return _tool == null || _address.text.trim().isNotEmpty;
      default:
        return true;
    }
  }

  Map<String, dynamic> _scheduleBody() => {
        'startDate': Fmt.isoDate(_start),
        'stageHours': _hours,
        'devs': _team.isEmpty ? 1 : _team.length,
      };

  Future<void> _loadPreview() async {
    setState(() => _loadingPreview = true);
    try {
      final json = await ref.read(apiProvider).postMap('/v1/projects/preview-schedule', data: _scheduleBody());
      if (mounted) setState(() => _preview = json);
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _loadingPreview = false);
    }
  }

  Future<void> _next() async {
    if (!_stepOk(_step)) return;
    setState(() => _step += 1);
    if (_step == 2 || _step == 4) await _loadPreview();
  }

  Future<void> _save({required bool draft}) async {
    setState(() => _saving = true);
    try {
      final created = await ref.read(apiProvider).postMap('/v1/projects', data: {
        'name': _name.text.trim(),
        'unitId': _unitId,
        'poId': _poId,
        'teamIds': _team.toList(),
        if (_goalId != null) 'goalId': _goalId,
        if (_gain.text.trim().isNotEmpty) 'expectedGain': _gain.text.trim(),
        ..._scheduleBody(),
        'draft': draft,
        if (_tool != null) 'connector': {'tool': _tool, 'address': _address.text.trim()},
      });
      invalidateProjects(ref);
      if (!mounted) return;
      Toast.show(context, draft ? 'Projeto salvo na fila.' : 'Projeto criado.');
      context.go(Paths.project(created.s('id')));
    } on ApiException catch (e) {
      if (mounted) Toast.show(context, e.message, error: true);
    } finally {
      if (mounted) setState(() => _saving = false);
    }
  }

  Future<void> _pickDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _start,
      firstDate: DateTime.now().subtract(const Duration(days: 30)),
      lastDate: DateTime.now().add(const Duration(days: 365)),
      locale: const Locale('pt', 'BR'),
    );
    if (picked != null) setState(() => _start = picked);
  }

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    final session = ref.watch(sessionProvider);
    final units = ref.watch(unitsProvider).value ?? const <Json>[];
    final goals = ref.watch(goalsProvider).value?.list('items') ?? const <Json>[];
    final pos = ref.watch(peopleByRoleProvider('po')).value ?? const <Json>[];
    final devs = ref.watch(peopleByRoleProvider('desenvolvedor')).value ?? const <Json>[];
    // O PO que cadastra assume o projeto por padrão.
    if (_poId == null && session != null && session.role == UserRole.po) _poId = session.user.id;

    Widget body;
    switch (_step) {
      case 0:
        body = Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            RadarTextField(label: 'Nome do projeto', controller: _name, onChanged: (_) => setState(() {}), autofocus: true),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              initialValue: _unitId,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'Unidade'),
              items: [for (final u in units) DropdownMenuItem(value: u.s('id'), child: Text(u.s('name')))],
              onChanged: (v) => setState(() => _unitId = v),
            ),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              initialValue: _goalId,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'Objetivo estratégico (opcional)'),
              items: [for (final g in goals) DropdownMenuItem(value: g.s('id'), child: Text(g.s('name')))],
              onChanged: (v) => setState(() => _goalId = v),
            ),
            const SizedBox(height: 16),
            RadarTextField(label: 'Ganho esperado (opcional)', controller: _gain, maxLength: 200, hint: 'Ex.: reduzir em 30% o tempo de conciliação'),
          ],
        );
      case 1:
        body = Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            DropdownButtonFormField<String>(
              initialValue: _poId,
              isExpanded: true,
              decoration: const InputDecoration(labelText: 'PO responsável'),
              items: [
                for (final p in pos)
                  DropdownMenuItem(value: p.s('id'), child: Text('${p.s('name')} · ${p.strings('unitNames').join(', ')}')),
                if (session != null && session.role == UserRole.po && !pos.any((p) => p.s('id') == session.user.id))
                  DropdownMenuItem(value: session.user.id, child: Text(session.user.name)),
              ],
              onChanged: (v) => setState(() => _poId = v),
            ),
            const SizedBox(height: 16),
            Text('Equipe de desenvolvimento', style: Theme.of(context).textTheme.titleSmall),
            const SizedBox(height: 4),
            Text('O prazo das etapas feitas pela equipe depende de quantas pessoas entram.',
                style: TextStyle(color: c.textMuted, fontSize: 13)),
            const SizedBox(height: 8),
            if (devs.isEmpty)
              Text('Nenhum desenvolvedor encontrado. Você pode criar o projeto sem equipe e definir depois.',
                  style: TextStyle(color: c.textMuted)),
            Wrap(
              spacing: 8,
              runSpacing: 8,
              children: [
                for (final d in devs)
                  FilterChip(
                    label: Text(d.s('name')),
                    selected: _team.contains(d.s('id')),
                    onSelected: (v) => setState(() => v ? _team.add(d.s('id')) : _team.remove(d.s('id'))),
                  ),
              ],
            ),
          ],
        );
      case 2:
        body = Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Row(
              children: [
                Expanded(child: Text('Início: ${Fmt.date(Fmt.isoDate(_start))}')),
                SecondaryButton(label: 'Mudar data', small: true, icon: Icons.event_outlined, onPressed: _pickDate),
              ],
            ),
            const SizedBox(height: 12),
            Text('Ajuste as horas de cada etapa. As datas são recalculadas em dias úteis.',
                style: TextStyle(color: c.textMuted)),
            const SizedBox(height: 12),
            for (var i = 0; i < _hours.length; i++)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 4),
                child: Row(
                  children: [
                    SizedBox(width: 28, child: Text('${i + 1}.')),
                    Expanded(child: Text(ProjectStages.all[i].name)),
                    SizedBox(
                      width: 70,
                      child: Text(ProjectStages.all[i].owner, style: TextStyle(color: c.textMuted, fontSize: 12)),
                    ),
                    SizedBox(
                      width: 96,
                      child: TextFormField(
                        initialValue: '${_hours[i]}',
                        keyboardType: TextInputType.number,
                        textAlign: TextAlign.right,
                        decoration: const InputDecoration(isDense: true, suffixText: ' h'),
                        onChanged: (v) {
                          final n = int.tryParse(v);
                          if (n != null && n >= 0 && n <= 5000) _hours[i] = n;
                        },
                      ),
                    ),
                    SizedBox(
                      width: 150,
                      child: Text(
                        _preview == null || _preview!.list('stages').length <= i
                            ? ''
                            : '${Fmt.dayMonth(_preview!.list('stages')[i].sOrNull('start'))} → ${Fmt.dayMonth(_preview!.list('stages')[i].sOrNull('end'))}',
                        textAlign: TextAlign.right,
                        style: TextStyle(color: c.textMuted, fontSize: 12),
                      ),
                    ),
                  ],
                ),
              ),
            const SizedBox(height: 12),
            Row(
              children: [
                SecondaryButton(label: 'Recalcular datas', icon: Icons.calculate_outlined, small: true, loading: _loadingPreview, onPressed: _loadPreview),
                const Spacer(),
                if (_preview != null)
                  Text('Entrega prevista: ${Fmt.date(_preview!.sOrNull('deliveryDate'))} · ${Fmt.hours(_preview!.i('totalHours'))}',
                      style: const TextStyle(fontWeight: FontWeight.w700)),
              ],
            ),
          ],
        );
      case 3:
        body = Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text('De onde o Radar lê o trabalho deste projeto? Pode ficar para depois.', style: TextStyle(color: c.textMuted)),
            const SizedBox(height: 12),
            SegmentedButton<String>(
              emptySelectionAllowed: true,
              segments: const [
                ButtonSegment(value: 'github', label: Text('GitHub'), icon: Icon(Icons.code_rounded)),
                ButtonSegment(value: 'jira', label: Text('Jira'), icon: Icon(Icons.view_kanban_outlined)),
                ButtonSegment(value: 'sheet', label: Text('Planilha'), icon: Icon(Icons.table_chart_outlined)),
              ],
              selected: {?_tool},
              onSelectionChanged: (v) => setState(() => _tool = v.isEmpty ? null : v.first),
            ),
            if (_tool != null) ...[
              const SizedBox(height: 16),
              RadarTextField(
                label: _tool == 'github' ? 'Repositório (dono/nome)' : (_tool == 'jira' ? 'Chave ou endereço do projeto' : 'Endereço da planilha'),
                controller: _address,
                onChanged: (_) => setState(() {}),
              ),
            ],
          ],
        );
      default:
        final unit = units.where((u) => u.s('id') == _unitId).map((u) => u.s('name')).join();
        final po = pos.where((p) => p.s('id') == _poId).map((p) => p.s('name')).join();
        body = Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            _Line('Projeto', _name.text.trim()),
            _Line('Unidade', unit),
            _Line('PO', po.isEmpty ? (session?.user.name ?? '') : po),
            _Line('Equipe', _team.isEmpty ? 'A definir' : '${_team.length} pessoa(s)'),
            _Line('Início', Fmt.date(Fmt.isoDate(_start))),
            _Line('Entrega prevista', _preview == null ? '—' : Fmt.date(_preview!.sOrNull('deliveryDate'))),
            _Line('Horas estimadas', Fmt.hours(ProjectStages.totalHours(_hours))),
            _Line('Fonte', _tool == null ? 'Nenhuma por enquanto' : '$_tool · ${_address.text.trim()}'),
          ],
        );
    }

    return RadarPage(
      title: 'Novo projeto',
      maxWidth: 860,
      leading: IconButton(
        tooltip: 'Voltar à lista',
        icon: const Icon(Icons.arrow_back_rounded),
        onPressed: () => context.go(Paths.projects),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              for (var i = 0; i < _steps.length; i++) ...[
                if (i > 0) Expanded(child: Divider(color: i <= _step ? c.accent : c.border)),
                Semantics(
                  label: 'Passo ${i + 1}: ${_steps[i]}',
                  child: CircleAvatar(
                    radius: 13,
                    backgroundColor: i <= _step ? c.accent : c.surfaceRaised,
                    child: Text('${i + 1}', style: TextStyle(fontSize: 12, color: i <= _step ? c.onAccent : c.textMuted)),
                  ),
                ),
              ],
            ],
          ),
          const SizedBox(height: 8),
          Center(child: Text(_steps[_step], style: const TextStyle(fontWeight: FontWeight.w700))),
          const SizedBox(height: 16),
          SectionCard(child: body),
          const SizedBox(height: 16),
          Row(
            children: [
              if (_step > 0)
                SecondaryButton(label: 'Voltar', onPressed: _saving ? null : () => setState(() => _step -= 1)),
              const Spacer(),
              if (_step < _steps.length - 1)
                PrimaryButton(label: 'Continuar', onPressed: _stepOk(_step) ? _next : null)
              else ...[
                SecondaryButton(label: 'Salvar na fila', onPressed: _saving ? null : () => _save(draft: true)),
                const SizedBox(width: 8),
                PrimaryButton(label: 'Criar projeto', loading: _saving, onPressed: () => _save(draft: false)),
              ],
            ],
          ),
        ],
      ),
    );
  }
}

class _Line extends StatelessWidget {
  const _Line(this.label, this.value);

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    final c = context.radar;
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(width: 150, child: Text(label, style: TextStyle(color: c.textMuted))),
          Expanded(child: Text(value, style: const TextStyle(fontWeight: FontWeight.w600))),
        ],
      ),
    );
  }
}
