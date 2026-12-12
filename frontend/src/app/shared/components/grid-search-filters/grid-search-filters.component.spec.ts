import { TestBed } from '@angular/core/testing';
import { GridSearchFiltersComponent } from './grid-search-filters.component';

describe('GridSearchFiltersComponent', () => {
  it('emits immediate search changes and clears the search', () => {
    const fixture = TestBed.createComponent(GridSearchFiltersComponent);
    const component = fixture.componentInstance;
    const changes = vi.fn();
    component.searchValueChange.subscribe(changes);
    component.onSearchInput('  tarefa  ');
    component.clearSearch();
    expect(changes.mock.calls).toEqual([['  tarefa  '], ['']]);
  });

  it('debounces trimmed search terms', async () => {
    const fixture = TestBed.createComponent(GridSearchFiltersComponent);
    const emitted = vi.fn();
    fixture.componentInstance.debouncedSearchChange.subscribe(emitted);
    fixture.componentInstance.onSearchInput('  GMUD  ');
    await new Promise((resolve) => setTimeout(resolve, 400));
    expect(emitted).toHaveBeenCalledWith('GMUD');
  });
});
