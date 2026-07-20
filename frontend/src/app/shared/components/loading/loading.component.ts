import { Component, input } from '@angular/core';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';

@Component({
  selector: 'app-loading',
  standalone: true,
  imports: [MatProgressSpinnerModule],
  template: `
    <div class="app-loading" role="status" [attr.aria-label]="label()">
      <mat-spinner [diameter]="diameter()" />
      <span class="app-loading__label">{{ label() }}</span>
    </div>
  `,
  styles: [
    `
      .app-loading {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 0.75rem;
        padding: 2rem;
        color: var(--mat-sys-on-surface-variant, #5f6368);
      }
    `,
  ],
})
export class LoadingComponent {
  readonly label = input('Loading…');
  readonly diameter = input(40);
}
