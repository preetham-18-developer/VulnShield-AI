import { useEffect, useState } from 'react';
import { AlertTriangle, ClipboardCheck, Database, ShieldAlert } from 'lucide-react';
import { Area, AreaChart, Bar, BarChart, CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { PageHeader, MetricCard, DemoBadge, LoadingState, ErrorState } from '../components/common/UI';
import { getDashboard, getFindings } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

const severityData = [
  { name: 'Critical', value: 18 }, { name: 'High', value: 34 },
  { name: 'Medium', value: 61 }, { name: 'Low', value: 71 },
];
const riskData = [
  { name: 'Mon', open: 88, residual: 82 }, { name: 'Tue', open: 84, residual: 78 },
  { name: 'Wed', open: 79, residual: 70 }, { name: 'Thu', open: 76, residual: 64 },
  { name: 'Fri', open: 71, residual: 57 }, { name: 'Sat', open: 69, residual: 51 },
  { name: 'Sun', open: 64, residual: 43 },
];

export default function Dashboard() {
  const [summary, setSummary] = useState(null);
  const [findings, setFindings] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([getDashboard(), getFindings()])
      .then(([dashboard, findingData]) => { setSummary(dashboard); setFindings(findingData.slice(0, 4)); })
      .catch((reason) => setError(reason?.response?.data?.message || reason.message));
  }, []);

  if (error) return <ErrorState message={error} />;
  if (!summary) return <LoadingState label="Loading operational summary" />;

  return (
    <>
      <PageHeader eyebrow="Security posture" title="Risk overview"
        description="A decision-focused view of exposure, findings, and remediation progress."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      <section className="metrics-grid">
        <MetricCard label="Vulnerabilities" value={summary.totalVulnerabilities} detail={`${summary.totalFindings} findings tracked`} icon={ShieldAlert} />
        <MetricCard label="Affected assets" value={summary.totalAssets} detail="Across 5 environments" icon={Database} />
        <MetricCard label="Critical & high" value={summary.criticalFindings + summary.highFindings} detail={`${summary.openFindings} findings remain open`} icon={AlertTriangle} tone="danger" />
        <MetricCard label="Open tasks" value={summary.openRemediationTasks} detail={`${summary.overdueRemediationTasks} overdue`} icon={ClipboardCheck} tone="warning" />
      </section>
      <section className="grid-2">
        <article className="panel chart-panel"><div className="panel-header"><h2>Findings by severity</h2><span className="numeric">Current</span></div><div className="panel-body">
          <ResponsiveContainer width="100%" height="100%"><BarChart data={severityData} margin={{ top: 8, right: 8, bottom: 0, left: -20 }}>
            <CartesianGrid stroke="#ECEDE5" vertical={false} /><XAxis dataKey="name" tickLine={false} axisLine={false} /><YAxis tickLine={false} axisLine={false} />
            <Tooltip /><Bar dataKey="value" fill="#73941E" radius={[4,4,0,0]} />
          </BarChart></ResponsiveContainer>
        </div></article>
        <article className="panel chart-panel"><div className="panel-header"><h2>Risk reduction trend</h2><span className="numeric">{summary.totalExpectedRiskReduction}% reduction</span></div><div className="panel-body">
          <ResponsiveContainer width="100%" height="100%"><LineChart data={riskData} margin={{ top: 8, right: 8, bottom: 0, left: -20 }}>
            <CartesianGrid stroke="#ECEDE5" vertical={false} /><XAxis dataKey="name" tickLine={false} axisLine={false} /><YAxis tickLine={false} axisLine={false} />
            <Tooltip /><Legend /><Line type="monotone" dataKey="open" stroke="#B42318" strokeWidth={2} dot={false} /><Line type="monotone" dataKey="residual" stroke="#59752A" strokeWidth={2} dot={false} />
          </LineChart></ResponsiveContainer>
        </div></article>
      </section>
      <section className="panel" style={{ marginTop: 16 }}>
        <div className="panel-header"><h2>Priority findings</h2><a className="button" href="/findings">View findings</a></div>
        <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Affected asset</th><th>CVSS</th><th>EPSS</th><th>Priority</th><th>Status</th></tr></thead>
          <tbody>{findings.map((finding) => <tr key={finding.id}><td className="numeric"><strong>{finding.cveId}</strong></td><td>{finding.assetName}</td><td className="numeric">{finding.cvss}</td><td className="numeric">{Math.round(finding.epss * 100)}%</td><td><span className={`status-badge ${finding.priority.toLowerCase()}`}>{finding.priority}</span></td><td>{finding.status}</td></tr>)}</tbody>
        </table></div>
      </section>
    </>
  );
}
