import { Observable, catchError, of } from 'rxjs';
import { environment } from '../../../environments/environment';

export function withMockFallback<T>(source: Observable<T>, mockFactory: () => T): Observable<T> {
  if (!environment.useMockFallback) {
    return source;
  }
  return source.pipe(catchError(() => of(mockFactory())));
}
