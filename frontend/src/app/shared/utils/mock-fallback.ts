import { Observable, catchError, of } from 'rxjs';
import { environment } from '../../../environments/environment';

/**
 * Wraps an API call so the dashboard stays usable for local demos even when
 * `analytics-api` / `ingestion-service` are not running. Controlled by
 * `environment.useMockFallback` (disabled in production builds), per the
 * "allow anonymous with mock if API down" requirement.
 */
export function withMockFallback<T>(source: Observable<T>, mockFactory: () => T): Observable<T> {
  if (!environment.useMockFallback) {
    return source;
  }
  return source.pipe(catchError(() => of(mockFactory())));
}
