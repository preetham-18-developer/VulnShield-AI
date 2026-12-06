import { useEffect, useState } from 'react';
import { Upload } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState, Modal } from '../components/common/UI';
import { getKevVulnerabilities, getVulnerabilities, getVulnerabilityByCve, importCsv } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Vulnerabilities() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [severity, setSeverity] = useState('ALL');
  const [kevOnly, setKevOnly] = useState(false);
  const [selected, setSelected] = useState(null);
  const [importOpen, setImportOpen] = useState(false);
  const [file, setFile] = useState(null);
  const [source, setSource] = useState('NVD');
  const [feedback, setFeedback] = useState('');
  const [importing, setImporting] = useState(false);
  const [lookingUp, setLookingUp] = useState(false);

  useEffect(() => {
    setLoading(true);
    setError('');
    const request = kevOnly ? getKevVulnerabilities() : getVulnerabilities();
    request.then(setItems).catch((reason) => setError(reason.message)).finally(() => setLoading(false));
  }, [kevOnly]);

  const filtered = items.filter((item) =>
    (severity === 'ALL' || item.cvssSeverity === severity)
    && `${item.cveId} ${item.description} ${item.product}`.toLowerCase().includes(search.toLowerCase()));

  async function showDetails(item) {
    setLookingUp(true);
    setFeedback('');
    try {
      setSelected(await getVulnerabilityByCve(item.cveId));
    } catch (reason) {
      setFeedback(reason.message);
    } finally {
      setLookingUp(false);
    }
  }

  async function handleImport(event) {
    event.preventDefault();
    if (!file || importing) return;
    setImporting(true);
    setFeedback('');
    try {
      const result = await importCsv(file, source);
      setFeedback(`Import job ${result.id} is ${result.status}. ${result.errorSummary || 'No processing details were returned.'}`);
      setImportOpen(false);
      setFile(null);
    } catch (reason) {
      setFeedback(reason.message);
    } finally {
      setImporting(false);
    }
  }

  return (
    <>
      <PageHeader eyebrow="Threat intelligence" title="Vulnerability intelligence"
        description="Authoritative vulnerability evidence with CVSS, EPSS, and KEV context."
        actions={<><button className="button" type="button" onClick={() => setImportOpen(true)}><Upload size={16} />Import CSV</button>{USE_MOCK_DATA && <DemoBadge />}</>} />
      {feedback && <div className="panel-footer" role="status" style={{ marginBottom: 16 }}>{feedback}</div>}
      <section className="panel">
        <div className="table-toolbar">
          <div className="search-wrap"><SearchIcon /><input className="search-input" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search CVE or product" /></div>
          <select className="search-input" style={{ paddingLeft: 12, maxWidth: 160 }} value={kevOnly ? 'KEV' : 'ALL'} onChange={(event) => setKevOnly(event.target.value === 'KEV')}>
            <option value="ALL">All records</option><option value="KEV">CISA KEV only</option>
          </select>
          <select className="search-input" style={{ paddingLeft: 12, maxWidth: 180 }} value={severity} onChange={(event) => setSeverity(event.target.value)}>
            <option value="ALL">All severities</option><option>CRITICAL</option><option>HIGH</option><option>MEDIUM</option><option>LOW</option>
          </select>
        </div>
        {loading ? <LoadingState /> : error ? <ErrorState message={error} /> : !filtered.length
          ? <EmptyState title={items.length ? 'No matching vulnerabilities' : 'No vulnerability records'} detail={items.length ? 'Try adjusting your filters.' : 'The backend currently has no vulnerability records.'} />
          : <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Product</th><th>CVSS</th><th>EPSS</th><th>KEV</th><th>Severity</th><th /></tr></thead>
            <tbody>{filtered.map((item) => <tr key={item.id}>
              <td className="numeric"><strong>{item.cveId}</strong></td>
              <td>{item.product || '—'}</td>
              <td className="numeric">{item.cvssScore ?? 'Incomplete'}</td>
              <td className="numeric">{item.epssProbability == null ? 'Incomplete' : `${(item.epssProbability * 100).toFixed(1)}%`}</td>
              <td>{item.kevListed ? <StatusBadge tone="critical">Listed</StatusBadge> : 'No'}</td>
              <td><StatusBadge tone={item.cvssSeverity?.toLowerCase()}>{item.cvssSeverity || 'Incomplete'}</StatusBadge></td>
              <td><button className="button" type="button" onClick={() => showDetails(item)} disabled={lookingUp}>{lookingUp ? 'Loading...' : 'Details'}</button></td>
            </tr>)}</tbody>
          </table></div>}
      </section>
      <Modal open={!!selected} title={selected?.cveId || 'Vulnerability'} onClose={() => setSelected(null)}>
        {selected && <div className="field-grid">
          <div className="field"><label>Description</label><p>{selected.description || '—'}</p></div>
          <div className="field"><label>Required action</label><p>{selected.requiredAction || '—'}</p></div>
          <div className="field"><label>CWE</label><p>{selected.primaryCwe || '—'}</p></div>
          <div className="field"><label>Vendor / product</label><p>{selected.vendorProject || '—'} / {selected.product || '—'}</p></div>
        </div>}
      </Modal>
      <Modal open={importOpen} title="Import vulnerability intelligence" onClose={() => !importing && setImportOpen(false)}
        footer={<><button className="button" type="button" onClick={() => setImportOpen(false)} disabled={importing}>Cancel</button><button className="button primary" type="submit" form="csv-import" disabled={!file || importing}>{importing ? 'Uploading...' : 'Upload'}</button></>}>
        <form id="csv-import" onSubmit={handleImport}>
          <div className="field-grid">
            <div className="field"><label>Source</label><select value={source} onChange={(event) => setSource(event.target.value)}>{['NVD', 'CISA_KEV', 'EPSS', 'CPE', 'OTHER'].map((value) => <option key={value}>{value}</option>)}</select></div>
            <div className="field"><label>CSV file</label><input type="file" accept=".csv,text/csv" onChange={(event) => setFile(event.target.files?.[0] || null)} /></div>
          </div>
          {!USE_MOCK_DATA && <p className="page-description">The backend currently creates a queued job only; CSV parsing and vulnerability persistence are not implemented.</p>}
        </form>
      </Modal>
    </>
  );
}

function SearchIcon() {
  return <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" /></svg>;
}
