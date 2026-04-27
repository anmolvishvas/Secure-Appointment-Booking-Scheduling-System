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
  selector: 'app-register',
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
        <mat-card-title class="page-title">Create account</mat-card-title>
        <mat-card-subtitle class="page-subtitle">Customer accounts only</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <form [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Full name</mat-label>
            <input matInput formControlName="fullName" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Email</mat-label>
            <input matInput type="email" formControlName="email" autocomplete="username" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Password (min 8)</mat-label>
            <input matInput type="password" formControlName="password" autocomplete="new-password" />
          </mat-form-field>
          <button mat-flat-button color="primary" class="primary-btn" type="submit" [disabled]="loading || form.invalid">
            @if (loading) {
              <mat-spinner diameter="20" />
            } @else {
              Register
            }
          </button>
        </form>
        <p class="hint"><a routerLink="/login">Back to login</a></p>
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
export class RegisterComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly snack = inject(MatSnackBar);

  loading = false;
  form = this.fb.nonNullable.group({
    fullName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    this.loading = true;
    const v = this.form.getRawValue();
    this.auth
      .register({
        email: v.email,
        password: v.password,
        fullName: v.fullName,
        role: 'CUSTOMER',
      })
      .subscribe({
        next: () => void this.router.navigateByUrl('/dashboard'),
        error: (err) => {
          this.loading = false;
          const msg = err?.error?.message ?? 'Registration failed';
          this.snack.open(msg, 'Dismiss', { duration: 5000 });
        },
        complete: () => (this.loading = false),
      });
  }
}
