import { RESOURCE_DEFINITIONS, relationResourceFor, resourceByKey } from './resource-catalog';

describe('resource catalog', () => {
  it('contains unique resources with API paths and navigation metadata', () => {
    expect(RESOURCE_DEFINITIONS.length).toBeGreaterThan(30);
    expect(new Set(RESOURCE_DEFINITIONS.map((item) => item.key)).size).toBe(RESOURCE_DEFINITIONS.length);
    expect(RESOURCE_DEFINITIONS.every((item) => item.path.startsWith('/api/v1/') && item.section && item.icon)).toBe(true);
  });

  it('resolves known modules and rejects unknown keys', () => {
    expect(resourceByKey('clientes')).toMatchObject({ path: '/api/v1/clientes', label: 'Clientes' });
    expect(resourceByKey(null)).toBeUndefined();
    expect(resourceByKey('no-such-page')).toBeUndefined();
  });

  it('maps relationship fields to their selectable source modules', () => {
    expect(relationResourceFor('responsavelContaId')).toBe('usuarios');
    expect(relationResourceFor('decididoPor')).toBe('usuarios');
    expect(relationResourceFor('aprovadoPor')).toBe('usuarios');
    expect(relationResourceFor('enviadoPor')).toBe('usuarios');
    expect(relationResourceFor('projetoId')).toBe('projetos');
    expect(relationResourceFor('unidadeNegocioId')).toBe('unidades-negocio');
    expect(relationResourceFor('equipeId')).toBe('equipes');
    expect(relationResourceFor('roleIds')).toBe('roles');
    expect(relationResourceFor('plainText')).toBeUndefined();
  });
});
