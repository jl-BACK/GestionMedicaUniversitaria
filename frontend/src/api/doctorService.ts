import api from './axiosConfig';
import type { Doctor, CreateDoctorRequest } from '../types';

/**
 * Servicio para gestionar la información de los médicos.
 */
export const doctorService = {
  /**
   * Obtiene la lista de todos los médicos.
   */
  findAll: async () => {
    const response = await api.get<Doctor[]>('/doctors');
    return response.data;
  },
  /**
   * Busca un médico por su identificador único.
   */
  findById: async (id: number) => {
    const response = await api.get<Doctor>(`/doctors/${id}`);
    return response.data;
  },
  /**
   * Crea un nuevo registro de médico.
   */
  create: async (doctor: CreateDoctorRequest) => {
    const response = await api.post<Doctor>('/doctors', doctor);
    return response.data;
  },
  /**
   * Actualiza la información de un médico existente.
   */
  update: async (id: number, doctor: Partial<CreateDoctorRequest>) => {
    const response = await api.put<Doctor>(`/doctors/${id}`, doctor);
    return response.data;
  },
  /**
   * Elimina un médico del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/doctors/${id}`);
  }
};
