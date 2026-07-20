import { Injectable, computed, signal } from '@angular/core';

const TOKEN_STORAGE_KEY = 'transitairquality.jwt';

export interface AuthUser {
  readonly subject: string;
  readonly roles: readonly string[];
}

/**
 * Minimal JWT-in-localStorage auth for the local demo. There is no real
 * login backend in Phase 5, so `loginAsDemoUser` mints a self-contained,
 * unsigned demo JWT good enough to unlock the route guard and to exercise
 * the auth interceptor. Swap `loginAsDemoUser` for a real OIDC/Keycloak
 * flow once the dashboard talks to a token endpoint (see
 * `ingestion-service` `SecurityConfig`, which expects Keycloak realm
 * `transitairquality`).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly tokenSignal = signal<string | null>(this.readStoredToken());

  readonly token = computed(() => this.tokenSignal());
  readonly isAuthenticated = computed(() => this.tokenSignal() !== null);
  readonly currentUser = computed<AuthUser | null>(() => this.decodeUser(this.tokenSignal()));

  private readStoredToken(): string | null {
    if (typeof localStorage === 'undefined') {
      return null;
    }
    return localStorage.getItem(TOKEN_STORAGE_KEY);
  }

  getToken(): string | null {
    return this.tokenSignal();
  }

  loginAsDemoUser(): void {
    const header = this.base64UrlEncode(JSON.stringify({ alg: 'none', typ: 'JWT' }));
    const payload = this.base64UrlEncode(
      JSON.stringify({
        sub: 'demo-user',
        realm_access: { roles: ['VIEWER', 'ANALYST'] },
        exp: Math.floor(Date.now() / 1000) + 8 * 60 * 60,
      }),
    );
    const demoToken = `${header}.${payload}.demo-signature`;
    localStorage.setItem(TOKEN_STORAGE_KEY, demoToken);
    this.tokenSignal.set(demoToken);
  }

  setToken(token: string): void {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
    this.tokenSignal.set(token);
  }

  logout(): void {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
    this.tokenSignal.set(null);
  }

  private base64UrlEncode(value: string): string {
    return btoa(value).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  }

  private decodeUser(token: string | null): AuthUser | null {
    if (!token) {
      return null;
    }
    try {
      const [, payloadSegment] = token.split('.');
      if (!payloadSegment) {
        return null;
      }
      const normalized = payloadSegment.replace(/-/g, '+').replace(/_/g, '/');
      const json = JSON.parse(atob(normalized)) as {
        sub?: string;
        realm_access?: { roles?: string[] };
      };
      return {
        subject: json.sub ?? 'unknown',
        roles: json.realm_access?.roles ?? [],
      };
    } catch {
      return null;
    }
  }
}
