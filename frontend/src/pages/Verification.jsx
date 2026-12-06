import { useState } from 'react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getVerification, submitVerification } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Verification() {
  const [taskId, setTaskId] = useState('');
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [searched, setSearched] = useState(false);
  const [error, setError] = useState('');
  const [feedback, setFeedback] = useState('');
  const [form, setForm] = useState({ result: 'PASSED', evidenceReference: '', verificationNotes: '', verifiedBy: '' });

  async function loadHistory(event) {
    if (event) event.preventDefault();
    if (!/^\d+$/.test(taskId) || Number(taskId) < 1) {
      setError('Enter a valid remediation task ID.');
      return;
    }
    setLoading(true);
    setError('');
    setFeedback('');
    setSearched(true);
    try {
      setRecords(await getVerification(taskId));
    } catch (reason) {
      setRecords([]);
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  async function submit(event) {
    event.preventDefault();
    if (submitting) return;
    if (!/^\d+$/.test(taskId) || Number(taskId) < 1) {
      setError('Enter a valid remediation task ID.');
      return;
    }
    setSubmitting(true);
    setError('');
    setFeedback('');
    try {
      const record = await submitVerification({
        remediationTaskId: Number(taskId),
        findingId: null,
        ...form,
      });
      setRecords((current) => [record, ...current]);
      setFeedback('Verification evidence was submitted. No vulnerability finding was automatically marked resolved.');
      try {
        setRecords(await getVerification(taskId));
      } catch (reason) {
        setError(`Evidence was submitted, but verification history could not be refreshed: ${reason.message}`);
      }
    } catch (reason) {
      setError(reason.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Evidence validation" title="Verification"
        description="Load history by remediation task ID and submit evidence to the backend. No rescan is performed."
        actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
      {error && <ErrorState message={error} />}
      {feedback && <div className="panel-footer" role="status" style={{ marginBottom: 16 }}>{feedback}</div>}
      <div className="grid-2" style={{ gridTemplateColumns: '340px minmax(0,1fr)', alignItems: 'start' }}>
        <section className="panel">
          <div className="panel-header"><h2>Verification evidence</h2></div>
          <form className="panel-body" onSubmit={submit}>
            <div className="field" style={{ marginBottom: 12 }}><label htmlFor="verification-task-id">Remediation task ID</label><input id="verification-task-id" inputMode="numeric" value={taskId} onChange={(event) => setTaskId(event.target.value)} placeholder="Enter an existing task ID" required /></div>
            <div className="field" style={{ marginBottom: 12 }}><label>Result</label><select value={form.result} onChange={(event) => setForm({ ...form, result: event.target.value })}><option>PASSED</option><option>FAILED</option><option>PENDING</option><option>INCONCLUSIVE</option></select></div>
            <div className="field" style={{ marginBottom: 12 }}><label>Evidence reference</label><input value={form.evidenceReference} onChange={(event) => setForm({ ...form, evidenceReference: event.target.value })} placeholder="Rescan report URL or record ID" required /></div>
            <div className="field" style={{ marginBottom: 12 }}><label>Verified by</label><input value={form.verifiedBy} onChange={(event) => setForm({ ...form, verifiedBy: event.target.value })} required /></div>
            <div className="field"><label>Verification notes</label><textarea value={form.verificationNotes} onChange={(event) => setForm({ ...form, verificationNotes: event.target.value })} /></div>
            <button className="button primary" type="submit" style={{ width: '100%', marginTop: 16 }} disabled={submitting || loading}>{submitting ? 'Submitting...' : 'Submit evidence'}</button>
          </form>
        </section>
        <section className="panel">
          <div className="panel-header"><h2>Verification history</h2><button className="button" type="button" onClick={loadHistory} disabled={!taskId || loading || submitting}>{loading ? 'Loading...' : 'Load history'}</button></div>
          {loading ? <LoadingState /> : records.length
            ? <div className="table-wrap"><table><thead><tr><th>Record</th><th>Result</th><th>Evidence</th><th>Submitted</th></tr></thead>
              <tbody>{records.map((record) => <tr key={record.id}>
                <td className="numeric">VR-{record.id}</td>
                <td><StatusBadge tone={record.result?.toLowerCase() === 'passed' ? 'verified' : 'pending'}>{record.result}</StatusBadge></td>
                <td>{record.evidenceReference || '—'}</td>
                <td>{record.verifiedAt ? new Date(record.verifiedAt).toLocaleString() : '—'}</td>
              </tr>)}</tbody></table></div>
            : searched ? <EmptyState title="No verification records" detail="The backend returned no records for this task." />
              : <EmptyState title="No task selected" detail="Enter an existing remediation task ID and load its verification history." />}
        </section>
      </div>
    </>
  );
}
