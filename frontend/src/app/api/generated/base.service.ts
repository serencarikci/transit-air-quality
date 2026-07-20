import { HttpParams } from '@angular/common/http';
import { ListQueryParams } from '../models';

/**
 * Shared helpers used by every generated-compatible service. Openapi-generator
 * normally inlines this logic per-method; it is factored out here for
 * readability but kept dependency-free so swapping in real generated code
 * later is a drop-in replacement.
 */
export abstract class BaseApiService {
  protected buildParams(
    params: Readonly<Record<string, string | number | boolean | undefined | null>> = {},
  ): HttpParams {
    let httpParams = new HttpParams();
    for (const [key, value] of Object.entries(params)) {
      if (value !== undefined && value !== null && value !== '') {
        httpParams = httpParams.set(key, String(value));
      }
    }
    return httpParams;
  }

  protected buildListParams(query: ListQueryParams = {}): HttpParams {
    return this.buildParams({ page: query.page, size: query.size, sort: query.sort });
  }
}
