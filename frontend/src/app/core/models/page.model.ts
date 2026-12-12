import { HttpParams } from '@angular/common/http';

export type SortDirection = 'asc' | 'desc';

export interface PageQuery {
  page?: number;
  size?: number;
  sort?: string;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

interface RawSpringPage<T> {
  content?: T[];
  totalElements?: number;
  totalPages?: number;
  size?: number;
  number?: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
  page?: {
    size?: number;
    number?: number;
    totalElements?: number;
    totalPages?: number;
  };
}

export function normalizePageResponse<T>(
  raw: RawSpringPage<T> | null | undefined,
  fallbackSize = 20,
): PageResponse<T> {
  const content = Array.isArray(raw?.content) ? raw.content : [];
  const totalElements =
    raw?.totalElements ?? raw?.page?.totalElements ?? content.length;
  const size = raw?.size ?? raw?.page?.size ?? fallbackSize;
  const number = raw?.number ?? raw?.page?.number ?? 0;
  const totalPages =
    raw?.totalPages ??
    raw?.page?.totalPages ??
    (size > 0 ? Math.max(1, Math.ceil(totalElements / size)) : 0);

  return {
    content,
    totalElements,
    totalPages,
    size,
    number,
    first: raw?.first ?? number <= 0,
    last: raw?.last ?? (totalPages === 0 || number >= totalPages - 1),
    empty: raw?.empty ?? content.length === 0,
  };
}

export function buildQueryParams(
  filters: Record<string, string | number | boolean | null | undefined>,
): HttpParams {
  let params = new HttpParams();
  for (const [key, value] of Object.entries(filters)) {
    if (value === null || value === undefined) {
      continue;
    }
    const text = typeof value === 'string' ? value.trim() : String(value);
    if (text.length === 0) {
      continue;
    }
    params = params.set(key, text);
  }
  return params;
}
