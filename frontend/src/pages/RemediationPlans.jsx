import { useState } from 'react';
import { Link } from 'react-router-dom';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getRemediationPlan } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function RemediationPlans() {
  const [planId, setPlanId] = useState('');
  const [plan, setPlan] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [searched, setSearched] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (loading) return;
    if (!/^\d+$/.test(planId) || Number(planId) < 1) {
      setError('Enter a valid plan ID.');
      return;
    }

    setLoading(true);
    setError('');
    setSearched(true);
    try {
      setPlan(await getRemediationPlan(planId));
    } catch (reason) {
      setPlan(null);
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  const actions = plan?.selectedActions || [];

  return (
    <>
      <PageHeader eyebrow="Workflow" title="Remediation plans"
        description="Retrieve an individual plan using the backend plan ID. The backend does not expose a plan-list endpoint."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      <section className="panel">
        <form className="table-toolbar" onSubmit={submit}>
          <div className="field" style={{ maxWidth: 280 }}><label htmlFor="plan-id">Plan ID</label><input id="plan-id" value={planId} onChange={(event) => setPlanId(event.target.value)} inputMode="numeric" placeholder="Enter a plan ID" /></div>
          <button className="button primary" type="submit" disabled={loading || !planId}>{loading ? 'Loading...' : 'Load plan'}</button>
        </form>
        {loading ? <LoadingState label="Loading plan from backend" />
          : error ? <ErrorState message={error} />
            : plan ? <div className="panel-body">
              <div className="panel-header"><div><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>PLAN-{plan.planId}</span><h2>{plan.planName}</h2></div><StatusBadge tone="confirmed">{plan.status}</StatusBadge></div>
              <div className="metrics-grid">
                <div className="metric-card"><span>Selected actions</span><strong className="metric-value">{actions.length}</strong></div>
                <div className="metric-card"><span>Estimated hours</span><strong className="metric-value">{plan.totalEstimatedHours ?? '—'}</strong></div>
                <div className="metric-card"><span>Estimated cost</span><strong className="metric-value">{plan.totalEstimatedCost ?? '—'}</strong></div>
                <div className="metric-card"><span>Expected risk reduction</span><strong className="metric-value">{plan.expectedRiskReduction ?? '—'}</strong></div>
              </div>
              <p className="page-description">Created {plan.createdAt ? new Date(plan.createdAt).toLocaleString() : 'date unavailable'}</p>
              {actions.length ? <div className="table-wrap"><table><thead><tr><th>Action</th><th>Action ID</th><th>Hours</th><th>Cost</th><th>Downtime</th></tr></thead><tbody>{actions.map((action) => <tr key={action.actionId}>
                <td><strong>{action.title || '—'}</strong><br /><span className="numeric" style={{ fontSize: 11, color: 'var(--muted)' }}>{action.actionCode || '—'}</span></td>
                <td className="numeric">{action.actionId}</td><td className="numeric">{action.estimatedEngineerHours ?? '—'}</td><td className="numeric">{action.estimatedCost ?? '—'}</td><td className="numeric">{action.estimatedDowntimeMinutes ?? '—'}</td>
              </tr>)}</tbody></table></div> : <EmptyState title="No action details returned" detail="The backend returned no selected actions for this plan." />}
              <Link className="button" to={`/remediation-tasks?planId=${encodeURIComponent(plan.planId)}`}>View plan tasks</Link>
            </div>
              : searched ? <EmptyState title="Plan not found" detail="No plan was returned for the requested ID." />
                : <EmptyState title="No plan selected" detail="Enter an existing plan ID to retrieve its backend record." />}
      </section>
    </>
  );
}
