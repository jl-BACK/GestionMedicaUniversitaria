export interface Specialty {
  id: number;
  name: string;
}

export interface Doctor {
  id: number;
  fullName: string;
  licenseNumber: string;
  specialty: Specialty;
  email: string;
  phone: string;
}

export interface Patient {
  id: number;
  fullName: string;
  documentNumber: string;
  email: string;
  phone: string;
}

export interface Appointment {
  id: number;
  patient: Patient;
  doctor: Doctor;
  startAt: string;
  endAt: string;
  status: 'SCHEDULED' | 'CONFIRMED' | 'CANCELLED' | 'COMPLETED' | 'NO_SHOW';
  appointmentType: {
    id: number;
    name: string;
    durationMinutes: number;
  };
  observations?: string;
}

export interface CatalogItem {
    id: number;
    name: string;
    description: string;
}

export interface CreatePatientRequest {
  fullName: string;
  documentNumber: string;
  email: string;
  phone: string;
}

export interface CreateDoctorRequest {
  fullName: string;
  licenseNumber: string;
  specialtyId: number;
  email: string;
  phone: string;
}

export interface CreateAppointmentRequest {
  patientId: number;
  doctorId: number;
  appointmentTypeId: number;
  officeId: number;
  startAt: string;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  documentNumber: string;
  phone: string;
}
