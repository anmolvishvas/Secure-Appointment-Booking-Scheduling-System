import { Component, OnInit, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';
import { UserResponse } from '../../core/models/api.models';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [MatCardModule, MatProgressSpinnerModule, MatSnackBarModule],
  template: `
    <mat-card class="page-shell">
      <mat-card-header>
        <mat-card-title class="page-title">Profile</mat-card-title>
        <mat-card-subtitle class="page-subtitle">Your account details and storage status</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        @if (loading) {
          <div class="centered-state">
            <mat-spinner diameter="40" />
            <span>Loading profile...</span>
          </div>
        } @else if (user) {
          <div class="profile-grid">
            <div class="item">
              <span class="label">Name</span>
              <strong>{{ user.fullName }}</strong>
            </div>
            <div class="item">
              <span class="label">Email</span>
              <strong>{{ user.email }}</strong>
            </div>
            <div class="item">
              <span class="label">Role</span>
              <span class="status-pill status-confirmed">{{ user.role }}</span>
            </div>
            <div class="item">
              <span class="label">Active</span>
              <span class="status-pill" [class]="user.active ? 'status-completed' : 'status-cancelled'">
                {{ user.active ? 'Yes' : 'No' }}
              </span>
            </div>
            <div class="item full">
              <span class="label">Profile image (MongoDB)</span>
              <span>{{ user.hasProfileImage ? 'Uploaded' : 'Not uploaded yet' }}</span>
            </div>
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .profile-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
        gap: 0.85rem;
        margin-top: 0.4rem;
      }
      .item {
        border: 1px solid var(--app-border);
        border-radius: 12px;
        padding: 0.85rem;
        display: grid;
        gap: 0.4rem;
      }
      .item.full {
        grid-column: 1 / -1;
      }
      .label {
        color: var(--app-muted);
        font-size: 0.8rem;
        text-transform: uppercase;
        letter-spacing: 0.04em;
      }
    `,
  ],
})
export class ProfileComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly snack = inject(MatSnackBar);

  loading = true;
  user: UserResponse | null = null;

  ngOnInit(): void {
    this.auth.me().subscribe({
      next: (u) => {
        this.user = u;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snack.open('Failed to load profile', 'Dismiss', { duration: 4000 });
      },
    });
  }
}
