import { buildQueryParams, normalizePageResponse } from './page.model';

describe('page model helpers', () => {
  it('normalizes a Spring page with the top-level page fields', () => {
    expect(normalizePageResponse({ content: ['a', 'b'], totalElements: 21, totalPages: 3, size: 10, number: 1 })).toMatchObject({
      content: ['a', 'b'], totalElements: 21, totalPages: 3, size: 10, number: 1, first: false, last: false, empty: false,
    });
  });

  it('supports the nested Spring page representation and empty responses', () => {
    expect(normalizePageResponse({ content: [], page: { size: 5, number: 2, totalElements: 10, totalPages: 2 } })).toMatchObject({
      totalElements: 10, size: 5, number: 2, totalPages: 2, first: false, last: true, empty: true,
    });
    expect(normalizePageResponse(null).content).toEqual([]);
  });

  it('omits empty optional query params and preserves false and zero', () => {
    const params = buildQueryParams({ page: 0, active: false, search: '  cliente  ', missing: null, blank: '  ' });
    expect(params.keys()).toEqual(['page', 'active', 'search']);
    expect(params.get('page')).toBe('0');
    expect(params.get('active')).toBe('false');
    expect(params.get('search')).toBe('cliente');
  });
});
