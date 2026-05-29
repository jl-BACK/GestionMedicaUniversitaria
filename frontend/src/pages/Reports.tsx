import React, { useEffect, useState } from 'react';
import { reportService, type DoctorProductivity, type OfficeOccupancy } from '../api/reportService';
import { BarChart3, TrendingUp, Hotel } from 'lucide-react';

/**
 * Página de reportes que visualiza estadísticas de productividad médica y ocupación de consultorios.
 */
const Reports: React.FC = () => {
  const [productivity, setProductivity] = useState<DoctorProductivity[]>([]);
  const [occupancy, setOccupancy] = useState<OfficeOccupancy[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      reportService.getDoctorProductivity(),
      reportService.getOfficeOccupancy()
    ]).then(([p, o]) => {
      setProductivity(p);
      setOccupancy(o);
    }).finally(() => setLoading(false));
  }, []);

  return (
    <div className="reports-page">
      <header className="page-header" style={{ marginBottom: '2.5rem' }}>
        <h1 style={{ fontSize: '1.75rem', fontWeight: '800', marginBottom: '0.5rem' }}>Reportes y Estadísticas</h1>
        <p style={{ color: 'var(--secondary)' }}>Análisis de productividad y ocupación del sistema.</p>
      </header>

      {loading ? (
        <div style={{ padding: '4rem', textAlign: 'center' }}>
          <p className="text-center" style={{ color: 'var(--secondary)' }}>Generando reportes...</p>
        </div>
      ) : (
        <div className="reports-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', gap: '2rem' }}>
          
          {/* Card: Productividad de Doctores */}
          <div className="card" style={{ padding: '2rem' }}>
            <div className="flex align-center gap-3" style={{ marginBottom: '2rem' }}>
              <div style={{ padding: '0.75rem', borderRadius: '12px', backgroundColor: 'rgba(0, 74, 153, 0.1)' }}>
                <TrendingUp size={24} color="var(--primary)" />
              </div>
              <h2 style={{ margin: 0, fontSize: '1.25rem', fontWeight: '700' }}>Productividad de Doctores</h2>
            </div>
            <div className="report-list">
              {productivity.length > 0 ? productivity.map(doc => (
                <div key={doc.doctorId} style={{ marginBottom: '1.5rem' }}>
                  <div className="flex justify-between" style={{ marginBottom: '0.6rem' }}>
                    <span style={{ fontWeight: '600' }}>{doc.doctorName}</span>
                    <span style={{ color: 'var(--secondary)', fontWeight: '700', fontSize: '0.9rem' }}>{doc.appointmentsCount} citas</span>
                  </div>
                  <div style={{ backgroundColor: 'var(--gray-100)', height: '12px', borderRadius: '6px', border: '1px solid var(--gray-200)' }}>
                    <div style={{ 
                      backgroundColor: 'var(--primary)', 
                      height: '100%', 
                      borderRadius: '6px', 
                      width: `${Math.min((doc.appointmentsCount / 20) * 100, 100)}%`,
                      transition: 'width 1s ease-out'
                    }}></div>
                  </div>
                </div>
              )) : <p className="text-center" style={{ color: 'var(--secondary)', padding: '2rem' }}>No hay datos de productividad disponibles.</p>}
            </div>
          </div>

          {/* Card: Ocupación de Consultorios */}
          <div className="card" style={{ padding: '2rem' }}>
            <div className="flex align-center gap-3" style={{ marginBottom: '2rem' }}>
              <div style={{ padding: '0.75rem', borderRadius: '12px', backgroundColor: 'rgba(40, 167, 69, 0.1)' }}>
                <Hotel size={24} color="var(--success)" />
              </div>
              <h2 style={{ margin: 0, fontSize: '1.25rem', fontWeight: '700' }}>Ocupación de Consultorios</h2>
            </div>
            <div className="report-list">
              {occupancy.length > 0 ? occupancy.map(off => (
                <div key={off.officeId} style={{ marginBottom: '1.5rem' }}>
                  <div className="flex justify-between" style={{ marginBottom: '0.6rem' }}>
                    <span style={{ fontWeight: '600' }}>{off.officeName}</span>
                    <span style={{ 
                      color: off.occupancyPercentage > 80 ? 'var(--danger)' : 'var(--success)',
                      fontWeight: '700',
                      fontSize: '0.9rem'
                    }}>
                      {off.occupancyPercentage}%
                    </span>
                  </div>
                  <div style={{ backgroundColor: 'var(--gray-100)', height: '12px', borderRadius: '6px', border: '1px solid var(--gray-200)' }}>
                    <div style={{ 
                      backgroundColor: off.occupancyPercentage > 80 ? 'var(--danger)' : 'var(--success)', 
                      height: '100%', 
                      borderRadius: '6px', 
                      width: `${off.occupancyPercentage}%`,
                      transition: 'width 1s ease-out'
                    }}></div>
                  </div>
                </div>
              )) : <p className="text-center" style={{ color: 'var(--secondary)', padding: '2rem' }}>No hay datos de ocupación disponibles.</p>}
            </div>
          </div>

          <div className="card" style={{ gridColumn: '1 / -1', padding: '2rem', display: 'flex', alignItems: 'center', gap: '1.5rem' }}>
            <div style={{ padding: '1rem', borderRadius: '12px', backgroundColor: 'rgba(23, 162, 184, 0.1)' }}>
              <BarChart3 size={32} color="var(--info)" />
            </div>
            <div>
              <h2 style={{ fontSize: '1.15rem', fontWeight: '700', marginBottom: '0.5rem' }}>Resumen de Eficiencia</h2>
              <p style={{ color: 'var(--secondary)', fontSize: '1rem', lineHeight: '1.5' }}>
                El sistema ha registrado un total de <strong style={{ color: 'var(--dark)' }}>{productivity.reduce((acc, curr) => acc + curr.appointmentsCount, 0)}</strong> citas exitosas este mes. 
                La ocupación promedio de la facultad es del <strong style={{ color: 'var(--dark)' }}>{occupancy.length > 0 ? (occupancy.reduce((acc, curr) => acc + curr.occupancyPercentage, 0) / occupancy.length).toFixed(1) : 0}%</strong>.
              </p>
            </div>
          </div>

        </div>
      )}
    </div>
  );
};

export default Reports;
