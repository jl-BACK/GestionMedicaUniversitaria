import React, { useState, useEffect } from 'react';
import { appointmentService } from '../api/appointmentService';
import { patientService } from '../api/patientService';
import { doctorService } from '../api/doctorService';
import { appointmentTypeService, officeService, type AppointmentType, type Office } from '../api/masterDataService';
import type { CreateAppointmentRequest, Patient, Doctor } from '../types';

interface AppointmentFormProps {
  onSuccess: () => void;
  onCancel: () => void;
}

/**
 * Componente de formulario para la creación de nuevas citas médicas.
 */
const AppointmentForm: React.FC<AppointmentFormProps> = ({ onSuccess, onCancel }) => {
  const [formData, setFormData] = useState<CreateAppointmentRequest>({
    patientId: 0,
    doctorId: 0,
    startAt: '',
    appointmentTypeId: 0,
    officeId: 0
  });

  const [patients, setPatients] = useState<Patient[]>([]);
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [types, setTypes] = useState<AppointmentType[]>([]);
  const [offices, setOffices] = useState<Office[]>([]);
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([
      patientService.findAll(),
      doctorService.findAll(),
      appointmentTypeService.findAll(),
      officeService.findAll()
    ]).then(([p, d, t, o]) => {
      setPatients(p);
      setDoctors(d);
      setTypes(t);
      setOffices(o);
    });
  }, []);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setFormData(prev => ({ 
      ...prev, 
      [name]: name.endsWith('Id') ? parseInt(value) : value 
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.patientId || !formData.doctorId || !formData.appointmentTypeId || !formData.officeId) {
      setError('Por favor complete todos los campos');
      return;
    }
    setLoading(true);
    setError(null);
    try {
      await appointmentService.create(formData);
      onSuccess();
    } catch (err: any) {
      setError(err.response?.data?.message || 'Error al agendar la cita');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div style={{ color: 'var(--danger)', marginBottom: '1rem', fontSize: '0.9rem' }}>{error}</div>}
      
      <div className="form-group">
        <label>Paciente</label>
        <select name="patientId" value={formData.patientId} onChange={handleChange} required>
          <option value="0">Seleccione un paciente...</option>
          {patients.map(p => (
           <option key={p.id} value={p.id}>{p.fullName} ({p.documentNumber})</option>
          ))}
        </select>
      </div>
      
      <div className="form-group">
        <label>Doctor / Especialista</label>
        <select name="doctorId" value={formData.doctorId} onChange={handleChange} required>
          <option value="0">Seleccione un doctor...</option>
          {doctors.map(d => (
            <option key={d.id} value={d.id}>{d.fullName}-{d.specialty.name}</option>
          ))}
        </select>
      </div>

      <div className="form-group">
        <label>Tipo de Cita</label>
        <select name="appointmentTypeId" value={formData.appointmentTypeId} onChange={handleChange} required>
          <option value="0">Seleccione tipo...</option>
          {types.map(t => (
            <option key={t.id} value={t.id}>{t.name} ({t.durationMinutes} min)</option>
          ))}
        </select>
      </div>

      <div className="form-group">
        <label>Consultorio</label>
        <select name="officeId" value={formData.officeId} onChange={handleChange} required>
          <option value="0">Seleccione consultorio...</option>
          {offices.map(o => (
            <option key={o.id} value={o.id}>{o.number} - {o.location}</option>
          ))}
        </select>
      </div>
      
      <div className="form-group">
        <label>Fecha y Hora</label>
        <input type="datetime-local" name="startAt" value={formData.startAt} onChange={handleChange} required />
      </div>

      <div className="form-actions">
        <button type="button" className="btn btn-secondary" onClick={onCancel} disabled={loading}>
          Cancelar
        </button>
        <button type="submit" className="btn btn-primary" disabled={loading}>
          {loading ? 'Procesando...' : 'Agendar Cita'}
        </button>
      </div>
    </form>
  );
};

export default AppointmentForm;
