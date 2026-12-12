import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { AccessDeniedPage } from './access-denied.page';

describe('AccessDeniedPage', () => {
  it('explains the access restriction and links back to the dashboard', () => {
    TestBed.configureTestingModule({ imports: [AccessDeniedPage], providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(AccessDeniedPage); fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Acesso negado');
    expect((fixture.nativeElement as HTMLElement).querySelector('a[routerLink="/"]')).not.toBeNull();
  });
});
