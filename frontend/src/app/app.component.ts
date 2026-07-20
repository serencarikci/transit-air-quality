import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from './core/services/auth.service';
import { TimezoneService } from './core/services/timezone.service';

interface NavLink {
  readonly path: string;
  readonly label: string;
  readonly icon: string;
}

const NAV_LINKS: readonly NavLink[] = [
  { path: '/overview', label: 'Overview', icon: 'dashboard' },
  { path: '/fleet', label: 'Fleet', icon: 'directions_bus' },
  { path: '/air-quality', label: 'Air Quality', icon: 'air' },
  { path: '/occupancy', label: 'Occupancy', icon: 'groups' },
  { path: '/data-quality', label: 'Data Quality', icon: 'fact_check' },
  { path: '/alerts', label: 'Alerts', icon: 'notifications_active' },
  { path: '/predictions', label: 'Predictions', icon: 'insights' },
  { path: '/imports', label: 'Imports', icon: 'upload_file' },
  { path: '/system-health', label: 'System Health', icon: 'monitor_heart' },
];

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatTooltipModule,
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {
  protected readonly auth = inject(AuthService);
  protected readonly timezone = inject(TimezoneService);
  protected readonly navLinks = NAV_LINKS;
  protected readonly appTitle = 'Transit Air Quality';
}
