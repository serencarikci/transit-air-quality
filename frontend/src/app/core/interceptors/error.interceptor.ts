import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ProblemDetail } from '../../api/models';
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
 * Centralizes RFC 7807 problem-detail handling (see
 * `ProblemDetailsAdvice` in ingestion-service) so components don't each
 * need bespoke error parsing. Surfaces a toast and re-throws so callers can
 * still apply feature-specific fallbacks (e.g. mock data).
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notifications = inject(NotificationService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        notifications.error(describeError(error));
      }
      return throwError(() => error);
    }),
  );
};
