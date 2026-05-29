import React, { useState } from 'react';
import { scheduleService, type DoctorSchedule } from '../api/scheduleService';

interface Props {
  doctorId: number;
  onSaved?: (schedule: DoctorSchedule) => void;
}

const days = [
  { value: 'MONDAY', label: 'Lunes' },
  { value: 'TUESDAY', label: 'Martes' },
  { value: 'WEDNESDAY', label: 'Miércoles' },
  { value: 'THURSDAY', label: 'Jueves' },
  { value: 'FRIDAY', label: 'Viernes' },
  { value: 'SATURDAY', label: 'Sábado' },
  { value: 'SUNDAY', label: 'Domingo' }
];

/**
 * Componente de formulario para añadir un nuevo horario de atención a un médico.
 */
const DoctorScheduleForm: React.FC<Props> = ({ doctorId, onSaved }) => {
  const [form, setForm] = useState({ dayOfWeek: 'MONDAY', startTime: '09:00', endTime: '17:00' });
  const [loading, setLoading] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    try {
      const schedule = await scheduleService.create(doctorId, {
        dayOfWeek: form.dayOfWeek,
        startTime: form.startTime,
        endTime: form.endTime
      });
      setForm({ dayOfWeek: 'MONDAY', startTime: '09:00', endTime: '17:00' });
      onSaved && onSaved(schedule);
    } catch (err: any) {
      alert(err.response?.data?.message || 'Error al guardar horario');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="card" style={{ display: 'flex', gap: '1rem', alignItems: 'flex-end', marginBottom: '1.5rem', padding: '1rem', backgroundColor: 'var(--gray-100)', boxShadow: 'none', border: '1px solid var(--gray-200)' }}>
      <div style={{ flex: 1 }}>
        <label style={{ display: 'block', fontSize: '0.8rem', marginBottom: '0.3rem', fontWeight: 'bold' }}>Día</label>
        <select name="dayOfWeek" value={form.dayOfWeek} onChange={handleChange} style={{ width: '100%', padding: '0.5rem', borderRadius: '8px', border: '1px solid var(--gray-300)' }}>
          {days.map(d => <option key={d.value} value={d.value}>{d.label}</option>)}
        </select>
      </div>

      <div style={{ flex: 1 }}>
        <label style={{ display: 'block', fontSize: '0.8rem', marginBottom: '0.3rem', fontWeight: 'bold' }}>Inicio</label>
        <input type="time" name="startTime" value={form.startTime} onChange={handleChange} required style={{ width: '100%', padding: '0.5rem', borderRadius: '8px', border: '1px solid var(--gray-300)' }} />
      </div>

      <div style={{ flex: 1 }}>
        <label style={{ display: 'block', fontSize: '0.8rem', marginBottom: '0.3rem', fontWeight: 'bold' }}>Fin</label>
        <input type="time" name="endTime" value={form.endTime} onChange={handleChange} required style={{ width: '100%', padding: '0.5rem', borderRadius: '8px', border: '1px solid var(--gray-300)' }} />
      </div>

      <button type="submit" className="btn btn-primary" disabled={loading} style={{ padding: '0.5rem 1rem' }}>
        {loading ? '...' : 'Añadir'}
      </button>
    </form>
  );
};

export default DoctorScheduleForm;
