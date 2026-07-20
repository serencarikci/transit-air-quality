import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { LoadingComponent } from '../../shared/components/loading/loading.component';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { TimezoneService } from '../../core/services/timezone.service';
import { Alert } from '../../api/models';
import { AlertsService } from './alerts.service';

const SEVERITY_ORDER: Record<Alert['severity'], number> = { CRITICAL: 0, HIGH: 1, WARNING: 2, INFO: 3 };

@Component({
  selector: 'app-alerts',
  standalone: true,
  imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule, MatChipsModule, LoadingComponent, EmptyStateComponent],
  templateUrl: './alerts.component.html',
  styleUrl: './alerts.component.scss',
})
export class AlertsComponent {
  private readonly alertsService = inject(AlertsService);
  private readonly auth = inject(AuthService);
  private readonly notifications = inject(NotificationService);
  protected readonly timezone = inject(TimezoneService);

  protected readonly loading = signal(true);
  protected readonly alerts = signal<readonly Alert[]>([]);
  protected readonly columns = ['severity', 'title', 'vehicleId', 'raisedAt', 'status', 'actions'];

  protected readonly sortedAlerts = computed(() =>
    [...this.alerts()].sort((a, b) => SEVERITY_ORDER[a.severity] - SEVERITY_ORDER[b.severity]),
  );

  constructor() {
    this.refresh();
  }

  refresh(): void {
    this.loading.set(true);
    this.alertsService.listAlerts().subscribe({
      next: (alerts) => {
        this.alerts.set(alerts);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  acknowledge(alert: Alert): void {
    const actor = this.auth.currentUser()?.subject ?? 'demo-user';
    this.alertsService.acknowledge(alert.alertId, actor).subscribe((updated) => {
      this.replaceAlert(updated);
      this.notifications.success('Alert acknowledged.');
    });
  }

  resolve(alert: Alert): void {
    const actor = this.auth.currentUser()?.subject ?? 'demo-user';
    this.alertsService.resolve(alert.alertId, actor).subscribe((updated) => {
      this.replaceAlert(updated);
      this.notifications.success('Alert resolved.');
    });
  }

  private replaceAlert(updated: Alert): void {
    this.alerts.set(this.alerts().map((alert) => (alert.alertId === updated.alertId ? updated : alert)));
  }
}
