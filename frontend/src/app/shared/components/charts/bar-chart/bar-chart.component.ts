import { Component, computed, input } from '@angular/core';
import type { EChartsCoreOption } from 'echarts/core';
import { NgxEchartsDirective } from 'ngx-echarts';

export interface BarChartDatum {
  readonly category: string;
  readonly value: number;
  readonly color?: string;
}

/** Reusable categorical bar chart used by issue categories, status counts, risk distribution. */
@Component({
  selector: 'app-bar-chart',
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
export class BarChartComponent {
  readonly data = input.required<readonly BarChartDatum[]>();
  readonly title = input<string | undefined>(undefined);
  readonly horizontal = input(false);
  readonly height = input(280);
  readonly ariaLabel = input('Category chart');

  readonly chartOptions = computed<EChartsCoreOption>(() => {
    const data = this.data();
    const categoryAxis: EChartsCoreOption['xAxis'] = {
      type: 'category',
      data: data.map((datum) => datum.category),
      axisLabel: { interval: 0, rotate: this.horizontal() ? 0 : 20 },
    };
    const valueAxis: EChartsCoreOption['xAxis'] = { type: 'value' };

    return {
      title: this.title()
        ? { text: this.title(), textStyle: { fontSize: 13, fontWeight: 700, color: '#0f172a', fontFamily: 'Manrope, sans-serif' } }
        : undefined,
      tooltip: { trigger: 'item', textStyle: { fontFamily: 'Manrope, sans-serif' } },
      color: ['#16a34a', '#ea580c', '#dc2626', '#991b1b', '#2563eb'],
      grid: { left: this.horizontal() ? 120 : 48, right: 16, top: this.title() ? 40 : 16, bottom: 48 },
      xAxis: this.horizontal() ? valueAxis : categoryAxis,
      yAxis: this.horizontal() ? categoryAxis : valueAxis,
      series: [
        {
          type: 'bar',
          data: data.map((datum) => ({ value: datum.value, itemStyle: datum.color ? { color: datum.color } : undefined })),
          itemStyle: { borderRadius: [4, 4, 0, 0] },
        },
      ],
      textStyle: { fontFamily: 'Manrope, sans-serif' },
    };
  });
}
