import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatChipsModule } from '@angular/material/chips';
import { MatListModule } from '@angular/material/list';
import { MatTabsModule } from '@angular/material/tabs';
import { AnalyticsService, SensorsService } from '../../../api/generated';
import { Alert, MissingInterval, Sensor, TimeBucket, Vehicle, VehicleAirQuality } from '../../../api/models';
import { ChartSeries } from '../../../shared/components/charts/line-chart/line-chart.component';
import { LineChartComponent } from '../../../shared/components/charts/line-chart/line-chart.component';
import { HeatmapCell, HeatmapChartComponent } from '../../../shared/components/charts/heatmap-chart/heatmap-chart.component';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { TimeRangePickerComponent, TimeRangeSelection } from '../../../shared/components/time-range-picker/time-range-picker.component';
import { TimezoneService } from '../../../core/services/timezone.service';
import { mockSensors } from '../../../shared/mocks/sensor.mock';
import { mockMissingIntervals } from '../../../shared/mocks/data-quality.mock';
import { withMockFallback } from '../../../shared/utils/mock-fallback';
import { FleetService } from '../fleet.service';

@Component({
  selector: 'app-vehicle-detail',
  standalone: true,
  imports: [
    MatCardModule,
    MatTabsModule,
    MatListModule,
    MatChipsModule,
    LoadingComponent,
    EmptyStateComponent,
    LineChartComponent,
    HeatmapChartComponent,
    TimeRangePickerComponent,
  ],
  templateUrl: './vehicle-detail.component.html',
  styleUrl: './vehicle-detail.component.scss',
})
export class VehicleDetailComponent {
  /** Bound automatically from the `:vehicleId` route param (withComponentInputBinding). */
  readonly vehicleId = input<string>('');

  private readonly fleetService = inject(FleetService);
  private readonly sensorsService = inject(SensorsService);
  private readonly analyticsService = inject(AnalyticsService);
  protected readonly timezone = inject(TimezoneService);

  protected readonly loading = signal(true);
  protected readonly vehicle = signal<Vehicle | null>(null);
  protected readonly sensors = signal<readonly Sensor[]>([]);
  protected readonly alerts = signal<readonly Alert[]>([]);
  protected readonly airQuality = signal<VehicleAirQuality | null>(null);
  protected readonly co2Series = signal<ChartSeries[]>([]);
  protected readonly pmSeries = signal<ChartSeries[]>([]);
  protected readonly occupancySeries = signal<ChartSeries[]>([]);
  protected readonly missingIntervals = signal<readonly MissingInterval[]>([]);

  protected readonly riskTimelineSeries = computed<ChartSeries[]>(() => {
    const history = this.airQuality()?.history ?? [];
    return [
      {
        name: 'Risk score',
        points: history.map((point) => ({ timestamp: point.windowStart, value: point.airQualityRiskScore })),
        color: '#dc2626',
      },
    ];
  });

  protected readonly heatmapCells = computed<HeatmapCell[]>(() =>
    this.missingIntervals().map((interval) => ({
      x: new Date(interval.gapStart).toISOString().slice(11, 16),
      y: interval.sensorId,
      value: interval.gapMinutes,
    })),
  );

  protected readonly heatmapXCategories = computed(() =>
    Array.from(new Set(this.heatmapCells().map((cell) => cell.x))).sort(),
  );
  protected readonly heatmapYCategories = computed(() =>
    Array.from(new Set(this.heatmapCells().map((cell) => cell.y))).sort(),
  );

  // `vehicleId` is populated by the router via `withComponentInputBinding` from
  // the `:vehicleId` route param; react to it here since it's a signal input.
  private readonly loadOnVehicleChange = effect(() => {
    const id = this.vehicleId();
    if (id) {
      this.loadVehicle(id);
      this.loadRange(id, defaultRange());
    }
  });

  onRangeSelected(range: TimeRangeSelection): void {
    this.loadRange(this.vehicleId(), range);
  }

  private loadVehicle(vehicleId: string): void {
    this.loading.set(true);
    this.fleetService.getVehicle(vehicleId).subscribe({
      next: (vehicle) => {
        this.vehicle.set(vehicle);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });

    this.sensorsService
      .listSensors({ vehicleId })
      .subscribe({ next: (sensors) => this.sensors.set(sensors), error: () => this.sensors.set(mockSensors(vehicleId)) });

    this.fleetService.getAlerts(vehicleId).subscribe((alerts) => this.alerts.set(alerts));
    this.fleetService.getAirQuality(vehicleId).subscribe((airQuality) => this.airQuality.set(airQuality));

    withMockFallback(this.analyticsService.getMissingData(), () => mockMissingIntervals())
      .subscribe((intervals) => this.missingIntervals.set(intervals.filter((i) => i.vehicleId === vehicleId)));
  }

  private loadRange(vehicleId: string, range: TimeRangeSelection): void {
    this.fleetService
      .getMeasurements(vehicleId, { metric: 'CO2', from: range.from, to: range.to, bucket: range.bucket })
      .subscribe((series) =>
        this.co2Series.set([
          {
            name: 'CO2 (ppm)',
            points: series.points.map((point) => ({ timestamp: point.bucket, value: point.avgValue })),
            color: '#2563eb',
          },
        ]),
      );

    this.fleetService
      .getMeasurements(vehicleId, { metric: 'PM25', from: range.from, to: range.to, bucket: range.bucket })
      .subscribe((series) =>
        this.pmSeries.set([
          {
            name: 'PM2.5 (µg/m³)',
            points: series.points.map((point) => ({ timestamp: point.bucket, value: point.avgValue })),
            color: '#64748b',
          },
        ]),
      );

    this.fleetService
      .getOccupancy(vehicleId, { from: range.from, to: range.to, bucket: range.bucket })
      .subscribe((series) =>
        this.occupancySeries.set([
          {
            name: 'Occupancy ratio',
            points: series.points.map((point) => ({ timestamp: point.bucket, value: point.avgOccupancyRatio })),
            color: '#ea580c',
          },
        ]),
      );
  }
}

function defaultRange(): TimeRangeSelection {
  return {
    from: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    to: new Date().toISOString(),
    bucket: '15m' as TimeBucket,
  };
}
