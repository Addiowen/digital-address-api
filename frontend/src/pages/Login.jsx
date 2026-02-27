import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { api } from '../services/api';

export default function Login() {
  const [email, setEmail]       = useState('admin@digitaladdress.ke');
  const [password, setPassword] = useState('');
  const [error, setError]       = useState('');
  const [loading, setLoading]   = useState(false);
  const { login }               = useAuth();
  const navigate                = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      const res = await api.login(email, password);
      login(res.data.token);
      navigate('/');
    } catch (err) {
      setError(err.message || 'Invalid credentials. Please try again.');
    } finally { setLoading(false); }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', fontFamily: "'Outfit', sans-serif", background: 'linear-gradient(135deg, #e8f4fd 0%, #f0f7ff 30%, #fef9f0 65%, #f0fdf4 100%)', position: 'relative', overflow: 'hidden' }}>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap');
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

        .mesh-bg::before { content: ''; position: absolute; inset: 0; background: radial-gradient(ellipse 70% 50% at 15% 25%, rgba(99,179,237,0.22) 0%, transparent 55%), radial-gradient(ellipse 60% 50% at 85% 75%, rgba(154,230,180,0.2) 0%, transparent 55%), radial-gradient(ellipse 45% 55% at 55% 100%, rgba(252,211,77,0.12) 0%, transparent 50%); pointer-events: none; }

        /* Floating shapes */
        .float-shape { position: absolute; border-radius: 50%; filter: blur(40px); pointer-events: none; animation: float 8s ease-in-out infinite; }
        @keyframes float { 0%,100%{transform:translateY(0)} 50%{transform:translateY(-20px)} }

        /* Left panel */
        .left-panel { flex: 1; display: flex; flex-direction: column; justify-content: center; padding: 60px 64px; position: relative; z-index: 1; }

        /* Glass card */
        .glass-card { background: rgba(255,255,255,0.78); backdrop-filter: blur(32px) saturate(200%); -webkit-backdrop-filter: blur(32px) saturate(200%); border: 1px solid rgba(255,255,255,0.95); border-radius: 24px; padding: 40px; box-shadow: 0 8px 40px rgba(0,0,0,0.08), 0 1px 0 rgba(255,255,255,0.8) inset; }

        .field-label { display: block; font-size: 12px; font-weight: 600; color: #475569; letter-spacing: 0.05em; text-transform: uppercase; margin-bottom: 7px; }
        .field-input { width: 100%; padding: 12px 16px; background: rgba(248,250,252,0.9); border: 1.5px solid rgba(226,232,240,0.9); border-radius: 12px; font-size: 14px; color: #1e293b; font-family: 'Outfit', sans-serif; outline: none; transition: all 0.2s ease; }
        .field-input:focus { border-color: #22c55e; background: rgba(240,253,244,0.8); box-shadow: 0 0 0 3px rgba(34,197,94,0.12); }
        .field-input::placeholder { color: #cbd5e1; }

        .submit-btn { width: 100%; padding: 14px; background: linear-gradient(135deg, #16a34a, #15803d); border: none; border-radius: 13px; color: white; font-size: 15px; font-weight: 600; font-family: 'Outfit', sans-serif; cursor: pointer; transition: all 0.22s ease; letter-spacing: 0.01em; box-shadow: 0 4px 16px rgba(22,163,74,0.3), inset 0 1px 0 rgba(255,255,255,0.15); }
        .submit-btn:hover:not(:disabled) { transform: translateY(-1px); box-shadow: 0 8px 24px rgba(22,163,74,0.35), inset 0 1px 0 rgba(255,255,255,0.15); }
        .submit-btn:active:not(:disabled) { transform: translateY(0); }
        .submit-btn:disabled { opacity: 0.6; cursor: not-allowed; }

        .error-box { background: rgba(254,242,242,0.9); border: 1px solid rgba(252,165,165,0.6); border-radius: 10px; padding: 11px 14px; font-size: 13px; color: #dc2626; display: flex; align-items: center; gap: 8px; }

        .feature-item { display: flex; align-items: flex-start; gap: 14px; }
        .feature-icon { width: 40px; height: 40px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }

        .card-enter { animation: cardIn 0.55s cubic-bezier(0.16,1,0.3,1); }
        @keyframes cardIn { from { opacity:0; transform: translateY(20px) scale(0.98); } to { opacity:1; transform: translateY(0) scale(1); } }
        @keyframes spin { to { transform: rotate(360deg); } }

        .stat-chip { display: inline-flex; align-items: center; gap: 6px; padding: 6px 14px; background: rgba(255,255,255,0.7); border: 1px solid rgba(255,255,255,0.9); border-radius: 20px; font-size: 13px; color: #475569; backdrop-filter: blur(8px); }
      `}</style>

      {/* Background */}
      <div className="mesh-bg" style={{ position: 'absolute', inset: 0 }} />
      <div className="float-shape" style={{ width: 320, height: 320, background: 'rgba(134,239,172,0.25)', top: '5%', left: '10%', animationDelay: '0s' }} />
      <div className="float-shape" style={{ width: 240, height: 240, background: 'rgba(147,197,253,0.2)', bottom: '10%', right: '15%', animationDelay: '-3s' }} />
      <div className="float-shape" style={{ width: 180, height: 180, background: 'rgba(253,230,138,0.2)', top: '60%', left: '35%', animationDelay: '-5s' }} />

      {/* Left panel — branding */}
      <div className="left-panel" style={{ maxWidth: 560 }}>
        <div style={{ marginBottom: 48 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 40 }}>
            <div style={{ width: 44, height: 44, borderRadius: 14, background: 'linear-gradient(135deg, #16a34a, #15803d)', display: 'flex', alignItems: 'center', justifyContent: 'center', boxShadow: '0 6px 20px rgba(22,163,74,0.3)' }}>
              <svg width="22" height="22" fill="none" stroke="white" strokeWidth="2" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg>
            </div>
            <div>
              <div style={{ fontSize: 17, fontWeight: 700, color: '#0f172a' }}>Digital Address Kenya</div>
              <div style={{ fontSize: 12, color: '#64748b' }}>Admin Management Portal</div>
            </div>
          </div>

          <h1 style={{ fontSize: 42, fontWeight: 700, color: '#0f172a', letterSpacing: '-1.5px', lineHeight: 1.15, marginBottom: 16 }}>
            Powering last-mile<br />
            <span style={{ color: '#16a34a' }}>delivery in Kenya.</span>
          </h1>
          <p style={{ fontSize: 16, color: '#64748b', lineHeight: 1.7, maxWidth: 420 }}>
            Manage tenants, monitor digital addresses, and track delivery outcomes across East Africa from one unified dashboard.
          </p>
        </div>

        {/* Features */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: 20, marginBottom: 40 }}>
          {[
            { icon: '📍', color: 'rgba(34,197,94,0.12)', border: 'rgba(34,197,94,0.2)', title: 'GPS-based Digital Addresses', desc: 'Unique codes for every location in Kenya' },
            { icon: '🏢', color: 'rgba(59,130,246,0.1)', border: 'rgba(59,130,246,0.2)', title: 'Multi-tenant Architecture', desc: 'Isolated API keys and address scopes per business' },
            { icon: '📦', color: 'rgba(245,158,11,0.1)', border: 'rgba(245,158,11,0.2)', title: 'Delivery Intelligence', desc: 'Auto-verification after 3 successful deliveries' },
          ].map(({ icon, color, border, title, desc }) => (
            <div key={title} className="feature-item">
              <div className="feature-icon" style={{ background: color, border: `1px solid ${border}` }}>
                <span style={{ fontSize: 18 }}>{icon}</span>
              </div>
              <div>
                <div style={{ fontSize: 14, fontWeight: 600, color: '#1e293b', marginBottom: 2 }}>{title}</div>
                <div style={{ fontSize: 13, color: '#64748b' }}>{desc}</div>
              </div>
            </div>
          ))}
        </div>

        {/* Stats */}
        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          {['🇰🇪 Kenya-first', '🔒 JWT + API Key Auth', '⚡ PostGIS powered'].map(s => (
            <div key={s} className="stat-chip">{s}</div>
          ))}
        </div>
      </div>

      {/* Right panel — form */}
      <div style={{ flex: 1, display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '32px', position: 'relative', zIndex: 1 }}>
        <div className="card-enter" style={{ width: '100%', maxWidth: 420 }}>
          <div className="glass-card">
            <div style={{ marginBottom: 32 }}>
              <h2 style={{ fontSize: 24, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.5px' }}>Sign in</h2>
              <p style={{ fontSize: 14, color: '#94a3b8', marginTop: 5 }}>Access the admin portal</p>
            </div>

            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
              <div>
                <label className="field-label">Email address</label>
                <input className="field-input" type="email" value={email} onChange={e => setEmail(e.target.value)} required placeholder="you@digitaladdress.ke" />
              </div>
              <div>
                <label className="field-label">Password</label>
                <input className="field-input" type="password" value={password} onChange={e => setPassword(e.target.value)} required placeholder="••••••••" autoComplete="current-password" />
              </div>

              {error && (
                <div className="error-box">
                  <svg width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
                  {error}
                </div>
              )}

              <button type="submit" disabled={loading} className="submit-btn">
                {loading ? (
                  <span style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: 10 }}>
                    <span style={{ width: 16, height: 16, border: '2px solid rgba(255,255,255,0.35)', borderTopColor: 'white', borderRadius: '50%', display: 'inline-block', animation: 'spin 0.7s linear infinite' }} />
                    Authenticating...
                  </span>
                ) : 'Sign in to Dashboard →'}
              </button>
            </form>

            <div style={{ marginTop: 24, paddingTop: 20, borderTop: '1px solid rgba(226,232,240,0.6)', textAlign: 'center' }}>
              <span style={{ fontSize: 12, color: '#94a3b8' }}>Secure admin access · Digital Address Kenya v1.0</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
