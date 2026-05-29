
import api from './axiosConfig';

export interface AppointmentType {
  id: number;
  name: string;
  durationMinutes: number;
  description: string;
}

/**
 * Servicio para gestionar los tipos de cita.
 */
export const appointmentTypeService = {
  /**
   * Obtiene todos los tipos de cita registrados.
   */
  findAll: async () => {
    const response = await api.get<AppointmentType[]>('/appointment-types');
    return response.data;
  },
  /**
   * Crea un nuevo tipo de cita.
   */
  create: async (data: { name: string; durationMinutes: number; description?: string }) => {
    const response = await api.post<AppointmentType>('/appointment-types', data);
    return response.data;
  },
  /**
   * Actualiza un tipo de cita existente.
   */
  update: async (id: number, data: { name: string; durationMinutes: number; description?: string }) => {
    const response = await api.put<AppointmentType>(`/appointment-types/${id}`, data);
    return response.data;
  },
  /**
   * Elimina un tipo de cita del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/appointment-types/${id}`);
  },
};