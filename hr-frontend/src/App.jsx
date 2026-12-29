import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import LoginPage      from './pages/LoginPage';
import DashboardPage  from './pages/DashboardPage';
import CreateJobPage  from './pages/CreateJobPage';
import JobsPage       from './pages/JobsPage';
import SchedulesPage  from './pages/SchedulesPage';
import ProtectedRoute from './components/ProtectedRoute';

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />

        <Route path="/dashboard" element={
          <ProtectedRoute><DashboardPage /></ProtectedRoute>
        }/>
        <Route path="/create-job" element={
          <ProtectedRoute><CreateJobPage /></ProtectedRoute>
        }/>
        <Route path="/jobs" element={
          <ProtectedRoute><JobsPage /></ProtectedRoute>
        }/>
        <Route path="/schedules" element={
          <ProtectedRoute><SchedulesPage /></ProtectedRoute>
        }/>

        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
