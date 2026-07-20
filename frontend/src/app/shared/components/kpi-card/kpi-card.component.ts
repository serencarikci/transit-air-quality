import { Component, input } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';

export type KpiTrend = 'up' | 'down' | 'flat';

@Component({
  selector: 'app-kpi-card',
  standalone: true,
  imports: [MatCardModule, MatIconModule],
  template: `
    <mat-card class="kpi-card" [class.kpi-card--accent]="accent()" [attr.aria-label]="label() + ': ' + value()">
      <mat-card-content>
        <div class="kpi-card__header">
          @if (icon()) {
            <mat-icon aria-hidden="true">{{ icon() }}</mat-icon>
          }
          <span class="kpi-card__label">{{ label() }}</span>
        </div>
        <div class="kpi-card__value">{{ value() }}</div>
        @if (hint()) {
          <div class="kpi-card__hint">{{ hint() }}</div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .kpi-card {
        height: 100%;
      }
      .kpi-card--accent {
        border-left: 4px solid var(--mat-sys-error, #b3261e);
      }
      .kpi-card__header {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        color: var(--mat-sys-on-surface-variant, #5f6368);
        font-size: 0.85rem;
      }
      .kpi-card__value {
        font-size: 2rem;
        font-weight: 600;
        line-height: 1.2;
        margin-top: 0.25rem;
      }
      .kpi-card__hint {
        font-size: 0.75rem;
        color: var(--mat-sys-on-surface-variant, #5f6368);
        margin-top: 0.25rem;
      }
    `,
  ],
})
export class KpiCardComponent {
  readonly label = input.required<string>();
  readonly value = input.required<string | number>();
  readonly hint = input<string | undefined>(undefined);
  readonly icon = input<string | undefined>(undefined);
  readonly accent = input(false);
}
