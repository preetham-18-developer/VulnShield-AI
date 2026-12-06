import { useEffect, useState } from 'react';
import { Send } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState } from '../components/common/UI';
import { getRemediationPlans } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function RemediationPlans() {
  const [items,setItems]=useState([]),[loading,setLoading]=useState(true),[error,setError]=useState('');
  useEffect(()=>{getRemediationPlans().then(setItems).catch((reason)=>setError(reason.message)).finally(()=>setLoading(false));},[]);
  return <>
    <PageHeader eyebrow="Workflow" title="Remediation plans" description="Review selected actions and evidence-backed reduction targets." actions={USE_MOCK_DATA?<DemoBadge/>:null}/>
    <section className="panel">{loading?<LoadingState/>:error?<ErrorState message={error}/>:<div className="table-wrap"><table><thead><tr><th>Plan</th><th>Created</th><th>Actions</th><th>Risk reduction</th><th>Effort / budget</th><th>Status</th><th /></tr></thead><tbody>{items.map((plan)=><tr key={plan.id}><td><strong>{plan.name}</strong><br/><span className="numeric" style={{fontSize:11,color:'var(--muted)'}}>PLAN-{plan.id}</span></td><td>{plan.createdAt}</td><td className="numeric">{plan.actions}</td><td className="numeric">{plan.riskReduction}%</td><td><span className="numeric">{plan.hours}h</span><br/><span className="numeric">${plan.budget}</span></td><td><StatusBadge tone="confirmed">{plan.status}</StatusBadge></td><td><button className="button" type="button" disabled={plan.status==='SUBMITTED'} onClick={()=>alert('ServiceNow submission requires a confirmed backend workflow endpoint.')}><Send size={14}/>Submit</button></td></tr>)}</tbody></table></div>}</section>
  </>;
}
