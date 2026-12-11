import 'package:flutter/material.dart';
import 'package:radar_core/radar_core.dart';

import '../../features/auth/session.dart';

/// Uma tela navegável do menu lateral.
class RadarDestination {
  const RadarDestination({required this.label, required this.path, required this.icon});

  final String label;
  final String path;
  final IconData icon;
}

/// Item de primeiro nível da sidebar. Com mais de um item vira um grupo.
class RadarNavSection {
  const RadarNavSection({required this.label, required this.icon, required this.items});

  final String label;
  final IconData icon;
  final List<RadarDestination> items;

  bool get isGroup => items.length > 1;
}

/// Caminhos fixos (usados pelas telas ao navegar).
abstract final class Paths {
  static const login = '/login';
  static const forgot = '/esqueci-senha';
  static const code = '/codigo';
  static const newPassword = '/nova-senha';
  static const passwordChanged = '/senha-alterada';
  static const invite = '/primeiro-acesso';
  static const register = '/cadastro';
  static const authCallback = '/auth/callback';
  static const completeProfile = '/completar-cadastro';
  static const splash = '/carregando';

  static const dashboardDirector = '/painel/diretoria';
  static const dashboardManager = '/painel/gestao';
  static const dashboardUnit = '/painel/por-unidade';
  static const initiatives = '/painel/iniciativas';
  static const overlaps = '/painel/sobreposicoes';
  static const risks = '/painel/riscos';
  static const report = '/painel/relatorio';

  static const projects = '/projetos';
  static const projectNew = '/projetos/novo';
  static const projectsMine = '/projetos/meus';

  static const sources = '/fontes';
  static const sourceNew = '/fontes/nova';
  static const deliveries = '/entregas';
  static const strategy = '/estrategia';

  static const settings = '/configuracoes';
  static const profile = '/configuracoes/perfil';
  static const achievements = '/configuracoes/conquistas';
  static const permissions = '/configuracoes/permissoes';
  static const notifications = '/notificacoes';

  static String initiative(String id) => '/painel/iniciativas/$id';
  static String overlap(String id) => '/painel/sobreposicoes/$id';
  static String project(String id) => '/projetos/$id';
  static String projectTasks(String id) => '/projetos/$id/tarefas';
}

abstract final class RadarNav {
  /// Página inicial padrão de cada perfil.
  static String homeFor(UserRole role) {
    switch (role) {
      case UserRole.diretoria:
        return Paths.dashboardDirector;
      case UserRole.gestao:
        return Paths.dashboardManager;
      case UserRole.po:
        return Paths.projectsMine;
      case UserRole.desenvolvedor:
        return Paths.deliveries;
    }
  }

  /// Caminhos que a pessoa pode escolher como página inicial.
  static List<RadarDestination> homeChoices(Session s) {
    return [for (final section in sectionsFor(s)) ...section.items];
  }

  static String homeOf(Session s) {
    final saved = s.user.prefs.homePage;
    final allowed = homeChoices(s).map((d) => d.path);
    return allowed.contains(saved) ? saved : homeFor(s.role);
  }

  /// Menu lateral de acordo com o que a pessoa pode ver.
  static List<RadarNavSection> sectionsFor(Session s) {
    final sections = <RadarNavSection>[];

    if (s.canRead(Feature.dashboard)) {
      final first = switch (s.role) {
        UserRole.diretoria => const RadarDestination(
            label: 'Diretoria', path: Paths.dashboardDirector, icon: Icons.bar_chart_rounded),
        UserRole.gestao => const RadarDestination(
            label: 'Gestão', path: Paths.dashboardManager, icon: Icons.bar_chart_rounded),
        _ => const RadarDestination(
            label: 'Minhas unidades', path: Paths.dashboardManager, icon: Icons.bar_chart_rounded),
      };
      sections.add(RadarNavSection(
        label: 'Painéis',
        icon: Icons.insights_rounded,
        items: [
          first,
          const RadarDestination(label: 'Por unidade', path: Paths.dashboardUnit, icon: Icons.apartment_rounded),
          const RadarDestination(label: 'Iniciativas', path: Paths.initiatives, icon: Icons.layers_outlined),
        ],
      ));
    } else if (s.canRead(Feature.initiatives)) {
      sections.add(const RadarNavSection(
        label: 'Iniciativas',
        icon: Icons.layers_outlined,
        items: [RadarDestination(label: 'Iniciativas', path: Paths.initiatives, icon: Icons.layers_outlined)],
      ));
    }

    if (s.canRead(Feature.projectRegistry) || s.canRead(Feature.projectTasks)) {
      if (s.role == UserRole.po) {
        sections.add(const RadarNavSection(
          label: 'Projetos',
          icon: Icons.folder_open_rounded,
          items: [
            RadarDestination(label: 'Todos os projetos', path: Paths.projects, icon: Icons.folder_open_rounded),
            RadarDestination(label: 'Meus projetos (PO)', path: Paths.projectsMine, icon: Icons.person_outline_rounded),
          ],
        ));
      } else {
        sections.add(const RadarNavSection(
          label: 'Projetos',
          icon: Icons.folder_open_rounded,
          items: [RadarDestination(label: 'Projetos', path: Paths.projects, icon: Icons.folder_open_rounded)],
        ));
      }
    }

    if (s.canRead(Feature.sources)) {
      sections.add(const RadarNavSection(
        label: 'Fontes de dados',
        icon: Icons.hub_outlined,
        items: [RadarDestination(label: 'Fontes de dados', path: Paths.sources, icon: Icons.hub_outlined)],
      ));
    }

    if (s.canRead(Feature.myDeliveries) || s.canRead(Feature.dashboard)) {
      final label = s.role == UserRole.desenvolvedor ? 'Minhas entregas' : 'Entregas dos devs';
      sections.add(RadarNavSection(
        label: label,
        icon: Icons.rocket_launch_outlined,
        items: [RadarDestination(label: label, path: Paths.deliveries, icon: Icons.rocket_launch_outlined)],
      ));
    }

    if (s.canRead(Feature.goals)) {
      sections.add(const RadarNavSection(
        label: 'Estratégia',
        icon: Icons.track_changes_rounded,
        items: [RadarDestination(label: 'Estratégia', path: Paths.strategy, icon: Icons.track_changes_rounded)],
      ));
    }

    sections.add(const RadarNavSection(
      label: 'Configurações',
      icon: Icons.settings_outlined,
      items: [RadarDestination(label: 'Configurações', path: Paths.settings, icon: Icons.settings_outlined)],
    ));
    return sections;
  }

  /// Destino do menu cujo caminho é o começo de [location].
  static RadarDestination? match(List<RadarNavSection> sections, String location) {
    RadarDestination? best;
    for (final section in sections) {
      for (final d in section.items) {
        if (location == d.path || location.startsWith('${d.path}/')) {
          if (best == null || d.path.length > best.path.length) best = d;
        }
      }
    }
    // Sobreposições, riscos e relatório pertencem à seção Painéis.
    if (best == null && location.startsWith('/painel/')) {
      for (final section in sections) {
        if (section.label == 'Painéis') return section.items.first;
      }
    }
    return best;
  }

  static RadarNavSection? sectionOf(List<RadarNavSection> sections, RadarDestination d) {
    for (final s in sections) {
      if (s.items.contains(d)) return s;
    }
    return null;
  }

  /// Nome da tela para a trilha de navegação.
  static String leafLabel(String location) {
    const names = {
      Paths.overlaps: 'Sobreposições',
      Paths.risks: 'Riscos',
      Paths.report: 'Relatório de iniciativas',
      Paths.projectNew: 'Novo projeto',
      Paths.sourceNew: 'Conectar fonte',
      Paths.profile: 'Meu perfil',
      Paths.achievements: 'Minhas conquistas',
      Paths.permissions: 'Perfis e permissões',
      Paths.notifications: 'Notificações',
    };
    for (final e in names.entries) {
      if (location == e.key || location.startsWith('${e.key}/')) return e.value;
    }
    return '';
  }
}
