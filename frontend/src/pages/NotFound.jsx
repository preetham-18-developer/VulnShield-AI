import { PageHeader } from '../components/common/UI';

export default function NotFound() {
  return <><PageHeader eyebrow="404" title="Page not found" description="The requested VulnShield workspace does not exist." /><a className="button primary" href="/dashboard">Return to dashboard</a></>;
}
