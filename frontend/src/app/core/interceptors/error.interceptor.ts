import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ProblemDetail } from '../../api/models';
import { environment } from '../../../environments/environment';
import { NotificationService } from '../services/notification.service';

function isProblemDetail(body: unknown): body is ProblemDetail {
  return typeof body === 'object' && body !== null && 'title' in body && 'status' in body;
}

function describeError(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'Cannot reach analytics-api. Make sure the server is running (http://localhost:8080).';
  }
  if (isProblemDetail(error.error)) {
    const problem = error.error;
    return problem.detail ? `${problem.title}: ${problem.detail}` : problem.title;
  }
  return `Request failed (HTTP ${error.status}).`;
}

/**
 * Surfaces API failures as toasts, then re-throws so feature services can
 * still apply mock fallback. When mock fallback is on, connection failures
 * stay silent — the UI will load demo data instead.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        const mockWillHandle = environment.useMockFallback && (error.status === 0 || error.status >= 500);
        if (!mockWillHandle) {
          notifications.error(describeError(error));
        }
      }
      return throwError(() => error);
    }),
  );
};
