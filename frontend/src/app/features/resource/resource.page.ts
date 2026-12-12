import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, ValidatorFn, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { EMPTY, catchError, forkJoin, map, of } from 'rxjs';
import { environment } from '../../../environments/environment';
import { normalizePageResponse } from '../../core/models/page.model';
import { ToastService } from '../../shared/services/toast.service';
import { ResourceDefinition, relationResourceFor, resourceByKey } from './resource-catalog';

type Schema = { type?: string; format?: string; enum?: string[]; nullable?: boolean; readOnly?: boolean; description?: string; $ref?: string; properties?: Record<string, Schema>; required?: string[]; items?: Schema; minLength?: number; maxLength?: number; minimum?: number; maximum?: number; pattern?: string; };
type OpenApi = { paths: Record<string, Record<string, any>>; components: { schemas: Record<string, Schema> } };
interface Field { name: string; label: string; type: string; format?: string; required: boolean; options?: string[]; description?: string; relationResource?: string; minLength?: number; maxLength?: number; minimum?: number; maximum?: number; pattern?: string; }
interface RelationOption { value: string; label: string; }

const DECISION_SCOPE_FIELDS = ['unidadeNegocioId', 'projetoId', 'sobreposicaoId', 'riscoId'];

const RELATION_DISPLAY_FIELDS: Record<string, string[]> = {
  usuarios: ['fullName', 'username', 'email'], 'unidades-negocio': ['nome', 'codigo', 'descricao'], equipes: ['nome', 'codigo', 'descricao'], clientes: ['nome', 'codigo'], contratos: ['nome', 'codigo'],
  projetos: ['nome', 'codigo'], riscos: ['titulo', 'causaRaiz', 'descricaoCausa', 'impacto'], 'sobreposicoes-escopo': ['analiseIa', 'status'], tarefas: ['titulo', 'codigo', 'descricao'], epicos: ['nome', 'titulo', 'codigo'], sprints: ['nome', 'codigo', 'objetivo'],
  integracoes: ['nome', 'sistema', 'tipo'], 'alocacoes-profissionais': ['dataInicio', 'percentualAlocacao', 'horasSemanais'], timesheets: ['periodoInicio', 'periodoFim', 'status'], 'timesheet-itens': ['descricao', 'dataTrabalho'], 'timer-sessoes': ['descricao', 'iniciadoEm', 'status'],
  roles: ['roleName', 'description'], permissoes: ['codigo', 'descricao'], 'kanban-boards': ['nome', 'codigo', 'descricao'], 'kanban-colunas': ['nome', 'codigo', 'categoria'], 'kanban-cards': ['titulo', 'nome', 'posicao'], 'kanban-card-labels': ['nome', 'cor'], 'kanban-card-comentarios': ['comentario', 'conteudo', 'texto'],
};

@Component({
  selector: 'app-resource-page', standalone: true, imports: [ReactiveFormsModule],
  template: `
    @if (resource(); as current) {
      <section class="resource-page">
        <header class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-4">
          <div><p class="text-primary text-uppercase small fw-bold letter-space mb-1">{{ current.section }}</p><h1 class="h3 fw-bold mb-1">{{ current.label }}</h1><p class="text-body-secondary mb-0">Consulte e mantenha os registros conectados à API GMUD.</p></div>
          <div class="d-flex gap-2"><button class="btn btn-outline-secondary" type="button" [disabled]="loading()" (click)="load()"><i class="bi bi-arrow-clockwise me-2"></i>Atualizar</button>@if (canCreate()) { <button class="btn btn-primary" type="button" (click)="openCreate()"><i class="bi bi-plus-lg me-2"></i>Novo registro</button> }</div>
        </header>
        <div class="gmud-card mb-3 p-3 d-flex flex-column flex-sm-row align-items-sm-center gap-3 justify-content-between"><div class="input-group resource-search"><span class="input-group-text bg-transparent"><i class="bi bi-search"></i></span><input class="form-control border-start-0" placeholder="Filtrar nesta página" aria-label="Filtrar registros" [value]="search()" (input)="search.set(value($event))"></div><div class="small text-body-secondary text-nowrap">{{ totalElements() }} registros</div></div>
        @if (error()) { <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-circle me-2"></i>{{ error() }} <button class="btn btn-sm btn-outline-danger ms-2" (click)="load()">Tentar novamente</button></div> }
        <section class="gmud-card overflow-hidden" [attr.aria-label]="current.label + ' encontrados'">
          @if (loading()) { <div class="py-5 text-center text-body-secondary"><span class="spinner-border spinner-border-sm text-primary me-2"></span>Carregando {{ current.label.toLowerCase() }}…</div> }
          @else if (!error() && filteredRows().length === 0) { <div class="text-center py-5 px-3"><span class="empty-icon"><i class="bi" [class]="current.icon"></i></span><h2 class="h6 fw-bold mt-3">Nenhum registro encontrado</h2><p class="small text-body-secondary mb-0">Ajuste a busca ou crie um novo registro.</p></div> }
          @else if (!loading()) { <div class="table-responsive"><table class="table table-hover align-middle mb-0 resource-table"><thead><tr>@for (column of columns(); track column.name) { <th>{{ column.label }}</th> }<th class="text-end">Ações</th></tr></thead><tbody>@for (row of filteredRows(); track rowKey(row)) { <tr>@for (column of columns(); track column.name) { <td [title]="displayField(row, column)">{{ displayField(row, column) }}</td> }<td class="text-end text-nowrap">@if (canEdit()) { <button class="btn btn-sm btn-outline-secondary me-1" type="button" aria-label="Editar registro" (click)="openEdit(row)"><i class="bi bi-pencil"></i></button> } @if (canDelete()) { <button class="btn btn-sm btn-outline-danger" type="button" aria-label="Excluir registro" (click)="remove(row)"><i class="bi bi-trash"></i></button> }</td></tr> }</tbody></table></div> }
          <footer class="resource-pagination d-flex align-items-center justify-content-between gap-2 px-3 py-2 border-top gmud-border"><small class="text-body-secondary">Página {{ page() + 1 }} de {{ totalPages() || 1 }}</small><div class="d-flex gap-2"><button class="btn btn-sm btn-outline-secondary" [disabled]="page() === 0 || loading()" (click)="changePage(-1)"><i class="bi bi-chevron-left me-1"></i>Anterior</button><button class="btn btn-sm btn-outline-secondary" [disabled]="page() + 1 >= totalPages() || loading()" (click)="changePage(1)">Próxima<i class="bi bi-chevron-right ms-1"></i></button></div></footer>
        </section>
        @if (modalOpen()) { <div class="resource-modal-backdrop" role="presentation" (click)="closeModal()"><section class="resource-modal gmud-card" role="dialog" aria-modal="true" [attr.aria-label]="editing() ? 'Editar ' + current.label : 'Novo ' + current.label" (click)="$event.stopPropagation()"><header class="d-flex justify-content-between align-items-start gap-3 p-4 border-bottom gmud-border"><div><p class="text-primary text-uppercase small fw-bold mb-1">{{ current.label }}</p><h2 class="h5 fw-bold mb-0">{{ editing() ? 'Editar registro' : 'Novo registro' }}</h2></div><button class="btn-close" type="button" aria-label="Fechar" (click)="closeModal()"></button></header><form [formGroup]="form" (ngSubmit)="save()"><div class="p-4 resource-fields">@if (isExclusiveDecisionResource()) { <div class="alert alert-info py-2 mb-3" role="status">Decis?es executivas devem ter exatamente um escopo: unidade de neg?cio, projeto, sobreposi??o ou risco.</div>@if (!hasValidResourceConstraints()) { <div class="alert alert-warning py-2 mb-3" role="alert">Selecione apenas um escopo para habilitar o salvamento.</div> } }@for (field of fields(); track field.name) { <div class="mb-3"><label class="form-label small fw-semibold" [for]="'field-' + field.name">{{ field.label }} @if (field.required) { <span class="text-danger">*</span> }</label>@if (field.relationResource) { @if (field.type === 'array') { <select multiple class="form-select" [id]="'field-' + field.name" [formControlName]="field.name" (change)="relationChanged(field)">@for (option of relationOptions()[field.relationResource]; track option.value) { <option [ngValue]="option.value" [selected]="relationOptionSelected(field, option)">{{ option.label }}</option> }</select> } @else { <select class="form-select" [id]="'field-' + field.name" [formControlName]="field.name" (change)="relationChanged(field)"><option [ngValue]="null">Selecione...</option>@for (option of relationOptions()[field.relationResource]; track option.value) { <option [ngValue]="option.value" [selected]="relationOptionSelected(field, option)">{{ option.label }}</option> }</select> } @if (relationIsLoading(field)) { <small class="form-text text-body-secondary">Carregando op\u00e7\u00f5es...</small> } @if (relationErrors()[field.relationResource]; as relationError) { <div class="form-text text-danger">{{ relationError }} <button class="btn btn-link btn-sm p-0" type="button" (click)="retryRelation(field)">Recarregar</button></div> } } @else if (field.options?.length) { <select class="form-select" [id]="'field-' + field.name" [formControlName]="field.name"><option value="">Selecione…</option>@for (option of field.options; track option) { <option [value]="option">{{ option }}</option> }</select> } @else if (field.type === 'boolean') { <select class="form-select" [id]="'field-' + field.name" [formControlName]="field.name"><option [ngValue]="true">Sim</option><option [ngValue]="false">Não</option></select> } @else if ((field.type === 'string' || field.type === 'array' || field.type === 'object') && !field.format) { @if (isLongText(field)) { <textarea class="form-control" rows="3" [id]="'field-' + field.name" [formControlName]="field.name" [attr.minlength]="field.minLength ?? null" [attr.maxlength]="field.maxLength ?? null" [attr.pattern]="field.pattern ?? null"></textarea> } @else { <input class="form-control" [id]="'field-' + field.name" [type]="inputType(field)" [formControlName]="field.name" [required]="field.required" [attr.minlength]="field.minLength ?? null" [attr.maxlength]="field.maxLength ?? null" [attr.pattern]="field.pattern ?? null" [placeholder]="field.format === 'uuid' ? 'Identificador (UUID)' : ''"> } } @else { <input class="form-control" [id]="'field-' + field.name" [type]="inputType(field)" [formControlName]="field.name" [required]="field.required" [step]="field.type === 'number' || field.type === 'integer' ? 'any' : null" [attr.min]="field.minimum ?? null" [attr.max]="field.maximum ?? null" [attr.minlength]="field.minLength ?? null" [attr.maxlength]="field.maxLength ?? null" [attr.pattern]="field.pattern ?? null"> } @if (field.description) { <small class="form-text text-body-secondary">{{ field.description }}</small> }</div> }</div><footer class="p-3 border-top gmud-border d-flex justify-content-end gap-2"><button type="button" class="btn btn-outline-secondary" [disabled]="saving()" (click)="closeModal()">Cancelar</button><button class="btn btn-primary" type="submit" [disabled]="saving() || form.invalid || !hasValidResourceConstraints()">@if (saving()) { <span class="spinner-border spinner-border-sm me-2"></span>Salvando… } @else { Salvar registro }</button></footer></form></section></div> }
      </section>
    } @else { <div class="alert alert-warning">Este módulo não está disponível.</div> }
  `,
  styles: [`.resource-search{max-width:420px}.resource-table{min-width:680px}.resource-table th,.resource-table td{max-width:260px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}.resource-modal-backdrop{position:fixed;inset:0;z-index:1080;background:rgba(15,23,42,.58);display:flex;align-items:center;justify-content:center;padding:1rem}.resource-modal{width:min(100%,760px);max-height:calc(100vh - 2rem);overflow:auto}.resource-fields{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:0 1rem}.resource-fields>.mb-3:has(textarea){grid-column:1/-1}@media(max-width:575px){.resource-fields{grid-template-columns:1fr}.resource-pagination{align-items:flex-start!important;flex-direction:column}.resource-search{max-width:none}}`],
})
export class ResourcePage implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly toast = inject(ToastService);
  private docs: OpenApi | null = null;
  private operationPath = '';
  private detailPath = '';
  private detailMethods: Record<string, any> = {};
  private requestSchema: Schema | null = null;
  private responseSchema: Schema | null = null;
  protected readonly resource = signal<ResourceDefinition | undefined>(undefined);
  protected readonly rows = signal<Record<string, any>[]>([]);
  protected readonly fields = signal<Field[]>([]);
  protected readonly columns = signal<Field[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly modalOpen = signal(false);
  protected readonly editing = signal(false);
  protected readonly page = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly totalElements = signal(0);
  protected readonly search = signal('');
  protected readonly relationOptions = signal<Record<string, RelationOption[]>>({});
  protected readonly relationLoadingResources = signal<string[]>([]);
  protected readonly relationErrors = signal<Record<string, string>>({});
  protected readonly form = new FormGroup<any>({});
  protected readonly filteredRows = computed(() => {
    const query = this.search().trim().toLocaleLowerCase();
    if (!query) return this.rows();
    return this.rows().filter((row) => Object.values(row).some((value) => String(value ?? '').toLocaleLowerCase().includes(query)));
  });
  protected readonly canCreate = signal(false);
  protected readonly canEdit = signal(false);
  protected readonly canDelete = signal(false);
  private editingRow: Record<string, any> | null = null;

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      this.resource.set(resourceByKey(params.get('resource')));
      this.page.set(0); this.search.set('');
      if (this.resource()) this.initialize();
    });
  }

  protected load(): void {
    const resource = this.resource(); if (!resource) return;
    this.loading.set(true); this.error.set('');
    const params = new HttpParams().set('page', this.page()).set('size', 20).set('sort', 'id,desc');
    this.http.get<any>(resource.path, { params }).pipe(catchError((err) => { this.error.set(err?.status === 403 ? 'Seu perfil não tem permissão para consultar este módulo.' : 'Não foi possível carregar os dados. Confira sua sessão e tente novamente.'); return of(null); }), takeUntilDestroyed(this.destroyRef)).subscribe((raw) => {
      if (raw !== null) {
        const page = normalizePageResponse<Record<string, any>>(raw, 20);
        this.rows.set(page.content); this.totalPages.set(page.totalPages); this.totalElements.set(page.totalElements);
      }
      this.loading.set(false);
    });
  }

  protected openCreate(): void {
    this.editing.set(false); this.editingRow = null;
    this.form.reset(Object.fromEntries(this.fields().map((field) => [field.name, this.defaultValue(field)])));
    this.modalOpen.set(true); this.loadRelationOptions(this.fields());
  }
  protected openEdit(row: Record<string, any>): void {
    this.editing.set(true); this.editingRow = row;
    const values: Record<string, any> = {};
    for (const field of this.fields()) {
      const value = row[field.name];
      values[field.name] = value === null || value === undefined ? (field.type === 'boolean' ? false : this.defaultValue(field)) :
        field.type === 'array' && field.relationResource ? value :
        field.type === 'array' || field.type === 'object' ? JSON.stringify(value) :
        field.format === 'date-time' ? this.toLocalDateTime(String(value)) : value;
    }
    this.form.reset(values); this.modalOpen.set(true); this.loadRelationOptions(this.fields());
  }
  protected closeModal(): void { if (!this.saving()) this.modalOpen.set(false); }
  protected changePage(amount: number): void { this.page.update((value) => value + amount); this.load(); }
  protected value(event: Event): string { return (event.target as HTMLInputElement).value; }
  protected display(value: unknown): string { if (value === null || value === undefined || value === '') return '—'; if (typeof value === 'object') return JSON.stringify(value); return String(value); }
  protected displayField(row: Record<string, any>, field: Field): string {
    const value = row[field.name];
    if (!field.relationResource) return this.display(value);
    if (value === null || value === undefined || value === '') return '—';
    const option = this.relationOptions()[field.relationResource]?.find((item) => item.value === String(value));
    if (option) return option.label;
    return this.relationLoadingResources().includes(field.relationResource) ? 'Carregando...' : 'Registro relacionado';
  }
  protected relationIsLoading(field: Field): boolean { return !!field.relationResource && this.relationLoadingResources().includes(field.relationResource); }
  protected retryRelation(field: Field): void { if (field.relationResource) this.loadRelationOptions([field]); }
  protected relationOptionSelected(field: Field, option: RelationOption): boolean {
    const value = this.form.controls[field.name]?.value;
    return Array.isArray(value) ? value.includes(option.value) : value === option.value;
  }
  protected rowKey(row: Record<string, any>): string { return String(row['id'] ?? row['userId'] ?? JSON.stringify(row)); }
  protected inputType(field: Field): string { if (/password|senha/i.test(field.name)) return 'password'; if (field.format === 'email') return 'email'; if (field.format === 'uri' || field.format === 'url') return 'url'; if (field.format === 'date') return 'date'; if (field.format === 'date-time') return 'datetime-local'; if (field.type === 'integer' || field.type === 'number') return 'number'; return 'text'; }
  protected isLongText(field: Field): boolean { return field.type === 'array' || field.type === 'object' || /descri|justific|observa|causa|analise|resumo|motivo|coment/i.test(field.name); }

  protected isExclusiveDecisionResource(): boolean { return this.resource()?.key === 'decisoes-executivas'; }
  protected hasValidResourceConstraints(): boolean {
    if (!this.isExclusiveDecisionResource()) return true;
    const selected = DECISION_SCOPE_FIELDS.filter((name) => {
      const value = this.form.controls[name]?.value;
      return Array.isArray(value) ? value.length > 0 : value !== null && value !== undefined && value !== '';
    });
    return selected.length === 1;
  }
  protected relationChanged(field: Field): void {
    if (!this.isExclusiveDecisionResource() || !DECISION_SCOPE_FIELDS.includes(field.name)) return;
    const value = this.form.controls[field.name]?.value;
    const selected = Array.isArray(value) ? value.length > 0 : value !== null && value !== undefined && value !== '';
    if (!selected) return;
    for (const name of DECISION_SCOPE_FIELDS) {
      if (name !== field.name && this.form.controls[name]) this.form.controls[name].setValue(null);
    }
  }

  protected save(): void {
    if (this.form.invalid || !this.resource() || !this.hasValidResourceConstraints()) return;
    this.saving.set(true);
    const payload: Record<string, unknown> = {};
    for (const field of this.fields()) {
      const value = this.form.controls[field.name].value;
      if ((value === '' || value === null || value === undefined) && !field.required) payload[field.name] = null;
      else if (field.type === 'number' || field.type === 'integer') payload[field.name] = value === '' ? null : Number(value);
      else if (field.type === 'array' && Array.isArray(value)) payload[field.name] = value;
      else if (field.type === 'array' || field.type === 'object') {
        if (!value) payload[field.name] = field.type === 'array' ? [] : null;
        else { try { payload[field.name] = JSON.parse(value); } catch { payload[field.name] = field.type === 'array' ? String(value).split(',').map((item) => item.trim()).filter(Boolean) : value; } }
      } else if (field.format === 'date-time' && value) payload[field.name] = new Date(value).toISOString();
      else payload[field.name] = value;
    }
    const url = this.editing() ? this.buildDetailUrl(this.editingRow!) : this.resource()!.path;
    const request = this.editing() ? this.http.put(url, payload) : this.http.post(url, payload);
    request.pipe(catchError((err) => { this.toast.error(err?.status === 401 ? 'Sua sessão expirou. Entre novamente para continuar.' : err?.mensagem || err?.error?.mensagem || err?.error?.message || 'Não foi possível salvar. Verifique os dados informados.'); return of(null); }), takeUntilDestroyed(this.destroyRef)).subscribe((result) => {
      this.saving.set(false);
      if (result !== null) { this.modalOpen.set(false); this.toast.success(this.editing() ? 'Registro atualizado.' : 'Registro criado.'); this.load(); }
    });
  }

  protected remove(row: Record<string, any>): void {
    if (!confirm(`Excluir este registro de ${this.resource()?.label.toLowerCase()}?`)) return;
    this.http.delete(this.buildDetailUrl(row)).pipe(catchError((err) => { this.toast.error(err?.error?.mensagem || 'Não foi possível excluir este registro.'); return EMPTY; }), takeUntilDestroyed(this.destroyRef)).subscribe(() => {
      this.toast.success('Registro excluído.'); if (this.rows().length === 1 && this.page() > 0) this.page.update((n) => n - 1); this.load();
    });
  }

  private initialize(): void {
    this.canCreate.set(false); this.canEdit.set(false); this.canDelete.set(false); this.rows.set([]); this.loading.set(true);
    this.http.get<OpenApi>(environment.apiDocsUrl).pipe(catchError(() => { this.error.set('Não foi possível carregar o contrato OpenAPI da API GMUD.'); this.loading.set(false); return of(null); }), takeUntilDestroyed(this.destroyRef)).subscribe((docs) => {
      if (!docs) return;
      this.docs = docs; const path = this.resource()!.path;
      const list = docs.paths[path] ?? {}; const detail = Object.entries(docs.paths).find(([candidate]) => candidate.startsWith(`${path}/`) && candidate.includes('{'));
      this.operationPath = path; this.detailPath = detail?.[0] ?? ''; this.detailMethods = detail?.[1] ?? {};
      this.canCreate.set(!!list['post']); this.canEdit.set(!!this.detailMethods['put']); this.canDelete.set(!!this.detailMethods['delete']);
      this.requestSchema = this.resolveSchema(list['post']?.requestBody?.content?.['application/json']?.schema);
      const listResponse = this.resolveSchema(list['get']?.responses?.['200']?.content?.['*/*']?.schema ?? list['get']?.responses?.['200']?.content?.['application/json']?.schema);
      this.responseSchema = listResponse?.properties?.['content']?.items ? this.resolveSchema(listResponse.properties['content'].items) : listResponse?.items ? this.resolveSchema(listResponse.items) : listResponse;
      this.fields.set(this.toFields(this.requestSchema));
      this.columns.set(this.toFields(this.responseSchema).filter((field) => field.name !== 'id').slice(0, 5));
      this.form.reset();
      for (const controlName of Object.keys(this.form.controls)) this.form.removeControl(controlName);
      for (const field of this.fields()) this.form.addControl(field.name, new FormControl(this.defaultValue(field), this.validatorsFor(field)));
      this.loadRelationOptions([...this.fields(), ...this.columns()], () => this.load());
    });
  }

  private resolveSchema(schema: Schema | undefined): Schema | null {
    if (!schema) return null;
    if (!schema.$ref) return schema;
    const key = schema.$ref.split('/').pop()!;
    return this.docs?.components.schemas[key] ?? null;
  }
  private toFields(schema: Schema | null): Field[] {
    if (!schema?.properties || !this.docs) return [];
    return Object.entries(schema.properties).filter(([name, prop]) => name !== 'id' && !prop.readOnly).map(([name, raw]) => {
      const prop = this.resolveSchema(raw) ?? raw;
      const enumSchema = raw.$ref ? this.resolveSchema(raw) : null;
      const options = prop.enum ?? enumSchema?.enum;
      const relationResource = relationResourceFor(name);
      const labelName = relationResource ? name.replace(/Ids?$/, '') : name;
      return { name, label: labelName.replace(/([A-Z])/g, ' $1').replace(/^./, (letter) => letter.toUpperCase()), type: prop.type ?? 'string', format: prop.format, required: schema.required?.includes(name) ?? false, options, description: prop.description, relationResource, minLength: prop.minLength, maxLength: prop.maxLength, minimum: prop.minimum, maximum: prop.maximum, pattern: prop.pattern };
    });
  }
  private validatorsFor(field: Field): ValidatorFn[] {
    const validators: ValidatorFn[] = [];
    if (field.required) validators.push(Validators.required);
    if (field.required && field.type === 'string') validators.push(Validators.pattern(/\S/));
    if (field.minLength !== undefined && field.type === 'string') validators.push(Validators.minLength(field.minLength));
    if (field.maxLength !== undefined && field.type === 'string') validators.push(Validators.maxLength(field.maxLength));
    if (field.minimum !== undefined && (field.type === 'number' || field.type === 'integer')) validators.push(Validators.min(field.minimum));
    if (field.maximum !== undefined && (field.type === 'number' || field.type === 'integer')) validators.push(Validators.max(field.maximum));
    if (field.pattern && field.type === 'string') validators.push(Validators.pattern(field.pattern));
    if (field.format === 'email') validators.push(Validators.email);
    return validators;
  }
  private defaultValue(field: Field): unknown { if (field.type === 'array' && field.relationResource) return []; if (field.type === 'boolean') return false; if (field.type === 'number' || field.type === 'integer' || field.relationResource) return null; if (field.type === 'array') return []; return ''; }
  private toLocalDateTime(value: string): string {
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? '' : new Date(date.getTime() - date.getTimezoneOffset() * 60_000).toISOString().slice(0, 16);
  }
  private buildDetailUrl(row: Record<string, any>): string {
    let path = this.detailPath || `${this.operationPath}/{id}`;
    path = path.replace(/\{([^}]+)\}/g, (_match, name: string) => encodeURIComponent(String(row[name] ?? '')));
    return path;
  }

  private loadRelationOptions(fields: Field[], afterLoad?: () => void): void {
    const resources = [...new Set(fields.map((field) => field.relationResource).filter((key): key is string => !!key))];
    const pending = resources.filter((key) => !Object.hasOwn(this.relationOptions(), key));
    if (pending.length === 0) { afterLoad?.(); return; }
    this.relationErrors.update((current) => Object.fromEntries(Object.entries(current).filter(([key]) => !pending.includes(key))));
    this.relationLoadingResources.update((current) => [...new Set([...current, ...pending])]);
    const requests = pending.map((key) => {
      const definition = resourceByKey(key);
      if (!definition) return of({ key, options: [] as RelationOption[], error: 'Cadastro relacionado não encontrado.' });
      const params = new HttpParams().set('page', 0).set('size', 200).set('sort', 'id,asc');
      return this.http.get<any>(definition.path, { params }).pipe(
        map((raw) => ({ key, options: normalizePageResponse<Record<string, any>>(raw, 200).content.map((row) => ({ value: String(row['id']), label: this.relationLabel(key, row) })), error: '' })),
        catchError((err) => of({ key, options: [] as RelationOption[], error: err?.status === 403 ? 'Sem permissão para carregar as opções.' : 'Não foi possível carregar as opções. Tente novamente.' })),
      );
    });
    forkJoin(requests).pipe(takeUntilDestroyed(this.destroyRef)).subscribe((entries) => {
      this.relationOptions.update((current) => ({ ...current, ...Object.fromEntries(entries.filter((entry) => !entry.error).map(({ key, options }) => [key, options])) }));
      this.relationErrors.update((current) => ({ ...current, ...Object.fromEntries(entries.filter((entry) => !!entry.error).map(({ key, error }) => [key, error])) }));
      this.relationLoadingResources.update((current) => current.filter((key) => !pending.includes(key)));
      afterLoad?.();
    });
  }

  private relationLabel(resourceKey: string, row: Record<string, any>): string {
    const candidates = [...new Set(['nome', 'titulo', 'fullName', 'roleName', 'codigo', 'username', 'descricao', 'description', 'email', ...(RELATION_DISPLAY_FIELDS[resourceKey] ?? [])])];
    const main = candidates.map((key) => row[key]).find((value) => value !== null && value !== undefined && String(value).trim() !== '');
    const value = main === undefined ? '' : String(main);
    const code = row['codigo'];
    if (code && value && value !== String(code)) return `${code} — ${value}`;
    if (value) return value;
    if (resourceKey === 'kanban-cards') return `Cartão ${Number(row['posicao'] ?? 0) + 1}`;
    return resourceByKey(resourceKey)?.label ?? 'Registro relacionado';
  }
}
