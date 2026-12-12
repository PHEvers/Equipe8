import { TestBed } from '@angular/core/testing';
import { ToastService } from './toast.service';

describe('ToastService', () => {
  it('adds and dismisses messages', () => {
    const service = TestBed.inject(ToastService);
    service.success('Salvo');
    service.error('Falhou');
    expect(service.toasts().map((toast) => toast.variant)).toEqual(['success', 'danger']);
    service.dismiss(service.toasts()[0].id);
    expect(service.toasts().map((toast) => toast.message)).toEqual(['Falhou']);
  });

  it('provides convenience variants and dismisses timed messages', () => {
    vi.useFakeTimers();
    const service = TestBed.inject(ToastService);
    service.warning('Atenção');
    service.show('info', 'Informação', 'Informação', 0);
    expect(service.toasts()).toHaveLength(2);
    vi.advanceTimersByTime(5000);
    expect(service.toasts().map((toast) => toast.message)).toEqual(['Informação']);
    vi.useRealTimers();
  });
});
