import { expect, test } from '@playwright/test';
import { openApi, resources } from './support';
import { relationResourceFor, resourceByKey } from '../src/app/features/resource/resource-catalog';

function resolveSchema(schema: any): any {
  if (!schema?.$ref) return schema ?? {};
  const name = schema.$ref.split('/').pop();
  return openApi.components.schemas[name] ?? {};
}

test('catálogo Angular corresponde às rotas CRUD documentadas pela API', () => {
  for (const resource of resources) {
    const collection = openApi.paths[resource.path];
    expect(collection?.get, `${resource.key} precisa de GET na coleção`).toBeTruthy();
    const detail = Object.entries(openApi.paths).find(([path]) => path.startsWith(`${resource.path}/`) && path.includes('{'))?.[1] as Record<string, any> | undefined;
    if (collection.post) {
      expect(detail?.get, `${resource.key} precisa de GET por id`).toBeTruthy();
      expect(detail?.put, `${resource.key} precisa de PUT para edição`).toBeTruthy();
      expect(detail?.delete, `${resource.key} precisa de DELETE para exclusão`).toBeTruthy();
    }

    const bodySchema = resolveSchema(collection?.post?.requestBody?.content?.['application/json']?.schema);
    if (collection.post) expect(Object.keys(bodySchema.properties ?? {}).length, `${resource.key} precisa documentar o DTO de criação`).toBeGreaterThan(0);
    for (const [fieldName, rawSchema] of Object.entries(bodySchema.properties ?? {}) as [string, any][]) {
      const field = resolveSchema(rawSchema);
      const isUuid = field.format === 'uuid' || resolveSchema(field.items).format === 'uuid';
      if (!isUuid) continue;
      const relationKey = relationResourceFor(fieldName);
      expect(relationKey, `${resource.key}.${fieldName} UUID precisa de seletor relacionado`).toBeTruthy();
      expect(resourceByKey(relationKey ?? '')?.path, `${resource.key}.${fieldName} deve apontar para um cadastro conhecido`).toBeTruthy();
    }
  }
});

test('decisão executiva mantém os quatro campos de escopo UUID documentados', () => {
  const schema = resolveSchema(openApi.paths['/api/v1/decisoes-executivas'].post.requestBody.content['application/json'].schema);
  for (const field of ['unidadeNegocioId', 'projetoId', 'sobreposicaoId', 'riscoId']) {
    expect(resolveSchema(schema.properties[field]).format).toBe('uuid');
  }
  expect(schema.required ?? []).not.toEqual(expect.arrayContaining(['unidadeNegocioId', 'projetoId', 'sobreposicaoId', 'riscoId']));
  expect(schema.oneOf).toHaveLength(4);
  expect(schema.oneOf.map((scope: any) => scope.required[0])).toEqual(['unidadeNegocioId', 'projetoId', 'sobreposicaoId', 'riscoId']);
});

test('OpenAPI publica enum e restrições para formulários genéricos', () => {
  const expected: Record<string, Record<string, string[]>> = {
    '/api/v1/tarefas': { status: ['BACKLOG', 'A_FAZER', 'EM_ANDAMENTO', 'EM_REVISAO', 'BLOQUEADA', 'CONCLUIDA', 'CANCELADA'], tipo: ['TASK', 'STORY', 'BUG', 'FEATURE', 'SPIKE', 'SUBTASK', 'MELHORIA', 'CHAMADO', 'SUPORTE'], prioridade: ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'] },
    '/api/v1/contratos': { modeloCobranca: ['TIME_MATERIAL', 'FIXED_PRICE', 'DEDICATED_TEAM'] },
    '/api/v1/riscos': { severidade: ['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'], status: ['ABERTO', 'MITIGANDO', 'RESOLVIDO', 'ACEITO'] },
  };
  for (const [path, fields] of Object.entries(expected)) {
    const schema = resolveSchema(openApi.paths[path].post.requestBody.content['application/json'].schema);
    for (const [name, values] of Object.entries(fields)) expect(schema.properties[name].enum).toEqual(values);
  }
  const currencySchema = resolveSchema(openApi.paths['/api/v1/contratos'].post.requestBody.content['application/json'].schema);
  expect(currencySchema.properties.moeda.pattern).toBe('^[A-Z]{3}$');
  expect(currencySchema.properties.nome.maxLength).toBe(200);
});
