import { useEffect, useState } from 'react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState } from '../components/common/UI';
import { getRemediationTasks } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function RemediationTasks() {
  const [items,setItems]=useState([]),[loading,setLoading]=useState(true),[error,setError]=useState('');
  useEffect(()=>{getRemediationTasks().then(setItems).catch((reason)=>setError(reason.message)).finally(()=>setLoading(false));},[]);
  return <>
    <PageHeader eyebrow="Execution" title="Remediation tasks" description="Track assignment, approval, due dates, and remediation status." actions={USE_MOCK_DATA?<DemoBadge/>:null}/>
    <section className="panel">{loading?<LoadingState/>:error?<ErrorState message={error}/>:<div className="table-wrap"><table><thead><tr><th>Task</th><th>Vulnerability</th><th>Affected asset</th><th>Team</th><th>Priority</th><th>Due date</th><th>Approval</th><th>Status</th></tr></thead><tbody>{items.map((task)=><tr key={task.id}><td className="numeric"><strong>TASK-{task.id}</strong></td><td className="numeric">{task.cveId}</td><td>{task.assetName}</td><td>{task.team}</td><td><StatusBadge tone={task.priority.toLowerCase()}>{task.priority}</StatusBadge></td><td>{task.dueDate}</td><td>{task.approval}</td><td>{task.status}</td></tr>)}</tbody></table></div>}</section>
  </>;
}
