import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getRemediationTasks, updateRemediationTaskStatus } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

const taskStatuses = ['OPEN', 'PENDING_APPROVAL', 'APPROVED', 'SCHEDULED', 'IN_PROGRESS', 'BLOCKED', 'COMPLETED', 'FAILED', 'CANCELLED'];

export default function RemediationTasks() {
  const [searchParams] = useSearchParams();
  const initialPlanId = searchParams.get('planId') || '';
  const [searchBy, setSearchBy] = useState(initialPlanId ? 'plan' : 'task');
  const [query, setQuery] = useState(initialPlanId);
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const [error, setError] = useState('');
  const [updatingId, setUpdatingId] = useState(null);
  const [statusDrafts, setStatusDrafts] = useState({});

  async function load(value = query, mode = searchBy) {
    if (!value.trim()) {
      setError(mode === 'team' ? 'Enter an assigned team.' : `Enter a ${mode} ID.`);
      return;
    }
    if (mode !== 'team' && (!/^\d+$/.test(value) || Number(value) < 1)) {
      setError(`Enter a valid ${mode} ID.`);
      return;
    }

    setLoading(true);
    setError('');
    setSearched(true);
    try {
      const filters = mode === 'task' ? { taskId: value } : mode === 'plan' ? { planId: value } : { team: value.trim() };
      const result = await getRemediationTasks(filters);
      setItems(Array.isArray(result) ? result : [result]);
      setStatusDrafts({});
    } catch (reason) {
      setItems([]);
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (initialPlanId) load(initialPlanId, 'plan');
  }, []);

  async function saveStatus(task) {
    const status = statusDrafts[task.id] || task.status;
    if (updatingId != null || status === task.status) return;
    setUpdatingId(task.id);
    setError('');
    try {
      const updated = await updateRemediationTaskStatus(task.id, status);
      setItems((current) => current.map((item) => item.id === task.id ? updated : item));
      setStatusDrafts((current) => ({ ...current, [task.id]: updated.status }));
    } catch (reason) {
      setError(reason.message);
    } finally {
      setUpdatingId(null);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Execution" title="Remediation tasks"
        description="Retrieve tasks by task ID, plan ID, or assigned team; status changes are sent to the backend."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      <section className="panel">
        <form className="table-toolbar" onSubmit={(event) => { event.preventDefault(); load(); }}>
          <select className="search-input" style={{ maxWidth: 180, paddingLeft: 12 }} value={searchBy} onChange={(event) => setSearchBy(event.target.value)}>
            <option value="task">Task ID</option><option value="plan">Plan ID</option><option value="team">Assigned team</option>
          </select>
          <input className="search-input" value={query} onChange={(event) => setQuery(event.target.value)} placeholder={searchBy === 'team' ? 'Enter assigned team' : `Enter ${searchBy} ID`} />
          <button className="button primary" type="submit" disabled={loading || !query.trim()}>{loading ? 'Loading...' : 'Load tasks'}</button>
        </form>
        {loading ? <LoadingState label="Loading remediation tasks" /> : error ? <ErrorState message={error} />
          : !items.length ? <EmptyState title={searched ? 'No tasks found' : 'No task selected'} detail={searched ? 'No task records were returned for this search.' : 'Enter a task ID, plan ID, or assigned team to retrieve backend task records.'} />
            : <div className="table-wrap"><table><thead><tr><th>Task</th><th>Description / action</th><th>Assigned team</th><th>Assignee</th><th>Due</th><th>ServiceNow sys_id</th><th>Status</th><th /></tr></thead>
              <tbody>{items.map((task) => {
                const draft = statusDrafts[task.id] ?? task.status;
                return <tr key={task.id}>
                  <td className="numeric"><strong>TASK-{task.id}</strong></td>
                  <td>{task.description || '—'}{task.actionCode && <><br /><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{task.actionCode}</span></>}</td>
                  <td>{task.assignedTeam || '—'}</td><td>{task.assignedTo || '—'}</td>
                  <td>{task.dueAt ? new Date(task.dueAt).toLocaleString() : '—'}</td><td className="numeric">{task.serviceNowSysId || '—'}</td>
                  <td><StatusBadge tone={task.status?.toLowerCase()}>{task.status || 'Unknown'}</StatusBadge></td>
                  <td><div style={{ display: 'flex', gap: 6 }}>
                    <select aria-label={`New status for task ${task.id}`} value={draft} onChange={(event) => setStatusDrafts((current) => ({ ...current, [task.id]: event.target.value }))}>
                      {taskStatuses.map((status) => <option key={status}>{status}</option>)}
                    </select>
                    <button className="button" type="button" onClick={() => saveStatus(task)} disabled={updatingId != null || draft === task.status}>{updatingId === task.id ? 'Saving...' : 'Update'}</button>
                  </div></td>
                </tr>;
              })}</tbody>
            </table></div>}
      </section>
    </>
  );
}
