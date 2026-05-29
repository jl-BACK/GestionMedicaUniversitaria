import api from './axiosConfig';
import type { Appointment, CreateAppointmentRequest } from '../types';

/**
 * Servicio para gestionar las citas médicas.
 */
export const appointmentService = {
  /**
   * Obtiene todas las citas registradas.
   */
  findAll: async () => {
    const response = await api.get<Appointment[]>('/appointments');
    return response.data;
  },
  /**
   * Crea una nueva cita médica.
   */
  create: async (appointment: CreateAppointmentRequest) => {
    const response = await api.post<Appointment>('/appointments', appointment);
    return response.data;
  },
  /**
   * Confirma una cita médica existente.
   */
  confirm: async (id: number) => {
    const response = await api.put<Appointment>(`/appointments/${id}/confirm`);
    return response.data;
  },
  /**
   * Cancela una cita médica con un motivo específico.
   */
  cancel: async (id: number, cancellationReason: string) => {
    const response = await api.put<Appointment>(`/appointments/${id}/cancel`, { cancellationReason });
    return response.data;
  },
  /**
   * Marca una cita médica como completada.
   */
  complete: async (id: number, observations?: string) => {
    const response = await api.put<Appointment>(`/appointments/${id}/complete`, { observations });
    return response.data;
  },
  /**
   * Registra que un paciente no asistió a su cita.
   */
  markNoShow: async (id: number) => {
    const response = await api.put<Appointment>(`/appointments/${id}/no-show`);
    return response.data;
  },
  /**
   * Elimina una cita del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/appointments/${id}`);
  }
};
