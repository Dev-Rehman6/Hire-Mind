import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosInstance';
import '../styles/CreateJob.css';

const LEVELS = ['Intern', 'Junior', 'Mid', 'Senior'];

export default function CreateJobPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    title: '',
    department: '',
    level: 'Junior',
    location: 'Karachi, Pakistan',
    description: '',
  });
  const [loading, setLoading]   = useState(false);
  const [success, setSuccess]   = useState(false);
  const [copied, setCopied]     = useState(false);
  const [error, setError]       = useState('');

  const indeedFeedUrl = 'http://localhost:8080/api/indeed/feed.xml';

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await api.post('/jobs', form);
      setSuccess(true);
      setTimeout(() => navigate('/dashboard'), 1500);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create job.');
    } finally {
      setLoading(false);
    }
  };

  const copyFeedUrl = () => {
    navigator.clipboard.writeText(indeedFeedUrl);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="create-job-page">
      <div className="page-header">
        <button className="btn-back" onClick={() => navigate('/dashboard')}>
          ← Back to Dashboard
        </button>
        <h2>Post a New Job</h2>
      </div>

      <div className="create-job-card">
        <form onSubmit={handleSubmit}>
          <div className="form-row">
            <div className="form-group">
              <label>Job Title *</label>
              <input
                name="title"
                value={form.title}
                onChange={handleChange}
                placeholder="e.g. Backend Developer"
                required
              />
            </div>

            <div className="form-group">
              <label>Department</label>
              <input
                name="department"
                value={form.department}
                onChange={handleChange}
                placeholder="e.g. Engineering"
              />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label>Level *</label>
              <select name="level" value={form.level} onChange={handleChange}>
                {LEVELS.map((l) => (
                  <option key={l} value={l}>{l}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label>Location</label>
              <input
                name="location"
                value={form.location}
                onChange={handleChange}
                placeholder="Karachi, Pakistan"
              />
            </div>
          </div>

          <div className="form-group full-width">
            <label>Job Description *</label>
            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
              rows={6}
              placeholder="Describe responsibilities, requirements..."
              required
            />
          </div>

          {error   && <p className="error-msg">{error}</p>}
          {success && <p className="success-msg">Job posted! Redirecting...</p>}

          <div className="form-actions">
            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? 'Posting...' : 'Post Job'}
            </button>

            <button type="button" className="btn-secondary" onClick={copyFeedUrl}>
              {copied ? '✓ Copied!' : '📋 Copy Indeed XML Feed URL'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
