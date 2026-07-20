import { Component, computed, effect, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { TimeBucket } from '../../../api/models';

export interface TimeRangeSelection {
  readonly from: string;
  readonly to: string;
  readonly bucket: TimeBucket;
}

const BUCKETS: readonly TimeBucket[] = ['1m', '5m', '15m', '1h', '1d'];

/** Reusable from/to/bucket picker used by vehicle detail, air-quality, occupancy, etc. */
@Component({
  selector: 'app-time-range-picker',
  standalone: true,
  imports: [FormsModule, MatFormFieldModule, MatInputModule, MatDatepickerModule, MatSelectModule, MatButtonModule],
  template: `
    <form class="time-range-picker" (ngSubmit)="emitSelection()" aria-label="Time range picker">
      <mat-form-field subscriptSizing="dynamic">
        <mat-label>Start</mat-label>
        <input matInput [matDatepicker]="fromPicker" [(ngModel)]="fromDate" name="fromDate" required />
        <mat-datepicker-toggle matIconSuffix [for]="fromPicker" />
        <mat-datepicker #fromPicker />
      </mat-form-field>

      <mat-form-field subscriptSizing="dynamic">
        <mat-label>End</mat-label>
        <input matInput [matDatepicker]="toPicker" [(ngModel)]="toDate" name="toDate" required />
        <mat-datepicker-toggle matIconSuffix [for]="toPicker" />
        <mat-datepicker #toPicker />
      </mat-form-field>

      <mat-form-field subscriptSizing="dynamic">
        <mat-label>Bucket</mat-label>
        <mat-select [(ngModel)]="bucket" name="bucket">
          @for (option of buckets; track option) {
            <mat-option [value]="option">{{ option }}</mat-option>
          }
        </mat-select>
      </mat-form-field>

      <button mat-flat-button color="primary" type="submit" [disabled]="!hasValidRange()">Apply</button>
    </form>
  `,
  styles: [
    `
      .time-range-picker {
        display: flex;
        flex-wrap: wrap;
        align-items: flex-start;
        gap: 0.75rem;
      }
      mat-form-field {
        min-width: 150px;
      }
    `,
  ],
})
export class TimeRangePickerComponent {
  readonly initialFrom = input<Date>(new Date(Date.now() - 24 * 60 * 60 * 1000));
  readonly initialTo = input<Date>(new Date());
  readonly initialBucket = input<TimeBucket>('5m');

  readonly rangeSelected = output<TimeRangeSelection>();

  readonly buckets = BUCKETS;

  fromDate: Date = this.initialFrom();
  toDate: Date = this.initialTo();
  bucket: TimeBucket = this.initialBucket();

  private readonly syncDefaults = effect(() => {
    this.fromDate = this.initialFrom();
    this.toDate = this.initialTo();
    this.bucket = this.initialBucket();
  });

  readonly hasValidRange = computed(() => this.fromDate < this.toDate);

  emitSelection(): void {
    if (!(this.fromDate instanceof Date) || !(this.toDate instanceof Date)) {
      return;
    }
    this.rangeSelected.emit({
      from: this.fromDate.toISOString(),
      to: this.toDate.toISOString(),
      bucket: this.bucket,
    });
  }
}
