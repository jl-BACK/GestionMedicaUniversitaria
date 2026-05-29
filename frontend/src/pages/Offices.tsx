import React, { useEffect, useState } from 'react';
import { officeService, type Office } from '../api/officeService';
import { Building2, CheckCircle2, XCircle, Search, Plus } from 'lucide-react';
import Modal from '../components/Modal';
import OfficeForm from '../components/OfficeForm';

/**
 * Página de gestión de consultorios que permite visualizar su disponibilidad y editar su información.
 */
const Offices: React.FC = () => {
  const [offices, setOffices] = useState<Office[]>([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedOffice, setSelectedOffice] = useState<Office | undefined>();

  const fetchOffices = () => {
    setLoading(true);
    officeService.findAll()
      .then(setOffices)
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchOffices();
  }, []);

  const handleCreate = () => {
    setSelectedOffice(undefined);
    setIsModalOpen(true);
  };

  const handleEdit = (office: Office) => {
    setSelectedOffice(office);
    setIsModalOpen(true);
  };

  const handleSuccess = () => {
    setIsModalOpen(false);
    fetchOffices();
  };

  const getStatusBadge = (status: string) => {
    const isAvailable = status === 'ACTIVE';
    return (
      <span style={{ 
        backgroundColor: isAvailable ? 'rgba(40, 167, 69, 0.15)' : 'rgba(220, 53, 69, 0.15)', 
        color: isAvailable ? '#155724' : '#721c24', 
        padding: '0.35rem 0.85rem', 
        borderRadius: '20px', 
        fontSize: '0.75rem',
        fontWeight: '700',
        display: 'inline-flex',
        alignItems: 'center',
        gap: '0.4rem',
        textTransform: 'uppercase',
        letterSpacing: '0.025em'
      }}>
        {isAvailable ? <CheckCircle2 size={14} /> : <XCircle size={14} />}
        {isAvailable ? 'Activo' : 'Inactivo'}
      </span>
    );
  };

  return (
    <div className="offices-page">
      <header className="page-header justify-between flex align-center" style={{ marginBottom: '2.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Gestión de Consultorios</h1>
          <p style={{ color: 'var(--secondary)' }}>Control de disponibilidad y estado de los espacios físicos.</p>
        </div>
        <button className="btn btn-primary" onClick={handleCreate}>
          <Plus size={20} />
          Nuevo Consultorio
        </button>
      </header>

      <Modal 
        isOpen={isModalOpen} 
        onClose={() => setIsModalOpen(false)} 
        title={selectedOffice ? "Editar Consultorio" : "Registrar Nuevo Consultorio"}
      >
        <OfficeForm 
          office={selectedOffice}
          onSuccess={handleSuccess} 
          onCancel={() => setIsModalOpen(false)} 
        />
      </Modal>

      <div className="card" style={{ padding: '0' }}>
        <div className="table-actions flex justify-between align-center" style={{ padding: '1.5rem 2rem' }}>
          <div className="search-bar flex align-center gap-2" style={{ backgroundColor: 'var(--gray-100)', padding: '0.75rem 1.25rem', borderRadius: 'var(--border-radius-sm)', width: '350px', border: '1px solid var(--gray-200)' }}>
            <Search size={18} color="var(--secondary)" />
            <input type="text" placeholder="Buscar consultorio..." style={{ background: 'none', border: 'none', outline: 'none', width: '100%', fontSize: '0.95rem' }} />
          </div>
        </div>

        {loading ? (
          <div style={{ padding: '4rem', textAlign: 'center' }}>
            <p className="text-center" style={{ color: 'var(--secondary)' }}>Cargando consultorios...</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Número</th>
                <th>Ubicación</th>
                <th>Descripción</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {offices.length > 0 ? offices.map(office => (
                <tr key={office.id}>
                  <td>
                    <div className="flex align-center gap-2">
                      <div style={{ backgroundColor: 'rgba(0, 74, 153, 0.1)', padding: '0.5rem', borderRadius: '10px', display: 'flex' }}>
                        <Building2 size={18} color="var(--primary)" />
                      </div>
                      <strong style={{ fontSize: '1rem' }}>{office.number}</strong>
                    </div>
                  </td>
                  <td>{office.location}</td>
                  <td style={{ color: 'var(--secondary)', fontSize: '0.9rem' }}>{office.description}</td>
                  <td>{getStatusBadge(office.status)}</td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      <button className="btn btn-secondary" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem' }} onClick={() => handleEdit(office)}>
                        Editar
                      </button>
                      <button className="btn" style={{ padding: '0.4rem 0.8rem', fontSize: '0.85rem', color: 'var(--danger)', border: '1px solid var(--danger)', background: 'transparent' }} onClick={async () => {
                        if (!window.confirm('¿Eliminar este consultorio?')) return;
                        try {
                          await officeService.delete(office.id);
                          fetchOffices();
                        } catch (err: any) {
                          alert(err.response?.data?.message || 'Error al eliminar');
                        }
                      }}>
                        Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              )) : (
                <tr>
                  <td colSpan={5} style={{ padding: '4rem', textAlign: 'center', color: 'var(--secondary)' }}>No se encontraron consultorios.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
};

export default Offices;
