import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Sensor, SensorHealth } from '../models';
import { BASE_PATH } from './configuration';
import { toParams, unwrapList } from './http-utils';

@Injectable({ providedIn: 'root' })
export class SensorsService {
  private readonly http = inject(HttpClient);
  private readonly basePath = inject(BASE_PATH);

  listSensors(query?: { vehicleId?: string }): Observable<readonly Sensor[]> {
    return unwrapList(
      this.http.get<Sensor[] | { content: Sensor[] }>(`${this.basePath}/sensors`, {
        params: toParams(query),
      }),
    );
  }

  getHealth(sensorId: string): Observable<SensorHealth> {
    return this.http.get<SensorHealth>(
      `${this.basePath}/sensors/${encodeURIComponent(sensorId)}/health`,
    );
  }
}
