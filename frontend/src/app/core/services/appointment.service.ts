import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { AppointmentResponse, AvailabilitySlotResponse, ProviderResponse } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class AppointmentService {
  private readonly api = inject(ApiService);

  listProviders(): Observable<ProviderResponse[]> {
    return this.api.get<ProviderResponse[]>('/api/providers');
  }

  availability(providerId: number, date: string): Observable<AvailabilitySlotResponse[]> {
    return this.api.get<AvailabilitySlotResponse[]>(`/api/providers/${providerId}/availability`, { date });
  }

  listAppointments(): Observable<AppointmentResponse[]> {
    return this.api.get<AppointmentResponse[]>('/api/appointments');
  }

  book(providerId: number, appointmentDate: string, timeSlot: string): Observable<AppointmentResponse> {
    return this.api.post<AppointmentResponse>('/api/appointments', { providerId, appointmentDate, timeSlot });
  }

  cancel(id: number): Observable<AppointmentResponse> {
    return this.api.patch<AppointmentResponse>(`/api/appointments/${id}/cancel`, {});
  }

  reschedule(id: number, appointmentDate: string, timeSlot: string): Observable<AppointmentResponse> {
    return this.api.patch<AppointmentResponse>(`/api/appointments/${id}/reschedule`, { appointmentDate, timeSlot });
  }

  updateStatus(id: number, status: string): Observable<AppointmentResponse> {
    return this.api.patch<AppointmentResponse>(`/api/appointments/${id}/status`, { status });
  }
}
