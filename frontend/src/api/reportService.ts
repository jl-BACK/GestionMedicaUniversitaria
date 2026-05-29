import api from './axiosConfig';

export interface DoctorProductivity {
  doctorId: number;
  doctorName: string;
  appointmentsCount: number;
}

export interface OfficeOccupancy {
  officeId: number;
  officeName: string;
  occupancyPercentage: number;
}

/**
 * Servicio para obtener reportes y estadísticas del sistema.
 */
export const reportService = {
  /**
   * Obtiene la productividad de los médicos basándose en el conteo de citas.
   */
  getDoctorProductivity: async () => {
    const response = await api.get<DoctorProductivity[]>('/reports/doctor-productivity');
    return response.data;
  },
  /**
   * Obtiene el porcentaje de ocupación de los consultorios.
   */
  getOfficeOccupancy: async () => {
    const response = await api.get<OfficeOccupancy[]>('/reports/office-occupancy');
    return response.data;
  }
};
