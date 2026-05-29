import api from './axiosConfig';

export interface Office {
  id: number;
  number: string;
  location: string;
  description: string;
  status: 'ACTIVE' | 'INACTIVE';
}

/**
 * Servicio para gestionar los consultorios médicos.
 */
export const officeService = {
  /**
   * Obtiene la lista de todos los consultorios.
   */
  findAll: async () => {
    const response = await api.get<Office[]>('/offices');
    return response.data;
  },
  /**
   * Busca un consultorio por su identificador único.
   */
  findById: async (id: number) => {
    const response = await api.get<Office>(`/offices/${id}`);
    return response.data;
  },
  /**
   * Crea un nuevo consultorio.
   */
  create: async (data: { number: string, location: string, description?: string }) => {
    const response = await api.post<Office>('/offices', data);
    return response.data;
  },
  /**
   * Actualiza la información de un consultorio existente.
   */
  update: async (id: number, data: Partial<Office>) => {
    const response = await api.put<Office>(`/offices/${id}`, data);
    return response.data;
  },
  /**
   * Elimina un consultorio del sistema.
   */
  delete: async (id: number) => {
    return await api.delete(`/offices/${id}`);
  }
};
