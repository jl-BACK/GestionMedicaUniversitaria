import React, { useState, useEffect } from 'react';
import { doctorService } from '../api/doctorService';
import { specialtyService } from '../api/specialtyService';
import type { CreateDoctorRequest, Specialty } from '../types';

interface DoctorFormProps {
  onSuccess: () => void;
  onCancel: () => void;
  doctor?: import('../types').Doctor | null;
}

/**
 * Componente de formulario para crear o editar la información de un médico.
 */
const DoctorForm: React.FC<DoctorFormProps> = ({ onSuccess, onCancel, doctor = null }) => {
  const [formData, setFormData] = useState<CreateDoctorRequest>({
    fullName: '',
    licenseNumber: '',
    specialtyId: 0,
    email: '',
    phone: ''
  });
  const [specialties, setSpecialties] = useState<Specialty[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    specialtyService.findAll().then(setSpecialties);
  }, []);

  useEffect(() => {
    if (doctor) {
      setFormData({
        fullName: doctor.fullName || '',
        licenseNumber: doctor.licenseNumber || '',
        specialtyId: doctor.specialty?.id || 0,
        email: doctor.email || '',
        phone: doctor.phone || ''
      });
    }
  }, [doctor]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ 
      ...prev, 
      [name]: name === 'specialtyId' ? parseInt(value) : value 
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (formData.specialtyId === 0) {
      setError('Por favor seleccione una especialidad');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      if (doctor && doctor.id) {
        await doctorService.update(doctor.id, formData);
      } else {
        await doctorService.create(formData);
      }
      onSuccess();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al registrar el doctor');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem', fontSize: '0.9rem' }}>{error}</div>}
      
      <div className="form-group">
        <label>Nombre Completo</label>
        <input name="fullName" value={formData.fullName} onChange={handleChange} required placeholder="Ej: Dr. Carlos Martínez" />
      </div>

      <div className="form-group">
        <label>Número de Licencia</label>
        <input name="licenseNumber" value={formData.licenseNumber} onChange={handleChange} required placeholder="Ej: LIC-12345" />
      </div>
      
      <div className="form-group">
        <label>Especialidad</label>
        <select name="specialtyId" value={formData.specialtyId} onChange={handleChange} required>
          <option value="0">Seleccione una especialidad...</option>
          {specialties.map(s => (
            <option key={s.id} value={s.id}>{s.name}</option>
          ))}
        </select>
      </div>
      
      <div className="form-group">
        <label>Correo Electrónico</label>
        <input type="email" name="email" value={formData.email} onChange={handleChange} required placeholder="carlos.martinez@universidad.edu" />
      </div>
      
      <div className="form-group">
        <label>Teléfono</label>
        <input name="phone" value={formData.phone} onChange={handleChange} required placeholder="Ej: +57 310..." />
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
          Cancelar
        </button>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Guardando...' : (doctor ? 'Guardar cambios' : 'Registrar Doctor')}
        </button>
      </div>
    </form>
  );
};

export default DoctorForm;
