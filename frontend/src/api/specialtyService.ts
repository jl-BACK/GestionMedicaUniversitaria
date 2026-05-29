import api from './axiosConfig';
import type { Specialty } from '../types';

/**
 * Servicio para gestionar las especialidades médicas.
 */
export const specialtyService = {
  /**
   * Obtiene la lista de todas las especialidades.
   */
  findAll: async () => {
    const response = await api.get<Specialty[]>('/specialties');
    return response.data;
  },
  /**
   * Crea una nueva especialidad médica.
   */
  create: async (data: { name: string, description?: string }) => {
    const response = await api.post<Specialty>('/specialties', data);
    return response.data;
  },
  /**
   * Actualiza una especialidad existente.
   */
  update: async (id: number, data: { name: string, description?: string }) => {
    const response = await api.put<Specialty>(`/specialties/${id}`, data);
    return response.data;
  },
  /**
   * Elimina una especialidad del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/specialties/${id}`);
  }
};
