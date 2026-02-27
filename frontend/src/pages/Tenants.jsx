import React, { useEffect, useState } from 'react';
import { api } from '../services/api';

const TIER = {
  STARTER:    { bg: 'rgba(100,116,139,0.1)',  color: '#475569',  border: 'rgba(100,116,139,0.25)', dot: '#94a3b8' },
  GROWTH:     { bg: 'rgba(59,130,246,0.1)',   color: '#1d4ed8',  border: 'rgba(59,130,246,0.25)',  dot: '#3b82f6' },
  ENTERPRISE: { bg: 'rgba(245,158,11,0.1)',   color: '#92400e',  border: 'rgba(245,158,11,0.3)',   dot: '#f59e0b' },
};
const STATUS = {
  ACTIVE:    { bg: 'rgba(22,163,74,0.09)',  color: '#166534', border: 'rgba(22,163,74,0.25)',  dot: '#22c55e' },
  SUSPENDED: { bg: 'rgba(220,38,38,0.09)', color: '#991b1b', border: 'rgba(220,38,38,0.25)',  dot: '#ef4444' },
  PENDING:   { bg: 'rgba(234,179,8,0.1)',  color: '#713f12', border: 'rgba(234,179,8,0.3)',   dot: '#eab308' },
};

function Badge({ label, style }) {
  return (
    <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5, padding: '3px 10px', borderRadius: 20, fontSize: 11.5, fontWeight: 600, background: style?.bg, color: style?.color, border: `1px solid ${style?.border}` }}>
      <span style={{ width: 5, height: 5, borderRadius: '50%', background: style?.dot, flexShrink: 0 }} />
      {label}
    </span>
  );
}

export default function Tenants() {
  const [tenants, setTenants]     = useState([]);
  const [loading, setLoading]     = useState(true);
  const [showForm, setShowForm]   = useState(false);
  const [form, setForm]           = useState({ businessName: '', businessEmail: '', businessPhone: '', tier: 'STARTER' });
  const [newCreds, setNewCreds]   = useState(null);
  const [error, setError]         = useState('');
  const [creating, setCreating]   = useState(false);
  const [copied, setCopied]       = useState('');
  const [suspending, setSuspending] = useState('');

  const load = () => {
    setLoading(true);
    api.listTenants().then(r => setTenants(r.data?.content || [])).catch(console.error).finally(() => setLoading(false));
  };
  useEffect(() => { load(); }, []);

  const handleCreate = async (e) => {
    e.preventDefault(); setError(''); setCreating(true);
    try {
      const res = await api.createTenant(form);
      setNewCreds(res.data);
      setShowForm(false);
      setForm({ businessName: '', businessEmail: '', businessPhone: '', tier: 'STARTER' });
      load();
    } catch (err) { setError(err.message); }
    finally { setCreating(false); }
  };

  const copyKey = (key, label) => {
    navigator.clipboard.writeText(key);
    api.setActiveApiKey(key);
    setCopied(label);
    setTimeout(() => setCopied(''), 2500);
  };

  const handleSuspend = async (id) => {
    if (!window.confirm('Suspend this tenant? Their API keys will stop working immediately.')) return;
    setSuspending(id);
    try { await api.suspendTenant(id); load(); } catch (err) { alert(err.message); }
    finally { setSuspending(''); }
  };

  return (
    <div style={{ padding: '36px 36px', maxWidth: 1050 }}>
      <style>{`
        .glass-table { background: rgba(255,255,255,0.78); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.95); border-radius: 20px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.06); }
        .th { font-size: 10.5px; font-weight: 700; color: #94a3b8; letter-spacing: 0.08em; text-transform: uppercase; padding: 13px 18px; text-align: left; background: rgba(248,250,252,0.8); border-bottom: 1px solid rgba(226,232,240,0.7); }
        .td { padding: 14px 18px; font-size: 13.5px; color: #475569; border-bottom: 1px solid rgba(241,245,249,0.9); vertical-align: middle; }
        .tr:hover .td { background: rgba(248,250,252,0.7); }
        .tr:last-child .td { border-bottom: none; }
        .td-name { color: #0f172a; font-weight: 600; }

        .cta-btn { padding: 10px 20px; background: linear-gradient(135deg, #16a34a, #15803d); border: none; border-radius: 11px; color: white; font-size: 13.5px; font-weight: 600; cursor: pointer; font-family: 'Outfit', sans-serif; transition: all 0.2s; box-shadow: 0 3px 12px rgba(22,163,74,0.3); }
        .cta-btn:hover { transform: translateY(-1px); box-shadow: 0 6px 20px rgba(22,163,74,0.35); }

        .danger-btn { padding: 6px 14px; border-radius: 8px; border: 1px solid rgba(220,38,38,0.2); background: rgba(254,242,242,0.8); color: #dc2626; font-size: 11.5px; font-weight: 600; cursor: pointer; transition: all 0.15s; font-family: 'Outfit', sans-serif; }
        .danger-btn:hover { background: rgba(254,226,226,0.9); border-color: rgba(220,38,38,0.35); box-shadow: 0 2px 8px rgba(220,38,38,0.1); }
        .danger-btn:disabled { opacity: 0.4; cursor: not-allowed; }

        /* Modal */
        .overlay { position: fixed; inset: 0; background: rgba(15,23,42,0.35); backdrop-filter: blur(8px); -webkit-backdrop-filter: blur(8px); z-index: 100; display: flex; align-items: center; justify-content: center; padding: 24px; animation: overlayIn 0.18s ease; }
        @keyframes overlayIn { from{opacity:0} to{opacity:1} }
        .modal { background: rgba(255,255,255,0.95); backdrop-filter: blur(32px); -webkit-backdrop-filter: blur(32px); border: 1px solid rgba(255,255,255,1); border-radius: 22px; padding: 32px; width: 100%; max-width: 440px; box-shadow: 0 20px 60px rgba(0,0,0,0.15); animation: modalIn 0.25s cubic-bezier(0.16,1,0.3,1); }
        @keyframes modalIn { from{opacity:0;transform:translateY(16px) scale(0.97)} to{opacity:1;transform:translateY(0) scale(1)} }

        .field-label { display: block; font-size: 11px; font-weight: 700; color: #64748b; letter-spacing: 0.06em; text-transform: uppercase; margin-bottom: 6px; }
        .field-input { width: 100%; padding: 11px 14px; background: rgba(248,250,252,0.9); border: 1.5px solid rgba(226,232,240,0.9); border-radius: 11px; font-size: 13.5px; color: #1e293b; font-family: 'Outfit', sans-serif; outline: none; transition: all 0.18s; }
        .field-input:focus { border-color: #22c55e; box-shadow: 0 0 0 3px rgba(34,197,94,0.1); background: rgba(240,253,244,0.7); }
        .field-input::placeholder { color: #cbd5e1; }
        select.field-input option { background: white; }

        .key-box { font-family: 'JetBrains Mono', monospace; font-size: 11px; background: rgba(248,250,252,0.9); border: 1px solid rgba(226,232,240,0.8); border-radius: 9px; padding: 10px 14px; color: #334155; word-break: break-all; line-height: 1.6; }
        .copy-btn { padding: 8px 16px; background: linear-gradient(135deg, #16a34a, #15803d); border: none; border-radius: 9px; color: white; font-size: 12px; font-weight: 600; cursor: pointer; white-space: nowrap; font-family: 'Outfit', sans-serif; transition: all 0.18s; box-shadow: 0 2px 8px rgba(22,163,74,0.25); }
        .copy-btn:hover { box-shadow: 0 4px 12px rgba(22,163,74,0.35); }

        .shimmer { background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%); background-size: 200% 100%; animation: shimmer 1.4s infinite; border-radius: 6px; }
        @keyframes shimmer { 0%{background-position:200% 0} 100%{background-position:-200% 0} }

        .success-banner { background: linear-gradient(135deg, rgba(240,253,244,0.95), rgba(236,253,245,0.9)); border: 1px solid rgba(134,239,172,0.6); border-radius: 16px; padding: 20px 22px; margin-bottom: 24px; box-shadow: 0 4px 20px rgba(22,163,74,0.08); animation: modalIn 0.3s ease; }
      `}</style>

      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 28 }}>
        <div>
          <h1 style={{ fontSize: 30, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.8px' }}>Tenants</h1>
          <p style={{ fontSize: 14, color: '#64748b', marginTop: 4 }}>{tenants.length} registered business{tenants.length !== 1 ? 'es' : ''}</p>
        </div>
        <button className="cta-btn" onClick={() => setShowForm(true)}>+ Onboard Business</button>
      </div>

      {/* New credentials banner */}
      {newCreds && (
        <div className="success-banner">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
            <div style={{ display: 'flex', align: 'center', gap: 8 }}>
              <span style={{ fontSize: 18 }}>🎉</span>
              <span style={{ fontSize: 14, fontWeight: 700, color: '#166534', marginLeft: 6 }}>{newCreds.businessName} onboarded successfully!</span>
            </div>
            <button onClick={() => setNewCreds(null)} style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#94a3b8', fontSize: 20 }}>×</button>
          </div>
          <p style={{ fontSize: 12.5, color: '#64748b', marginBottom: 16, lineHeight: 1.6 }}>
            Save these API keys — they will not be shown again. Click <strong>"Copy & Use"</strong> to automatically set the key as active for the Addresses page.
          </p>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
            {[
              { label: 'Live API Key', key: newCreds.credentials?.apiKey, env: 'LIVE' },
              { label: 'Sandbox API Key', key: newCreds.sandboxCredentials?.apiKey, env: 'SANDBOX' },
            ].filter(k => k.key).map(({ label, key, env }) => (
              <div key={env}>
                <div style={{ fontSize: 10.5, fontWeight: 700, color: '#64748b', letterSpacing: '0.07em', textTransform: 'uppercase', marginBottom: 6 }}>
                  {env === 'LIVE' ? '🟢' : '🟡'} {label}
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  <div className="key-box" style={{ flex: 1 }}>{key}</div>
                  <button className="copy-btn" onClick={() => copyKey(key, label)}>
                    {copied === label ? '✓ Copied!' : 'Copy & Use'}
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Table */}
      <div className="glass-table">
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr>{['Business', 'Email', 'Tier', 'Status', 'Addresses', 'Joined', ''].map(h => <th key={h} className="th">{h}</th>)}</tr>
          </thead>
          <tbody>
            {loading ? Array.from({ length: 4 }).map((_, i) => (
              <tr key={i} className="tr">
                {Array.from({ length: 7 }).map((_, j) => (
                  <td key={j} className="td"><div className="shimmer" style={{ height: 14, width: j === 0 ? '70%' : '50%' }} /></td>
                ))}
              </tr>
            )) : tenants.length === 0 ? (
              <tr><td colSpan={7} className="td" style={{ textAlign: 'center', padding: '56px', color: '#94a3b8' }}>
                <div style={{ fontSize: 32, marginBottom: 10 }}>🏢</div>
                <div style={{ fontSize: 14, fontWeight: 600, color: '#64748b', marginBottom: 4 }}>No tenants yet</div>
                <div style={{ fontSize: 13, color: '#94a3b8' }}>Click "Onboard Business" to get started.</div>
              </td></tr>
            ) : tenants.map(t => (
              <tr key={t.tenantId} className="tr">
                <td className="td td-name">{t.businessName}</td>
                <td className="td" style={{ fontFamily: "'JetBrains Mono', monospace", fontSize: 12 }}>{t.businessEmail}</td>
                <td className="td"><Badge label={t.tier} style={TIER[t.tier]} /></td>
                <td className="td"><Badge label={t.status} style={STATUS[t.status]} /></td>
                <td className="td" style={{ fontFamily: "'JetBrains Mono', monospace", fontWeight: 600, color: '#0f172a' }}>{(t.totalAddresses ?? 0).toLocaleString()}</td>
                <td className="td" style={{ fontSize: 12.5, color: '#94a3b8' }}>{t.createdAt ? new Date(t.createdAt).toLocaleDateString('en-KE', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'}</td>
                <td className="td">
                  {t.status === 'ACTIVE' && (
                    <button className="danger-btn" disabled={suspending === t.tenantId} onClick={() => handleSuspend(t.tenantId)}>
                      {suspending === t.tenantId ? '...' : 'Suspend'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Create modal */}
      {showForm && (
        <div className="overlay" onClick={e => e.target === e.currentTarget && setShowForm(false)}>
          <div className="modal">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
              <div>
                <h2 style={{ fontSize: 18, fontWeight: 700, color: '#0f172a' }}>Onboard New Business</h2>
                <p style={{ fontSize: 13, color: '#64748b', marginTop: 3 }}>Create a tenant and generate API keys</p>
              </div>
              <button onClick={() => setShowForm(false)} style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#94a3b8', fontSize: 22, lineHeight: 1 }}>×</button>
            </div>
            <form onSubmit={handleCreate} style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div><label className="field-label">Business Name</label><input className="field-input" value={form.businessName} onChange={e => setForm({...form, businessName: e.target.value})} placeholder="e.g. Sendy Kenya" required /></div>
              <div><label className="field-label">Business Email</label><input className="field-input" type="email" value={form.businessEmail} onChange={e => setForm({...form, businessEmail: e.target.value})} placeholder="tech@business.co.ke" required /></div>
              <div><label className="field-label">Phone (optional)</label><input className="field-input" value={form.businessPhone} onChange={e => setForm({...form, businessPhone: e.target.value})} placeholder="+254 7XX XXX XXX" /></div>
              <div>
                <label className="field-label">Subscription Tier</label>
                <select className="field-input" value={form.tier} onChange={e => setForm({...form, tier: e.target.value})}>
                  <option value="STARTER">Starter — 1,000 req/day</option>
                  <option value="GROWTH">Growth — 200,000 req/day</option>
                  <option value="ENTERPRISE">Enterprise — Unlimited</option>
                </select>
              </div>
              {error && <div style={{ background: 'rgba(254,242,242,0.9)', border: '1px solid rgba(252,165,165,0.5)', borderRadius: 9, padding: '10px 14px', fontSize: 13, color: '#dc2626' }}>⚠ {error}</div>}
              <div style={{ display: 'flex', gap: 10, marginTop: 4 }}>
                <button type="submit" disabled={creating} style={{ flex: 1, padding: 12, background: 'linear-gradient(135deg, #16a34a, #15803d)', border: 'none', borderRadius: 11, color: 'white', fontSize: 14, fontWeight: 600, cursor: creating ? 'not-allowed' : 'pointer', opacity: creating ? 0.65 : 1, fontFamily: "'Outfit', sans-serif", boxShadow: '0 4px 14px rgba(22,163,74,0.3)' }}>
                  {creating ? 'Creating...' : 'Create Tenant →'}
                </button>
                <button type="button" onClick={() => setShowForm(false)} style={{ padding: '12px 20px', background: 'rgba(241,245,249,0.9)', border: '1px solid rgba(226,232,240,0.8)', borderRadius: 11, color: '#64748b', fontSize: 14, cursor: 'pointer', fontFamily: "'Outfit', sans-serif" }}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
