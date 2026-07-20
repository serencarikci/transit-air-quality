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
        background: #fff;
        border: 1px solid var(--taq-line, #e2e8f0);
        border-radius: 12px;
        font-family: var(--taq-font, Manrope, sans-serif);
      }
      .kpi-card--accent {
        background: #fff7f7;
        border-color: #fecaca;
      }
      .kpi-card__header {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        color: var(--taq-muted, #64748b);
        font-size: 0.8rem;
        font-weight: 650;
      }
      .kpi-card__header mat-icon {
        font-size: 1.15rem;
        width: 1.15rem;
        height: 1.15rem;
        color: var(--taq-blue, #2563eb);
      }
      .kpi-card--accent .kpi-card__header mat-icon {
        color: #dc2626;
      }
      .kpi-card__value {
        font-size: 1.8rem;
        font-weight: 750;
        letter-spacing: -0.03em;
        line-height: 1.15;
        margin-top: 0.45rem;
        word-break: break-word;
        color: var(--taq-ink, #0f172a);
      }
      .kpi-card__hint {
        font-size: 0.75rem;
        color: var(--taq-muted, #64748b);
        margin-top: 0.4rem;
        font-weight: 550;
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
