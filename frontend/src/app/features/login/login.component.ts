import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../../core/services/auth.service';

/**
 * There is no real identity provider wired up in Phase 5. This page mints a
 * local demo JWT (see `AuthService.loginAsDemoUser`) so the route guard and
 * the auth interceptor have something realistic to exercise. In production
 * this would redirect to Keycloak (`transitairquality-dashboard` client, realm
 * `transitairquality`) instead.
 */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatIconModule],
  template: `
    <div class="login-page">
      <mat-card class="login-card">
        <mat-card-header>
          <mat-icon aria-hidden="true">directions_bus</mat-icon>
          <mat-card-title>Transit Air Quality</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          <p>
            This local demo has no real sign-in provider. To continue, start a
            demo session. The token is stored in
            <code>localStorage</code> and sent on API requests as the
            <code>Authorization: Bearer</code> header.
          </p>
        </mat-card-content>
        <mat-card-actions>
          <button mat-flat-button color="primary" type="button" (click)="loginAsDemo()">
            <mat-icon aria-hidden="true">login</mat-icon>
            Continue as demo user
          </button>
        </mat-card-actions>
      </mat-card>
    </div>
  `,
  styles: [
    `
      .login-page {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: calc(100vh - 64px);
        padding: 1rem;
      }
      .login-card {
        max-width: 440px;
      }
      mat-card-header {
        display: flex;
        align-items: center;
        gap: 0.5rem;
      }
    `,
  ],
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  loginAsDemo(): void {
    this.auth.loginAsDemoUser();
    const redirectTo = this.route.snapshot.queryParamMap.get('redirectTo') ?? '/overview';
    void this.router.navigateByUrl(redirectTo);
  }
}
