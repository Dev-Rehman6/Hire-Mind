import { useEffect, useState, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosInstance';
import '../styles/Dashboard.css';

const STATUSES = ['ALL', 'APPLIED', 'SCHEDULED', 'SELECTED', 'REJECTED'];
const LEVELS   = ['ALL', 'Intern', 'Junior', 'Mid', 'Senior'];

const STATUS_COLORS = {
  APPLIED:   '#3b82f6',
  SCHEDULED: '#f59e0b',
  SELECTED:  '#10b981',
  REJECTED:  '#ef4444',
};

export default function DashboardPage() {
  const navigate = useNavigate();
  const [applications, setApplications]   = useState([]);
  const [loading, setLoading]             = useState(true);
  const [filterStatus, setFilterStatus]   = useState('ALL');
  const [filterLevel, setFilterLevel]     = useState('ALL');
  const [actionLoading, setActionLoading] = useState(null);
  const [seedMsg, setSeedMsg]             = useState('');
  const [seeding, setSeeding]             = useState(false);
  const [scheduleModal, setScheduleModal] = useState(null); // { appId, name }
  const [scheduleSlot, setScheduleSlot]   = useState('');
  const [scheduleLoading, setScheduleLoading] = useState(false);

  const sheetUrl = `https://docs.google.com/spreadsheets/d/${import.meta.env.VITE_SHEET_ID || '1Hno8ZNygH6DIz2Zm1oPZQk7auIIOIVP3AcykpwaP15Q'}/edit`;

  const fetchApplications = useCallback(async () => {
    setLoading(true);
    try {
      const res = await api.get('/applications');
      setApplications(res.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchApplications(); }, [fetchApplications]);

  // Select / Reject
  const updateStatus = async (id, status) => {
    setActionLoading(id + status);
    try {
      const res = await api.patch(`/applications/${id}/status`, { status });
      setApplications(prev => prev.map(a => a.id === id ? res.data : a));
    } catch {
      alert('Status update failed.');
    } finally {
      setActionLoading(null);
    }
  };

  // Manual Schedule submit
  const submitManualSchedule = async () => {
    if (!scheduleSlot) return;
    setScheduleLoading(true);
    try {
      const res = await api.post(`/applications/${scheduleModal.appId}/schedule`, {
        interviewSlot: scheduleSlot,
      });
      setApplications(prev => prev.map(a => a.id === scheduleModal.appId ? res.data : a));
      setScheduleModal(null);
      setScheduleSlot('');
      alert(`✅ Interview scheduled for ${scheduleModal.name}! Confirmation email sent.`);
    } catch {
      alert('Scheduling failed. Try again.');
    } finally {
      setScheduleLoading(false);
    }
  };

  // Seed test data
  const seedData = async () => {
    setSeeding(true); setSeedMsg('');
    try {
      const res = await fetch('http://localhost:8080/api/test/seed', { method: 'POST' });
      setSeedMsg(await res.text());
      fetchApplications();
    } catch { setSeedMsg('Seed failed.'); }
    finally { setSeeding(false); }
  };

  const clearData = async () => {
    if (!window.confirm('Clear all data?')) return;
    await fetch('http://localhost:8080/api/test/clear', { method: 'DELETE' });
    setSeedMsg('Cleared.'); fetchApplications();
  };

  const handleLogout = () => { localStorage.clear(); navigate('/login'); };

  const filtered = applications.filter(app => {
    const sm = filterStatus === 'ALL' || app.status === filterStatus;
    const lm = filterLevel  === 'ALL' || app.job?.level === filterLevel;
    return sm && lm;
  });

  const stats = {
    total:     applications.length,
    applied:   applications.filter(a => a.status === 'APPLIED').length,
    scheduled: applications.filter(a => a.status === 'SCHEDULED').length,
    selected:  applications.filter(a => a.status === 'SELECTED').length,
    rejected:  applications.filter(a => a.status === 'REJECTED').length,
  };

  return (
    <div className="dashboard">

      {/* Top Bar */}
      <header className="top-bar">
        <div className="top-bar-left">
          <span className="top-logo">👥</span>
          <div>
            <h1>HR Dashboard</h1>
            <span className="user-label">{localStorage.getItem('userEmail')}</span>
          </div>
        </div>
        <div className="top-bar-right">
          <button className="btn-nav" onClick={() => navigate('/jobs')}>📋 Jobs</button>
          <button className="btn-nav" onClick={() => navigate('/schedules')}>📅 Schedules</button>
          <a href={sheetUrl} target="_blank" rel="noreferrer" className="btn-sheet">📊 Google Sheet</a>
          <button className="btn-primary" onClick={() => navigate('/create-job')}>+ New Job</button>
          <button className="btn-logout" onClick={handleLogout}>Logout</button>
        </div>
      </header>

      {/* Stats */}
      <div className="stats-row">
        {[
          { label: 'Total',     value: stats.total,     color: '#6366f1' },
          { label: 'Applied',   value: stats.applied,   color: '#3b82f6' },
          { label: 'Scheduled', value: stats.scheduled, color: '#f59e0b' },
          { label: 'Selected',  value: stats.selected,  color: '#10b981' },
          { label: 'Rejected',  value: stats.rejected,  color: '#ef4444' },
        ].map(s => (
          <div className="stat-card" key={s.label}>
            <span className="stat-value" style={{ color: s.color }}>{s.value}</span>
            <span className="stat-label">{s.label}</span>
          </div>
        ))}
      </div>

      {/* Test Data Bar */}
      <div className="seed-bar">
        <span className="seed-label">🧪 Test:</span>
        <button className="btn-seed" onClick={seedData} disabled={seeding}>
          {seeding ? 'Seeding...' : '+ Seed Data'}
        </button>
        <button className="btn-clear" onClick={clearData}>🗑 Clear All</button>
        <button className="btn-refresh" onClick={fetchApplications}>↻ Refresh</button>
        {seedMsg && <span className="seed-msg">{seedMsg}</span>}
      </div>

      {/* Filters */}
      <div className="filters-bar">
        <div className="filter-group">
          <label>Status</label>
          <div className="filter-buttons">
            {STATUSES.map(s => (
              <button key={s} className={`filter-btn ${filterStatus === s ? 'active' : ''}`}
                onClick={() => setFilterStatus(s)}>{s}</button>
            ))}
          </div>
        </div>
        <div className="filter-group">
          <label>Level</label>
          <div className="filter-buttons">
            {LEVELS.map(l => (
              <button key={l} className={`filter-btn ${filterLevel === l ? 'active' : ''}`}
                onClick={() => setFilterLevel(l)}>{l}</button>
            ))}
          </div>
        </div>
        <span className="result-count">{filtered.length} result(s)</span>
      </div>

      {/* Table */}
      {loading ? (
        <div className="loading">Loading applications...</div>
      ) : filtered.length === 0 ? (
        <div className="empty-state">
          <p>No applications yet.</p>
          <p style={{ fontSize: '13px', color: '#94a3b8', marginTop: '8px' }}>
            Candidates send CV to your email → system auto-parses → shows here.
          </p>
        </div>
      ) : (
        <div className="table-wrapper">
          <table className="applications-table">
            <thead>
              <tr>
                <th>Candidate</th>
                <th>Email</th>
                <th>Job</th>
                <th>Level</th>
                <th>Fit Score</th>
                <th>Skills</th>
                <th>AI Comments</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(app => (
                <tr key={app.id}>
                  <td className="bold">{app.candidateName}</td>
                  <td className="muted">{app.email}</td>
                  <td>{app.job?.title || '—'}</td>
                  <td><span className="level-badge">{app.job?.level || '—'}</span></td>
                  <td><FitScoreBar score={app.fitScore} threshold={50} /></td>
                  <td className="skills-cell" title={app.skills}>{app.skills || '—'}</td>
                  <td className="ai-comments" title={app.aiComments}>{app.aiComments || '—'}</td>
                  <td>
                    <span className="status-badge"
                      style={{ backgroundColor: STATUS_COLORS[app.status] }}>
                      {app.status}
                    </span>
                  </td>
                  <td className="actions">
                    {/* Select */}
                    {app.status !== 'SELECTED' && app.status !== 'REJECTED' && (
                      <button className="btn-select" disabled={!!actionLoading}
                        onClick={() => updateStatus(app.id, 'SELECTED')}>
                        {actionLoading === app.id + 'SELECTED' ? '...' : '✓ Select'}
                      </button>
                    )}
                    {/* Reject */}
                    {app.status !== 'SELECTED' && app.status !== 'REJECTED' && (
                      <button className="btn-reject" disabled={!!actionLoading}
                        onClick={() => updateStatus(app.id, 'REJECTED')}>
                        {actionLoading === app.id + 'REJECTED' ? '...' : '✗ Reject'}
                      </button>
                    )}
                    {/* Manual Schedule */}
                    {app.status === 'APPLIED' && (
                      <button className="btn-schedule"
                        onClick={() => setScheduleModal({ appId: app.id, name: app.candidateName })}>
                        📅 Schedule
                      </button>
                    )}
                    {(app.status === 'SELECTED' || app.status === 'REJECTED') && (
                      <span className="muted" style={{ fontSize: '12px' }}>Done</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Manual Schedule Modal */}
      {scheduleModal && (
        <div className="modal-overlay" onClick={() => setScheduleModal(null)}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <h3>📅 Schedule Interview</h3>
            <p className="modal-candidate">Candidate: <strong>{scheduleModal.name}</strong></p>
            <p className="modal-note">
              An email with interview details will be sent to the candidate automatically.
            </p>
            <div className="form-group">
              <label>Interview Date & Time</label>
              <input
                type="datetime-local"
                value={scheduleSlot}
                onChange={e => setScheduleSlot(e.target.value)}
                min={new Date().toISOString().slice(0, 16)}
              />
            </div>
            <div className="modal-actions">
              <button className="btn-primary" onClick={submitManualSchedule}
                disabled={!scheduleSlot || scheduleLoading}>
                {scheduleLoading ? 'Scheduling...' : '✓ Confirm & Send Email'}
              </button>
              <button className="btn-secondary" onClick={() => setScheduleModal(null)}>
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function FitScoreBar({ score, threshold = 50 }) {
  if (score == null) return <span>—</span>;
  const color = score >= threshold ? '#10b981' : '#ef4444';
  return (
    <div className="fitscore-cell">
      <div className="fitscore-bar-bg">
        <div className="fitscore-bar-fill"
          style={{ width: `${score}%`, backgroundColor: color }} />
      </div>
      <span className="fitscore-label" style={{ color }}>{score}</span>
    </div>
  );
}
