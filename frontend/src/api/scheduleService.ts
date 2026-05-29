import api from './axiosConfig';

export type DoctorSchedule = {
  id: number;
  doctorId: number;
  doctorName?: string;
  dayOfWeek: string;
  startTime: string; // HH:mm:ss or HH:mm
  endTime: string;
};

/**
 * Servicio para gestionar los horarios de los médicos.
 */
export const scheduleService = {
  /**
   * Obtiene los horarios programados para un médico específico.
   */
  findByDoctor: async (doctorId: number) => {
    const response = await api.get<DoctorSchedule[]>(`/doctors/${doctorId}/schedules`);
    return response.data;
  },

  /**
   * Crea un nuevo horario para un médico.
   */
  create: async (doctorId: number, data: { dayOfWeek: string; startTime: string; endTime: string }) => {
    const response = await api.post<DoctorSchedule>(`/doctors/${doctorId}/schedules`, data);
    return response.data;
  }
};
