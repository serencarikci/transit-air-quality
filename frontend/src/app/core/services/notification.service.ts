import { Injectable, inject } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';

/** Thin wrapper around MatSnackBar so error/success toasts stay consistent. */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly snackBar = inject(MatSnackBar);

  error(message: string): void {
    this.snackBar.open(message, 'Kapat', { duration: 6000, panelClass: 'app-snackbar-error' });
  }

  success(message: string): void {
    this.snackBar.open(message, undefined, { duration: 3000, panelClass: 'app-snackbar-success' });
  }

  info(message: string): void {
    this.snackBar.open(message, undefined, { duration: 4000 });
  }
}
