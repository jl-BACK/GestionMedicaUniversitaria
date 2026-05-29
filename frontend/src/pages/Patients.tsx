import React, { useEffect, useState } from 'react';
import { patientService } from '../api/patientService';
import type { Patient } from '../types';
import { UserPlus, Search } from 'lucide-react';
import Modal from '../components/Modal';
import PatientForm from '../components/PatientForm';

/**
 * Página de gestión de pacientes para visualizar, registrar y editar la información de los usuarios.
 */
const Patients: React.FC = () => {
  const [patients, setPatients] = useState<Patient[]>([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingPatient, setEditingPatient] = useState<import('../types').Patient | null>(null);

  const fetchPatients = () => {
    setLoading(true);
    patientService.findAll()
      .then(setPatients)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchPatients();
  }, []);

  const handleCreateSuccess = () => {
    setIsModalOpen(false);
    setEditingPatient(null);
    fetchPatients();
  };

  return (
    <div className="patients-page">
      <header className="page-header justify-between flex align-center" style={{ marginBottom: '2.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Pacientes</h1>
          <p style={{ color: 'var(--secondary)' }}>Gestión de la base de datos de pacientes.</p>
        </div>
        <button className="btn btn-primary" onClick={() => { setEditingPatient(null); setIsModalOpen(true); }}>
          <UserPlus size={20} />
          Nuevo Paciente
        </button>
      </header>

      <Modal 
        isOpen={isModalOpen} 
        onClose={() => { setIsModalOpen(false); setEditingPatient(null); }} 
        title={editingPatient ? 'Editar Paciente' : 'Registrar Nuevo Paciente'}
      >
        <PatientForm 
          onSuccess={handleCreateSuccess} 
          onCancel={() => { setIsModalOpen(false); setEditingPatient(null); }} 
          patient={editingPatient}
        />
      </Modal>

      <div className="card" style={{ padding: '0' }}>
        <div className="table-actions flex justify-between align-center" style={{ padding: '1.5rem 2rem' }}>
          <div className="search-bar flex align-center gap-2" style={{ backgroundColor: 'var(--gray-100)', padding: '0.75rem 1.25rem', borderRadius: 'var(--border-radius-sm)', width: '350px', border: '1px solid var(--gray-200)' }}>
            <Search size={18} color="var(--secondary)" />
            <input type="text" placeholder="Buscar paciente..." style={{ background: 'none', border: 'none', outline: 'none', width: '100%', fontSize: '0.95rem' }} />
          </div>
        </div>

        {loading ? (
          <div style={{ padding: '4rem', textAlign: 'center' }}>
            <p className="text-center" style={{ color: 'var(--secondary)' }}>Cargando pacientes...</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Documento</th>
                <th>Email</th>
                <th>Teléfono</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {patients.length > 0 ? patients.map(patient => (
                <tr key={patient.id}>
                  <td style={{ fontWeight: '600' }}>{patient.fullName}</td>
                  <td>{patient.documentNumber}</td>
                  <td>{patient.email}</td>
                  <td>{patient.phone}</td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      <button className="btn btn-secondary" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }} onClick={() => { setEditingPatient(patient); setIsModalOpen(true); }}>Editar</button>
                      <button className="btn" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', color: 'var(--danger)', border: '1px solid var(--danger)', background: 'transparent' }} onClick={async () => {
                        if (!window.confirm('¿Eliminar este paciente?')) return;
                        try {
                          await patientService.delete(patient.id);
                          fetchPatients();
                        } catch (err: any) {
                          alert(err.response?.data?.message || 'Error al eliminar');
                        }
                      }}>Eliminar</button>
                    </div>
                  </td>
                </tr>
              )) : (
                <tr>
                  <td colSpan={5} style={{ padding: '4rem', textAlign: 'center', color: 'var(--secondary)' }}>No se encontraron pacientes.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Patients;
