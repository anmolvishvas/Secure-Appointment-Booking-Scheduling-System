import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../core/services/auth.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule],
  template: `
    <mat-toolbar color="primary" class="toolbar page-shell">
      <span class="brand">Secure Appointments</span>
      <span class="spacer"></span>
      <a mat-button routerLink="/dashboard" routerLinkActive="is-active">Dashboard</a>
      @if (role === 'CUSTOMER') {
        <a mat-button routerLink="/booking" routerLinkActive="is-active">Book</a>
      }
      <a mat-button routerLink="/profile" routerLinkActive="is-active">Profile</a>
      <button mat-button type="button" (click)="logout()">Logout</button>
    </mat-toolbar>
    <main class="content">
      <router-outlet />
    </main>
  `,
  styles: [
    `
      .toolbar a.mat-mdc-button,
      .toolbar button.mat-mdc-button {
        color: rgba(255, 255, 255, 0.96);
        border-radius: 10px;
      }
      .toolbar {
        position: sticky;
        top: 0.75rem;
        z-index: 10;
        margin: 0.75rem auto 1rem;
        width: min(1100px, calc(100% - 1.5rem));
      }
      .brand {
        font-weight: 700;
        letter-spacing: 0.02em;
      }
      .spacer {
        flex: 1;
      }
      .is-active {
        background: rgba(255, 255, 255, 0.2);
      }
      .content {
        padding: 0.5rem 1rem 1.25rem;
        max-width: 1100px;
        margin: 0 auto;
      }
    `,
  ],
})
export class MainLayoutComponent {
  private readonly auth = inject(AuthService);
  readonly role = this.auth.getRole();

  logout(): void {
    this.auth.logout();
  }
}
