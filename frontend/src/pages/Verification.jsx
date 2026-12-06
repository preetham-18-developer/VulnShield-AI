import { useEffect, useState } from 'react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState } from '../components/common/UI';
import { getRemediationTasks, getVerification, submitVerification } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Verification() {
  const [tasks,setTasks]=useState([]),[taskId,setTaskId]=useState(''),[records,setRecords]=useState([]),[loading,setLoading]=useState(false),[error,setError]=useState('');
  const [form,setForm]=useState({result:'PASSED',evidenceReference:'',verificationNotes:'',verifiedBy:''});
  useEffect(()=>{getRemediationTasks().then((data)=>{setTasks(data);if(data[0])setTaskId(String(data[0].id));});},[]);
  useEffect(()=>{if(taskId){setLoading(true);getVerification(taskId).then(setRecords).catch((reason)=>setError(reason.message)).finally(()=>setLoading(false));}},[taskId]);
  async function submit(event){event.preventDefault();setError('');try{const record=await submitVerification({remediationTaskId:Number(taskId),findingId:null,...form});setRecords((current)=>[record,...current]);}catch(reason){setError(reason?.response?.data?.message||reason.message);} }
  return <>
    <PageHeader eyebrow="Evidence validation" title="Verification" description="Submit rescan evidence and retain the backend-confirmed verification result." actions={USE_MOCK_DATA?<DemoBadge/>:null}/>
    {error&&<ErrorState message={error}/>}
    <div className="grid-2" style={{gridTemplateColumns:'340px minmax(0,1fr)',alignItems:'start'}}>
      <section className="panel"><div className="panel-header"><h2>Verification evidence</h2></div><form className="panel-body" onSubmit={submit}>
        <div className="field" style={{marginBottom:12}}><label>Remediation task</label><select value={taskId} onChange={(event)=>setTaskId(event.target.value)}><option value="">Select task</option>{tasks.map((task)=><option value={task.id} key={task.id}>TASK-{task.id} · {task.cveId}</option>)}</select></div>
        <div className="field" style={{marginBottom:12}}><label>Result</label><select value={form.result} onChange={(event)=>setForm({...form,result:event.target.value})}><option>PASSED</option><option>FAILED</option><option>PENDING</option><option>INCONCLUSIVE</option></select></div>
        <div className="field" style={{marginBottom:12}}><label>Evidence reference</label><input value={form.evidenceReference} onChange={(event)=>setForm({...form,evidenceReference:event.target.value})} placeholder="Rescan report URL or record ID" required /></div>
        <div className="field" style={{marginBottom:12}}><label>Verified by</label><input value={form.verifiedBy} onChange={(event)=>setForm({...form,verifiedBy:event.target.value})} required /></div>
        <div className="field"><label>Verification notes</label><textarea value={form.verificationNotes} onChange={(event)=>setForm({...form,verificationNotes:event.target.value})} /></div>
        <button className="button primary" type="submit" style={{width:'100%',marginTop:16}}>Submit evidence</button>
      </form></section>
      <section className="panel"><div className="panel-header"><h2>Verification history</h2></div>{loading?<LoadingState/>:records.length?<div className="table-wrap"><table><thead><tr><th>Record</th><th>Result</th><th>Evidence</th><th>Submitted</th></tr></thead><tbody>{records.map((record)=><tr key={record.id}><td className="numeric">VR-{record.id}</td><td><StatusBadge tone={record.result?.toLower?.() === 'passed'?'verified':'pending'}>{record.result}</StatusBadge></td><td>{record.evidenceReference}</td><td>{record.verifiedAt?new Date(record.verifiedAt).toLocaleString(): '—'}</td></tr>)}</tbody></table></div>:<div className="empty-state"><strong>No verification records</strong><span>The backend has not confirmed any results for this task.</span></div>}</section>
    </div>
  </>;
}
