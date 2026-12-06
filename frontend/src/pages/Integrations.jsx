import { useEffect, useState } from 'react';
import { Database, Cloud, Server, Workflow } from 'lucide-react';
import { PageHeader, StatusBadge, DemoBadge, LoadingState, ErrorState } from '../components/common/UI';
import { getDashboard } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Integrations() {
  const [backendStatus, setBackendStatus] = useState(USE_MOCK_DATA ? 'DEMO MODE' : 'NOT CHECKED');
  const [databaseStatus, setDatabaseStatus] = useState(USE_MOCK_DATA ? 'DEMO MODE' : 'NOT VERIFIED');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (USE_MOCK_DATA) {
      setLoading(false);
      return;
    }
    getDashboard()
      .then(() => {
        setBackendStatus('UP');
        setDatabaseStatus('REACHABLE');
      })
      .catch((reason) => {
        setBackendStatus('UNAVAILABLE');
        setDatabaseStatus('NOT VERIFIED');
        setError(reason.message);
      })
      .finally(() => setLoading(false));
  }, []);

  const integrations = [
    { name: 'Spring Boot backend', detail: 'Status from a read-only dashboard API request', status: backendStatus, icon: Server },
    { name: 'PostgreSQL', detail: 'Reachability verified only when the database-backed dashboard responds', status: databaseStatus, icon: Database },
    { name: 'Gemini API', detail: 'No backend integration-status endpoint is exposed', status: 'STATUS UNAVAILABLE', icon: Cloud },
    { name: 'ServiceNow', detail: 'No backend integration-status endpoint is exposed', status: 'STATUS UNAVAILABLE', icon: Workflow },
  ];

  return (
    <>
      <PageHeader eyebrow="Platform" title="Integrations"
        description="Backend and database status uses a read-only application API check; external integration status is not exposed by the API."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      {loading ? <LoadingState label="Checking local backend health" /> : error ? <ErrorState message={error} /> : null}
      <section className="grid-2">{integrations.map(({ name, detail, status, icon: Icon }) => (
        <article className="panel" key={name}><div className="panel-body" style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <span className="metric-icon"><Icon size={20} /></span>
          <div style={{ flex: 1 }}><strong>{name}</strong><div style={{ color: 'var(--muted)', fontSize: 13, marginTop: 4 }}>{detail}</div></div>
          <StatusBadge tone={status === 'UP' ? 'verified' : 'pending'}>{status}</StatusBadge>
        </div></article>
      ))}</section>
    </>
  );
}
