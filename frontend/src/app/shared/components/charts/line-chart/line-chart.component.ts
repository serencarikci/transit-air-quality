import { Component, computed, input } from '@angular/core';
import type { EChartsCoreOption } from 'echarts/core';
import { NgxEchartsDirective } from 'ngx-echarts';

export interface ChartSeriesPoint {
  readonly timestamp: string;
  readonly value: number;
}

export interface ChartSeries {
  readonly name: string;
  readonly points: readonly ChartSeriesPoint[];
  readonly color?: string;
}

/**
 * Reusable time-series line chart used by CO2/PM2.5 series, occupancy
 * ratio, risk-score timeline, and measurement-density views.
 */
@Component({
  selector: 'app-line-chart',
  standalone: true,
  imports: [NgxEchartsDirective],
  template: `
    <div
      echarts
      class="app-chart"
      [style.height.px]="height()"
      [options]="chartOptions()"
      [autoResize]="true"
      role="img"
      [attr.aria-label]="ariaLabel()"
    ></div>
  `,
  styles: [
    `
      .app-chart {
        width: 100%;
      }
    `,
  ],
})
export class LineChartComponent {
  readonly series = input.required<readonly ChartSeries[]>();
  readonly title = input<string | undefined>(undefined);
  readonly yAxisLabel = input<string | undefined>(undefined);
  readonly height = input(280);
  readonly ariaLabel = input('Time series chart');
  readonly smooth = input(true);

  readonly chartOptions = computed<EChartsCoreOption>(() => {
    const seriesList = this.series();
    return {
      title: this.title() ? { text: this.title(), textStyle: { fontSize: 13 } } : undefined,
      tooltip: { trigger: 'axis' },
      legend: seriesList.length > 1 ? { bottom: 0 } : undefined,
      grid: { left: 48, right: 16, top: this.title() ? 40 : 16, bottom: seriesList.length > 1 ? 32 : 16 },
      dataZoom: [{ type: 'inside' }],
      xAxis: { type: 'time' },
      yAxis: { type: 'value', name: this.yAxisLabel() },
      series: seriesList.map((series) => ({
        name: series.name,
        type: 'line',
        smooth: this.smooth(),
        showSymbol: series.points.length < 60,
        color: series.color,
        data: series.points.map((point) => [point.timestamp, point.value]),
      })),
    };
  });
}
