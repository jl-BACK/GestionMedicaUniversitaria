import React, { useEffect, useState } from 'react';
import Modal from './Modal';
import { scheduleService, type DoctorSchedule } from '../api/scheduleService';
import DoctorScheduleForm from './DoctorScheduleForm';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  doctorId: number | null;
  doctorName?: string;
}

/**
 * Componente modal que muestra y permite gestionar los horarios de un médico específico.
 */
const DoctorScheduleModal: React.FC<Props> = ({ isOpen, onClose, doctorId, doctorName }) => {
  const [schedules, setSchedules] = useState<DoctorSchedule[]>([]);
  const [loading, setLoading] = useState(false);

  const fetchSchedules = async (id: number) => {
    setLoading(true);
    try {
      const data = await scheduleService.findByDoctor(id);
      setSchedules(data);
    } catch (err) {
      console.error(err);
      setSchedules([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (isOpen && doctorId) {
      fetchSchedules(doctorId);
    }
  }, [isOpen, doctorId]);

  useEffect(() => {
    if (!isOpen) {
      setSchedules([]);
    }
  }, [isOpen]);

  return (
    <Modal isOpen={isOpen} onClose={onClose} title={`Horarios - ${doctorName || ''}`}>
      {!doctorId ? (
        <p>Seleccionando doctor...</p>
      ) : (
        <div>
          <DoctorScheduleForm doctorId={doctorId} onSaved={() => fetchSchedules(doctorId)} />

          {loading ? (
            <p className="text-center" style={{ padding: '1rem' }}>Cargando horarios...</p>
          ) : (
            <div style={{ marginTop: '1rem' }}> 
              {schedules.length === 0 ? (
                <p style={{ textAlign: 'center', color: 'var(--secondary)', padding: '1rem' }}>
                  No hay horarios configurados para este doctor.
                </p>
              ) : (
                <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                  <thead>
                    <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--gray-200)' }}>
                      <th style={{ padding: '0.6rem' }}>Día</th>
                      <th style={{ padding: '0.6rem' }}>Horario</th>
                      <th style={{ padding: '0.6rem' }}>Acciones</th>
                    </tr>
                  </thead>
                  <tbody>
                    {schedules.map(s => (
                      <tr key={s.id} style={{ borderBottom: '1px solid var(--gray-200)' }}>
                        <td style={{ padding: '0.6rem', fontSize: '0.9rem' }}>
                          <strong>{s.dayOfWeek}</strong>
                        </td>
                        <td style={{ padding: '0.6rem', fontSize: '0.9rem' }}>
                          {s.startTime} - {s.endTime}
                        </td>
                        <td style={{ padding: '0.6rem' }}>
                           {/* Aquí se podría añadir opción de eliminar si existiera en el service */}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          )}
        </div>
      )}
    </Modal>
  );
};

export default DoctorScheduleModal;
