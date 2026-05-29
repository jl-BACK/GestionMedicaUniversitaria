import api from './axiosConfig';
import type { Patient, CreatePatientRequest } from '../types';

/**
 * Servicio para gestionar la información de los pacientes.
 */
export const patientService = {
  /**
   * Obtiene la lista de todos los pacientes.
   */
  findAll: async () => {
    const response = await api.get<Patient[]>('/patients');
    return response.data;
  },
  /**
   * Busca un paciente por su identificador único.
   */
  findById: async (id: number) => {
    const response = await api.get<Patient>(`/patients/${id}`);
    return response.data;
  },
  /**
   * Crea un nuevo registro de paciente.
   */
  create: async (patient: CreatePatientRequest) => {
    const response = await api.post<Patient>('/patients', patient);
    return response.data;
  },
  /**
   * Actualiza la información de un paciente existente.
   */
  update: async (id: number, patient: Partial<CreatePatientRequest>) => {
    const response = await api.put<Patient>(`/patients/${id}`, patient);
    return response.data;
  },
  /**
   * Elimina un paciente del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/patients/${id}`);
  }
};
