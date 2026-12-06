import { useEffect, useState } from 'react';
import { Play } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState } from '../components/common/UI';
import { getAssets, getFindings, runFindingMatching } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

export default function Findings() {
  const [items, setItems] = useState([]);
  const [assets, setAssets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [confidence, setConfidence] = useState('ALL');
  const [status, setStatus] = useState('ALL');
  const [assetId, setAssetId] = useState('ALL');
  const [matching, setMatching] = useState(false);
  const [feedback, setFeedback] = useState('');

  async function load() {
    setLoading(true);
    setError('');
    try {
      const [findingData, assetData] = await Promise.all([getFindings(), getAssets()]);
      setItems(findingData);
      setAssets(assetData);
    } catch (reason) {
      setError(reason.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  async function matchFindings() {
    if (matching) return;
    setMatching(true);
    setError('');
    setFeedback('');
    try {
      const result = await runFindingMatching();
      setFeedback(`Backend matching created ${result.createdFindings} finding(s).`);
      await load();
    } catch (reason) {
      setError(reason.message);
    } finally {
      setMatching(false);
    }
  }

  const confidences = [...new Set(items.map((item) => item.confidence).filter(Boolean))];
  const statuses = [...new Set(items.map((item) => item.status).filter(Boolean))];
  const filtered = items.filter((item) =>
    (confidence === 'ALL' || item.confidence === confidence)
    && (status === 'ALL' || item.status === status)
    && (assetId === 'ALL' || String(item.assetId) === assetId)
    && `${item.cveId} ${item.assetName} ${item.product}`.toLowerCase().includes(search.toLowerCase()));

  return (
    <>
      <PageHeader eyebrow="Evidence workspace" title="Findings"
        description="Backend-provided asset and vulnerability matches; use the matching operation to request new CPE matches."
        actions={<>{!USE_MOCK_DATA && <button className="button primary" type="button" onClick={matchFindings} disabled={matching || loading}><Play size={16} />{matching ? 'Matching...' : 'Run matching'}</button>}{USE_MOCK_DATA && <DemoBadge />}</>} />
      {feedback && <div className="panel-footer" role="status" style={{ marginBottom: 16 }}>{feedback}</div>}
      <section className="panel">
        <div className="table-toolbar">
          <div className="search-wrap"><input className="search-input" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search finding" /></div>
          <select className="search-input" style={{ maxWidth: 190, paddingLeft: 12 }} value={confidence} onChange={(event) => setConfidence(event.target.value)}>
            <option value="ALL">All matches</option>{confidences.map((value) => <option key={value}>{value}</option>)}
          </select>
          <select className="search-input" style={{ maxWidth: 190, paddingLeft: 12 }} value={status} onChange={(event) => setStatus(event.target.value)}>
            <option value="ALL">All statuses</option>{statuses.map((value) => <option key={value}>{value}</option>)}
          </select>
          <select className="search-input" style={{ maxWidth: 220, paddingLeft: 12 }} value={assetId} onChange={(event) => setAssetId(event.target.value)}>
            <option value="ALL">All assets</option>{assets.map((asset) => <option key={asset.id} value={asset.id}>{asset.assetName}</option>)}
          </select>
        </div>
        {loading ? <LoadingState /> : error ? <ErrorState message={error} /> : !filtered.length
          ? <EmptyState title={items.length ? 'No matching findings' : 'No findings in the database'} detail={items.length ? 'Try adjusting your filters.' : 'Matching requires assets and vulnerability records already stored; CSV upload currently queues a job only.'} />
          : <div className="table-wrap"><table><thead><tr><th>CVE</th><th>Affected asset</th><th>Product / version</th><th>CVSS / EPSS</th><th>KEV</th><th>Match</th><th>Status</th></tr></thead>
            <tbody>{filtered.map((item) => <tr key={item.id}>
              <td className="numeric"><strong>{item.cveId}</strong></td>
              <td>{item.assetName}</td>
              <td>{item.product}<br /><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.version}</span></td>
              <td className="numeric">{item.cvss ?? 'Incomplete'} / {item.epss == null ? 'Incomplete' : `${(item.epss * 100).toFixed(0)}%`}</td>
              <td>{item.kev ? 'Listed' : 'No'}</td>
              <td><StatusBadge tone={item.confidence.toLowerCase()}>{item.confidence}</StatusBadge></td>
              <td>{item.status}</td>
            </tr>)}</tbody>
          </table></div>}
      </section>
    </>
  );
}
