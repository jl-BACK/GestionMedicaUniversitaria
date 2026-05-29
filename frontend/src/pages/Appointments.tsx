import React, { useEffect, useState } from 'react';
import { appointmentService } from '../api/appointmentService';
import type { Appointment } from '../types';
import { CalendarPlus, Search, CheckCircle, XCircle, Clock, Trash2 } from 'lucide-react';
import Modal from '../components/Modal';
import AppointmentForm from '../components/AppointmentForm';

/**
 * Página de gestión de citas médicas que permite visualizar, agendar y actualizar estados de las citas.
 */
const Appointments: React.FC = () => {
  const [appointments, setAppointments] = useState<Appointment[]>([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);

  const fetchAppointments = () => {
    setLoading(true);
    appointmentService.findAll()
      .then(setAppointments)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchAppointments();
  }, []);

  const handleStatusUpdate = async (id: number, action: 'confirm' | 'cancel' | 'complete' | 'no-show') => {
    try {
      if (action === 'confirm') await appointmentService.confirm(id);
      if (action === 'cancel') await appointmentService.cancel(id, 'Cancelado por el usuario');
      if (action === 'complete') await appointmentService.complete(id, 'Atendido correctamente');
      if (action === 'no-show') await appointmentService.markNoShow(id);
      fetchAppointments();
    } catch (err: any) {
      const message = err.response?.data?.message || 'Error al actualizar el estado';
      alert(message);
    }
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('¿Estás seguro de que deseas eliminar esta cita permanentemente?')) return;
    try {
      await appointmentService.delete(id);
      fetchAppointments();
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error al eliminar la cita');
    }
  };

  const getStatusBadge = (status: string) => {
    const styles: Record<string, any> = {
      SCHEDULED: { bg: 'rgba(255, 193, 7, 0.15)', color: '#856404', text: 'Programada' },
      CONFIRMED: { bg: 'rgba(40, 167, 69, 0.15)', color: '#155724', text: 'Confirmada' },
      CANCELLED: { bg: 'rgba(220, 53, 69, 0.15)', color: '#721c24', text: 'Cancelada' },
      COMPLETED: { bg: 'rgba(0, 74, 153, 0.15)', color: '#004085', text: 'Completada' },
      NO_SHOW: { bg: 'rgba(108, 117, 125, 0.15)', color: '#383d41', text: 'No asistió' },
    };
    const style = styles[status] || styles.SCHEDULED;
    return (
      <span style={{ 
        backgroundColor: style.bg, 
        color: style.color, 
        padding: '0.35rem 0.85rem', 
        borderRadius: '20px', 
        fontSize: '0.75rem',
        fontWeight: '700',
        textTransform: 'uppercase',
        letterSpacing: '0.025em'
      }}>
        {style.text}
      </span>
    );
  };

  return (
    <div className="appointments-page">
      <header className="page-header justify-between flex align-center" style={{ marginBottom: '2.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Gestión de Citas</h1>
          <p style={{ color: 'var(--secondary)' }}>Agenda y control de citas médicas universitarias.</p>
        </div>
        <button className="btn btn-primary" onClick={() => setIsModalOpen(true)}>
          <CalendarPlus size={20} />
          Agendar Nueva Cita
        </button>
      </header>

      <Modal 
        isOpen={isModalOpen} 
        onClose={() => setIsModalOpen(false)} 
        title="Agendar Cita Médica"
      >
        <AppointmentForm 
          onSuccess={() => { setIsModalOpen(false); fetchAppointments(); }} 
          onCancel={() => setIsModalOpen(false)} 
        />
      </Modal>

      <div className="card" style={{ padding: '0' }}>
        <div className="table-actions flex justify-between align-center" style={{ padding: '1.5rem 2rem' }}>
          <div className="search-bar flex align-center gap-2" style={{ backgroundColor: 'var(--gray-100)', padding: '0.75rem 1.25rem', borderRadius: 'var(--border-radius-sm)', width: '350px', border: '1px solid var(--gray-200)' }}>
            <Search size={18} color="var(--secondary)" />
            <input type="text" placeholder="Buscar por paciente o doctor..." style={{ background: 'none', border: 'none', outline: 'none', width: '100%', fontSize: '0.95rem' }} />
          </div>
        </div>

        {loading ? (
          <div style={{ padding: '4rem', textAlign: 'center' }}>
             <p className="text-center" style={{ color: 'var(--secondary)' }}>Cargando agenda...</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Fecha y Hora</th>
                <th>Paciente</th>
                <th>Doctor</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {appointments.length > 0 ? appointments.map(app => (
                <tr key={app.id}>
                  <td>
                    <div className="flex align-center gap-2" style={{ fontWeight: '600' }}>
                      <Clock size={16} color="var(--primary)" />
                      {new Date(app.startAt).toLocaleString([], { dateStyle: 'short', timeStyle: 'short' })}
                    </div>
                  </td>
                  <td>{app.patient.fullName}</td>
                  <td>{app.doctor.fullName}</td>
                  <td>{getStatusBadge(app.status)}</td>
                  <td>
                    <div className="flex gap-2">
                      {/* Flujo: PROGRAMADA -> CONFIRMAR -> CONFIRMADA */}
                      {app.status === 'SCHEDULED' && (
                        <button 
                          className="icon-btn" 
                          style={{ color: 'var(--success)', backgroundColor: 'rgba(40, 167, 69, 0.1)', padding: '0.5rem', borderRadius: '8px' }} 
                          title="Confirmar Cita"
                          onClick={() => handleStatusUpdate(app.id, 'confirm')}
                        >
                          <CheckCircle size={18} />
                        </button>
                      )}

                      {/* Flujo: CONFIRMADA -> COMPLETAR o NO ASISTIÓ */}
                      {app.status === 'CONFIRMED' && (
                        <>
                          <button 
                            className="icon-btn" 
                            style={{ color: 'var(--primary)', backgroundColor: 'rgba(0, 74, 153, 0.1)', padding: '0.5rem', borderRadius: '8px' }} 
                            title="Completar Cita"
                            onClick={() => handleStatusUpdate(app.id, 'complete')}
                          >
                            <CheckCircle size={18} />
                          </button>
                          <button 
                            className="icon-btn" 
                            style={{ color: 'var(--secondary)', backgroundColor: 'rgba(108, 117, 125, 0.1)', padding: '0.5rem', borderRadius: '8px' }} 
                            title="Marcar como No Asistió"
                            onClick={() => handleStatusUpdate(app.id, 'no-show')}
                          >
                            <Clock size={18} />
                          </button>
                        </>
                      )}

                      {/* CANCELAR disponible en ambos estados iniciales */}
                      {(app.status === 'SCHEDULED' || app.status === 'CONFIRMED') && (
                        <button 
                          className="icon-btn" 
                          style={{ color: 'var(--danger)', backgroundColor: 'rgba(220, 53, 69, 0.1)', padding: '0.5rem', borderRadius: '8px' }} 
                          title="Cancelar Cita"
                          onClick={() => handleStatusUpdate(app.id, 'cancel')}
                        >
                          <XCircle size={18} />
                        </button>
                      )}

                      {/* ELIMINAR disponible para limpieza de registros (siempre visible para admins) */}
                      <button 
                        className="icon-btn" 
                        style={{ color: 'var(--danger)', backgroundColor: 'rgba(220, 53, 69, 0.05)', padding: '0.5rem', borderRadius: '8px', border: '1px solid rgba(220, 53, 69, 0.1)' }} 
                        title="Eliminar Registro"
                        onClick={() => handleDelete(app.id)}
                      >
                        <Trash2 size={18} />
                      </button>
                    </div>
                  </td>
                </tr>
              )) : (
                <tr>
                  <td colSpan={5} style={{ padding: '4rem', textAlign: 'center', color: 'var(--secondary)' }}>No hay citas agendadas.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Appointments;
