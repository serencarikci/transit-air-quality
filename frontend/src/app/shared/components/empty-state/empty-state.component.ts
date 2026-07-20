import { Component, input } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [MatIconModule],
  template: `
    <div class="app-empty-state" role="status">
      <mat-icon aria-hidden="true">{{ icon() }}</mat-icon>
      <p class="app-empty-state__title">{{ title() }}</p>
      @if (description()) {
        <p class="app-empty-state__description">{{ description() }}</p>
      }
    </div>
  `,
  styles: [
    `
      .app-empty-state {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 0.5rem;
        padding: 2.5rem 1rem;
        text-align: center;
        color: var(--mat-sys-on-surface-variant, #5f6368);
      }
      .app-empty-state mat-icon {
        font-size: 2.5rem;
        width: 2.5rem;
        height: 2.5rem;
        opacity: 0.6;
      }
      .app-empty-state__title {
        font-weight: 500;
        margin: 0;
      }
      .app-empty-state__description {
        margin: 0;
        font-size: 0.875rem;
      }
    `,
  ],
})
export class EmptyStateComponent {
  readonly icon = input('inbox');
  readonly title = input('No data found');
  readonly description = input<string | undefined>(undefined);
}
