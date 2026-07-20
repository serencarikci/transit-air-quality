import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { BarChartComponent, BarChartDatum } from '../../shared/components/charts/bar-chart/bar-chart.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { KpiCardComponent } from '../../shared/components/kpi-card/kpi-card.component';
import { LoadingComponent } from '../../shared/components/loading/loading.component';
import { OccupancyAnalytics } from '../../api/models';
import { OccupancyService } from './occupancy.service';

@Component({
  selector: 'app-occupancy',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatTableModule, KpiCardComponent, LoadingComponent, EmptyStateComponent, BarChartComponent],
  templateUrl: './occupancy.component.html',
  styleUrl: './occupancy.component.scss',
})
export class OccupancyComponent {
  private readonly occupancyService = inject(OccupancyService);

  protected readonly loading = signal(true);
  protected readonly analytics = signal<OccupancyAnalytics | null>(null);
  protected readonly columns = ['vehicleId', 'avgOccupancyRatio', 'maxOccupancyCount'];

  protected readonly chartData = computed<readonly BarChartDatum[]>(() =>
    (this.analytics()?.byVehicle ?? [])
      .slice()
      .sort((a, b) => b.avgOccupancyRatio - a.avgOccupancyRatio)
      .slice(0, 10)
      .map((entry) => ({ category: entry.vehicleId, value: entry.avgOccupancyRatio })),
  );

  constructor() {
    this.occupancyService.getOccupancyAnalytics().subscribe({
      next: (analytics) => {
        this.analytics.set(analytics);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
