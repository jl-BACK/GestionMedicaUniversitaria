import api from './axiosConfig';
import type { Specialty } from '../types';

export interface AppointmentType {
  id: number;
  name: string;
  durationMinutes: number;
}

export { officeService } from './officeService';
export type { Office } from './officeService';

/**
 * Servicio para gestionar datos maestros como tipos de cita.
 */
export const appointmentTypeService = {
  /**
   * Obtiene todos los tipos de cita disponibles.
   */
  findAll: async () => {
    const response = await api.get<AppointmentType[]>('/appointment-types');
    return response.data;
  }
};
