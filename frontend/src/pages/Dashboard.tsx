import React, { useEffect, useState } from 'react';
import { 
  Users, 
  UserRound, 
  CalendarCheck, 
  Clock 
} from 'lucide-react';
import { patientService } from '../api/patientService';
import { doctorService } from '../api/doctorService';
import { appointmentService } from '../api/appointmentService';
import type { Appointment } from '../types';

/**
 * Página principal del tablero que muestra estadísticas generales y próximas citas.
 */
const Dashboard: React.FC = () => {
  const [stats, setStats] = useState([
    { title: 'Citas Hoy', value: '0', icon: <Clock color="var(--primary)" />, color: 'var(--primary)' },
    { title: 'Pacientes', value: '0', icon: <UserRound color="var(--success)" />, color: 'var(--success)' },
    { title: 'Doctores', value: '0', icon: <Users color="var(--info)" />, color: 'var(--info)' },
    { title: 'Pendientes', value: '0', icon: <CalendarCheck color="var(--warning)" />, color: 'var(--warning)' },
  ]);
  const [upcomingAppointments, setUpcomingAppointments] = useState<Appointment[]>([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [patients, doctors, appointments] = await Promise.all([
          patientService.findAll(),
          doctorService.findAll(),
          appointmentService.findAll()
        ]);

        const today = new Date().toISOString().split('T')[0];
        const appointmentsToday = appointments.filter(a => a.startAt.startsWith(today));
        const pendingAppointments = appointments.filter(a => a.status === 'SCHEDULED');

        setStats([
          { title: 'Citas Hoy', value: appointmentsToday.length.toString(), icon: <Clock color="var(--primary)" />, color: 'var(--primary)' },
          { title: 'Pacientes', value: patients.length.toString(), icon: <UserRound color="var(--success)" />, color: 'var(--success)' },
          { title: 'Doctores', value: doctors.length.toString(), icon: <Users color="var(--info)" />, color: 'var(--info)' },
          { title: 'Pendientes', value: pendingAppointments.length.toString(), icon: <CalendarCheck color="var(--warning)" />, color: 'var(--warning)' },
        ]);

        const upcoming = appointments
          .filter(a => new Date(a.startAt) > new Date())
          .sort((a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime())
          .slice(0, 5);
        setUpcomingAppointments(upcoming);

      } catch (error) {
        console.error('Error fetching dashboard data:', error);
      }
    };

    fetchData();
  }, []);

  return (
    <div className="dashboard-page">
      <header className="page-header">
        <h1>Dashboard</h1>
        <p>Resumen general del sistema de reservas.</p>
      </header>
      
      <div className="stats-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: '1.5rem', marginBottom: '2.5rem' }}>
        {stats.map((stat, idx) => (
          <div key={idx} className="card stat-card" style={{ display: 'flex', alignItems: 'center', gap: '1.25rem', padding: '1.75rem' }}>
            <div className="stat-icon" style={{ padding: '1.25rem', borderRadius: '16px', backgroundColor: 'var(--gray-100)', color: stat.color, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              {React.cloneElement(stat.icon as React.ReactElement, { size: 28 })}
            </div>
            <div>
              <h3 style={{ fontSize: '0.85rem', color: 'var(--secondary)', fontWeight: '600', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: '0.25rem' }}>{stat.title}</h3>
              <p style={{ fontSize: '1.75rem', fontWeight: '800', color: 'var(--dark)' }}>{stat.value}</p>
            </div>
          </div>
        ))}
      </div>
      
      <div className="dashboard-content" style={{ display: 'grid', gridTemplateColumns: '1.6fr 1fr', gap: '2rem' }}>
        <div className="card" style={{ padding: '2rem' }}>
          <h2 style={{ fontSize: '1.25rem', fontWeight: '700', marginBottom: '1.5rem' }}>Próximas Citas</h2>
          {upcomingAppointments.length > 0 ? (
            <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: '0 0.5rem' }}>
              <thead>
                <tr style={{ textAlign: 'left' }}>
                  <th style={{ padding: '0.75rem 1rem' }}>Paciente</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Doctor</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Fecha</th>
                </tr>
              </thead>
              <tbody>
                {upcomingAppointments.map(app => (
                  <tr key={app.id}>
                    <td style={{ padding: '1rem', fontWeight: '600' }}>{app.patient.fullName}</td>
                    <td style={{ padding: '1rem' }}>{app.doctor.fullName}</td>
                    <td style={{ padding: '1rem', color: 'var(--secondary)', fontSize: '0.9rem' }}>
                      {new Date(app.startAt).toLocaleDateString()} · {new Date(app.startAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div style={{ padding: '3rem 1rem', textAlign: 'center', color: 'var(--secondary)' }}>
              No hay citas programadas para las próximas horas.
            </div>
          )}
        </div>
        <div className="card" style={{ padding: '2rem' }}>
          <h2 style={{ fontSize: '1.25rem', fontWeight: '700', marginBottom: '1.5rem' }}>Actividad Reciente</h2>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
             <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-start' }}>
                <div style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: 'var(--success)', marginTop: '0.5rem' }}></div>
                <p style={{ fontSize: '0.95rem', color: 'var(--secondary)', lineHeight: '1.4' }}>Sistema sincronizado con base de datos real.</p>
             </div>
             <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-start' }}>
                <div style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: 'var(--primary)', marginTop: '0.5rem' }}></div>
                <p style={{ fontSize: '0.95rem', color: 'var(--secondary)', lineHeight: '1.4' }}>Todos los campos de nombres actualizados.</p>
             </div>
             <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-start' }}>
                <div style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: 'var(--info)', marginTop: '0.5rem' }}></div>
                <p style={{ fontSize: '0.95rem', color: 'var(--secondary)', lineHeight: '1.4' }}>Nueva validación de horarios implementada.</p>
             </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
