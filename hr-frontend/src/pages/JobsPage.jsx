import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosInstance';
import '../styles/Jobs.css';

const STATUS_COLOR = { OPEN: '#10b981', CLOSED: '#ef4444' };

export default function JobsPage() {
  const navigate = useNavigate();
  const [jobs, setJobs]       = useState([]);
  const [loading, setLoading] = useState(true);
  const [copied, setCopied]   = useState(false);

  const feedUrl = 'http://localhost:8080/api/indeed/feed.xml';

  useEffect(() => {
    api.get('/jobs')
      .then(res => setJobs(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const deleteJob = async (id) => {
    if (!window.confirm('Delete this job?')) return;
    await api.delete(`/jobs/${id}`);
    setJobs(prev => prev.filter(j => j.id !== id));
  };

  const copyFeed = () => {
    navigator.clipboard.writeText(feedUrl);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="jobs-page">
      <div className="jobs-header">
        <div className="jobs-header-left">
          <button className="btn-back" onClick={() => navigate('/dashboard')}>← Dashboard</button>
          <h2>Job Postings</h2>
        </div>
        <div className="jobs-header-right">
          <button className="btn-secondary" onClick={copyFeed}>
            {copied ? '✓ Copied!' : '📋 Copy Indeed Feed URL'}
          </button>
          <button className="btn-primary" onClick={() => navigate('/create-job')}>+ New Job</button>
        </div>
      </div>

      {/* Indeed feed URL display */}
      <div className="feed-info">
        <span className="feed-label">Indeed XML Feed:</span>
        <code className="feed-url">{feedUrl}</code>
        <a href={feedUrl} target="_blank" rel="noreferrer" className="feed-preview">Preview ↗</a>
      </div>

      {loading ? (
        <div className="loading">Loading jobs...</div>
      ) : jobs.length === 0 ? (
        <div className="empty-state">No jobs yet. Create one!</div>
      ) : (
        <div className="jobs-grid">
          {jobs.map(job => (
            <div className="job-card" key={job.id}>
              <div className="job-card-top">
                <div>
                  <h3>{job.title}</h3>
                  <p className="job-dept">{job.department || 'No Department'} · {job.location}</p>
                </div>
                <span className="job-status-badge" style={{ backgroundColor: STATUS_COLOR[job.status] || '#6366f1' }}>
                  {job.status}
                </span>
              </div>
              <div className="job-meta">
                <span className="level-badge">{job.level}</span>
                <span className="job-date">Posted: {new Date(job.createdAt).toLocaleDateString()}</span>
              </div>
              <p className="job-desc">{job.description}</p>
              <div className="job-actions">
                <button className="btn-danger" onClick={() => deleteJob(job.id)}>Delete</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
