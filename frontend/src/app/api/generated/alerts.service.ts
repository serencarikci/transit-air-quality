import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Alert, AlertActionRequest } from '../models';
import { BASE_PATH } from './configuration';
import { unwrapList } from './http-utils';

@Injectable({ providedIn: 'root' })
export class AlertsService {
  private readonly http = inject(HttpClient);
  private readonly basePath = inject(BASE_PATH);

  listAlerts(): Observable<readonly Alert[]> {
    return unwrapList(
      this.http.get<Alert[] | { content: Alert[] }>(`${this.basePath}/alerts`),
    );
  }

  acknowledge(alertId: string, body: AlertActionRequest): Observable<Alert> {
    return this.http.post<Alert>(
      `${this.basePath}/alerts/${encodeURIComponent(alertId)}/acknowledge`,
      body,
    );
  }

  resolve(alertId: string, body: AlertActionRequest): Observable<Alert> {
    return this.http.post<Alert>(
      `${this.basePath}/alerts/${encodeURIComponent(alertId)}/resolve`,
      body,
    );
  }
}
