import { TestBed } from '@angular/core/testing';
import { ToastService } from '../../services/toast.service';
import { ToastContainerComponent } from './toast-container.component';

describe('ToastContainerComponent', () => {
  it('renders and dismisses notifications', () => {
    const fixture = TestBed.createComponent(ToastContainerComponent);
    const service = TestBed.inject(ToastService);
    service.success('Projeto salvo'); fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Projeto salvo');
    expect(fixture.componentInstance.variantClass('danger')).toBe('text-bg-danger');
    expect(fixture.componentInstance.iconClass('success')).toBe('bi-check-circle-fill');
    service.dismiss(service.toasts()[0].id); fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).not.toContain('Projeto salvo');
  });
});
