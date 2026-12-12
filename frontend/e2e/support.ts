import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import type { Page, Route } from '@playwright/test';
import { RESOURCE_DEFINITIONS, relationResourceFor } from '../src/app/features/resource/resource-catalog';

export const resources = RESOURCE_DEFINITIONS;
export const openApi = JSON.parse(readFileSync(join(__dirname, 'fixtures/openapi.json'), 'utf8')) as any;
export const authenticatedSession = {
  accessToken: 'playwright-access-token',
  refreshToken: 'playwright-refresh-token',
  user: { id: 'e2e-admin', username: 'e2e-admin', fullName: 'E2E Admin', email: 'e2e@example.test', roles: ['ROLE_ADMIN'], permissoes: ['ADMIN_GERIR', 'PROJETO_LER', 'PROJETO_ESCREVER'], enabled: true, mfaEnabled: false },
};

function resolveSchema(schema: any): any {
  if (!schema?.$ref) return schema ?? {};
  const name = schema.$ref.split('/').pop();
  return openApi.components.schemas[name] ?? {};
}

function responseItemSchema(key: string): any {
  const definition = resources.find((item) => item.key === key)!;
  const response = openApi.paths[definition.path]?.get?.responses?.['200']?.content?.['*/*']?.schema
    ?? openApi.paths[definition.path]?.get?.responses?.['200']?.content?.['application/json']?.schema;
  const pageSchema = resolveSchema(response);
  const itemSchema = pageSchema.properties?.content?.items ?? pageSchema.items;
  return resolveSchema(itemSchema);
}

function sampleValue(key: string, property: string, rawSchema: any): any {
  const schema = resolveSchema(rawSchema);
  const relation = relationResourceFor(property);
  if (relation) return schema.type === 'array' ? [`record-${relation}`] : `record-${relation}`;
  if (property === 'id') return `record-${key}`;
  if (schema.enum?.length) return schema.enum[0];
  if (schema.type === 'boolean') return true;
  if (schema.type === 'integer' || schema.type === 'number') return 1;
  if (schema.type === 'array') return [];
  if (schema.type === 'object') return {};
  if (schema.format === 'date') return '2026-01-15';
  if (schema.format === 'date-time') return '2026-01-15T12:00:00Z';
  if (schema.format === 'time') return '12:00:00';
  if (schema.format === 'uuid') return `uuid-${key}-${property}`;
  return `E2E ${property}`;
}

export function makeRecord(key: string, values: Record<string, unknown> = {}, id = `record-${key}`): Record<string, unknown> {
  const schema = responseItemSchema(key);
  const row: Record<string, unknown> = { id };
  for (const [property, rawSchema] of Object.entries(schema.properties ?? {})) {
    row[property] = sampleValue(key, property, rawSchema);
  }
  return { ...row, ...values, id };
}

export function springPage(content: unknown[]) {
  return { content, totalElements: content.length, totalPages: content.length ? 1 : 0, size: 20, number: 0, first: true, last: true, empty: content.length === 0 };
}

export async function installApiMocks(page: Page, targetKey?: string, options: { session?: typeof authenticatedSession | null } = {}) {
  const records = new Map<string, Record<string, unknown>[]>();
  const createdBodies: Record<string, unknown>[] = [];
  const updatedBodies: Record<string, unknown>[] = [];
  const deletedKeys: string[] = [];
  for (const resource of resources) records.set(resource.key, [makeRecord(resource.key)]);

  if (options.session !== null) {
    await page.addInitScript((session) => localStorage.setItem('gmud.session', JSON.stringify(session)), options.session ?? authenticatedSession);
  }
  await page.route('**/v3/api-docs', (route) => route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(openApi) }));
  await page.route('**/api/v1/**', async (route: Route) => {
    const request = route.request();
    const url = new URL(request.url());
    const resource = resources.find((candidate) => url.pathname === candidate.path || url.pathname.startsWith(`${candidate.path}/`));
    if (!resource) return route.fulfill({ status: 404, contentType: 'application/json', body: JSON.stringify({ mensagem: 'Rota E2E não simulada' }) });
    const detail = url.pathname !== resource.path;
    let current = records.get(resource.key) ?? [makeRecord(resource.key)];
    const id = decodeURIComponent(url.pathname.slice(resource.path.length + 1));
    if (request.method() === 'GET' && !detail) return route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(springPage(current)) });
    if (request.method() === 'GET' && detail) return route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(current.find((row) => Object.values(row).includes(id)) ?? current[0]) });
    if (request.method() === 'POST' && !detail) {
      const body = request.postDataJSON() as Record<string, unknown>;
      createdBodies.push(body);
      const created = makeRecord(resource.key, body, `created-${resource.key}`);
      records.set(resource.key, [created, ...current]);
      return route.fulfill({ status: 201, contentType: 'application/json', body: JSON.stringify(created) });
    }
    if (request.method() === 'PUT' && detail) {
      const body = request.postDataJSON() as Record<string, unknown>;
      updatedBodies.push(body);
      const target = current.find((row) => Object.values(row).includes(id)) ?? current[0];
      const updated = { ...target, ...body };
      records.set(resource.key, current.map((row) => row === target ? updated : row));
      return route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify(updated) });
    }
    if (request.method() === 'DELETE' && detail) {
      deletedKeys.push(resource.key);
      records.set(resource.key, current.filter((row) => !Object.values(row).includes(id)));
      return route.fulfill({ status: 204, body: '' });
    }
    return route.fulfill({ status: 405, body: '' });
  });
  return { createdBodies, updatedBodies, deletedKeys, records };
}

export async function fillRequiredFields(page: Page, resourceKey: string) {
  const definition = resources.find((item) => item.key === resourceKey)!;
  const requestBody = openApi.paths[definition.path]?.post?.requestBody?.content?.['application/json']?.schema;
  const requestSchema = resolveSchema(requestBody);
  for (const property of requestSchema.required ?? []) {
    const raw = requestSchema.properties?.[property];
    const schema = resolveSchema(raw);
    const control = page.locator(`#field-${property}`);
    if (relationResourceFor(property)) {
      const option = control.locator('option').nth(schema.type === 'array' ? 0 : 1);
      const label = (await option.textContent())?.trim();
      if (label) await control.selectOption({ label });
    } else if (schema.enum?.length) {
      await control.selectOption({ label: schema.enum[0] });
    } else if (schema.pattern === '^[A-Z]{3}$') {
      await control.fill('USD');
    } else if (schema.type === 'boolean') {
      await control.selectOption({ label: 'Sim' });
    } else if (schema.type === 'array' || schema.type === 'object') {
      await control.fill(schema.type === 'array' ? '[]' : '{}');
    } else if (schema.format === 'date') {
      await control.fill('2026-01-15');
    } else if (schema.format === 'date-time') {
      await control.fill('2026-01-15T12:00');
    } else if (schema.type === 'integer' || schema.type === 'number') {
      const minimum = Number(schema.minimum ?? 1);
      await control.fill(String(schema.maximum !== undefined ? Math.min(minimum, Number(schema.maximum)) : minimum));
    } else {
      const rawValue = property.toLowerCase().includes('password') ? 'E2e-Senha-123!' : `E2E ${property}`;
      const minLength = Number(schema.minLength ?? 0);
      const maxLength = schema.maxLength === undefined ? undefined : Number(schema.maxLength);
      const sizedValue = rawValue.padEnd(minLength, 'X');
      await control.fill(maxLength === undefined ? sizedValue : sizedValue.slice(0, maxLength));
    }
  }
}

export async function selectRelationshipFields(page: Page, resourceKey: string) {
  const definition = resources.find((item) => item.key === resourceKey)!;
  const requestBody = openApi.paths[definition.path]?.post?.requestBody?.content?.['application/json']?.schema;
  const requestSchema = resolveSchema(requestBody);
  for (const [property, raw] of Object.entries(requestSchema.properties ?? {}) as [string, any][]) {
    if (!relationResourceFor(property) || (resourceKey === 'decisoes-executivas' && ['unidadeNegocioId', 'projetoId', 'sobreposicaoId', 'riscoId'].includes(property))) continue;
    const control = page.locator(`#field-${property}`);
    await expectSelect(control);
    const optionIndex = raw.type === 'array' ? 0 : 1;
    await control.locator('option').nth(optionIndex).waitFor({ state: 'attached' });
    await control.selectOption({ index: optionIndex });
  }
}

async function expectSelect(control: ReturnType<Page['locator']>) {
  const tagName = await control.evaluate((element) => element.tagName.toLowerCase());
  if (tagName !== 'select') throw new Error(`Campo UUID deveria ser seletor, recebeu <${tagName}>`);
}
