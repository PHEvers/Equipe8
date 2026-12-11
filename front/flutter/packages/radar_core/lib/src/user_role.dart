/// Perfis de acesso do Radar (tela "Perfis e permissões").
enum UserRole {
  diretoria('Diretoria'),
  gestao('Gestão'),
  po('PO'),
  desenvolvedor('Desenvolvedor');

  const UserRole(this.label);

  /// Nome exibido na interface.
  final String label;

  /// Converte o nome salvo (por exemplo, vindo da API) em perfil.
  /// Retorna `null` se o valor for desconhecido.
  static UserRole? tryParse(String? value) {
    for (final role in values) {
      if (role.name == value) return role;
    }
    return null;
  }
}
