import { TestBed } from '@angular/core/testing';
import { ConfirmDeleteModalComponent } from './confirm-delete-modal.component';

describe('ConfirmDeleteModalComponent', () => {
  it('shows the record label and emits confirmation or cancellation', () => {
    const fixture = TestBed.createComponent(ConfirmDeleteModalComponent);
    fixture.componentRef.setInput('open', true); fixture.componentRef.setInput('recordLabel', 'CLI-1 — Cliente');
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('CLI-1 — Cliente');
    const confirmed = vi.fn(); const cancelled = vi.fn();
    fixture.componentInstance.confirmed.subscribe(confirmed); fixture.componentInstance.cancelled.subscribe(cancelled);
    fixture.componentInstance.confirmed.emit(); fixture.componentInstance.cancelled.emit();
    expect(confirmed).toHaveBeenCalledOnce(); expect(cancelled).toHaveBeenCalledOnce();
  });
});
