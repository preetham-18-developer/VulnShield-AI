import { useEffect, useState } from 'react';
import { Upload } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState, Modal } from '../components/common/UI';
import { getVulnerabilities, importCsv } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Vulnerabilities() {
  const [items, setItems] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState('');
  const [search, setSearch] = useState(''), [severity, setSeverity] = useState('ALL'), [selected, setSelected] = useState(null);
  const [importOpen, setImportOpen] = useState(false), [file, setFile] = useState(null), [source, setSource] = useState('NVD'), [feedback, setFeedback] = useState('');

  useEffect(() => { getVulnerabilities().then(setItems).catch((reason) => setError(reason.message)).finally(() => setLoading(false)); }, []);
  const filtered = items.filter((item) => (severity === 'ALL' || item.cvssSeverity === severity) && `${item.cveId} ${item.description} ${item.product}`.toLowerCase().includes(search.toLowerCase()));

  async function handleImport(event) {
    event.preventDefault();
    if (!file) return;
    try { const result = await importCsv(file, source); setFeedback(`${USE_MOCK_DATA ? 'Demonstration import created' : 'Import accepted'}: ${result.fileName}`); setImportOpen(false); }
    catch (reason) { setFeedback(reason?.response?.data?.message || reason.message); }
  }

  return <>
    <PageHeader eyebrow="Threat intelligence" title="Vulnerability intelligence"
      description="Authoritative vulnerability evidence with CVSS, EPSS, and KEV context."
      actions={<><button className="button" type="button" onClick={() => setImportOpen(true)}><Upload size={16} />Import CSV</button>{USE_MOCK_DATA && <DemoBadge />}</>} />
    {feedback && <div className="panel-footer" style={{ marginBottom: 16 }}>{feedback}</div>}
    <section className="panel">
      <div className="table-toolbar"><div className="search-wrap"><SearchIcon /><input className="search-input" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search CVE or product" /></div>
        <select className="search-input" style={{ paddingLeft: 12, maxWidth: 180 }} value={severity} onChange={(event) => setSeverity(event.target.value)}><option value="ALL">All severities</option><option>CRITICAL</option><option>HIGH</option><option>MEDIUM</option><option>LOW</option></select></div>
      {loading ? <LoadingState /> : error ? <ErrorState message={error} /> : !filtered.length ? <EmptyState /> :
        <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Product</th><th>CVSS</th><th>EPSS</th><th>KEV</th><th>Severity</th><th /></tr></thead>
          <tbody>{filtered.map((item) => <tr key={item.id}><td className="numeric"><strong>{item.cveId}</strong></td><td>{item.product}</td><td className="numeric">{item.cvssScore ?? 'Incomplete'}</td><td className="numeric">{item.epssProbability == null ? 'Incomplete' : `${(item.epssProbability * 100).toFixed(1)}%`}</td><td>{item.kevListed ? <StatusBadge tone="critical">Listed</StatusBadge> : 'No'}</td><td><StatusBadge tone={item.cvssSeverity?.toLowerCase()}>{item.cvssSeverity}</StatusBadge></td><td><button className="button" type="button" onClick={() => setSelected(item)}>Details</button></td></tr>)}</tbody></table></div>}
    </section>
    <Modal open={!!selected} title={selected?.cveId || 'Vulnerability'} onClose={() => setSelected(null)}>
      {selected && <div className="field-grid"><div className="field"><label>Description</label><p>{selected.description}</p></div><div className="field"><label>Required action</label><p>{selected.requiredAction}</p></div><div className="field"><label>CWE</label><p>{selected.primaryCwe}</p></div><div className="field"><label>Vendor / product</label><p>{selected.vendorProject} / {selected.product}</p></div></div>}
    </Modal>
    <Modal open={importOpen} title="Import vulnerability intelligence" onClose={() => setImportOpen(false)} footer={<><button className="button" type="button" onClick={() => setImportOpen(false)}>Cancel</button><button className="button primary" type="submit" form="csv-import">Upload</button></>}>
      <form id="csv-import" onSubmit={handleImport}>
        <div className="field-grid"><div className="field"><label>Source</label><select value={source} onChange={(event) => setSource(event.target.value)}>{['NVD','CISA_KEV','EPSS','CPE','OTHER'].map((value) => <option key={value}>{value}</option>)}</select></div><div className="field"><label>CSV file</label><input type="file" accept=".csv,text/csv" onChange={(event) => setFile(event.target.files?.[0] || null)} /></div></div>
      </form>
    </Modal>
  </>;
}

function SearchIcon() { return <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>; }
