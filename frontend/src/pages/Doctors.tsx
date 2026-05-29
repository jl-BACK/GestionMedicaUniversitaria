import React, { useEffect, useState } from 'react';
import { doctorService } from '../api/doctorService';
import type { Doctor } from '../types';
import { UserPlus, Search, Stethoscope } from 'lucide-react';
import Modal from '../components/Modal';
import DoctorForm from '../components/DoctorForm';
import DoctorScheduleModal from '../components/DoctorScheduleModal';

/**
 * Página para la gestión de médicos, permitiendo su registro, edición y gestión de horarios.
 */
const Doctors: React.FC = () => {
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingDoctor, setEditingDoctor] = useState<import('../types').Doctor | null>(null);
  const [scheduleModalOpen, setScheduleModalOpen] = useState(false);
  const [scheduleDoctor, setScheduleDoctor] = useState<Doctor | null>(null);

  const fetchDoctors = () => {
    setLoading(true);
    doctorService.findAll()
      .then(setDoctors)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchDoctors();
  }, []);

  const handleCreateSuccess = () => {
    setIsModalOpen(false);
    setEditingDoctor(null);
    fetchDoctors();
  };

  const openSchedule = (doctor: Doctor) => {
    setScheduleDoctor(doctor);
    setScheduleModalOpen(true);
  };

  return (
    <div className="doctors-page">
      <header className="page-header justify-between flex align-center" style={{ marginBottom: '2.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Doctores</h1>
          <p style={{ color: 'var(--secondary)' }}>Gestión de especialistas y personal médico.</p>
        </div>
        <button className="btn btn-primary" onClick={() => { setEditingDoctor(null); setIsModalOpen(true); }}>
          <UserPlus size={20} />
          Registrar Doctor
        </button>
      </header>

      <Modal 
        isOpen={isModalOpen} 
        onClose={() => { setIsModalOpen(false); setEditingDoctor(null); }} 
        title={editingDoctor ? 'Editar Doctor' : 'Registrar Nuevo Doctor'}
      >
        <DoctorForm 
          onSuccess={handleCreateSuccess} 
          onCancel={() => { setIsModalOpen(false); setEditingDoctor(null); }} 
          doctor={editingDoctor}
        />
      </Modal>

      <DoctorScheduleModal
        isOpen={scheduleModalOpen}
        onClose={() => { setScheduleModalOpen(false); setScheduleDoctor(null); }}
        doctorId={scheduleDoctor?.id ?? null}
        doctorName={scheduleDoctor?.fullName}
      />

      <div className="card" style={{ padding: '0' }}>
        <div className="table-actions flex justify-between align-center" style={{ padding: '1.5rem 2rem' }}>
          <div className="search-bar flex align-center gap-2" style={{ backgroundColor: 'var(--gray-100)', padding: '0.75rem 1.25rem', borderRadius: 'var(--border-radius-sm)', width: '350px', border: '1px solid var(--gray-200)' }}>
            <Search size={18} color="var(--secondary)" />
            <input type="text" placeholder="Buscar doctor o especialidad..." style={{ background: 'none', border: 'none', outline: 'none', width: '100%', fontSize: '0.95rem' }} />
          </div>
        </div>

        {loading ? (
          <div style={{ padding: '4rem', textAlign: 'center' }}>
            <p className="text-center" style={{ color: 'var(--secondary)' }}>Cargando especialistas...</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Especialista</th>
                <th>Especialidad</th>
                <th>Email</th>
                <th>Teléfono</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {doctors.length > 0 ? doctors.map(doctor => (
                <tr key={doctor.id}>
                  <td>
                    <div className="flex align-center gap-2">
                      <div style={{ backgroundColor: 'rgba(0, 74, 153, 0.1)', padding: '0.6rem', borderRadius: '12px', display: 'flex' }}>
                        <Stethoscope size={18} color="var(--primary)" />
                      </div>
                      <span style={{ fontWeight: '600' }}>{doctor.fullName}</span>
                    </div>
                  </td>
                  <td>
                    <span style={{ backgroundColor: 'var(--primary)', color: 'var(--white)', padding: '0.3rem 0.8rem', borderRadius: '20px', fontSize: '0.75rem', fontWeight: '700', textTransform: 'uppercase' }}>
                      {doctor.specialty.name}
                    </span>
                  </td>
                  <td>{doctor.email}</td>
                  <td>{doctor.phone}</td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
                      <button className="btn btn-secondary" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }} onClick={() => { setEditingDoctor(doctor); setIsModalOpen(true); }}>
                        Editar
                      </button>

                      <button className="btn btn-secondary" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', backgroundColor: 'var(--light)', border: '1px solid var(--gray-300)' }} onClick={() => openSchedule(doctor)}>
                        Horarios
                      </button>

                      <button className="btn" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', color: 'var(--danger)', border: '1px solid var(--danger)', background: 'transparent' }} onClick={async () => {
                        if (!window.confirm('¿Eliminar este doctor?')) return;
                        try {
                          await doctorService.delete(doctor.id);
                          fetchDoctors();
                        } catch (err: any) {
                          alert(err.response?.data?.message || 'Error al eliminar');
                        }
                      }}>Eliminar</button>
                    </div>
                  </td>
                </tr>
              )) : (
                <tr>
                  <td colSpan={5} style={{ padding: '4rem', textAlign: 'center', color: 'var(--secondary)' }}>No se encontraron especialistas.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Doctors;
