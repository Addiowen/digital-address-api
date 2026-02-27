import React, { useState, useEffect } from 'react';
import { Outlet, NavLink, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

const NAV = [
  { to: '/',          label: 'Overview',   icon: <HomeIcon />,    end: true },
  { to: '/tenants',   label: 'Tenants',    icon: <TenantIcon /> },
  { to: '/addresses', label: 'Addresses',  icon: <PinIcon /> },
];

function HomeIcon() {
  return <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>;
}
function TenantIcon() {
  return <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75"/></svg>;
}
function PinIcon() {
  return <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg>;
}
function LogoutIcon() {
  return <svg width="15" height="15" fill="none" stroke="currentColor" strokeWidth="1.8" viewBox="0 0 24 24"><path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4M16 17l5-5-5-5M21 12H9"/></svg>;
}

export default function Layout() {
  const { logout } = useAuth();
  const navigate   = useNavigate();
  const location   = useLocation();
  const [time, setTime] = useState(new Date());

  useEffect(() => {
    const t = setInterval(() => setTime(new Date()), 1000);
    return () => clearInterval(t);
  }, []);

  const handleLogout = () => { logout(); navigate('/login'); };
  const pageTitle = NAV.find(n => n.end ? location.pathname === n.to : location.pathname.startsWith(n.to))?.label || '';

  return (
    <div style={{ display: 'flex', height: '100vh', fontFamily: "'Outfit', sans-serif", overflow: 'hidden', background: 'linear-gradient(135deg, #e8f4fd 0%, #f0f7ff 30%, #fef9f0 60%, #f0fdf4 100%)' }}>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap');
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
        
        /* Scrollbar */
        ::-webkit-scrollbar { width: 5px; }
        ::-webkit-scrollbar-track { background: transparent; }
        ::-webkit-scrollbar-thumb { background: rgba(0,0,0,0.12); border-radius: 10px; }

        /* Mesh background */
        .bg-mesh { position: fixed; inset: 0; z-index: 0; pointer-events: none; }
        .bg-mesh::before { content: ''; position: absolute; inset: 0; background: radial-gradient(ellipse 80% 50% at 20% 20%, rgba(99,179,237,0.18) 0%, transparent 60%), radial-gradient(ellipse 60% 40% at 80% 70%, rgba(154,230,180,0.15) 0%, transparent 55%), radial-gradient(ellipse 50% 60% at 50% 100%, rgba(252,211,77,0.1) 0%, transparent 50%); }

        /* Sidebar */
        .sidebar { width: 240px; background: rgba(255,255,255,0.72); backdrop-filter: blur(24px) saturate(180%); -webkit-backdrop-filter: blur(24px) saturate(180%); border-right: 1px solid rgba(255,255,255,0.9); display: flex; flex-direction: column; position: relative; z-index: 10; flex-shrink: 0; box-shadow: 4px 0 24px rgba(0,0,0,0.04); }

        /* Nav links */
        .nav-item { display: flex; align-items: center; gap: 10px; padding: 10px 14px; border-radius: 12px; text-decoration: none; font-size: 14px; font-weight: 500; color: #64748b; transition: all 0.18s ease; border: 1px solid transparent; font-family: 'Outfit', sans-serif; cursor: pointer; background: none; width: 100%; }
        .nav-item:hover { background: rgba(255,255,255,0.8); color: #1e293b; border-color: rgba(255,255,255,0.9); box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
        .nav-item.active { background: linear-gradient(135deg, rgba(34,197,94,0.12), rgba(59,130,246,0.1)); color: #166534; border-color: rgba(34,197,94,0.25); box-shadow: 0 2px 12px rgba(34,197,94,0.12); font-weight: 600; }
        .nav-item.active svg { stroke: #16a34a; }

        /* Main area */
        .main-wrap { flex: 1; display: flex; flex-direction: column; overflow: hidden; position: relative; z-index: 1; }
        .topbar { padding: 14px 32px; background: rgba(255,255,255,0.6); backdrop-filter: blur(20px) saturate(180%); -webkit-backdrop-filter: blur(20px) saturate(180%); border-bottom: 1px solid rgba(255,255,255,0.8); display: flex; align-items: center; justify-content: space-between; position: sticky; top: 0; z-index: 5; flex-shrink: 0; box-shadow: 0 1px 12px rgba(0,0,0,0.03); }
        .main-scroll { flex: 1; overflow-y: auto; }

        /* Page transition */
        .page-fade { animation: pageIn 0.28s cubic-bezier(0.22,1,0.36,1); }
        @keyframes pageIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }

        /* Status */
        .status-pill { display: flex; align-items: center; gap: 6px; padding: 5px 12px; background: rgba(240,253,244,0.9); border: 1px solid rgba(134,239,172,0.6); border-radius: 20px; }
        .status-dot { width: 6px; height: 6px; border-radius: 50%; background: #22c55e; box-shadow: 0 0 6px rgba(34,197,94,0.6); animation: pulse 2s infinite; }
        @keyframes pulse { 0%,100%{opacity:1;transform:scale(1)} 50%{opacity:0.7;transform:scale(0.85)} }

        /* Logo */
        .logo-mark { width: 36px; height: 36px; border-radius: 12px; background: linear-gradient(135deg, #16a34a, #15803d); display: flex; align-items: center; justify-content: center; box-shadow: 0 4px 14px rgba(22,163,74,0.3), inset 0 1px 0 rgba(255,255,255,0.2); flex-shrink: 0; }

        /* Logout btn */
        .logout-btn { display: flex; align-items: center; gap: 8px; padding: 9px 14px; border-radius: 10px; border: 1px solid rgba(239,68,68,0.15); background: rgba(254,242,242,0.6); color: #dc2626; font-size: 13px; font-weight: 500; cursor: pointer; transition: all 0.18s; font-family: 'Outfit', sans-serif; width: 100%; }
        .logout-btn:hover { background: rgba(254,226,226,0.9); border-color: rgba(239,68,68,0.3); box-shadow: 0 2px 8px rgba(239,68,68,0.1); }

        /* Breadcrumb */
        .breadcrumb { font-size: 13px; color: #94a3b8; font-weight: 400; }
        .breadcrumb strong { color: #1e293b; font-weight: 600; }

        /* Time display */
        .time-display { font-family: 'JetBrains Mono', monospace; font-size: 12px; color: #64748b; background: rgba(255,255,255,0.7); padding: 5px 12px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.9); }
      `}</style>

      <div className="bg-mesh" />

      {/* Sidebar */}
      <aside className="sidebar">
        {/* Logo */}
        <div style={{ padding: '20px 18px 16px', borderBottom: '1px solid rgba(0,0,0,0.06)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <div className="logo-mark">
              <svg width="18" height="18" fill="none" stroke="white" strokeWidth="2" viewBox="0 0 24 24"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0118 0z"/><circle cx="12" cy="10" r="3"/></svg>
            </div>
            <div>
              <div style={{ fontSize: 15, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.3px' }}>DAK Admin</div>
              <div style={{ fontSize: 11, color: '#94a3b8', marginTop: 1, fontWeight: 400 }}>Digital Address Kenya</div>
            </div>
          </div>
        </div>

        {/* Nav section */}
        <div style={{ padding: '10px 12px 4px' }}>
          <div style={{ fontSize: 10, fontWeight: 600, color: '#cbd5e1', letterSpacing: '0.08em', textTransform: 'uppercase', padding: '6px 6px 8px' }}>Navigation</div>
          <nav style={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
            {NAV.map(({ to, label, icon, end }) => (
              <NavLink key={to} to={to} end={end}
                className={({ isActive }) => `nav-item${isActive ? ' active' : ''}`}
              >
                {icon}
                <span>{label}</span>
              </NavLink>
            ))}
          </nav>
        </div>

        {/* Spacer */}
        <div style={{ flex: 1 }} />

        {/* Time & Logout */}
        <div style={{ padding: '12px', borderTop: '1px solid rgba(0,0,0,0.06)', display: 'flex', flexDirection: 'column', gap: 8 }}>
          <div style={{ padding: '10px 14px', background: 'rgba(248,250,252,0.8)', borderRadius: 10, border: '1px solid rgba(226,232,240,0.8)' }}>
            <div style={{ fontSize: 10, color: '#94a3b8', fontWeight: 600, letterSpacing: '0.07em', textTransform: 'uppercase', marginBottom: 4 }}>EAT · Nairobi</div>
            <div style={{ fontFamily: "'JetBrains Mono', monospace", fontSize: 16, color: '#16a34a', fontWeight: 500 }}>
              {time.toLocaleTimeString('en-KE', { hour12: false })}
            </div>
            <div style={{ fontSize: 11, color: '#94a3b8', marginTop: 2 }}>
              {time.toLocaleDateString('en-KE', { weekday: 'short', day: 'numeric', month: 'short' })}
            </div>
          </div>
          <button onClick={handleLogout} className="logout-btn">
            <LogoutIcon />
            Sign out
          </button>
        </div>
      </aside>

      {/* Main */}
      <div className="main-wrap">
        <div className="topbar">
          <div>
            <div className="breadcrumb"><strong>{pageTitle || 'Overview'}</strong></div>
            <div style={{ fontSize: 11.5, color: '#94a3b8', marginTop: 1 }}>Digital Address Kenya · Admin Portal</div>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <div className="status-pill">
              <div className="status-dot" />
              <span style={{ fontSize: 12, color: '#16a34a', fontWeight: 500 }}>Live</span>
            </div>
            <div className="time-display">
              {time.toLocaleTimeString('en-KE', { hour12: true })}
            </div>
          </div>
        </div>
        <div className="main-scroll">
          <div className="page-fade" key={location.pathname}>
            <Outlet />
          </div>
        </div>
      </div>
    </div>
  );
}
