import React, { useState, useEffect } from 'react';
import { officeService, type Office } from '../api/officeService';

interface OfficeFormProps {
  office?: Office;
  onSuccess: () => void;
  onCancel: () => void;
}

/**
 * Componente de formulario para la creación y edición de consultorios.
 */
const OfficeForm: React.FC<OfficeFormProps> = ({ office, onSuccess, onCancel }) => {
  const [formData, setFormData] = useState({
    number: office?.number || '',
    location: office?.location || '',
    description: office?.description || '',
    status: office?.status || 'ACTIVE'
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (office) {
        await officeService.update(office.id, formData);
      } else {
        await officeService.create(formData);
      }
      onSuccess();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al guardar el consultorio');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem', fontSize: '0.9rem' }}>{error}</div>}

      <div className="form-group">
        <label>Número de Consultorio</label>
        <input 
          name="number" 
          value={formData.number} 
          onChange={handleChange} 
          required 
          disabled={!!office}
          placeholder="Ej: 101, A-12" 
        />
      </div>
      
      <div className="form-group">
        <label>Ubicación / Piso</label>
        <input 
          name="location" 
          value={formData.location} 
          onChange={handleChange} 
          required 
          placeholder="Ej: Piso 1, Ala Norte" 
        />
      </div>
      
      <div className="form-group">
        <label>Descripción</label>
        <textarea 
          name="description" 
          value={formData.description} 
          onChange={handleChange} 
          placeholder="Detalles adicionales..."
          style={{ width: '100%', padding: '0.5rem', borderRadius: 'var(--border-radius)', border: '1px solid var(--gray-300)' }}
        />
      </div>

      {office && (
        <div className="form-group">
          <label>Estado</label>
          <select name="status" value={formData.status} onChange={handleChange}>
            <option value="ACTIVE">Activo</option>
            <option value="INACTIVE">Inactivo</option>
          </select>
        </div>
      )}

      <div className="form-actions" style={{ marginTop: '2rem' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
          Cancelar
        </button>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Guardando...' : (office ? 'Actualizar Consultorio' : 'Crear Consultorio')}
        </button>
      </div>
    </form>
  );
};

export default OfficeForm;
