import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'overview' },
  {
    path: 'login',
    loadComponent: () => import('./features/login/login.component').then((m) => m.LoginComponent),
    title: 'Sign in — Transit Air Quality',
  },
  {
    path: 'overview',
    canActivate: [authGuard],
    loadComponent: () => import('./features/overview/overview.component').then((m) => m.OverviewComponent),
    title: 'Overview — Transit Air Quality',
  },
  {
    path: 'fleet',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/fleet/fleet-list/fleet-list.component').then((m) => m.FleetListComponent),
        title: 'Fleet — Transit Air Quality',
      },
      {
        path: ':vehicleId',
        loadComponent: () =>
          import('./features/fleet/vehicle-detail/vehicle-detail.component').then(
            (m) => m.VehicleDetailComponent,
          ),
        title: 'Vehicle Details — Transit Air Quality',
      },
    ],
  },
  {
    path: 'air-quality',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/air-quality/air-quality.component').then((m) => m.AirQualityComponent),
    title: 'Air Quality — Transit Air Quality',
  },
  {
    path: 'occupancy',
    canActivate: [authGuard],
    loadComponent: () => import('./features/occupancy/occupancy.component').then((m) => m.OccupancyComponent),
    title: 'Occupancy — Transit Air Quality',
  },
  {
    path: 'data-quality',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/data-quality/data-quality.component').then((m) => m.DataQualityComponent),
    title: 'Data Quality — Transit Air Quality',
  },
  {
    path: 'alerts',
    canActivate: [authGuard],
    loadComponent: () => import('./features/alerts/alerts.component').then((m) => m.AlertsComponent),
    title: 'Alerts — Transit Air Quality',
  },
  {
    path: 'predictions',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/predictions/predictions.component').then((m) => m.PredictionsComponent),
    title: 'Predictions — Transit Air Quality',
  },
  {
    path: 'imports',
    canActivate: [authGuard],
    loadComponent: () => import('./features/imports/imports.component').then((m) => m.ImportsComponent),
    title: 'Imports — Transit Air Quality',
  },
  {
    path: 'system-health',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/system-health/system-health.component').then((m) => m.SystemHealthComponent),
    title: 'System Health — Transit Air Quality',
  },
  { path: '**', redirectTo: 'overview' },
];
