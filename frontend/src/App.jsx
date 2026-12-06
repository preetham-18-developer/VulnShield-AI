import { Navigate, Route, Routes } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import Dashboard from './pages/Dashboard';
import Vulnerabilities from './pages/Vulnerabilities';
import Assets from './pages/Assets';
import Findings from './pages/Findings';
import RiskAnalysis from './pages/RiskAnalysis';
import Optimization from './pages/Optimization';
import RemediationPlans from './pages/RemediationPlans';
import RemediationTasks from './pages/RemediationTasks';
import Verification from './pages/Verification';
import Integrations from './pages/Integrations';
import HowItWorks from './pages/HowItWorks';
import NotFound from './pages/NotFound';

export default function App() {
  return (
    <Routes>
      <Route element={<MainLayout />}>
        <Route path="/" element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/vulnerabilities" element={<Vulnerabilities />} />
        <Route path="/assets" element={<Assets />} />
        <Route path="/findings" element={<Findings />} />
        <Route path="/risk" element={<RiskAnalysis />} />
        <Route path="/optimization" element={<Optimization />} />
        <Route path="/remediation-plans" element={<RemediationPlans />} />
        <Route path="/remediation-tasks" element={<RemediationTasks />} />
        <Route path="/verification" element={<Verification />} />
        <Route path="/how-it-works" element={<HowItWorks />} />
        <Route path="/integrations" element={<Integrations />} />
        <Route path="*" element={<NotFound />} />
      </Route>
    </Routes>
  );
}
