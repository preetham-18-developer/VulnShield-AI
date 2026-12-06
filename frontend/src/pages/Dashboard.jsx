import { useEffect, useState } from 'react';
import { AlertTriangle, ClipboardCheck, Database, ShieldAlert } from 'lucide-react';
import { Link } from 'react-router-dom';
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { PageHeader, MetricCard, DemoBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getDashboard, getFindings } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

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

  const severityData = [
    { name: 'Critical', value: summary.criticalFindings ?? 0 },
    { name: 'High', value: summary.highFindings ?? 0 },
  ];

  return (
    <>
      <PageHeader eyebrow="Security posture" title="Risk overview"
        description="A decision-focused view of exposure, findings, and remediation progress."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      <section className="metrics-grid">
        <MetricCard label="Vulnerabilities" value={summary.totalVulnerabilities ?? 0} detail={`${summary.totalFindings ?? 0} findings tracked`} icon={ShieldAlert} />
        <MetricCard label="Assets" value={summary.totalAssets ?? 0} detail="In inventory" icon={Database} />
        <MetricCard label="Critical & high" value={(summary.criticalFindings ?? 0) + (summary.highFindings ?? 0)} detail={`${summary.openFindings ?? 0} findings remain open`} icon={AlertTriangle} tone="danger" />
        <MetricCard label="Open tasks" value={summary.openRemediationTasks ?? 0} detail={`${summary.overdueRemediationTasks ?? 0} overdue`} icon={ClipboardCheck} tone="warning" />
      </section>
      <section className="grid-2">
        <article className="panel chart-panel"><div className="panel-header"><h2>Critical and high findings</h2><span className="numeric">Current</span></div><div className="panel-body">
          <ResponsiveContainer width="100%" height="100%"><BarChart data={severityData} margin={{ top: 8, right: 8, bottom: 0, left: -20 }}>
            <CartesianGrid stroke="#ECEDE5" vertical={false} /><XAxis dataKey="name" tickLine={false} axisLine={false} /><YAxis tickLine={false} axisLine={false} />
            <Tooltip /><Bar dataKey="value" fill="#73941E" radius={[4,4,0,0]} />
          </BarChart></ResponsiveContainer>
        </div></article>
        <article className="panel chart-panel">
          <div className="panel-header"><h2>Risk summary</h2><span className="numeric">Backend metrics</span></div>
          <div className="panel-body">
            <div className="metric-card"><span>Average risk score</span><strong className="metric-value">{summary.averageRiskScore ?? '—'}</strong></div>
            <div className="metric-card"><span>Expected risk reduction</span><strong className="metric-value">{summary.totalExpectedRiskReduction ?? '—'}</strong></div>
            <p className="page-description">Historical trend data is not exposed by the dashboard API.</p>
          </div>
        </article>
      </section>
      <section className="panel" style={{ marginTop: 16 }}>
        <div className="panel-header"><h2>Findings</h2><Link className="button" to="/findings">View findings</Link></div>
        {findings.length === 0 ? <EmptyState title="No findings in the database" detail="Findings will appear here after backend matching creates records." /> :
        <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Affected asset</th><th>CVSS</th><th>EPSS</th><th>Match</th><th>Status</th></tr></thead>
          <tbody>{findings.map((finding) => <tr key={finding.id}><td className="numeric"><strong>{finding.cveId}</strong></td><td>{finding.assetName}</td><td className="numeric">{finding.cvss ?? 'Incomplete'}</td><td className="numeric">{finding.epss == null ? 'Incomplete' : `${(finding.epss * 100).toFixed(1)}%`}</td><td>{finding.confidence}</td><td>{finding.status}</td></tr>)}</tbody>
        </table></div>
        }
      </section>
    </>
  );
}
