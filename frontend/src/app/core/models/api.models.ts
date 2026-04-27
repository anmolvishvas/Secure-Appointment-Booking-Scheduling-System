export type Role = 'ADMIN' | 'PROVIDER' | 'CUSTOMER';

export type AppointmentStatus = 'BOOKED' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED';

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
}

export interface UserResponse {
  id: number;
  email: string;
  fullName: string;
  role: Role;
  active: boolean;
  hasProfileImage: boolean;
}

export interface ProviderResponse {
  id: number;
  userId: number;
  fullName: string;
  email: string;
  specialty: string;
  bio: string;
}

export interface AvailabilitySlotResponse {
  id: number;
  providerId: number;
  slotDate: string;
  startTime: string;
  endTime: string;
  version: number;
}

export interface AppointmentResponse {
  id: number;
  providerId: number;
  providerName: string;
  customerId: number;
  customerName: string;
  appointmentDate: string;
  timeSlot: string;
  status: AppointmentStatus;
  createdAt: string;
  updatedAt: string;
  version: number;
}
