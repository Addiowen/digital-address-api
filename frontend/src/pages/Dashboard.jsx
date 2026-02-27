import React, { useEffect, useState } from 'react';
import { api } from '../services/api';
import { useNavigate } from 'react-router-dom';

function AnimatedNumber({ value }) {
  const [display, setDisplay] = useState(0);
  useEffect(() => {
    if (typeof value !== 'number') return;
    let start = 0; const end = value;
    const timer = setInterval(() => {
      start += Math.ceil(end / 60);
      if (start >= end) { setDisplay(end); clearInterval(timer); }
      else setDisplay(start);
    }, 16);
    return () => clearInterval(timer);
  }, [value]);
  return <>{typeof value === 'number' ? display.toLocaleString() : (value || '—')}</>;
}

const STATS = [
  { key: 'totalTenants',   label: 'Total Tenants',   sub: 'Registered businesses',  icon: TenantSVG,   grad: 'linear-gradient(135deg, #3b82f6, #1d4ed8)', shadow: 'rgba(59,130,246,0.25)' },
  { key: 'totalAddresses', label: 'Total Addresses',  sub: 'Across all tenants',     icon: PinSVG,      grad: 'linear-gradient(135deg, #16a34a, #15803d)', shadow: 'rgba(22,163,74,0.25)' },
  { key: 'platform',       label: 'Platform',         sub: 'Current version',        icon: PlatformSVG, grad: 'linear-gradient(135deg, #f59e0b, #d97706)', shadow: 'rgba(245,158,11,0.25)' },
];

function TenantSVG() { return <svg width="20" height="20" fill="none" stroke="white" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75"/></svg>; }
function PinSVG() { return <svg width="20" height="20" fill="none" stroke="white" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg>; }
function PlatformSVG() { return <svg width="20" height="20" fill="none" stroke="white" strokeWidth="1.8" viewBox="0 0 24 24"><rect x="2" y="3" width="20" height="14" rx="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>; }

const ACTIONS = [
  { label: 'Onboard New Business', desc: 'Create tenant and generate API key pair', to: '/tenants', color: '#3b82f6', bg: 'rgba(59,130,246,0.08)', border: 'rgba(59,130,246,0.2)', icon: <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M16 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="8.5" cy="7" r="4"/><line x1="20" y1="8" x2="20" y2="14"/><line x1="23" y1="11" x2="17" y2="11"/></svg> },
  { label: 'Browse All Addresses',  desc: 'View and filter addresses platform-wide', to: '/addresses', color: '#16a34a', bg: 'rgba(22,163,74,0.08)', border: 'rgba(22,163,74,0.2)', icon: <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg> },
  { label: 'API Documentation',     desc: 'Interactive Swagger UI for all endpoints', to: null, href: 'http://localhost:8080/swagger-ui.html', color: '#7c3aed', bg: 'rgba(124,58,237,0.08)', border: 'rgba(124,58,237,0.2)', icon: <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg> },
];

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    api.getStats().then(r => setStats(r.data)).catch(console.error).finally(() => setLoading(false));
  }, []);

  return (
    <div style={{ padding: '36px 36px', maxWidth: 1050 }}>
      <style>{`
        .stat-card { background: rgba(255,255,255,0.75); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.95); border-radius: 20px; padding: 26px; transition: all 0.22s ease; position: relative; overflow: hidden; box-shadow: 0 2px 16px rgba(0,0,0,0.05); }
        .stat-card:hover { transform: translateY(-3px); box-shadow: 0 12px 32px rgba(0,0,0,0.1); border-color: rgba(255,255,255,1); }
        .action-card { background: rgba(255,255,255,0.75); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1.5px solid rgba(255,255,255,0.9); border-radius: 16px; padding: 20px 22px; cursor: pointer; transition: all 0.2s ease; display: flex; align-items: center; gap: 16px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); text-decoration: none; }
        .action-card:hover { transform: translateY(-2px); box-shadow: 0 8px 24px rgba(0,0,0,0.09); }
        .shimmer { background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%); background-size: 200% 100%; animation: shimmer 1.4s infinite; border-radius: 8px; }
        @keyframes shimmer { 0%{background-position:200% 0} 100%{background-position:-200% 0} }
        .section-label { font-size: 11px; font-weight: 700; color: #94a3b8; letter-spacing: 0.1em; text-transform: uppercase; margin-bottom: 16px; }
      `}</style>

      {/* Header */}
      <div style={{ marginBottom: 36 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 6 }}>
          <div style={{ width: 8, height: 8, borderRadius: '50%', background: '#22c55e', boxShadow: '0 0 8px rgba(34,197,94,0.5)' }} />
          <span style={{ fontSize: 12, color: '#22c55e', fontWeight: 600, letterSpacing: '0.04em' }}>LIVE DASHBOARD</span>
        </div>
        <h1 style={{ fontSize: 30, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.8px' }}>Platform Overview</h1>
        <p style={{ fontSize: 14, color: '#64748b', marginTop: 5 }}>Monitor your Digital Address Kenya infrastructure in real time.</p>
      </div>

      {/* Stat cards */}
      <div className="section-label">Key Metrics</div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 40 }}>
        {STATS.map(({ key, label, sub, icon: Icon, grad, shadow }) => (
          <div key={key} className="stat-card">
            {/* Card glow */}
            <div style={{ position: 'absolute', top: -30, right: -30, width: 100, height: 100, borderRadius: '50%', background: shadow, filter: 'blur(35px)', opacity: 0.7, pointerEvents: 'none' }} />
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 20 }}>
              <div>
                <div style={{ fontSize: 12, fontWeight: 600, color: '#94a3b8', letterSpacing: '0.05em', textTransform: 'uppercase' }}>{label}</div>
                <div style={{ fontSize: 11, color: '#cbd5e1', marginTop: 2 }}>{sub}</div>
              </div>
              <div style={{ width: 42, height: 42, borderRadius: 13, background: grad, display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0, boxShadow: `0 4px 14px ${shadow}` }}>
                <Icon />
              </div>
            </div>
            {loading ? (
              <div className="shimmer" style={{ height: 40, width: '55%' }} />
            ) : (
              <div style={{ fontSize: 38, fontWeight: 700, color: '#0f172a', letterSpacing: '-1.5px', fontFamily: "'JetBrains Mono', monospace" }}>
                <AnimatedNumber value={typeof stats?.[key] === 'number' ? stats[key] : stats?.[key]} />
              </div>
            )}
          </div>
        ))}
      </div>

      {/* Quick actions */}
      <div className="section-label">Quick Actions</div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 14, marginBottom: 36 }}>
        {ACTIONS.map(({ label, desc, to, href, color, bg, border, icon }) => {
          const props = href
            ? { as: 'a', href, target: '_blank', rel: 'noreferrer' }
            : { onClick: () => navigate(to) };
          return (
            <div key={label} className="action-card"
              style={{ borderColor: border }}
              onClick={props.onClick}
              {...(href ? { as: undefined } : {})}
            >
              {href ? (
                <a href={href} target="_blank" rel="noreferrer" style={{ display: 'contents', textDecoration: 'none' }}>
                  <div style={{ width: 40, height: 40, borderRadius: 12, background: bg, border: `1px solid ${border}`, display: 'flex', alignItems: 'center', justifyContent: 'center', color, flexShrink: 0 }}>{icon}</div>
                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontSize: 13.5, fontWeight: 600, color: '#1e293b', marginBottom: 2 }}>{label}</div>
                    <div style={{ fontSize: 11.5, color: '#94a3b8', lineHeight: 1.4 }}>{desc}</div>
                  </div>
                  <svg style={{ marginLeft: 'auto', flexShrink: 0, color: '#cbd5e1' }} width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M18 13v6a2 2 0 01-2 2H5a2 2 0 01-2-2V8a2 2 0 012-2h6M15 3h6v6M10 14L21 3"/></svg>
                </a>
              ) : (
                <>
                  <div style={{ width: 40, height: 40, borderRadius: 12, background: bg, border: `1px solid ${border}`, display: 'flex', alignItems: 'center', justifyContent: 'center', color, flexShrink: 0 }}>{icon}</div>
                  <div style={{ minWidth: 0 }}>
                    <div style={{ fontSize: 13.5, fontWeight: 600, color: '#1e293b', marginBottom: 2 }}>{label}</div>
                    <div style={{ fontSize: 11.5, color: '#94a3b8', lineHeight: 1.4 }}>{desc}</div>
                  </div>
                  <svg style={{ marginLeft: 'auto', flexShrink: 0, color: '#cbd5e1' }} width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><polyline points="9 18 15 12 9 6"/></svg>
                </>
              )}
            </div>
          );
        })}
      </div>

      {/* Info banner */}
      <div style={{ background: 'linear-gradient(135deg, rgba(22,163,74,0.07), rgba(59,130,246,0.05))', border: '1px solid rgba(22,163,74,0.15)', borderRadius: 16, padding: '18px 22px', display: 'flex', gap: 16, alignItems: 'center' }}>
        <div style={{ width: 38, height: 38, borderRadius: 11, background: 'rgba(22,163,74,0.1)', border: '1px solid rgba(22,163,74,0.2)', display: 'flex', alignItems: 'center', justifyContent: 'center', flexShrink: 0 }}>
          <svg width="18" height="18" fill="none" stroke="#16a34a" strokeWidth="1.8" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
        </div>
        <div>
          <div style={{ fontSize: 13.5, fontWeight: 600, color: '#166534', marginBottom: 3 }}>Address auto-verification active</div>
          <div style={{ fontSize: 12.5, color: '#64748b', lineHeight: 1.6 }}>
            Addresses are automatically marked <strong>Verified</strong> after 3 successful delivery events. Verified addresses improve routing accuracy and build delivery confidence scores.
          </div>
        </div>
      </div>
    </div>
  );
}
