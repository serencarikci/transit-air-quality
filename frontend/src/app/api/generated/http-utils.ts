import { HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';

type ListBody<T> = readonly T[] | T[] | { readonly content: readonly T[] };

export function toParams(query?: Record<string, string | number | boolean | undefined | null>): HttpParams {
  let params = new HttpParams();
  if (!query) {
    return params;
  }
  for (const [key, value] of Object.entries(query)) {
    if (value === undefined || value === null || value === '') {
      continue;
    }
    params = params.set(key, String(value));
  }
  return params;
}

export function unwrapList<T>(source: Observable<ListBody<T>>): Observable<readonly T[]> {
  return source.pipe(
    map((body) => ('content' in body ? body.content : body)),
  );
}
