import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { LoginRequest, RegisterRequest } from './auth.requests';
import { Role, TokenResponse, UserResponse } from '../models/api.models';

const ACCESS = 'abs_access_token';
const REFRESH = 'abs_refresh_token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  login(body: LoginRequest): Observable<TokenResponse> {
    return this.api.post<TokenResponse>('/api/auth/login', body).pipe(tap((t) => this.persistTokens(t)));
  }

  register(body: RegisterRequest): Observable<TokenResponse> {
    return this.api.post<TokenResponse>('/api/auth/register', body).pipe(tap((t) => this.persistTokens(t)));
  }

  refresh(): Observable<TokenResponse> {
    const refreshToken = sessionStorage.getItem(REFRESH);
    if (!refreshToken) {
      throw new Error('No refresh token');
    }
    return this.api
      .post<TokenResponse>('/api/auth/refresh', { refreshToken })
      .pipe(tap((t) => this.persistTokens(t)));
  }

  me(): Observable<UserResponse> {
    return this.api.get<UserResponse>('/api/users/me');
  }

  logout(): void {
    sessionStorage.removeItem(ACCESS);
    sessionStorage.removeItem(REFRESH);
    void this.router.navigateByUrl('/login');
  }

  isAuthenticated(): boolean {
    return !!this.getAccessToken();
  }

  getAccessToken(): string | null {
    return sessionStorage.getItem(ACCESS);
  }

  getRole(): Role | null {
    const token = this.getAccessToken();
    if (!token) {
      return null;
    }
    const payload = decodeJwtPayload(token);
    const role = payload?.['role'] as string | undefined;
    if (role === 'ADMIN' || role === 'PROVIDER' || role === 'CUSTOMER') {
      return role;
    }
    return null;
  }

  private persistTokens(t: TokenResponse): void {
    sessionStorage.setItem(ACCESS, t.accessToken);
    sessionStorage.setItem(REFRESH, t.refreshToken);
  }
}

function decodeJwtPayload(token: string): Record<string, unknown> | null {
  try {
    const part = token.split('.')[1];
    if (!part) {
      return null;
    }
    const json = atob(part.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(json) as Record<string, unknown>;
  } catch {
    return null;
  }
}
