import React from 'react';
import { NavLink } from 'react-router-dom';
import { authService } from '../api/authService';
import { 
  LayoutDashboard, 
  Users, 
  UserRound, 
  CalendarCheck, 
  ClipboardList,
  Building2,
  Tag,
  LogOut
} from 'lucide-react';
import './Sidebar.css';

/**
 * Componente de barra lateral que contiene la navegación principal de la aplicación.
 */
const Sidebar: React.FC = () => {
  /**
   * Maneja el cierre de sesión del usuario.
   */
  const handleLogout = () => {
    authService.logout();
    window.location.href = '/login';
  };

  return (
    <aside className="sidebar">
      <div className="sidebar-header" style={{ padding: '0 0.5rem 2.5rem 0.5rem' }}>
        <div style={{ 
          backgroundColor: 'var(--primary)', 
          padding: '0.6rem', 
          borderRadius: '12px', 
          display: 'flex', 
          alignItems: 'center', 
          justifyContent: 'center',
          boxShadow: '0 4px 12px rgba(0, 74, 153, 0.2)'
        }}>
          <CalendarCheck size={28} color="var(--white)" />
        </div>
        <div>
          <h2 style={{ fontSize: '1.4rem', lineHeight: '1.2' }}>SIAU<span style={{ color: 'var(--secondary)', fontWeight: '400' }}>Salud</span></h2>
          <span style={{ fontSize: '0.65rem', textTransform: 'uppercase', letterSpacing: '0.05em', color: 'var(--secondary)', fontWeight: '700' }}>Integral de Agendamiento</span>
        </div>
      </div>
      
      <nav className="sidebar-nav">
        <NavLink to="/" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <LayoutDashboard size={20} />
          <span>Dashboard</span>
        </NavLink>
        
        <NavLink to="/appointments" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <CalendarCheck size={20} />
          <span>Citas</span>
        </NavLink>
        
        <NavLink to="/patients" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <UserRound size={20} />
          <span>Pacientes</span>
        </NavLink>
        
        <NavLink to="/doctors" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <Users size={20} />
          <span>Doctores</span>
        </NavLink>

        <NavLink to="/offices" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <Building2 size={20} />
          <span>Consultorios</span>
        </NavLink>

        <NavLink to="/specialties" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <Tag size={20} />
          <span>Catálogo</span>
        </NavLink>
        
        <NavLink to="/reports" className={({ isActive }) => isActive ? 'nav-item active' : 'nav-item'}>
          <ClipboardList size={20} />
          <span>Reportes</span>
        </NavLink>
      </nav>
      
      <div className="sidebar-footer">
        <button className="nav-item logout-btn" onClick={handleLogout}>
          <LogOut size={20} />
          <span>Cerrar Sesión</span>
        </button>
      </div>
    </aside>
  );
};

export default Sidebar;
