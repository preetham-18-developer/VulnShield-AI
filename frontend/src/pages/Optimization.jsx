import { useState } from 'react';
import { Activity, DollarSign, Clock3, RefreshCw } from 'lucide-react';
import { PageHeader, DemoBadge, MetricCard, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { runOptimization } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

const emptyForm = {
  planName: '',
  resourceCapacityId: '',
  remediationActionIds: '',
  availableEngineerHours: '',
  budgetLimit: '',
  downtimeLimitMinutes: '',
  planningStart: '',
  planningEnd: '',
};

function toNumberOrNull(value) {
  return value === '' ? null : Number(value);
}

function toInstant(value) {
  return value ? new Date(value).toISOString() : null;
}

export default function Optimization() {
  const [form, setForm] = useState(emptyForm);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    if (loading) return;
    setLoading(true);
    setError('');

    try {
      const actionIds = form.remediationActionIds.split(',').map((value) => value.trim()).filter(Boolean);
      if (!USE_MOCK_DATA && actionIds.length === 0) {
        throw new Error('Enter remediation action IDs verified from backend data. The backend does not expose an action catalog.');
      }
      if (actionIds.some((value) => !/^\d+$/.test(value) || Number(value) < 1)) {
        throw new Error('Remediation action IDs must be positive whole numbers.');
      }
      if (!form.availableEngineerHours && !form.resourceCapacityId) {
        throw new Error('Provide verified engineer-hour availability or a resource capacity ID.');
      }

      const payload = {
        planName: form.planName.trim() || null,
        resourceCapacityId: toNumberOrNull(form.resourceCapacityId),
        availableEngineerHours: toNumberOrNull(form.availableEngineerHours),
        budgetLimit: toNumberOrNull(form.budgetLimit),
        downtimeLimitMinutes: toNumberOrNull(form.downtimeLimitMinutes),
        remediationActionIds: actionIds.map(Number),
        planningStart: toInstant(form.planningStart),
        planningEnd: toInstant(form.planningEnd),
      };
      setResult(await runOptimization(payload));
    } catch (reason) {
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  function update(key, value) {
    setForm((current) => ({ ...current, [key]: value }));
  }

  return (
    <>
      <PageHeader eyebrow="Constraint-aware optimizer" title="Remediation optimization"
        description="Submit only action IDs and resource constraints verified in backend data; the frontend does not invent candidate actions or capacity."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      <div className="grid-3" style={{ gridTemplateColumns: '340px minmax(0,1fr)' }}>
        <section className="panel">
          <div className="panel-header"><h2>Optimization constraints</h2></div>
          <form onSubmit={submit} className="panel-body">
            <div className="field" style={{ marginBottom: 12 }}><label>Plan name</label><input value={form.planName} onChange={(event) => update('planName', event.target.value)} placeholder="Optional" /></div>
            <div className="field" style={{ marginBottom: 12 }}><label>Remediation action IDs</label><input value={form.remediationActionIds} onChange={(event) => update('remediationActionIds', event.target.value)} placeholder="Comma-separated backend IDs" /></div>
            <div className="field" style={{ marginBottom: 12 }}><label>Resource capacity ID</label><input type="number" min="1" value={form.resourceCapacityId} onChange={(event) => update('resourceCapacityId', event.target.value)} placeholder="Optional verified ID" /></div>
            <div className="field-grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field"><label>Engineer hours</label><input type="number" min="0" step="0.01" value={form.availableEngineerHours} onChange={(event) => update('availableEngineerHours', event.target.value)} placeholder="Optional with capacity ID" /></div>
              <div className="field"><label>Budget limit</label><input type="number" min="0" step="0.01" value={form.budgetLimit} onChange={(event) => update('budgetLimit', event.target.value)} placeholder="Optional" /></div>
              <div className="field"><label>Downtime limit (min)</label><input type="number" min="0" value={form.downtimeLimitMinutes} onChange={(event) => update('downtimeLimitMinutes', event.target.value)} placeholder="Optional" /></div>
              <div className="field"><label>Planning start</label><input type="datetime-local" value={form.planningStart} onChange={(event) => update('planningStart', event.target.value)} /></div>
              <div className="field"><label>Planning end</label><input type="datetime-local" value={form.planningEnd} onChange={(event) => update('planningEnd', event.target.value)} /></div>
            </div>
            {!USE_MOCK_DATA && <p className="page-description" style={{ marginTop: 12 }}>No backend endpoint lists remediation actions or resource capacities. Use IDs from an authorized backend source; otherwise this workflow cannot be submitted safely.</p>}
            <button className="button primary" type="submit" style={{ width: '100%', marginTop: 16 }} disabled={loading}>{loading ? 'Optimizing...' : 'Optimize remediation plan'}</button>
          </form>
        </section>
        <section>
          {loading ? <div className="panel"><LoadingState label="Running backend constraint-aware optimization" /></div>
            : error ? <div className="panel"><ErrorState message={error} /></div>
              : !result ? <div className="panel empty-state"><Activity size={24} /><strong>Configure and optimize</strong><span>Results appear only after the backend responds.</span></div>
                : <div>
                  <div className="metrics-grid" style={{ gridTemplateColumns: 'repeat(4,minmax(0,1fr))' }}>
                    <MetricCard label="Risk reduction" value={result.expectedRiskReduction ?? '—'} detail="Backend estimate" icon={Activity} />
                    <MetricCard label="Engineering" value={result.totalEstimatedHours == null ? '—' : `${result.totalEstimatedHours}h`} detail={`${result.availableEngineerHours ?? '—'}h available`} icon={Clock3} />
                    <MetricCard label="Estimated cost" value={result.totalEstimatedCost ?? '—'} detail="Backend estimate" icon={DollarSign} />
                    <MetricCard label="Downtime" value={result.totalEstimatedDowntimeMinutes == null ? '—' : `${result.totalEstimatedDowntimeMinutes}m`} detail="Backend estimate" icon={RefreshCw} />
                  </div>
                  <article className="panel"><div className="panel-header"><div><span className="eyebrow">Optimization result</span><h2>{result.planName || 'Unnamed plan'}</h2></div><StatusBadge tone="confirmed">{result.status}</StatusBadge></div>
                    <div className="panel-body">
                      <p style={{ color: 'var(--muted)', lineHeight: '24px' }}>{result.optimizationExplanation || 'No explanation was returned.'}</p>
                      {result.selectedActions?.length
                        ? <div className="table-wrap"><table><thead><tr><th>Selected action</th><th>Hours</th><th>Cost</th><th>Downtime</th><th>Risk reduction</th></tr></thead><tbody>{result.selectedActions.map((action) => <tr key={action.actionId}>
                          <td><strong>{action.title}</strong><br /><span className="numeric" style={{ fontSize: 11, color: 'var(--muted)' }}>{action.actionCode}</span></td>
                          <td className="numeric">{action.estimatedEngineerHours ?? '—'}h</td>
                          <td className="numeric">{action.estimatedCost ?? '—'}</td>
                          <td className="numeric">{action.estimatedDowntimeMinutes ?? '—'}m</td>
                          <td className="numeric">{action.estimatedRiskReduction ?? '—'}</td>
                        </tr>)}</tbody></table></div>
                        : <EmptyState title="No actions selected" detail="The backend returned no selected actions for these constraints." />}
                    </div>
                  </article>
                </div>}
        </section>
      </div>
    </>
  );
}
