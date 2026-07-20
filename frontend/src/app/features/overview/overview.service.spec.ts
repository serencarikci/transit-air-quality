import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { BASE_PATH } from '../../api/generated';
import { OverviewSnapshot } from '../../api/models';
import { OverviewService } from './overview.service';
import { environment } from '../../../environments/environment';

describe('OverviewService', () => {
  let service: OverviewService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: BASE_PATH, useValue: environment.apiBaseUrl },
      ],
    });
    service = TestBed.inject(OverviewService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('returns the overview snapshot returned by analytics-api', () => {
    const snapshot: OverviewSnapshot = {
      activeVehicleCount: 5,
      activeSensorCount: 20,
      highRiskVehicleCount: 1,
      dataQualityIssueCount: 3,
      importStatusSummary: [],
      co2Summary: { avg: 500, min: 400, max: 700, unit: 'ppm' },
      pm25Summary: { avg: 10, min: 2, max: 30, unit: 'µg/m³' },
      occupancySummary: { fleetAverageRatio: 0.4, peakRatio: 0.9, overCapacityVehicleCount: 0 },
    };

    let received: OverviewSnapshot | undefined;
    service.getOverview().subscribe((value) => (received = value));

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/analytics/overview`);
    expect(req.request.method).toBe('GET');
    req.flush(snapshot);

    expect(received).toEqual(snapshot);
  });

  it('falls back to mock data when the request fails and mock fallback is enabled', () => {
    let received: OverviewSnapshot | undefined;
    service.getOverview().subscribe((value) => (received = value));

    const req = httpMock.expectOne(`${environment.apiBaseUrl}/analytics/overview`);
    req.flush('boom', { status: 500, statusText: 'Server Error' });

    expect(received).toBeDefined();
    expect(received?.activeVehicleCount).toBeGreaterThan(0);
  });
});
