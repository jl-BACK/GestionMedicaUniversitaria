import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authService } from '../api/authService';
import { LogIn, CalendarCheck, UserPlus } from 'lucide-react';

/**
 * Página de inicio de sesión y registro de usuarios para el sistema.
 */
const Login: React.FC = () => {
  const [isLogin, setIsLogin] = useState(true); // Toggle entre login y registro
  const [username, setUsername] = useState('');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [documentNumber, setDocumentNumber] = useState('');
  const [phone, setPhone] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const resetForm = () => {
    setUsername('');
    setName('');
    setEmail('');
    setPassword('');
    setDocumentNumber('');
    setPhone('');
    setError('');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
     if (isLogin) {
         await authService.login(username, password);
     } else {
         await authService.register({ name, email, password, documentNumber, phone });
     }
      navigate('/');
    } catch (err: any) {
      setError(isLogin
        ? 'Credenciales inválidas. Por favor intente de nuevo.'
        : 'Error al registrar. Verifique los datos e intente de nuevo.'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{
      height: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      backgroundColor: '#f4f7f6'
    }}>
      <div className="card" style={{ width: '100%', maxWidth: '400px', padding: '2.5rem' }}>
        <div className="text-center" style={{ marginBottom: '2.5rem' }}>
          <div style={{ 
            backgroundColor: 'var(--primary)', 
            width: '64px', 
            height: '64px', 
            borderRadius: '16px', 
            margin: '0 auto 1.5rem', 
            display: 'flex', 
            alignItems: 'center', 
            justifyContent: 'center',
            boxShadow: '0 8px 20px rgba(0, 74, 153, 0.25)'
          }}>
            <CalendarCheck size={32} color="var(--white)" />
          </div>
          <h1 style={{ fontSize: '2rem', fontWeight: '800', marginBottom: '0.25rem', letterSpacing: '-0.025em' }}>
            SIAU<span style={{ color: 'var(--secondary)', fontWeight: '400' }}>Salud</span>
          </h1>
          <p style={{ color: 'var(--secondary)', fontSize: '0.95rem' }}>
            {isLogin ? 'Sistema Integral de Agendamiento Universitario' : 'Únete a nuestra red de salud universitaria'}
          </p>
        </div>

        {error && (
          <div style={{
            backgroundColor: '#fff1f0',
            border: '1px solid var(--danger)',
            color: 'var(--danger)',
            padding: '0.75rem',
            borderRadius: 'var(--border-radius)',
            marginBottom: '1.5rem',
            fontSize: '0.9rem'
          }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>

          {/* Campos exclusivos del registro */}
          {!isLogin && (
            <>
              <div className="form-group">
                <label>Nombre completo</label>
                <input
                  type="text"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                  placeholder="Ingrese su nombre"
                />
              </div>

              <div className="form-group">
                <label>Correo electrónico</label>
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  placeholder="correo@ejemplo.com"
                />
              </div>

              <div className="form-group">
                    <label>Número de documento</label>
                    <input type="text" value={documentNumber} onChange={(e) => setDocumentNumber(e.target.value)} required placeholder="Ingrese su documento" />
              </div>

              <div className="form-group">
                    <label>Teléfono</label>
                    <input type="text" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="Ingrese su teléfono" />
              </div>
            </>
          )}

          {/* Campo exclusivo del login */}
          {isLogin && (
            <div className="form-group">
              <label>Usuario</label>
              <input
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                placeholder="Ingrese su usuario"
              />
            </div>
          )}

          <div className="form-group" style={{ marginBottom: '2rem' }}>
            <label>Contraseña</label>
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              placeholder="********"
            />
          </div>

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', justifyContent: 'center', padding: '0.8rem' }}
            disabled={loading}
          >
            {loading ? (isLogin ? 'Iniciando...' : 'Registrando...') : (
              isLogin ? (
                <><LogIn size={20} /> Iniciar Sesión</>
              ) : (
                <><UserPlus size={20} /> Registrarse</>
              )
            )}
          </button>
        </form>

        {/* Toggle entre login y registro */}
        <div style={{ textAlign: 'center', marginTop: '1.5rem' }}>
          <span style={{ color: 'var(--secondary)', fontSize: '0.9rem' }}>
            {isLogin ? '¿No tienes cuenta? ' : '¿Ya tienes cuenta? '}
          </span>
          <button
            onClick={() => { setIsLogin(!isLogin); resetForm(); }}
            style={{
              background: 'none',
              border: 'none',
              color: 'var(--primary)',
              cursor: 'pointer',
              fontSize: '0.9rem',
              fontWeight: '600',
              padding: 0
            }}
          >
            {isLogin ? 'Regístrate aquí' : 'Inicia sesión aquí'}
          </button>
        </div>

      </div>
    </div>
  );
};

export default Login;