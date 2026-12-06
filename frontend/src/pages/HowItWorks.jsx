import { Link } from 'react-router-dom';
import {
  ArrowRight, BadgeCheck, CircleGauge, Database, FileUp, Network,
  SearchCheck, Wrench,
} from 'lucide-react';
import { PageHeader } from '../components/common/UI';

const steps = [
  {
    title: 'Add Your Assets',
    icon: Database,
    to: '/assets',
    destination: 'Open Assets',
    what: 'Register the applications, servers, and systems you want to monitor.',
    how: 'Create an asset record and enter its name, tag, host, vendor, product, version, environment, owner, criticality, and internet exposure.',
    result: 'The asset is saved in inventory and provides context for reviewing vulnerability findings.',
  },
  {
    title: 'Import Vulnerability Data',
    icon: FileUp,
    to: '/vulnerabilities',
    destination: 'Open Vulnerability Intelligence',
    what: 'Bring vulnerability data into VulnShield with a source label.',
    how: 'Choose NVD, CISA KEV, EPSS, CPE, or Other, then upload a CSV file.',
    result: 'VulnShield creates a queued import job with a status and processing counts. CSV parsing and persistence are not connected yet, so the upload does not populate vulnerability records.',
  },
  {
    title: 'Analyze Findings',
    icon: SearchCheck,
    to: '/findings',
    destination: 'Open Findings',
    what: 'Review vulnerability matches associated with affected assets.',
    how: 'Search findings by CVE, product, or asset, and filter by confirmed or potential match.',
    result: 'The findings list shows available asset and product details, match confidence, and status. This page displays backend-provided findings; it does not start matching.',
  },
  {
    title: 'Assess Risk',
    icon: CircleGauge,
    to: '/risk',
    destination: 'Open Risk Analysis',
    what: 'Understand a finding’s score, priority, and contributing factors.',
    how: 'Open Risk Analysis to request a calculation using CVSS, EPSS, KEV status, asset criticality, and internet exposure.',
    result: 'The backend returns scores and priorities, and marks assessments incomplete when CVSS or EPSS data is missing.',
  },
  {
    title: 'Optimize Remediation',
    icon: Wrench,
    to: '/optimization',
    destination: 'Open Optimization',
    what: 'Select remediation actions that fit available resource constraints.',
    how: 'Set a plan name, engineer-hour availability, budget, and downtime limit, then run optimization on the action IDs supplied by the page.',
    result: 'The backend saves an optimized plan and returns selected actions with estimated effort, cost, downtime, and risk reduction.',
  },
  {
    title: 'Manage Remediation',
    icon: Network,
    to: '/remediation-plans',
    destination: 'Open Remediation Plans',
    tasksTo: '/remediation-tasks',
    what: 'Review the plan and draft tasks produced by optimization.',
    how: 'Use Remediation Plans and Remediation Tasks to inspect available actions, assignments, and statuses.',
    result: 'The optimizer creates a saved plan and draft tasks. The live frontend lists are not yet wired to retrieve these records; list data is available only in demonstration mode.',
  },
  {
    title: 'Verify Fixes',
    icon: BadgeCheck,
    to: '/verification',
    destination: 'Open Verification',
    what: 'Record whether remediation was successful using submitted evidence.',
    how: 'When a remediation task is available, choose a result, enter an evidence reference and verifier, add optional notes, and submit.',
    result: 'The backend saves the verification record and updates task status for passed or failed results. The live frontend cannot currently load tasks, and VulnShield does not run a rescan.',
  },
];

export default function HowItWorks() {
  return (
    <>
      <PageHeader
        title="How VulnShield Works"
        description="A simple journey from vulnerability identification to verified remediation."
      />

      <nav className="workflow-step-nav" aria-label="Workflow steps">
        {steps.map(({ title }, index) => (
          <a
            className="workflow-step-nav-link"
            href={`#workflow-step-${index + 1}`}
            aria-label={`Go to step ${String(index + 1).padStart(2, '0')}: ${title}`}
            key={title}
          >
            <span>{String(index + 1).padStart(2, '0')}</span>
            <span>{title}</span>
          </a>
        ))}
      </nav>

      <div className="workflow-timeline">
        {steps.map(({ title, icon: Icon, to, destination, tasksTo, what, how, result }, index) => (
          <article
            className="workflow-step"
            id={`workflow-step-${index + 1}`}
            key={title}
          >
            <span className="workflow-step-number" aria-hidden="true">
              {String(index + 1).padStart(2, '0')}
            </span>
            <div className="workflow-step-card">
              <header className="workflow-step-header">
                <span className="workflow-step-icon" aria-hidden="true">
                  <Icon size={20} />
                </span>
                <h2>{title}</h2>
                <div className="workflow-open-links">
                  <Link className="workflow-open-link" to={to}>
                    {destination}
                    <ArrowRight size={16} aria-hidden="true" />
                  </Link>
                  {tasksTo && (
                    <Link className="workflow-open-link" to={tasksTo}>
                      Open Remediation Tasks
                      <ArrowRight size={16} aria-hidden="true" />
                    </Link>
                  )}
                </div>
              </header>
              <div className="workflow-step-details">
                <section className="workflow-detail">
                  <h3>WHAT WE DO</h3>
                  <p>{what}</p>
                </section>
                <section className="workflow-detail">
                  <h3>HOW WE DO IT</h3>
                  <p>{how}</p>
                </section>
                <section className="workflow-detail workflow-detail-result">
                  <h3>EXPECTED RESULT</h3>
                  <p>{result}</p>
                </section>
              </div>
            </div>
          </article>
        ))}
      </div>
    </>
  );
}
