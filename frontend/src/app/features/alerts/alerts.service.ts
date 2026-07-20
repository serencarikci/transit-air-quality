import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { AlertsService as GeneratedAlertsService } from '../../api/generated';
import { Alert } from '../../api/models';
import { mockAlerts } from '../../shared/mocks/alerts.mock';
import { withMockFallback } from '../../shared/utils/mock-fallback';

@Injectable({ providedIn: 'root' })
export class AlertsService {
  private readonly alertsService = inject(GeneratedAlertsService);

  listAlerts(): Observable<readonly Alert[]> {
    return withMockFallback(this.alertsService.listAlerts(), mockAlerts);
  }

  acknowledge(alertId: string, actor: string): Observable<Alert> {
    return withMockFallback(this.alertsService.acknowledge(alertId, { actor }), () =>
      mockAcknowledgedOrResolved(alertId, actor, 'acknowledgedAt'),
    );
  }

  resolve(alertId: string, actor: string): Observable<Alert> {
    return withMockFallback(this.alertsService.resolve(alertId, { actor }), () =>
      mockAcknowledgedOrResolved(alertId, actor, 'resolvedAt'),
    ).pipe(map((alert) => alert));
  }
}

function mockAcknowledgedOrResolved(alertId: string, actor: string, field: 'acknowledgedAt' | 'resolvedAt'): Alert {
  const existing = mockAlerts().find((alert) => alert.alertId === alertId) ?? mockAlerts()[0];
  return {
    ...existing,
    alertId,
    [field]: new Date().toISOString(),
    ...(field === 'acknowledgedAt' ? { acknowledgedBy: actor } : { resolvedBy: actor }),
  };
}
