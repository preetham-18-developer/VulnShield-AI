import { useEffect, useState } from 'react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getFindings } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Findings() {
  const [items, setItems] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState('');
  const [search, setSearch] = useState(''), [confidence, setConfidence] = useState('ALL');
  useEffect(() => { getFindings().then(setItems).catch((reason) => setError(reason.message)).finally(() => setLoading(false)); }, []);
  const filtered = items.filter((item) => (confidence === 'ALL' || item.confidence === confidence) && `${item.cveId} ${item.assetName} ${item.product}`.toLowerCase().includes(search.toLowerCase()));

  return <>
    <PageHeader eyebrow="Evidence workspace" title="Findings"
      description="Confirmed matches and potential matches requiring human review."
      actions={USE_MOCK_DATA ? <DemoBadge /> : null} />
    <section className="panel"><div className="table-toolbar"><div className="search-wrap"><input className="search-input" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search finding" /></div>
      <select className="search-input" style={{ maxWidth: 190, paddingLeft: 12 }} value={confidence} onChange={(event) => setConfidence(event.target.value)}><option value="ALL">All matches</option><option>CONFIRMED</option><option>POTENTIAL</option></select></div>
      {loading ? <LoadingState /> : error ? <ErrorState message={error} /> : !filtered.length ? <EmptyState /> :
        <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Affected asset</th><th>Product / version</th><th>CVSS / EPSS</th><th>KEV</th><th>Risk</th><th>Match</th><th>Status</th></tr></thead>
          <tbody>{filtered.map((item) => <tr key={item.id}><td className="numeric"><strong>{item.cveId}</strong></td><td>{item.assetName}</td><td>{item.product}<br/><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.version}</span></td><td className="numeric">{item.cvss} / {item.epss == null ? 'Incomplete' : `${(item.epss*100).toFixed(0)}%`}</td><td>{item.kev ? 'Listed' : 'No'}</td><td><strong className="numeric">{item.riskScore}</strong></td><td><StatusBadge tone={item.confidence.toLowerCase()}>{item.confidence}</StatusBadge></td><td>{item.status}</td></tr>)}</tbody></table></div>}
    </section>
  </>;
}
