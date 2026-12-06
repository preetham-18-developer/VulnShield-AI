import { useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getRiskAssessments, runRiskCalculation } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function RiskAnalysis() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [calculating, setCalculating] = useState(false);
  const [error, setError] = useState('');

  async function loadAssessments() {
    setLoading(true);
    setError('');
    try {
      setItems(await getRiskAssessments());
    } catch (reason) {
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadAssessments(); }, []);

  async function calculate() {
    if (calculating) return;
    setCalculating(true);
    setError('');
    try {
      setItems(await runRiskCalculation());
    } catch (reason) {
      setError(reason.message);
    } finally {
      setCalculating(false);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Explainable scoring" title="Risk analysis"
        description="Scores and priorities are supplied by the backend; calculation runs only when explicitly requested."
        actions={<>{!USE_MOCK_DATA && <button className="button" type="button" onClick={calculate} disabled={calculating || loading}><RefreshCw size={16} />{calculating ? 'Calculating...' : 'Calculate all findings'}</button>}{USE_MOCK_DATA && <DemoBadge />}</>} />
      {error ? <ErrorState message={error} /> : loading || calculating
        ? <LoadingState label={calculating ? 'Calculating backend risk assessments' : 'Loading stored risk assessments'} />
        : !items.length
          ? <EmptyState title="No risk assessments available" detail="Check that findings exist, then request a backend calculation." />
          : <div className="grid-2">{items.map((item) => <article className="panel" key={item.id}>
            <div className="panel-header"><div><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.cveId}</span><h2>Finding {item.findingId}</h2></div><StatusBadge tone={item.priority?.toLowerCase()}>{item.priority || 'Unknown'}</StatusBadge></div>
            <div className="panel-body">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: 16 }}><span style={{ color: 'var(--muted)' }}>Calculated risk</span><strong className="numeric" style={{ fontSize: 32 }}>{item.totalScore ?? 'Incomplete'}</strong></div>
              {[
                ['CVSS', item.cvssPoints], ['EPSS', item.epssPoints], ['KEV', item.kevPoints],
                ['Asset criticality', item.assetCriticalityPoints], ['Internet exposure', item.internetExposurePoints],
              ].map(([label, value]) => <div key={label} style={{ display: 'grid', gridTemplateColumns: '140px 1fr 48px', alignItems: 'center', gap: 8, marginBottom: 10 }}>
                <span style={{ fontSize: 13 }}>{label}</span>
                <span style={{ height: 6, borderRadius: 999, background: '#EEEFE7', overflow: 'hidden' }}><span style={{ display: 'block', width: `${Math.min(100, Number(value) || 0)}%`, height: '100%', background: 'var(--olive)' }} /></span>
                <span className="numeric" style={{ textAlign: 'right', fontSize: 12 }}>{value ?? '—'}</span>
              </div>)}
              {!item.scoreComplete && <div className="error-state" style={{ minHeight: 48, justifyContent: 'flex-start', marginTop: 12 }}>{item.missingDataNotes || 'Incomplete source evidence'}</div>}
            </div>
          </article>)}</div>}
    </>
  );
}
