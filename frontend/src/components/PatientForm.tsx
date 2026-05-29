import React, { useState, useEffect } from 'react';
import { patientService } from '../api/patientService';
import type { CreatePatientRequest } from '../types';

interface PatientFormProps {
  onSuccess: () => void;
  onCancel: () => void;
  patient?: import('../types').Patient | null;
}

/**
 * Componente de formulario para gestionar la información de los pacientes.
 */
const PatientForm: React.FC<PatientFormProps> = ({ onSuccess, onCancel, patient = null }) => {
  const [formData, setFormData] = useState<CreatePatientRequest>({
    fullName: '',
    documentNumber: '',
    email: '',
    phone: ''
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (patient) {
      setFormData({
        fullName: patient.fullName || '',
        documentNumber: patient.documentNumber || '',
        email: patient.email || '',
        phone: patient.phone || ''
      });
    }
  }, [patient]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);
    try {
      if (patient && patient.id) {
        await patientService.update(patient.id, formData);
      } else {
        await patientService.create(formData);
      }
      onSuccess();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al crear el paciente');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem', fontSize: '0.9rem' }}>{error}</div>}

      <div className="form-group">
        <label>Nombre completo</label>
        <input name="fullName" value={formData.fullName} onChange={handleChange} required placeholder="Ej: Juan Pérez" />
      </div>
      
      <div className="form-group">
        <label>Número de Documento</label>
        <input name="documentNumber" value={formData.documentNumber} onChange={handleChange} required placeholder="Ej: 12345678" />
      </div>
      
      <div className="form-group">
        <label>Correo Electrónico</label>
        <input type="email" name="email" value={formData.email} onChange={handleChange} required placeholder="juan.perez@example.com" />
      </div>
      
      <div className="form-group">
        <label>Teléfono</label>
        <input name="phone" value={formData.phone} onChange={handleChange} required placeholder="Ej: +57 300..." />
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
          Cancelar
        </button>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Guardando...' : (patient ? 'Guardar cambios' : 'Registrar Paciente')}
        </button>
      </div>
    </form>
  );
};

export default PatientForm;
