import { TestBed } from '@angular/core/testing';
import { BootstrapModalComponent } from './bootstrap-modal.component';

describe('BootstrapModalComponent', () => {
  it('selects a dialog size class', () => {
    const fixture = TestBed.createComponent(BootstrapModalComponent);
    expect(fixture.componentInstance.dialogSizeClass()).toBe('modal-lg');
    fixture.componentRef.setInput('size', 'sm'); expect(fixture.componentInstance.dialogSizeClass()).toBe('modal-sm');
    fixture.componentRef.setInput('size', 'xl'); expect(fixture.componentInstance.dialogSizeClass()).toBe('modal-xl');
    fixture.componentRef.setInput('size', 'md'); expect(fixture.componentInstance.dialogSizeClass()).toBe('');
  });

  it('asks before discarding edits and closes after confirmation', () => {
    const fixture = TestBed.createComponent(BootstrapModalComponent);
    fixture.componentRef.setInput('open', true); fixture.componentRef.setInput('dirty', true);
    const closed = vi.fn(); fixture.componentInstance.closed.subscribe(closed);
    fixture.componentInstance.requestClose();
    expect(fixture.componentInstance.confirmingDiscard()).toBe(true);
    expect(closed).not.toHaveBeenCalled();
    fixture.componentInstance.confirmDiscardAndClose();
    expect(closed).toHaveBeenCalledOnce();
  });

  it('ignores escape and close requests while submitting', () => {
    const fixture = TestBed.createComponent(BootstrapModalComponent);
    fixture.componentRef.setInput('open', true); fixture.componentRef.setInput('submitting', true);
    const closed = vi.fn(); fixture.componentInstance.closed.subscribe(closed);
    fixture.componentInstance.onEscapeKey(); fixture.componentInstance.requestClose();
    expect(closed).not.toHaveBeenCalled();
  });
});
