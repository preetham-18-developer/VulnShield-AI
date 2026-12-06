import { useEffect, useState } from 'react';
import { Eye, Plus, Trash2 } from 'lucide-react';
import { PageHeader, DemoBadge, StatusBadge, LoadingState, ErrorState, EmptyState, Modal } from '../components/common/UI';
import { deleteAsset, getAssets, saveAsset } from '../services/dataService';
import { USE_MOCK_DATA } from '../services/api';

const emptyAsset = { assetTag: '', assetName: '', hostname: '', vendor: '', product: '', version: '', criticality: 'MEDIUM', internetExposed: false, environment: 'Production', ownerTeam: '' };

export default function Assets() {
  const [items, setItems] = useState([]), [loading, setLoading] = useState(true), [error, setError] = useState('');
  const [search, setSearch] = useState(''), [criticality, setCriticality] = useState('ALL');
  const [editor, setEditor] = useState(null), [confirmId, setConfirmId] = useState(null), [selectedAsset, setSelectedAsset] = useState(null);
  const [saving, setSaving] = useState(false), [deleting, setDeleting] = useState(false);

  useEffect(() => { getAssets().then(setItems).catch((reason) => setError(reason.message)).finally(() => setLoading(false)); }, []);
  const filtered = items.filter((item) => (criticality === 'ALL' || item.criticality === criticality) && `${item.assetName} ${item.assetTag} ${item.ownerTeam}`.toLowerCase().includes(search.toLowerCase()));

  async function submit(event) {
    event.preventDefault();
    if (saving) return;
    setSaving(true);
    setError('');
    try {
      const saved = await saveAsset(editor, editor.id);
      setItems((current) => editor.id ? current.map((item) => item.id === editor.id ? saved : item) : [saved, ...current]);
      setEditor(null);
    } catch (reason) { setError(reason.message); }
    finally { setSaving(false); }
  }

  async function remove() {
    if (deleting) return;
    setDeleting(true);
    setError('');
    try { await deleteAsset(confirmId); setItems((current) => current.filter((item) => item.id !== confirmId)); setConfirmId(null); }
    catch (reason) { setError(reason.message); }
    finally { setDeleting(false); }
  }

  return <>
    <PageHeader eyebrow="Asset inventory" title="Assets"
      description="Maintain the infrastructure context used for exposure and finding analysis."
      actions={<><button className="button primary" type="button" onClick={() => setEditor({ ...emptyAsset })}><Plus size={16} />Add asset</button>{USE_MOCK_DATA && <DemoBadge />}</>} />
    <section className="panel">
      <div className="table-toolbar"><div className="search-wrap"><input className="search-input" value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search asset or owner" /></div>
        <select className="search-input" style={{ maxWidth: 180, paddingLeft: 12 }} value={criticality} onChange={(event) => setCriticality(event.target.value)}><option value="ALL">All criticality</option><option>CRITICAL</option><option>HIGH</option><option>MEDIUM</option><option>LOW</option></select></div>
      {loading ? <LoadingState /> : error ? <ErrorState message={error} /> : !filtered.length ? <EmptyState title={items.length ? 'No matching assets' : 'No assets in inventory'} detail={items.length ? 'Try adjusting your filters.' : 'Create an asset to begin building the inventory.'} /> :
        <div className="table-wrap"><table><thead><tr><th>Asset</th><th>Vendor / product</th><th>Environment</th><th>Criticality</th><th>Exposure</th><th>Owner</th><th /></tr></thead>
          <tbody>{filtered.map((item) => <tr key={item.id}><td><strong>{item.assetName}</strong><br/><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.assetTag}</span></td><td>{item.vendor} / {item.product}<br/><span className="numeric" style={{ color: 'var(--muted)', fontSize: 11 }}>{item.version}</span></td><td>{item.environment}</td><td><StatusBadge tone={item.criticality.toLowerCase()}>{item.criticality}</StatusBadge></td><td>{item.internetExposed ? 'Internet' : 'Internal'}</td><td>{item.ownerTeam}</td><td><div style={{ display: 'flex', gap: 6 }}><button className="button" type="button" onClick={() => setSelectedAsset(item)}><Eye size={14} />View</button><button className="button" type="button" onClick={() => setEditor({ ...item })}>Edit</button><button className="icon-button" type="button" aria-label={`Delete ${item.assetName}`} onClick={() => setConfirmId(item.id)}><Trash2 size={16} /></button></div></td></tr>)}</tbody>
        </table></div>}
    </section>
    <Modal open={!!selectedAsset} title={selectedAsset?.assetName || 'Asset details'} onClose={() => setSelectedAsset(null)}>
      {selectedAsset && <div className="field-grid">
        {[
          ['Asset tag', selectedAsset.assetTag], ['Hostname', selectedAsset.hostname], ['Vendor', selectedAsset.vendor],
          ['Product', selectedAsset.product], ['Version', selectedAsset.version], ['Environment', selectedAsset.environment],
          ['Criticality', selectedAsset.criticality], ['Internet exposure', selectedAsset.internetExposed ? 'Internet exposed' : 'Internal'],
          ['Owner team', selectedAsset.ownerTeam], ['Status', selectedAsset.assetStatus], ['Business service', selectedAsset.businessServiceName],
        ].map(([label, value]) => <div className="field" key={label}><label>{label}</label><p>{value || '—'}</p></div>)}
      </div>}
    </Modal>
    <Modal open={!!editor} title={editor?.id ? 'Edit asset' : 'Add asset'} onClose={() => !saving && setEditor(null)} footer={<><button className="button" type="button" onClick={() => setEditor(null)} disabled={saving}>Cancel</button><button className="button primary" type="submit" form="asset-form" disabled={saving}>{saving ? 'Saving...' : editor?.id ? 'Save changes' : 'Create asset'}</button></>}>
      {editor && <form id="asset-form" onSubmit={submit} className="field-grid">
        {[
          ['assetTag','Asset tag'], ['assetName','Asset name'], ['hostname','Hostname'], ['vendor','Vendor'], ['product','Product'], ['version','Version'], ['environment','Environment'], ['ownerTeam','Owner team'],
        ].map(([key, label]) => <div className="field" key={key}><label>{label}</label><input required value={editor[key] || ''} onChange={(event) => setEditor({ ...editor, [key]: event.target.value })} /></div>)}
        <div className="field"><label>Criticality</label><select value={editor.criticality} onChange={(event) => setEditor({ ...editor, criticality: event.target.value })}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select></div>
        <div className="field"><label>Internet exposure</label><select value={String(editor.internetExposed)} onChange={(event) => setEditor({ ...editor, internetExposed: event.target.value === 'true' })}><option value="false">Internal</option><option value="true">Internet exposed</option></select></div>
      </form>}
    </Modal>
    <Modal open={!!confirmId} title="Delete asset" onClose={() => !deleting && setConfirmId(null)} footer={<><button className="button" type="button" onClick={() => setConfirmId(null)} disabled={deleting}>Cancel</button><button className="button danger" type="button" onClick={remove} disabled={deleting}>{deleting ? 'Deleting...' : 'Delete asset'}</button></>}><p>Confirm deletion of this asset and its inventory context.</p></Modal>
  </>;
}
