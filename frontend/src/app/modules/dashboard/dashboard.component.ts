import { Component, OnInit, inject } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTableModule } from '@angular/material/table';
import { AppointmentService } from '../../core/services/appointment.service';
import { AuthService } from '../../core/services/auth.service';
import { AppointmentResponse, AppointmentStatus } from '../../core/models/api.models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [MatCardModule, MatButtonModule, MatProgressSpinnerModule, MatSnackBarModule, MatTableModule],
  template: `
    <mat-card class="page-shell">
      <mat-card-header>
        <mat-card-title class="page-title">Appointments</mat-card-title>
        <mat-card-subtitle class="page-subtitle">History and status lifecycle</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        @if (loading) {
          <div class="centered-state">
            <mat-spinner diameter="40" />
            <span>Loading your appointments...</span>
          </div>
        } @else if (rows.length === 0) {
          <div class="centered-state">
            <strong>No appointments yet</strong>
            <span>Your booking history will appear here.</span>
          </div>
        } @else {
          <div class="table-wrap">
            <table mat-table [dataSource]="rows" class="full">
            <ng-container matColumnDef="when">
              <th mat-header-cell *matHeaderCellDef>When</th>
              <td mat-cell *matCellDef="let a">{{ a.appointmentDate }} {{ formatTime(a.timeSlot) }}</td>
            </ng-container>
            <ng-container matColumnDef="provider">
              <th mat-header-cell *matHeaderCellDef>Provider</th>
              <td mat-cell *matCellDef="let a">{{ a.providerName }}</td>
            </ng-container>
            <ng-container matColumnDef="customer">
              <th mat-header-cell *matHeaderCellDef>Customer</th>
              <td mat-cell *matCellDef="let a">{{ a.customerName }}</td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Status</th>
              <td mat-cell *matCellDef="let a">
                <span class="status-pill" [class]="statusClass(a.status)">{{ a.status }}</span>
              </td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef>Actions</th>
              <td mat-cell *matCellDef="let a">
                @if (role === 'CUSTOMER' && canCustomerAct(a.status)) {
                  <button mat-button color="warn" type="button" (click)="cancel(a.id)">Cancel</button>
                }
                @if (role === 'PROVIDER' && a.status === 'BOOKED') {
                  <button mat-button color="primary" type="button" (click)="setStatus(a.id, 'CONFIRMED')">
                    Confirm
                  </button>
                }
                @if (role === 'PROVIDER' && a.status === 'CONFIRMED') {
                  <button mat-button color="primary" type="button" (click)="setStatus(a.id, 'COMPLETED')">
                    Complete
                  </button>
                }
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="displayed"></tr>
            <tr mat-row *matRowDef="let row; columns: displayed"></tr>
          </table>
          </div>
        }
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .full {
        width: 100%;
      }
      .table-wrap {
        overflow: auto;
        margin-top: 0.8rem;
        border: 1px solid var(--app-border);
        border-radius: 14px;
      }
      .mat-mdc-header-row {
        background: #f8fafc;
      }
      .mat-mdc-cell,
      .mat-mdc-header-cell {
        padding: 0.8rem 1rem;
      }
    `,
  ],
})
export class DashboardComponent implements OnInit {
  private readonly appointments = inject(AppointmentService);
  private readonly snack = inject(MatSnackBar);
  readonly auth = inject(AuthService);

  readonly role = this.auth.getRole();
  loading = true;
  rows: AppointmentResponse[] = [];
  displayed = ['when', 'provider', 'customer', 'status', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.appointments.listAppointments().subscribe({
      next: (r) => {
        this.rows = r;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.snack.open('Failed to load appointments', 'Dismiss', { duration: 4000 });
      },
    });
  }

  formatTime(slot: string): string {
    return slot.length >= 5 ? slot.substring(0, 5) : slot;
  }

  canCustomerAct(status: AppointmentStatus): boolean {
    return status === 'BOOKED' || status === 'CONFIRMED';
  }

  statusClass(status: AppointmentStatus): string {
    switch (status) {
      case 'BOOKED':
        return 'status-booked';
      case 'CONFIRMED':
        return 'status-confirmed';
      case 'COMPLETED':
        return 'status-completed';
      case 'CANCELLED':
        return 'status-cancelled';
      default:
        return '';
    }
  }

  cancel(id: number): void {
    this.appointments.cancel(id).subscribe({
      next: () => {
        this.snack.open('Cancelled', 'OK', { duration: 3000 });
        this.load();
      },
      error: (err) => this.snack.open(err?.error?.message ?? 'Cancel failed', 'Dismiss', { duration: 5000 }),
    });
  }

  setStatus(id: number, status: AppointmentStatus): void {
    this.appointments.updateStatus(id, status).subscribe({
      next: () => {
        this.snack.open('Updated', 'OK', { duration: 3000 });
        this.load();
      },
      error: (err) => this.snack.open(err?.error?.message ?? 'Update failed', 'Dismiss', { duration: 5000 }),
    });
  }
}
