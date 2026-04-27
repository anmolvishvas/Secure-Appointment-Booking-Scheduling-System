import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  template: `
    <mat-card class="card page-shell">
      <mat-card-header>
        <mat-card-title class="page-title">Welcome back</mat-card-title>
        <mat-card-subtitle class="page-subtitle">Sign in to manage your appointments</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <form [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Email</mat-label>
            <input matInput type="email" formControlName="email" autocomplete="username" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Password</mat-label>
            <input matInput type="password" formControlName="password" autocomplete="current-password" />
          </mat-form-field>
          <button mat-flat-button color="primary" class="primary-btn" type="submit" [disabled]="loading || form.invalid">
            @if (loading) {
              <mat-spinner diameter="20" />
            } @else {
              Login
            }
          </button>
        </form>
        <p class="hint"><a routerLink="/register">Create an account</a></p>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .card {
        max-width: 440px;
        margin: 4.5rem auto;
        padding: 0.35rem;
      }
      .full {
        width: 100%;
        display: block;
        margin-bottom: 0.5rem;
      }
      .primary-btn {
        min-width: 140px;
      }
      .hint {
        margin-top: 1.2rem;
        color: var(--app-muted);
      }
    `,
  ],
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly snack = inject(MatSnackBar);

  loading = false;
  form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading = true;
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => void this.router.navigateByUrl('/dashboard'),
      error: (err) => {
        this.loading = false;
        const msg = err?.error?.message ?? 'Login failed';
        this.snack.open(msg, 'Dismiss', { duration: 5000 });
      },
      complete: () => (this.loading = false),
    });
  }
}
