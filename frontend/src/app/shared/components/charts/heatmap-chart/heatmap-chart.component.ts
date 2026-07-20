import { Component, computed, input } from '@angular/core';
import type { EChartsCoreOption } from 'echarts/core';
import { NgxEchartsDirective } from 'ngx-echarts';

export interface HeatmapCell {
  readonly x: string;
  readonly y: string;
  readonly value: number;
}

/** Reusable X/Y heatmap used for the vehicle-detail missing-data grid (sensor x time bucket). */
@Component({
  selector: 'app-heatmap-chart',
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
export class HeatmapChartComponent {
  readonly xCategories = input.required<readonly string[]>();
  readonly yCategories = input.required<readonly string[]>();
  readonly cells = input.required<readonly HeatmapCell[]>();
  readonly height = input(240);
  readonly ariaLabel = input('Missing data heatmap');
  readonly maxValue = input(100);

  readonly chartOptions = computed<EChartsCoreOption>(() => {
    const xCategories = this.xCategories();
    const yCategories = this.yCategories();
    const data = this.cells().map((cell) => [
      xCategories.indexOf(cell.x),
      yCategories.indexOf(cell.y),
      cell.value,
    ]);

    return {
      tooltip: { position: 'top' },
      grid: { left: 100, right: 24, top: 16, bottom: 48 },
      xAxis: { type: 'category', data: xCategories, splitArea: { show: true } },
      yAxis: { type: 'category', data: yCategories, splitArea: { show: true } },
      visualMap: {
        min: 0,
        max: this.maxValue(),
        calculable: true,
        orient: 'horizontal',
        bottom: 0,
        inRange: { color: ['#16a34a', '#ea580c', '#dc2626', '#991b1b'] },
      },
      series: [
        {
          type: 'heatmap',
          data,
          label: { show: false },
          emphasis: { itemStyle: { shadowBlur: 6 } },
        },
      ],
    };
  });
}
