import { useState } from 'react';
import { Activity, DollarSign, Clock3, Users } from 'lucide-react';
import { PageHeader, DemoBadge, MetricCard, StatusBadge, LoadingState, ErrorState } from '../components/common/UI';
import { runOptimization } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Optimization() {
  const [form, setForm] = useState({ planName: 'Internet-edge containment', availableEngineerHours: 40, budgetLimit: 8000, downtimeLimitMinutes: 240, numberOfEngineers: 4, maintenanceWindow: '2026-12-08 22:00–02:00' });
  const [result, setResult] = useState(null), [loading, setLoading] = useState(false), [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault(); setLoading(true); setError('');
    try { setResult(await runOptimization({ ...form, remediationActionIds: [1,2,3,4] })); }
    catch (reason) { setError(reason?.response?.data?.message || reason.message); }
    finally { setLoading(false); }
  }
  function update(key, value) { setForm((current) => ({ ...current, [key]: value })); }

  return <>
    <PageHeader eyebrow="Constraint-aware optimizer" title="Remediation optimization"
      description="Select a feasible plan from actual backend constraints. Synthetic output is never presented as a real result."
      actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
    <div className="grid-3" style={{ gridTemplateColumns: '340px minmax(0,1fr)' }}>
      <section className="panel"><div className="panel-header"><h2>Optimization constraints</h2></div><form onSubmit={submit} className="panel-body">
        <div className="field" style={{ marginBottom: 12 }}><label>Plan name</label><input value={form.planName} onChange={(event) => update('planName', event.target.value)} required /></div>
        <div className="field-grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
          <div className="field"><label>Engineer hours</label><input type="number" min="0" value={form.availableEngineerHours} onChange={(event) => update('availableEngineerHours', Number(event.target.value))} /></div>
          <div className="field"><label>Budget</label><input type="number" min="0" value={form.budgetLimit} onChange={(event) => update('budgetLimit', Number(event.target.value))} /></div>
          <div className="field"><label>Downtime (min)</label><input type="number" min="0" value={form.downtimeLimitMinutes} onChange={(event) => update('downtimeLimitMinutes', Number(event.target.value))} /></div>
          <div className="field"><label>Engineers</label><input type="number" min="1" value={form.numberOfEngineers} onChange={(event) => update('numberOfEngineers', Number(event.target.value))} /></div>
        </div>
        <div className="field" style={{ marginTop: 12 }}><label>Maintenance window</label><input value={form.maintenanceWindow} onChange={(event) => update('maintenanceWindow', event.target.value)} /></div>
        <button className="button primary" type="submit" style={{ width: '100%', marginTop: 16 }} disabled={loading}>{loading ? 'Optimizing...' : 'Optimize remediation plan'}</button>
      </form></section>
      <section>
        {loading ? <div className="panel"><LoadingState label="Running constraint-aware optimization" /></div> : error ? <div className="panel"><ErrorState message={error} /></div> : !result ? <div className="panel empty-state"><Activity size={24} /><strong>Configure and optimize</strong><span>Results will appear only after the backend responds or demonstration mode is explicitly active.</span></div> :
          <div>
            <div className="metrics-grid" style={{ gridTemplateColumns: 'repeat(4,minmax(0,1fr))' }}>
              <MetricCard label="Risk reduction" value={`${result.expectedRiskReduction}%`} detail="Expected" icon={Activity} />
              <MetricCard label="Engineering" value={`${result.totalEstimatedHours}h`} detail={`${Math.round(result.totalEstimatedHours / form.numberOfEngineers)}h / engineer`} icon={Users} />
              <MetricCard label="Budget" value={`$${result.totalEstimatedCost}`} detail={`${Math.round(result.totalEstimatedCost/result.budgetLimit*100)}% utilized`} icon={DollarSign} />
              <MetricCard label="Downtime" value={`${result.totalEstimatedDowntimeMinutes}m`} detail="Estimated" icon={Clock3} />
            </div>
            <article className="panel"><div className="panel-header"><div><span className="eyebrow">Optimization result</span><h2>{result.planName}</h2></div><StatusBadge tone="confirmed">{result.status}</StatusBadge></div>
              <div className="panel-body"><p style={{ color: 'var(--muted)', lineHeight: '24px' }}>{result.optimizationExplanation}</p>
                <div className="table-wrap"><table><thead><tr><th>Selected action</th><th>Hours</th><th>Cost</th><th>Downtime</th><th>Risk reduction</th></tr></thead><tbody>{result.selectedActions.map((action) => <tr key={action.actionId}><td><strong>{action.title}</strong><br/><span className="numeric" style={{ fontSize: 11, color: 'var(--muted)' }}>{action.actionCode}</span></td><td className="numeric">{action.estimatedEngineerHours}h</td><td className="numeric">${action.estimatedCost}</td><td className="numeric">{action.estimatedDowntimeMinutes}m</td><td className="numeric">{action.estimatedRiskReduction}%</td></tr>)}</tbody></table></div>
              </div>
            </article>
          </div>}
      </section>
    </div>
  </>;
}
