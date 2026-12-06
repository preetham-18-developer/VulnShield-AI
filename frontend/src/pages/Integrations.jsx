import { PageHeader, StatusBadge, DemoBadge } from '../components/common/UI';
import { USE_MOCK_DATA } from '../services/api';
import { Database, Cloud, Server, Workflow } from 'lucide-react';

const integrations = [
  { name: 'Spring Boot backend', detail: 'REST API and application services', status: 'UNCONFIRMED', icon: Server },
  { name: 'PostgreSQL', detail: 'Authoritative asset and finding data', status: 'UNCONFIRMED', icon: Database },
  { name: 'Gemini API', detail: 'Supporting advisory guidance', status: 'NOT EXPOSED', icon: Cloud },
  { name: 'ServiceNow', detail: 'Approved remediation workflow', status: 'NOT EXPOSED', icon: Workflow },
];

export default function Integrations() {
  return <>
    <PageHeader eyebrow="Platform" title="Integrations" description="Connection status appears only for confirmed health or integration endpoints." actions={USE_MOCK_DATA?<DemoBadge/>:null}/>
    <section className="grid-2">{integrations.map(({name,detail,status,icon:Icon})=><article className="panel" key={name}><div className="panel-body" style={{display:'flex',alignItems:'center',gap:16}}>
      <span className="metric-icon"><Icon size={20}/></span><div style={{flex:1}}><strong>{name}</strong><div style={{color:'var(--muted)',fontSize:13,marginTop:4}}>{detail}</div></div><StatusBadge tone="pending">{status}</StatusBadge>
    </div></article>)}</section>
  </>;
}
