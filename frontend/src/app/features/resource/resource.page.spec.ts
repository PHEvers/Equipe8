import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { of } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ToastService } from '../../shared/services/toast.service';
import { ResourcePage } from './resource.page';

const docs = {
  paths: {
    '/api/v1/clientes': {
      get: { responses: { '200': { content: { '*/*': { schema: { $ref: '#/components/schemas/PageClienteResponseDto' } } } } } },
      post: { requestBody: { content: { 'application/json': { schema: { $ref: '#/components/schemas/ClienteRequestDto' } } } } },
    },
    '/api/v1/clientes/{id}': { get: {}, put: {}, delete: {} },
  },
  components: { schemas: {
    PageClienteResponseDto: { type: 'object', properties: { content: { type: 'array', items: { $ref: '#/components/schemas/ClienteResponseDto' } } } },
    ClienteResponseDto: { type: 'object', properties: { id: { type: 'string' }, codigo: { type: 'string' }, nome: { type: 'string' }, ativo: { type: 'boolean' }, responsavelContaId: { type: 'string', format: 'uuid' } } },
    ClienteRequestDto: { type: 'object', required: ['codigo', 'nome'], properties: { codigo: { type: 'string', maxLength: 10 }, nome: { type: 'string' }, ativo: { type: 'boolean' }, responsavelContaId: { type: 'string', format: 'uuid' } } },
  } },
};
const page = (content: unknown[]) => ({ content, totalElements: content.length, totalPages: content.length ? 1 : 0, size: 20, number: 0, first: true, last: true, empty: !content.length });

describe('ResourcePage', () => {
  let http: HttpTestingController; let fixture: ReturnType<typeof TestBed.createComponent<ResourcePage>>; let component: any;
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [ResourcePage], providers: [provideHttpClient(), provideHttpClientTesting(),
        { provide: ActivatedRoute, useValue: { paramMap: of(convertToParamMap({ resource: 'clientes' })) } }],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ResourcePage); component = fixture.componentInstance as any; fixture.detectChanges();
  });
  afterEach(() => { http.verify(); vi.unstubAllGlobals(); });

  function initialize(rows: unknown[] = []) {
    http.expectOne(environment.apiDocsUrl).flush(docs);
    http.expectOne((request) => request.url === '/api/v1/usuarios').flush(page([{ id: 'user-1', fullName: 'Ana Souza', username: 'ana' }]));
    const list = http.expectOne((request) => request.url === '/api/v1/clientes');
    expect(list.request.params.get('page')).toBe('0');
    list.flush(page(rows)); fixture.detectChanges();
  }

  it('reads OpenAPI schemas, loads the page, and filters visible rows', () => {
    initialize([{ id: '1', codigo: 'CLI-1', nome: 'Acme', ativo: true, responsavelContaId: 'user-1' }, { id: '2', codigo: 'CLI-2', nome: 'Beta', ativo: false }]);
    expect(component.fields().map((field: any) => field.name)).toEqual(['codigo', 'nome', 'ativo', 'responsavelContaId']);
    expect(component.canCreate()).toBe(true); expect(component.canEdit()).toBe(true); expect(component.canDelete()).toBe(true);
    const relationField = component.fields().find((field: any) => field.name === 'responsavelContaId');
    expect(relationField.label).toBe('Responsavel Conta');
    expect(component.displayField(component.rows()[0], relationField)).toBe('Ana Souza');
    component.search.set('acme');
    expect(component.filteredRows().map((row: any) => row.nome)).toEqual(['Acme']);
  });

  it('sends a create payload based on the request DTO and refreshes the list', () => {
    initialize();
    component.openCreate(); component.form.patchValue({ codigo: 'CLI-3', nome: 'Gamma', ativo: true, responsavelContaId: 'user-1' }); component.save();
    const create = http.expectOne({ method: 'POST', url: '/api/v1/clientes' });
    expect(create.request.body).toEqual({ codigo: 'CLI-3', nome: 'Gamma', ativo: true, responsavelContaId: 'user-1' });
    create.flush({ id: '3', codigo: 'CLI-3', nome: 'Gamma', ativo: true });
    http.expectOne((request) => request.url === '/api/v1/clientes').flush(page([]));
    expect(component.modalOpen()).toBe(false);
    expect(TestBed.inject(ToastService).toasts()[0].message).toBe('Registro criado.');
  });

  it('applies maxLength validation from the OpenAPI request schema', () => {
    initialize();
    component.openCreate();
    component.form.patchValue({ codigo: 'X'.repeat(11), nome: 'Cliente' });
    expect(component.form.controls['codigo'].errors).toEqual({ maxlength: { requiredLength: 10, actualLength: 11 } });
    expect(component.form.invalid).toBe(true);
  });

  it('treats a 204 delete as success and reloads the current page', () => {
    initialize([{ id: '1', codigo: 'CLI-1', nome: 'Acme', ativo: true }]);
    vi.stubGlobal('confirm', vi.fn(() => true));
    component.remove({ id: '1' });
    http.expectOne({ method: 'DELETE', url: '/api/v1/clientes/1' }).flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne((request) => request.url === '/api/v1/clientes').flush(page([]));
    expect(TestBed.inject(ToastService).toasts()[0].message).toBe('Registro excluído.');
  });

  it('renders relationship IDs as a selectable person name when editing', () => {
    initialize([{ id: '1', codigo: 'CLI-1', nome: 'Acme', ativo: true, responsavelContaId: 'user-1' }]);
    component.openEdit(component.rows()[0]); fixture.detectChanges();
    const selector = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>('#field-responsavelContaId');
    expect(selector).not.toBeNull();
    expect(component.form.controls['responsavelContaId'].value).toBe('user-1');
    expect(selector?.selectedOptions[0]?.textContent).toContain('Ana Souza');
    expect((fixture.nativeElement as HTMLElement).querySelector('input#field-responsavelContaId')).toBeNull();
  });

  it('updates the relationship form value when a different UUID option is selected', () => {
    initialize();
    component.openCreate(); fixture.detectChanges();
    const selector = (fixture.nativeElement as HTMLElement).querySelector<HTMLSelectElement>('#field-responsavelContaId')!;
    selector.selectedIndex = 1;
    selector.dispatchEvent(new Event('change'));
    expect(component.form.controls['responsavelContaId'].value).toBe('user-1');
  });

  it('explains when a save fails because the login session is no longer authorized', () => {
    initialize();
    component.openCreate(); component.form.patchValue({ codigo: 'CLI-3', nome: 'Gamma' }); component.save();
    http.expectOne({ method: 'POST', url: '/api/v1/clientes' }).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(TestBed.inject(ToastService).toasts()[0].message).toContain('sessão expirou');
  });
});
