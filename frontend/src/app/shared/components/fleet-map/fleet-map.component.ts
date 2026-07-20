import { AfterViewInit, Component, ElementRef, OnDestroy, effect, input, viewChild } from '@angular/core';
import * as L from 'leaflet';

export interface FleetMapMarker {
  readonly vehicleId: string;
  readonly latitude: number;
  readonly longitude: number;
  readonly riskLevel?: 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL';
}

const RISK_COLOR: Record<string, string> = {
  LOW: '#2e7d32',
  MODERATE: '#f9a825',
  HIGH: '#ef6c00',
  CRITICAL: '#c62828',
};

// Angular's esbuild builder bundles asset URLs referenced this way, which
// avoids the classic "broken marker icon" issue with Leaflet + webpack/esbuild.
const markerIconUrl = new URL('leaflet/dist/images/marker-icon.png', import.meta.url).href;
const markerIconRetinaUrl = new URL('leaflet/dist/images/marker-icon-2x.png', import.meta.url).href;
const markerShadowUrl = new URL('leaflet/dist/images/marker-shadow.png', import.meta.url).href;

/** Reusable Leaflet map plotting fleet vehicle positions, colored by risk level. */
@Component({
  selector: 'app-fleet-map',
  standalone: true,
  template: `<div #mapHost class="app-fleet-map" [style.height.px]="height()" role="img" [attr.aria-label]="ariaLabel()"></div>`,
  styles: [
    `
      .app-fleet-map {
        width: 100%;
        border-radius: 8px;
      }
    `,
  ],
})
export class FleetMapComponent implements AfterViewInit, OnDestroy {
  readonly markers = input<readonly FleetMapMarker[]>([]);
  readonly height = input(420);
  readonly ariaLabel = input('Fleet location map');

  private readonly mapHost = viewChild.required<ElementRef<HTMLDivElement>>('mapHost');
  private map: L.Map | undefined;
  private markerLayer: L.LayerGroup | undefined;

  constructor() {
    // Signal inputs don't trigger ngOnChanges, so react to `markers()` here instead.
    effect(() => {
      this.markers();
      this.renderMarkers();
    });
  }

  ngAfterViewInit(): void {
    this.map = L.map(this.mapHost().nativeElement, { zoomControl: true }).setView([41.015, 28.979], 11);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
      maxZoom: 19,
    }).addTo(this.map);

    this.markerLayer = L.layerGroup().addTo(this.map);
    this.renderMarkers();
  }

  ngOnDestroy(): void {
    this.map?.remove();
  }

  private renderMarkers(): void {
    if (!this.map || !this.markerLayer) {
      return;
    }
    this.markerLayer.clearLayers();

    for (const marker of this.markers()) {
      const color = RISK_COLOR[marker.riskLevel ?? 'LOW'] ?? RISK_COLOR['LOW'];
      const icon = L.divIcon({
        className: 'app-fleet-map__marker',
        html: `<span style="background:${color}" title="${marker.vehicleId}"></span>`,
        iconSize: [16, 16],
      });
      L.marker([marker.latitude, marker.longitude], { icon, title: marker.vehicleId })
        .bindPopup(`<strong>${marker.vehicleId}</strong><br/>Risk: ${marker.riskLevel ?? 'N/A'}`)
        .addTo(this.markerLayer);
    }

    if (this.markers().length > 0) {
      const bounds = L.latLngBounds(this.markers().map((marker) => [marker.latitude, marker.longitude]));
      this.map.fitBounds(bounds, { padding: [24, 24], maxZoom: 14 });
    }
  }
}

// Keep default icon URLs valid even though this component uses divIcon
// markers; some Leaflet internals (e.g. popup close button) still reference them.
L.Icon.Default.mergeOptions({
  iconUrl: markerIconUrl,
  iconRetinaUrl: markerIconRetinaUrl,
  shadowUrl: markerShadowUrl,
});
