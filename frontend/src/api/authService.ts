import api from './axiosConfig';

export interface LoginResponse {
  token: string;
  expiresIn: number;
}

/**
 * Servicio para la autenticación y gestión de sesiones.
 */
export const authService = {
  /**
   * Inicia sesión con usuario y contraseña.
   */
  login: async (username: string, password: string) => {
    const response = await api.post<LoginResponse>('/auth/login', { username, password });
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
    }
    return response.data;
  },

  /**
   * Registra un nuevo usuario con rol PATIENT por defecto y retorna un token JWT de acceso.
   */
  register: async (data: any) => {
    const response = await api.post<LoginResponse>('/auth/register', data);
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
    }
    return response.data;
  },


  /**
   * Cierra la sesión del usuario eliminando el token.
   */
  logout: () => {
    localStorage.removeItem('token');
  },
  /**
   * Obtiene el token de autenticación del almacenamiento local.
   */
  getToken: () => {
    return localStorage.getItem('token');
  },
  /**
   * Verifica si el usuario está autenticado.
   */
  isAuthenticated: () => {
    return !!localStorage.getItem('token');
  }
};
