import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api/axiosInstance';
import '../styles/Schedules.css';

export default function SchedulesPage() {
  const navigate = useNavigate();
  const [slots, setSlots]       = useState([]);
  const [loading, setLoading]   = useState(true);
  const [newSlot, setNewSlot]   = useState('');
  const [adding, setAdding]     = useState(false);
  const [error, setError]       = useState('');

  const fetchSlots = () => {
    setLoading(true);
    api.get('/schedules')
      .then(res => setSlots(res.data))
      .catch(console.error)
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchSlots(); }, []);

  const addSlot = async (e) => {
    e.preventDefault();
    if (!newSlot) return;
    setAdding(true);
    setError('');
    try {
      await api.post('/schedules', { interviewSlot: newSlot });
      setNewSlot('');
      fetchSlots();
    } catch {
      setError('Failed to add slot.');
    } finally {
      setAdding(false);
    }
  };

  const deleteSlot = async (id) => {
    if (!window.confirm('Delete this slot?')) return;
    await api.delete(`/schedules/${id}`);
    setSlots(prev => prev.filter(s => s.id !== id));
  };

  const free   = slots.filter(s => !s.isBooked);
  const booked = slots.filter(s => s.isBooked);

  return (
    <div className="schedules-page">
      <div className="page-header">
        <button className="btn-back" onClick={() => navigate('/dashboard')}>← Dashboard</button>
        <h2>Interview Schedules</h2>
      </div>

      {/* Add Slot Form */}
      <div className="add-slot-card">
        <h3>Add Free Interview Slot</h3>
        <form onSubmit={addSlot} className="add-slot-form">
          <input
            type="datetime-local"
            value={newSlot}
            onChange={e => setNewSlot(e.target.value)}
            required
          />
          <button type="submit" className="btn-primary" disabled={adding}>
            {adding ? 'Adding...' : '+ Add Slot'}
          </button>
        </form>
        {error && <p className="error-msg">{error}</p>}
      </div>

      {loading ? (
        <div className="loading">Loading slots...</div>
      ) : (
        <>
          {/* Free Slots */}
          <div className="slots-section">
            <h3 className="slots-title">
              <span className="dot free" /> Free Slots ({free.length})
            </h3>
            {free.length === 0 ? (
              <p className="muted-text">No free slots. Add one above.</p>
            ) : (
              <div className="slots-list">
                {free.map(slot => (
                  <div className="slot-card free" key={slot.id}>
                    <span className="slot-time">
                      📅 {new Date(slot.interviewSlot).toLocaleString()}
                    </span>
                    <button className="btn-danger-sm" onClick={() => deleteSlot(slot.id)}>Delete</button>
                  </div>
                ))}
              </div>
            )}
          </div>

          {/* Booked Slots */}
          <div className="slots-section">
            <h3 className="slots-title">
              <span className="dot booked" /> Booked Slots ({booked.length})
            </h3>
            {booked.length === 0 ? (
              <p className="muted-text">No booked slots yet.</p>
            ) : (
              <div className="slots-list">
                {booked.map(slot => (
                  <div className="slot-card booked" key={slot.id}>
                    <div>
                      <span className="slot-time">
                        📅 {new Date(slot.interviewSlot).toLocaleString()}
                      </span>
                      {slot.application && (
                        <span className="slot-candidate">
                          👤 {slot.application.candidateName} — {slot.application.email}
                        </span>
                      )}
                    </div>
                    <span className="booked-badge">BOOKED</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
