import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';
import { FleetMapComponent, FleetMapMarker } from '../../../shared/components/fleet-map/fleet-map.component';
import { LoadingComponent } from '../../../shared/components/loading/loading.component';
import { TimezoneService } from '../../../core/services/timezone.service';
import { Vehicle } from '../../../api/models';
import { FleetService } from '../fleet.service';

const COLUMNS = ['vehicleId', 'fleetCode', 'passengerCapacity', 'active', 'latestRiskLevel', 'lastMeasurementAt'];

@Component({
  selector: 'app-fleet-list',
  standalone: true,
  imports: [
    RouterLink,
    FormsModule,
    MatTableModule,
    MatFormFieldModule,
    MatInputModule,
    MatIconModule,
    MatButtonModule,
    MatChipsModule,
    LoadingComponent,
    EmptyStateComponent,
    FleetMapComponent,
  ],
  templateUrl: './fleet-list.component.html',
  styleUrl: './fleet-list.component.scss',
})
export class FleetListComponent {
  private readonly fleetService = inject(FleetService);
  protected readonly timezone = inject(TimezoneService);

  protected readonly loading = signal(true);
  protected readonly vehicles = signal<readonly Vehicle[]>([]);
  protected readonly filterText = signal('');
  protected readonly columns = COLUMNS;

  protected readonly filteredVehicles = computed(() => {
    const query = this.filterText().trim().toLowerCase();
    if (!query) {
      return this.vehicles();
    }
    return this.vehicles().filter(
      (vehicle) =>
        vehicle.vehicleId.toLowerCase().includes(query) || vehicle.fleetCode.toLowerCase().includes(query),
    );
  });

  protected readonly mapMarkers = computed<readonly FleetMapMarker[]>(() =>
    this.filteredVehicles()
      .filter((vehicle) => vehicle.latitude !== undefined && vehicle.longitude !== undefined)
      .map((vehicle) => ({
        vehicleId: vehicle.vehicleId,
        latitude: vehicle.latitude as number,
        longitude: vehicle.longitude as number,
        riskLevel: vehicle.latestRiskLevel,
      })),
  );

  constructor() {
    this.fleetService.listVehicles().subscribe({
      next: (vehicles) => {
        this.vehicles.set(vehicles);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }
}
