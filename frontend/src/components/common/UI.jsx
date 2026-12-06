import { AlertCircle, LoaderCircle, Search } from 'lucide-react';

export function PageHeader({ eyebrow, title, description, actions }) {
  return (
    <div className="page-header">
      <div>{eyebrow && <p className="eyebrow">{eyebrow}</p>}<h1>{title}</h1>{description && <p className="page-description">{description}</p>}</div>
      {actions && <div className="page-actions">{actions}</div>}
    </div>
  );
}

export function DemoBadge() {
  return <span className="demo-badge">Demonstration data</span>;
}

export function MetricCard({ label, value, detail, tone, icon: Icon }) {
  return (
    <article className="metric-card">
      <div className="metric-top"><span>{label}</span>{Icon && <span className={`metric-icon ${tone || ''}`}><Icon size={18} /></span>}</div>
      <strong className="metric-value">{value}</strong>
      {detail && <span className="metric-detail">{detail}</span>}
    </article>
  );
}

export function StatusBadge({ children, tone = 'neutral' }) {
  return <span className={`status-badge ${tone}`}>{children}</span>;
}

export function LoadingState({ label = 'Loading...' }) {
  return <div className="loading-state"><LoaderCircle className="spin" size={20} />{label}</div>;
}

export function ErrorState({ message = 'The request could not be completed.' }) {
  return <div className="error-state"><AlertCircle size={18} />{message}</div>;
}

export function EmptyState({ title = 'No records found', detail = 'Try adjusting your filters.' }) {
  return <div className="empty-state"><Search size={22} /><strong>{title}</strong><span>{detail}</span></div>;
}

export function Modal({ open, title, children, onClose, footer }) {
  if (!open) return null;
  return (
    <div className="modal-backdrop" role="presentation" onMouseDown={(event) => event.target === event.currentTarget && onClose()}>
      <section className="modal" role="dialog" aria-modal="true" aria-label={title}>
        <div className="modal-header"><h2>{title}</h2><button type="button" onClick={onClose} aria-label="Close">×</button></div>
        <div className="modal-body">{children}</div>
        {footer && <div className="modal-footer">{footer}</div>}
      </section>
    </div>
  );
}
