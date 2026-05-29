import React, { useState } from 'react';
import { specialtyService } from '../api/specialtyService';

interface SpecialtyFormProps {
  onSuccess: () => void;
  onCancel: () => void;
}

/**
 * Componente de formulario para registrar nuevas especialidades médicas.
 */
const SpecialtyForm: React.FC<SpecialtyFormProps> = ({ onSuccess, onCancel }) => {
  const [formData, setFormData] = useState({
    name: '',
    description: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      await specialtyService.create(formData);
      onSuccess();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al crear la especialidad');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem', fontSize: '0.9rem' }}>{error}</div>}

      <div className="form-group">
        <label>Nombre de la Especialidad</label>
        <input name="name" value={formData.name} onChange={handleChange} required placeholder="Ej: Cardiología, Pediatría" />
      </div>
      
      <div className="form-group">
        <label>Descripción</label>
        <textarea 
          name="description" 
          value={formData.description} 
          onChange={handleChange} 
          placeholder="Descripción breve..."
          style={{ width: '100%', padding: '0.5rem', borderRadius: 'var(--border-radius)', border: '1px solid var(--gray-300)' }}
        />
      </div>

      <div className="form-actions" style={{ marginTop: '2rem' }}>
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
          Cancelar
        </button>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Guardando...' : 'Crear Especialidad'}
        </button>
      </div>
    </form>
  );
};

export default SpecialtyForm;
