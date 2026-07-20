import * as echarts from 'echarts/core';
import { BarChart, HeatmapChart, LineChart } from 'echarts/charts';
import {
  DataZoomComponent,
  GridComponent,
  LegendComponent,
  TitleComponent,
  TooltipComponent,
  VisualMapComponent,
} from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';

/**
 * ngx-echarts v19 requires a tree-shaken custom build (the monolithic
 * `echarts` bundle import no longer works with Angular 19's build
 * pipeline). Register exactly the chart/component types the dashboard's
 * shared chart components use, once, at bootstrap. See `app.config.ts`
 * (`provideEchartsCore`).
 */
echarts.use([
  LineChart,
  BarChart,
  HeatmapChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent,
  VisualMapComponent,
  DataZoomComponent,
  CanvasRenderer,
]);

export { echarts };
