import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AppointmentService } from '../../core/services/appointment.service';
import { ProviderResponse, AvailabilitySlotResponse } from '../../core/models/api.models';

@Component({
  selector: 'app-booking',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    MatSnackBarModule,
  ],
  template: `
    <mat-card class="page-shell">
      <mat-card-header>
        <mat-card-title class="page-title">Book appointment</mat-card-title>
        <mat-card-subtitle class="page-subtitle">Choose provider, date, and available slot</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <form [formGroup]="form" (ngSubmit)="submit()">
          <mat-form-field appearance="outline" class="full">
            <mat-label>Provider</mat-label>
            <mat-select formControlName="providerId" (selectionChange)="onProviderOrDateChange()">
              @for (p of providers; track p.id) {
                <mat-option [value]="p.id">{{ p.fullName }} — {{ p.specialty }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Date</mat-label>
            <input matInput type="date" formControlName="date" (change)="onProviderOrDateChange()" />
          </mat-form-field>
          <mat-form-field appearance="outline" class="full">
            <mat-label>Start time</mat-label>
            <mat-select formControlName="timeSlot">
              @for (s of slots; track s.id) {
                <mat-option [value]="toSlotValue(s)">{{ s.startTime }} – {{ s.endTime }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          @if (slotsLoading) {
            <div class="centered-state spinner-box">
              <mat-spinner diameter="32" />
              <span>Checking availability...</span>
            </div>
          } @else if (form.controls.providerId.value && form.controls.date.value && slots.length === 0) {
            <div class="centered-state empty-slots">
              <strong>No slots found</strong>
              <span>Try another date for this provider.</span>
            </div>
          }
          <div class="actions">
            <button mat-flat-button color="primary" class="primary-btn" type="submit" [disabled]="loading || form.invalid">
              @if (loading) {
                <mat-spinner diameter="20" />
              } @else {
                Book
              }
            </button>
          </div>
        </form>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .full {
        width: 100%;
        display: block;
        margin-bottom: 0.75rem;
      }
      .spinner-box,
      .empty-slots {
        border: 1px dashed var(--app-border);
        border-radius: 12px;
        margin-top: 0.35rem;
      }
      .actions {
        margin-top: 1rem;
      }
      .primary-btn {
        min-width: 170px;
      }
    `,
  ],
})
export class BookingComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(AppointmentService);
  private readonly snack = inject(MatSnackBar);

  providers: ProviderResponse[] = [];
  slots: AvailabilitySlotResponse[] = [];
  slotsLoading = false;
  loading = false;

  form = this.fb.group({
    providerId: [null as number | null, Validators.required],
    date: ['', Validators.required],
    timeSlot: ['', Validators.required],
  });

  ngOnInit(): void {
    this.api.listProviders().subscribe({
      next: (p) => (this.providers = p),
      error: () => this.snack.open('Could not load providers', 'Dismiss', { duration: 4000 }),
    });
  }

  onProviderOrDateChange(): void {
    const pid = this.form.controls.providerId.value;
    const date = this.form.controls.date.value;
    this.form.controls.timeSlot.setValue('');
    this.slots = [];
    if (!pid || !date) {
      return;
    }
    this.slotsLoading = true;
    this.api.availability(pid, date).subscribe({
      next: (s) => {
        this.slots = s;
        this.slotsLoading = false;
      },
      error: () => {
        this.slotsLoading = false;
        this.snack.open('Could not load availability', 'Dismiss', { duration: 4000 });
      },
    });
  }

  /** Backend expects time_slot as HH:mm matching start of booking inside the window. */
  toSlotValue(s: AvailabilitySlotResponse): string {
    const t = s.startTime;
    return t.length >= 5 ? t.substring(0, 5) : t;
  }

  submit(): void {
    if (this.form.invalid) {
      return;
    }
    const v = this.form.getRawValue();
    const providerId = v.providerId;
    const date = v.date;
    const timeSlot = v.timeSlot;
    if (providerId == null || !date || !timeSlot) {
      return;
    }
    this.loading = true;
    this.api.book(providerId, date, timeSlot).subscribe({
      next: () => {
        this.loading = false;
        this.snack.open('Booked successfully', 'OK', { duration: 4000 });
        this.form.controls.timeSlot.setValue('');
      },
      error: (err) => {
        this.loading = false;
        this.snack.open(err?.error?.message ?? 'Booking failed', 'Dismiss', { duration: 6000 });
      },
    });
  }
}
