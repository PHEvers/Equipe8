import { TestBed } from '@angular/core/testing';
import { GridPaginationComponent } from './grid-pagination.component';

describe('GridPaginationComponent', () => {
  it('shows the record range and a bounded set of page buttons', () => {
    const fixture = TestBed.createComponent(GridPaginationComponent);
    fixture.componentRef.setInput('page', 5);
    fixture.componentRef.setInput('pageSize', 20);
    fixture.componentRef.setInput('totalElements', 500);
    fixture.componentRef.setInput('totalPages', 25);
    fixture.componentRef.setInput('currentCount', 20);
    fixture.detectChanges();
    expect(fixture.componentInstance.summaryText()).toBe('Exibindo 101–120 de 500 registros');
    expect(fixture.componentInstance.visiblePages()).toEqual([3, 4, 5, 6, 7]);
  });

  it('emits valid page and page-size changes only', () => {
    const fixture = TestBed.createComponent(GridPaginationComponent);
    fixture.componentRef.setInput('page', 1);
    fixture.componentRef.setInput('totalPages', 3);
    const page = vi.fn(); const size = vi.fn();
    fixture.componentInstance.pageChange.subscribe(page);
    fixture.componentInstance.pageSizeChange.subscribe(size);
    fixture.componentInstance.goToPage(2);
    fixture.componentInstance.goToPage(3);
    fixture.componentInstance.goToPage(1);
    fixture.componentInstance.onSizeSelect({ target: { value: '50' } } as unknown as Event);
    fixture.componentInstance.onSizeSelect({ target: { value: '0' } } as unknown as Event);
    expect(page).toHaveBeenCalledOnce(); expect(page).toHaveBeenCalledWith(2);
    expect(size).toHaveBeenCalledWith(50);
  });
});
