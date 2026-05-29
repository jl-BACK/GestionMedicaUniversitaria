import React, { useEffect, useState } from 'react';
import { specialtyService } from '../api/specialtyService';
import { appointmentTypeService } from '../api/appointmentTypeService';
import { Plus, Search, Tag, Trash2 } from 'lucide-react';
import Modal from '../components/Modal';
import SpecialtyForm from '../components/SpecialtyForm';
import AppointmentTypeForm from '../components/AppointmentTypeForm';

/**
 * Página de catálogo para la gestión de especialidades médicas y tipos de citas.
 */
const Catalogo: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'especialidades' | 'citas'>('especialidades');
  const [items, setItems] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);

  // Función para obtener datos según la pestaña activa
  const fetchData = async () => {
    setLoading(true);
    try {
      const service = activeTab === 'especialidades' ? specialtyService : appointmentTypeService;
      const data = await service.findAll();
      setItems(data);
    } catch (error) {
      console.error("Error al cargar datos:", error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [activeTab]);

  const handleDelete = async (id: number) => {
    if (window.confirm('¿Estás seguro de que deseas eliminar este elemento?')) {
      try {
        const service = activeTab === 'especialidades' ? specialtyService : appointmentTypeService;
        await service.delete(id);
        fetchData(); // Recargar la lista
      } catch (err: any) {
        const msg = err?.response?.data?.message || err?.message || 'Error al eliminar el elemento.';
        console.error('Delete error:', err);
        alert(msg);
      }
    }
  };

  return (
    <div className="catalogo-page">
      <header className="page-header justify-between flex align-center" style={{ marginBottom: '2.5rem' }}>
        <div>
          <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Catálogo</h1>
          <p style={{ color: 'var(--secondary)' }}>Gestión de {activeTab === 'especialidades' ? 'especialidades' : 'tipos de citas'}.</p>
        </div>
        <div className="flex align-center gap-2">
          <button
            className="btn btn-secondary"
            onClick={() => setActiveTab(activeTab === 'especialidades' ? 'citas' : 'especialidades')}
          >
            {activeTab === 'especialidades' ? 'Ver Tipos de Cita' : 'Ver Especialidades'}
          </button>
          <button className="btn btn-primary" onClick={() => setIsModalOpen(true)}>
            <Plus size={20} />
            Nueva {activeTab === 'especialidades' ? 'Especialidad' : 'Cita'}
          </button>
        </div>
      </header>


      <div className="card" style={{ padding: '0' }}>
        {loading ? (
          <div style={{ padding: '4rem', textAlign: 'center' }}>
            <p className="text-center" style={{ color: 'var(--secondary)' }}>Cargando catálogo...</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Descripción</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {items.length > 0 ? items.map(item => (
                <tr key={item.id}>
                  <td>
                    <div className="flex align-center gap-2">
                      <div style={{ backgroundColor: 'rgba(0, 74, 153, 0.1)', padding: '0.5rem', borderRadius: '10px', display: 'flex' }}>
                        <Tag size={18} color="var(--primary)" />
                      </div>
                      <span style={{ fontWeight: '600' }}>{item.name}</span>
                    </div>
                  </td>
                  <td style={{ color: 'var(--secondary)' }}>{item.description || 'Sin descripción'}</td>
                  <td>
                    <button onClick={() => handleDelete(item.id)} className="icon-btn" style={{ color: 'var(--danger)', backgroundColor: 'rgba(220, 53, 69, 0.1)', padding: '0.5rem', borderRadius: '8px' }} title="Eliminar">
                      <Trash2 size={18} />
                    </button>
                  </td>
                </tr>
              )) : (
                <tr>
                  <td colSpan={3} style={{ padding: '4rem', textAlign: 'center', color: 'var(--secondary)' }}>No hay registros encontrados.</td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      <Modal isOpen={isModalOpen} onClose={() => setIsModalOpen(false)} title={`Nuevo ${activeTab}`}>
        {activeTab === 'especialidades' ? (
          <SpecialtyForm onSuccess={fetchData} onCancel={() => setIsModalOpen(false)} />
        ) : (
          <AppointmentTypeForm onSuccess={fetchData} onCancel={() => setIsModalOpen(false)} />
        )}
      </Modal>
    </div>
  );
};

export default Catalogo;