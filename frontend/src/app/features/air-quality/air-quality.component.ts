import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { BarChartComponent, BarChartDatum } from '../../shared/components/charts/bar-chart/bar-chart.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { KpiCardComponent } from '../../shared/components/kpi-card/kpi-card.component';
import { LoadingComponent } from '../../shared/components/loading/loading.component';
import { CorrelationAnalytics, FleetAirQualityAnalytics } from '../../api/models';
import { AirQualityService } from './air-quality.service';

const RISK_COLORS: Record<string, string> = {
  LOW: '#16a34a',
  MODERATE: '#ea580c',
  HIGH: '#dc2626',
  CRITICAL: '#991b1b',
};

@Component({
  selector: 'app-air-quality',
  standalone: true,
  imports: [RouterLink, MatCardModule, MatTableModule, KpiCardComponent, LoadingComponent, EmptyStateComponent, BarChartComponent],
  templateUrl: './air-quality.component.html',
  styleUrl: './air-quality.component.scss',
})
export class AirQualityComponent {
  private readonly airQualityService = inject(AirQualityService);

  protected readonly loading = signal(true);
  protected readonly analytics = signal<FleetAirQualityAnalytics | null>(null);
  protected readonly correlation = signal<CorrelationAnalytics | null>(null);
  protected readonly columns = ['vehicleId', 'riskScore', 'riskLevel'];

  protected readonly distributionChartData = computed<readonly BarChartDatum[]>(() => {
    const distribution = this.analytics()?.riskLevelDistribution;
    if (!distribution) {
      return [];
    }
    return Object.entries(distribution).map(([level, count]) => ({
      category: level,
      value: count,
      color: RISK_COLORS[level],
    }));
  });

  protected readonly rankedVehicles = computed(() =>
    [...(this.analytics()?.byVehicle ?? [])].sort((a, b) => b.riskScore - a.riskScore),
  );

  constructor() {
    this.airQualityService.getFleetAirQuality().subscribe({
      next: (analytics) => {
        this.analytics.set(analytics);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
    this.airQualityService.getCorrelation().subscribe((correlation) => this.correlation.set(correlation));
  }
}
