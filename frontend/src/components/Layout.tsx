import React from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import { Bell, User } from 'lucide-react';
import './Layout.css';
import { authService } from '../api/authService';
import { jwtDecode } from 'jwt-decode';

interface JwtPayload {
  sub: string; // username
  name?: string;
}

/**
 * Componente de diseño principal que incluye la barra lateral, el encabezado y el área de contenido.
 */
const Layout: React.FC = () => {
  /**
   * Obtiene el nombre de usuario decodificando el token JWT.
   */
  const getUsername = (): string => {
    const token = authService.getToken();
    if (!token) return 'Usuario';
    try {
      const decoded = jwtDecode<JwtPayload>(token);
      return decoded.name || decoded.sub || 'Usuario';
    } catch {
      return 'Usuario';
    }
  };

  return (
    <div className="app-layout">
      <Sidebar />
      <div className="content-wrapper">
        <header className="main-header">
          <div className="header-search">
          </div>
          <div className="header-actions">
            <button className="icon-btn">
              <Bell size={20} />
            </button>
            <div className="user-profile">
              <div className="avatar">
                <User size={20} />
              </div>
              <span className="username">{getUsername()}</span>
            </div>
          </div>
        </header>
        <main className="main-content-area">
          <Outlet />
        </main>
      </div>
    </div>
  );
};

export default Layout;