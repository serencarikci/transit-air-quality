import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatListModule } from '@angular/material/list';
import { BarChartComponent, BarChartDatum } from '../../shared/components/charts/bar-chart/bar-chart.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { KpiCardComponent } from '../../shared/components/kpi-card/kpi-card.component';
import { LoadingComponent } from '../../shared/components/loading/loading.component';
import { TimezoneService } from '../../core/services/timezone.service';
import { OverviewSnapshot } from '../../api/models';
import { OverviewService } from './overview.service';

@Component({
  selector: 'app-overview',
  standalone: true,
  imports: [
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatListModule,
    KpiCardComponent,
    LoadingComponent,
    EmptyStateComponent,
    BarChartComponent,
  ],
  templateUrl: './overview.component.html',
  styleUrl: './overview.component.scss',
})
export class OverviewComponent {
  private readonly overviewService = inject(OverviewService);
  protected readonly timezone = inject(TimezoneService);

  protected readonly loading = signal(true);
  protected readonly overview = signal<OverviewSnapshot | null>(null);

  protected readonly importStatusChartData = computed<readonly BarChartDatum[]>(() =>
    (this.overview()?.importStatusSummary ?? []).map((entry) => ({ category: entry.status, value: entry.count })),
  );

  constructor() {
    this.overviewService.getOverview().subscribe({
      next: (snapshot) => {
        this.overview.set(snapshot);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
      },
    });
  }
}
