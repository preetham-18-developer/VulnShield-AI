import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState } from '../components/common/UI';
import { runRiskCalculation } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function RiskAnalysis() {
  const [items, setItems] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState('');
  async function load() { setLoading(true); setError(''); try { setItems(await runRiskCalculation()); } catch (reason) { setError(reason?.response?.data?.message || reason.message); } finally { setLoading(false); } }
  useEffect(() => { load(); }, []);

  return <>
    <PageHeader eyebrow="Explainable scoring" title="Risk analysis"
      description="Factor contributions and missing evidence remain explicit; this page does not alter source values."
      actions={<><button className="button" type="button" onClick={load} disabled={loading}><RefreshCw size={16} />Recalculate</button>{USE_MOCK_DATA && <DemoBadge />}</>} />
    {loading ? <LoadingState label="Calculating assessments" /> : error ? <ErrorState message={error} /> :
      <div className="grid-2">{items.map((item) => <article className="panel" key={item.id}>
        <div className="panel-header"><div><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.cveId}</span><h2>Finding {item.findingId}</h2></div><StatusBadge tone={item.priority?.toLowerCase()}>{item.priority}</StatusBadge></div>
        <div className="panel-body"><div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: 16 }}><span style={{ color: 'var(--muted)' }}>Calculated risk</span><strong className="numeric" style={{ fontSize: 32 }}>{item.totalScore ?? 'Incomplete'}</strong></div>
          {[
            ['CVSS', item.cvssPoints], ['EPSS', item.epssPoints], ['KEV', item.kevPoints],
            ['Asset criticality', item.assetCriticalityPoints], ['Internet exposure', item.internetExposurePoints],
          ].map(([label, value]) => <div key={label} style={{ display: 'grid', gridTemplateColumns: '140px 1fr 48px', alignItems: 'center', gap: 8, marginBottom: 10 }}><span style={{ fontSize: 13 }}>{label}</span><span style={{ height: 6, borderRadius: 999, background: '#EEEFE7', overflow: 'hidden' }}><span style={{ display: 'block', width: `${Math.min(100, Number(value) || 0)}%`, height: '100%', background: 'var(--olive)' }}/></span><span className="numeric" style={{ textAlign: 'right', fontSize: 12 }}>{value ?? '—'}</span></div>)}
          {!item.scoreComplete && <div className="error-state" style={{ minHeight: 48, justifyContent: 'flex-start', marginTop: 12 }}>Incomplete evidence: missing CVSS or EPSS data</div>}
        </div>
      </article>)}</div>}
  </>;
}
