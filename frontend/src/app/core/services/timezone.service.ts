import { Injectable, computed, signal } from '@angular/core';

export type TimezoneMode = 'utc' | 'local';

const STORAGE_KEY = 'transitairquality.timezoneMode';

/**
 * All API timestamps are ISO-8601 UTC (per docs/api/README.md). This service
 * holds the dashboard-wide display preference so every chart/table/date can
 * consistently render either the raw UTC instant or the browser's local time.
 */
@Injectable({ providedIn: 'root' })
export class TimezoneService {
  private readonly modeSignal = signal<TimezoneMode>(this.readStoredMode());

  readonly mode = computed(() => this.modeSignal());
  readonly isUtc = computed(() => this.modeSignal() === 'utc');

  toggle(): void {
    this.setMode(this.modeSignal() === 'utc' ? 'local' : 'utc');
  }

  setMode(mode: TimezoneMode): void {
    this.modeSignal.set(mode);
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem(STORAGE_KEY, mode);
    }
  }

  format(isoTimestamp: string | undefined | null): string {
    if (!isoTimestamp) {
      return '—';
    }
    const date = new Date(isoTimestamp);
    if (Number.isNaN(date.getTime())) {
      return isoTimestamp;
    }
    return this.modeSignal() === 'utc' ? this.formatUtc(date) : date.toLocaleString();
  }

  private formatUtc(date: Date): string {
    return date.toISOString().replace('T', ' ').replace('Z', ' UTC');
  }

  private readStoredMode(): TimezoneMode {
    if (typeof localStorage === 'undefined') {
      return 'utc';
    }
    const stored = localStorage.getItem(STORAGE_KEY);
    return stored === 'local' ? 'local' : 'utc';
  }
}
