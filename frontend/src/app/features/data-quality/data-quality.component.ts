import { Component, computed, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { BarChartComponent, BarChartDatum } from '../../shared/components/charts/bar-chart/bar-chart.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading/loading.component';
import { TimezoneService } from '../../core/services/timezone.service';
import { DataQualitySummary, ImportErrorResponse, MissingInterval } from '../../api/models';
import { DataQualityService } from './data-quality.service';

@Component({
  selector: 'app-data-quality',
  standalone: true,
  imports: [MatCardModule, MatTableModule, LoadingComponent, EmptyStateComponent, BarChartComponent],
  templateUrl: './data-quality.component.html',
  styleUrl: './data-quality.component.scss',
})
export class DataQualityComponent {
  private readonly dataQualityService = inject(DataQualityService);
  protected readonly timezone = inject(TimezoneService);

  protected readonly loading = signal(true);
  protected readonly summary = signal<DataQualitySummary | null>(null);
  protected readonly missingIntervals = signal<readonly MissingInterval[]>([]);
  protected readonly importErrors = signal<readonly ImportErrorResponse[]>([]);

  protected readonly sensorColumns = ['sensorId', 'vehicleId', 'issueCount', 'dominantIssueCode', 'lastIssueAt'];
  protected readonly missingColumns = ['vehicleId', 'sensorId', 'gapStart', 'gapEnd', 'gapMinutes'];
  protected readonly errorColumns = ['rowNumber', 'field', 'rawValue', 'errorCode', 'message'];

  protected readonly statusChartData = computed<readonly BarChartDatum[]>(() => {
    const counts = this.summary()?.statusCounts;
    if (!counts) {
      return [];
    }
    return Object.entries(counts).map(([status, count]) => ({ category: status, value: count }));
  });

  protected readonly categoryChartData = computed<readonly BarChartDatum[]>(() =>
    (this.summary()?.issueCategories ?? []).map((category) => ({ category: category.issueCode, value: category.count })),
  );

  constructor() {
    this.dataQualityService.getSummary().subscribe({
      next: (summary) => {
        this.summary.set(summary);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
    this.dataQualityService.getMissingIntervals().subscribe((intervals) => this.missingIntervals.set(intervals));
    this.dataQualityService.getRecentImportErrors().subscribe((errors) => this.importErrors.set(errors));
  }
}
