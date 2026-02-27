import React, { useEffect, useState, useCallback } from 'react';
import { api } from '../services/api';

const STATUS_S = {
  ACTIVE:   { bg: 'rgba(59,130,246,0.09)',  color: '#1d4ed8', border: 'rgba(59,130,246,0.25)', dot: '#3b82f6' },
  VERIFIED: { bg: 'rgba(22,163,74,0.09)',   color: '#166534', border: 'rgba(22,163,74,0.25)',  dot: '#22c55e' },
  INACTIVE: { bg: 'rgba(100,116,139,0.09)', color: '#475569', border: 'rgba(100,116,139,0.2)', dot: '#94a3b8' },
};
function Badge({ label, style }) {
  return <span style={{ display: 'inline-flex', alignItems: 'center', gap: 5, padding: '3px 10px', borderRadius: 20, fontSize: 11.5, fontWeight: 600, background: style?.bg, color: style?.color, border: `1px solid ${style?.border}` }}>
    <span style={{ width: 5, height: 5, borderRadius: '50%', background: style?.dot }} />{label}
  </span>;
}

export default function Addresses() {
  const [mode, setMode]         = useState('admin');
  const [addresses, setAddresses] = useState([]);
  const [loading, setLoading]   = useState(false);
  const [error, setError]       = useState('');
  const [inputKey, setInputKey] = useState(api.getActiveApiKey() || '');
  const [activeKey, setActiveKey] = useState(api.getActiveApiKey() || '');
  const [tenants, setTenants]   = useState([]);
  const [filterTenant, setFilterTenant] = useState('');
  const [page, setPage]         = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [total, setTotal]       = useState(0);
  const [search, setSearch]     = useState('');
  const [expanded, setExpanded] = useState(null);

  useEffect(() => {
    if (mode === 'admin') {
      api.listTenants(0, 100).then(r => setTenants(r.data?.content || [])).catch(() => {});
    }
  }, [mode]);

  const loadAdmin = useCallback((tid = '', p = 0) => {
    setLoading(true); setError('');
    api.listAllAddresses(tid || null, p)
      .then(r => { const d = r.data; setAddresses(d?.content || []); setTotalPages(d?.totalPages || 0); setTotal(d?.totalElements || 0); setPage(p); })
      .catch(err => { setError(err.message); setAddresses([]); })
      .finally(() => setLoading(false));
  }, []);

  const loadTenant = useCallback((key, p = 0) => {
    if (!key) return;
    setLoading(true); setError('');
    api.setActiveApiKey(key);
    api.listAddresses(p)
      .then(r => { const d = r.data; setAddresses(d?.content || []); setTotalPages(d?.totalPages || 0); setTotal(d?.totalElements || 0); setPage(p); })
      .catch(err => { setError(err.message); setAddresses([]); })
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => { if (mode === 'admin') loadAdmin('', 0); }, [mode]);

  const handleKeySubmit = (e) => { e.preventDefault(); setActiveKey(inputKey); loadTenant(inputKey, 0); };
  const filtered = search ? addresses.filter(a => [a.addressCode, a.county, a.subCounty, a.buildingName, a.streetName].some(f => f?.toLowerCase().includes(search.toLowerCase()))) : addresses;
  const currentLoad = (p) => mode === 'admin' ? loadAdmin(filterTenant, p) : loadTenant(activeKey, p);

  return (
    <div style={{ padding: '36px 36px', maxWidth: 1100 }}>
      <style>{`
        .glass-table { background: rgba(255,255,255,0.78); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.95); border-radius: 20px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.06); }
        .th { font-size: 10.5px; font-weight: 700; color: #94a3b8; letter-spacing: 0.08em; text-transform: uppercase; padding: 13px 18px; text-align: left; background: rgba(248,250,252,0.8); border-bottom: 1px solid rgba(226,232,240,0.7); }
        .td { padding: 13px 18px; font-size: 13px; color: #475569; border-bottom: 1px solid rgba(241,245,249,0.8); vertical-align: middle; }
        .tr-data:hover .td { background: rgba(248,250,252,0.8); cursor: pointer; }
        .tr-data.expanded .td { background: rgba(240,253,244,0.5); }
        .tr-detail .td-detail { background: rgba(248,250,252,0.6); border-bottom: 1px solid rgba(241,245,249,0.9); padding: 0; }

        .detail-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 0; }
        .detail-cell { padding: 14px 18px; border-right: 1px solid rgba(226,232,240,0.5); }
        .detail-cell:last-child, .detail-cell:nth-child(4n) { border-right: none; }
        .detail-cell label { font-size: 9.5px; font-weight: 700; color: #94a3b8; text-transform: uppercase; letter-spacing: 0.07em; display: block; margin-bottom: 4px; }
        .detail-cell span { font-size: 12.5px; color: #334155; }

        /* Mode tabs */
        .mode-tab { padding: 8px 18px; border-radius: 10px; font-size: 13px; font-weight: 600; cursor: pointer; border: 1.5px solid transparent; transition: all 0.18s; font-family: 'Outfit', sans-serif; display: flex; align-items: center; gap: 7px; }
        .mode-tab.on { background: rgba(255,255,255,0.9); border-color: rgba(255,255,255,1); color: #1e293b; box-shadow: 0 2px 10px rgba(0,0,0,0.08); }
        .mode-tab.off { background: transparent; color: #94a3b8; }
        .mode-tab.off:hover { background: rgba(255,255,255,0.5); color: #64748b; }

        /* Controls */
        .ctrl-panel { background: rgba(255,255,255,0.72); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.95); border-radius: 14px; padding: 16px 18px; margin-bottom: 18px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); }
        .key-input { flex: 1; padding: 10px 14px; background: rgba(248,250,252,0.9); border: 1.5px solid rgba(226,232,240,0.8); border-radius: 10px; font-size: 13px; color: #1e293b; font-family: 'JetBrains Mono', monospace; outline: none; transition: all 0.18s; }
        .key-input:focus { border-color: #22c55e; box-shadow: 0 0 0 3px rgba(34,197,94,0.1); background: rgba(240,253,244,0.7); }
        .key-input::placeholder { color: #cbd5e1; font-family: 'Outfit', sans-serif; }
        .filter-select { padding: 10px 14px; background: rgba(248,250,252,0.9); border: 1.5px solid rgba(226,232,240,0.8); border-radius: 10px; font-size: 13px; color: #334155; font-family: 'Outfit', sans-serif; outline: none; cursor: pointer; flex: 1; }
        .filter-select option { background: white; }
        .search-input { width: 100%; padding: 10px 14px; background: rgba(248,250,252,0.8); border: 1.5px solid rgba(226,232,240,0.7); border-radius: 10px; font-size: 13px; color: #334155; font-family: 'Outfit', sans-serif; outline: none; transition: all 0.18s; }
        .search-input:focus { border-color: rgba(59,130,246,0.4); background: rgba(239,246,255,0.7); }
        .search-input::placeholder { color: #cbd5e1; }
        .action-btn { padding: 10px 18px; background: linear-gradient(135deg, #16a34a, #15803d); border: none; border-radius: 10px; color: white; font-size: 13px; font-weight: 600; cursor: pointer; font-family: 'Outfit', sans-serif; transition: all 0.18s; white-space: nowrap; box-shadow: 0 3px 10px rgba(22,163,74,0.25); }
        .action-btn:hover:not(:disabled) { box-shadow: 0 5px 16px rgba(22,163,74,0.35); }
        .action-btn:disabled { opacity: 0.45; cursor: not-allowed; }
        .ghost-btn { padding: 10px 14px; background: rgba(241,245,249,0.9); border: 1.5px solid rgba(226,232,240,0.8); border-radius: 10px; color: #64748b; font-size: 13px; cursor: pointer; font-family: 'Outfit', sans-serif; }
        .page-btn { padding: 7px 14px; background: rgba(255,255,255,0.8); border: 1px solid rgba(226,232,240,0.8); border-radius: 9px; color: #475569; font-size: 12.5px; cursor: pointer; font-family: 'Outfit', sans-serif; transition: all 0.15s; box-shadow: 0 1px 4px rgba(0,0,0,0.04); }
        .page-btn:hover:not(:disabled) { background: rgba(240,253,244,0.9); border-color: rgba(22,163,74,0.3); color: #166534; }
        .page-btn:disabled { opacity: 0.35; cursor: not-allowed; }

        .shimmer { background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%); background-size: 200% 100%; animation: shimmer 1.4s infinite; border-radius: 6px; }
        @keyframes shimmer { 0%{background-position:200% 0} 100%{background-position:-200% 0} }
        .expand-anim { animation: expandIn 0.18s ease; }
        @keyframes expandIn { from{opacity:0;transform:scaleY(0.95)} to{opacity:1;transform:scaleY(1)} }
      `}</style>

      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: 24 }}>
        <div>
          <h1 style={{ fontSize: 30, fontWeight: 700, color: '#0f172a', letterSpacing: '-0.8px' }}>Addresses</h1>
          <p style={{ fontSize: 14, color: '#64748b', marginTop: 4 }}>
            {total > 0 ? `${total.toLocaleString()} address${total !== 1 ? 'es' : ''} ${mode === 'admin' && !filterTenant ? 'platform-wide' : 'for this tenant'}` : 'Platform address registry'}
          </p>
        </div>
        {/* Mode toggle */}
        <div style={{ display: 'flex', gap: 6, background: 'rgba(241,245,249,0.8)', borderRadius: 12, padding: 4, border: '1px solid rgba(226,232,240,0.7)' }}>
          <button className={`mode-tab ${mode === 'admin' ? 'on' : 'off'}`} onClick={() => { setMode('admin'); setAddresses([]); setSearch(''); }}>
            <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
            Admin View
          </button>
          <button className={`mode-tab ${mode === 'tenant' ? 'on' : 'off'}`} onClick={() => { setMode('tenant'); setAddresses([]); setSearch(''); }}>
            <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
            Tenant View
          </button>
        </div>
      </div>

      {/* Admin controls */}
      {mode === 'admin' && (
        <div className="ctrl-panel">
          <div style={{ fontSize: 11, fontWeight: 700, color: '#94a3b8', letterSpacing: '0.07em', textTransform: 'uppercase', marginBottom: 10 }}>Filter by Tenant</div>
          <div style={{ display: 'flex', gap: 8 }}>
            <select className="filter-select" value={filterTenant} onChange={e => { setFilterTenant(e.target.value); loadAdmin(e.target.value, 0); }}>
              <option value="">All tenants</option>
              {tenants.map(t => <option key={t.tenantId} value={t.tenantId}>{t.businessName}</option>)}
            </select>
            <button className="action-btn" onClick={() => loadAdmin(filterTenant, 0)} disabled={loading}>
              {loading ? 'Loading...' : '↺ Refresh'}
            </button>
          </div>
          <div style={{ marginTop: 10, fontSize: 12, color: '#94a3b8', display: 'flex', alignItems: 'center', gap: 6 }}>
            <span style={{ width: 6, height: 6, borderRadius: '50%', background: '#22c55e', display: 'inline-block', boxShadow: '0 0 6px rgba(34,197,94,0.5)' }} />
            Authenticated via admin JWT — no API key required
          </div>
        </div>
      )}

      {/* Tenant key input */}
      {mode === 'tenant' && (
        <div className="ctrl-panel">
          <div style={{ fontSize: 11, fontWeight: 700, color: '#94a3b8', letterSpacing: '0.07em', textTransform: 'uppercase', marginBottom: 10 }}>Tenant API Key</div>
          <form onSubmit={handleKeySubmit} style={{ display: 'flex', gap: 8 }}>
            <input className="key-input" value={inputKey} onChange={e => setInputKey(e.target.value)} placeholder="Paste dak_live_... or dak_test_... key" />
            <button type="submit" className="action-btn" disabled={!inputKey || loading}>{loading ? 'Loading...' : 'Load'}</button>
            {activeKey && <button type="button" className="ghost-btn" onClick={() => { api.setActiveApiKey(null); setActiveKey(''); setInputKey(''); setAddresses([]); }}>Clear</button>}
          </form>
          {activeKey && !error && (
            <div style={{ marginTop: 10, fontSize: 12, color: '#16a34a', display: 'flex', alignItems: 'center', gap: 6 }}>
              <span style={{ width: 6, height: 6, borderRadius: '50%', background: '#22c55e', display: 'inline-block' }} />
              Active: <span style={{ fontFamily: "'JetBrains Mono', monospace" }}>{activeKey.slice(0, 22)}...</span>
            </div>
          )}
        </div>
      )}

      {/* Error */}
      {error && (
        <div style={{ marginBottom: 16, background: 'rgba(254,242,242,0.9)', border: '1px solid rgba(252,165,165,0.5)', borderRadius: 12, padding: '13px 16px', fontSize: 13.5, color: '#dc2626', display: 'flex', gap: 8, alignItems: 'center' }}>
          <svg width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>
          {error === 'HTTP 401' ? 'Invalid or expired credentials.' : error}
        </div>
      )}

      {/* Empty tenant state */}
      {mode === 'tenant' && !activeKey && !loading && (
        <div style={{ textAlign: 'center', padding: '80px 0' }}>
          <div style={{ width: 64, height: 64, borderRadius: 20, background: 'rgba(241,245,249,0.9)', border: '1px solid rgba(226,232,240,0.8)', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 16px' }}>
            <svg width="28" height="28" fill="none" stroke="#94a3b8" strokeWidth="1.5" viewBox="0 0 24 24"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0110 0v4"/></svg>
          </div>
          <div style={{ fontSize: 15, fontWeight: 600, color: '#64748b', marginBottom: 6 }}>Enter a tenant API key</div>
          <div style={{ fontSize: 13, color: '#94a3b8' }}>Or switch to Admin View to see all addresses platform-wide.</div>
        </div>
      )}

      {/* Table */}
      {(mode === 'admin' || (mode === 'tenant' && activeKey)) && !error && (
        <>
          {addresses.length > 0 && (
            <div style={{ marginBottom: 14 }}>
              <input className="search-input" value={search} onChange={e => setSearch(e.target.value)} placeholder="🔍  Filter by code, county, building, street..." />
            </div>
          )}

          <div className="glass-table">
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr>
                  {['Code', 'Location', ...(mode === 'admin' ? ['Tenant'] : []), 'Building', 'Status', 'Success Rate', 'Created'].map(h => <th key={h} className="th">{h}</th>)}
                </tr>
              </thead>
              <tbody>
                {loading ? Array.from({ length: 5 }).map((_, i) => (
                  <tr key={i}>{Array.from({ length: mode === 'admin' ? 7 : 6 }).map((_, j) => <td key={j} className="td"><div className="shimmer" style={{ height: 13, width: `${45 + j * 8 % 35}%` }} /></td>)}</tr>
                )) : filtered.length === 0 ? (
                  <tr><td colSpan={mode === 'admin' ? 7 : 6} className="td" style={{ textAlign: 'center', padding: '56px', color: '#94a3b8' }}>
                    <div style={{ fontSize: 28, marginBottom: 10 }}>📍</div>
                    <div style={{ fontSize: 14, fontWeight: 600, color: '#64748b', marginBottom: 4 }}>{search ? `No results for "${search}"` : 'No addresses found'}</div>
                  </td></tr>
                ) : filtered.map(a => (
                  <React.Fragment key={a.id}>
                    <tr className={`tr-data${expanded === a.id ? ' expanded' : ''}`} onClick={() => setExpanded(expanded === a.id ? null : a.id)}>
                      <td className="td" style={{ fontFamily: "'JetBrains Mono', monospace", fontWeight: 600, color: '#0369a1', fontSize: 12 }}>{a.addressCode}</td>
                      <td className="td">
                        <div style={{ fontWeight: 600, color: '#0f172a', fontSize: 13 }}>{a.county}</div>
                        <div style={{ fontSize: 11.5, color: '#94a3b8', marginTop: 2 }}>{a.subCounty}{a.ward ? ` · ${a.ward}` : ''}</div>
                      </td>
                      {mode === 'admin' && <td className="td" style={{ fontFamily: "'JetBrains Mono', monospace", fontSize: 11, color: '#94a3b8' }}>{a.tenantId?.slice(0, 8)}...</td>}
                      <td className="td" style={{ fontSize: 13 }}>{a.buildingName || <span style={{ color: '#cbd5e1' }}>—</span>}</td>
                      <td className="td"><Badge label={a.verified ? 'VERIFIED' : (a.status || 'ACTIVE')} style={a.verified ? STATUS_S.VERIFIED : STATUS_S[a.status] || STATUS_S.ACTIVE} /></td>
                      <td className="td">
                        {a.deliverySuccessRate != null ? (
                          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                            <div style={{ flex: 1, height: 5, background: 'rgba(226,232,240,0.8)', borderRadius: 3, minWidth: 50, overflow: 'hidden' }}>
                              <div style={{ height: '100%', width: `${a.deliverySuccessRate}%`, background: a.deliverySuccessRate > 80 ? '#22c55e' : a.deliverySuccessRate > 50 ? '#f59e0b' : '#ef4444', borderRadius: 3, transition: 'width 0.6s ease' }} />
                            </div>
                            <span style={{ fontSize: 11.5, color: '#475569', fontFamily: "'JetBrains Mono', monospace", fontWeight: 500 }}>{a.deliverySuccessRate}%</span>
                          </div>
                        ) : <span style={{ color: '#e2e8f0' }}>—</span>}
                      </td>
                      <td className="td" style={{ fontSize: 12, color: '#94a3b8' }}>
                        {a.createdAt ? new Date(a.createdAt).toLocaleDateString('en-KE', { day: 'numeric', month: 'short', year: 'numeric' }) : '—'}
                      </td>
                    </tr>
                    {expanded === a.id && (
                      <tr className="tr-detail">
                        <td colSpan={mode === 'admin' ? 7 : 6} className="td-detail">
                          <div className="detail-grid expand-anim">
                            {[
                              { label: 'Street', value: a.streetName },
                              { label: 'Estate / Area', value: a.estateArea },
                              { label: 'Floor', value: a.floorNumber },
                              { label: 'House / Unit', value: a.houseNumber },
                              { label: 'Landmark', value: a.landmark },
                              { label: 'Description', value: a.description },
                              { label: 'Tenant ID', value: a.tenantId },
                              { label: 'Google Maps', value: a.googleMapsUrl, link: true },
                            ].filter(i => i.value).map(({ label, value, link }) => (
                              <div key={label} className="detail-cell">
                                <label>{label}</label>
                                <span style={label.includes('ID') ? { fontFamily: "'JetBrains Mono', monospace", fontSize: 11 } : {}}>
                                  {link ? <a href={value} target="_blank" rel="noreferrer" style={{ color: '#2563eb', textDecoration: 'none', fontSize: 12 }}>Open in Maps ↗</a> : value}
                                </span>
                              </div>
                            ))}
                          </div>
                        </td>
                      </tr>
                    )}
                  </React.Fragment>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: 8, marginTop: 20 }}>
              <button className="page-btn" onClick={() => currentLoad(0)} disabled={page === 0}>«</button>
              <button className="page-btn" onClick={() => currentLoad(page - 1)} disabled={page === 0}>‹ Prev</button>
              <span style={{ fontSize: 13, color: '#64748b', padding: '0 12px', fontFamily: "'JetBrains Mono', monospace" }}>
                {page + 1} / {totalPages}
              </span>
              <button className="page-btn" onClick={() => currentLoad(page + 1)} disabled={page >= totalPages - 1}>Next ›</button>
              <button className="page-btn" onClick={() => currentLoad(totalPages - 1)} disabled={page >= totalPages - 1}>»</button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
