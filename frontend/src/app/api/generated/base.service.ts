import { HttpParams } from '@angular/common/http';
import { ListQueryParams } from '../models';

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
