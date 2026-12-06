import { useState } from 'react';
import { Outlet, NavLink, useLocation } from 'react-router-dom';
import {
  Bell, ChevronLeft, ChevronRight, Database, LayoutDashboard, Menu,
  BookOpen, Network, Search, ShieldCheck, Target, Workflow, Wrench, X,
} from 'lucide-react';

const navItems = [
  { label: 'Dashboard', to: '/dashboard', icon: LayoutDashboard },
  { label: 'Vulnerability Intelligence', to: '/vulnerabilities', icon: ShieldCheck },
  { label: 'Asset Inventory', to: '/assets', icon: Database },
  { label: 'Risk & Findings', to: '/findings', icon: Target, paths: ['/findings', '/risk'] },
  { label: 'Remediation', to: '/optimization', icon: Wrench, paths: ['/optimization', '/remediation-plans', '/remediation-tasks', '/verification'] },
  { label: 'How It Works', to: '/how-it-works', icon: BookOpen },
  { label: 'Integrations', to: '/integrations', icon: Network },
];

const secondaryGroups = [
  {
    paths: ['/findings', '/risk'],
    tabs: [
      { label: 'Findings', to: '/findings' },
      { label: 'Risk Analysis', to: '/risk' },
    ],
  },
  {
    paths: ['/optimization', '/remediation-plans', '/remediation-tasks', '/verification'],
    tabs: [
      { label: 'Optimization', to: '/optimization' },
      { label: 'Remediation Plans', to: '/remediation-plans' },
      { label: 'Remediation Tasks', to: '/remediation-tasks' },
      { label: 'Verification', to: '/verification' },
    ],
  },
];

export default function MainLayout() {
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const location = useLocation();
  const current = navItems.find((item) =>
    (item.paths || [item.to]).some((path) => location.pathname.startsWith(path)));
  const secondaryGroup = secondaryGroups.find((group) =>
    group.paths.some((path) => location.pathname.startsWith(path)));
  const pageTitle = secondaryGroup
    ? secondaryGroup.tabs.find((tab) => tab.to === location.pathname)?.label
    : current?.label;

  const sidebar = (isCollapsed) => (
    <aside className={`sidebar ${isCollapsed ? 'collapsed' : ''}`}>
      <div className="brand">
        <div className="brand-mark"><ShieldCheck size={22} /></div>
        {!isCollapsed && <div><strong>VulnShield</strong><span>AI</span></div>}
      </div>
      <nav className="nav-list" aria-label="Primary navigation">
        {navItems.map(({ label, to, icon: Icon, paths = [to] }) => {
          const isActive = paths.some((path) => location.pathname.startsWith(path));
          return (
            <NavLink key={to} to={to} title={isCollapsed ? label : undefined}
              className={`nav-item ${isActive ? 'active' : ''}`}
              aria-label={label}
              aria-current={isActive ? 'page' : undefined}
              onClick={() => setMobileOpen(false)}>
              <Icon size={19} strokeWidth={1.8} />
              {!isCollapsed && <span>{label}</span>}
            </NavLink>
          );
        })}
      </nav>
      <button className="collapse-button" type="button" onClick={() => setCollapsed((value) => !value)}
        aria-label={isCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}>
        {isCollapsed ? <ChevronRight size={18} /> : <ChevronLeft size={18} />}
      </button>
    </aside>
  );

  return (
    <div className="app-shell">
      <div className="desktop-sidebar">{sidebar(collapsed)}</div>
      {mobileOpen && <div className="mobile-backdrop" onClick={() => setMobileOpen(false)} />}
      {mobileOpen && <div className="mobile-drawer">
        <button className="drawer-close" type="button" onClick={() => setMobileOpen(false)} aria-label="Close navigation"><X /></button>
        {sidebar(false)}
      </div>}
      <div className="workspace">
        <header className="topbar">
          <button className="mobile-menu" type="button" onClick={() => setMobileOpen(true)} aria-label="Open navigation"><Menu /></button>
          <div className="breadcrumb">
            <span>Operations</span>
            <b>/</b>
            <strong>{pageTitle || current?.label || 'Page'}</strong>
          </div>
          <div className="topbar-actions">
            <button className="icon-button" type="button" aria-label="Search"><Search size={18} /></button>
            <button className="icon-button notification-button" type="button" aria-label="Notifications">
              <Bell size={18} /><span />
            </button>
            <button className="profile-button" type="button" aria-label="Open profile">
              <span className="avatar">VS</span>
              <span className="profile-copy"><strong>VulnShield</strong><small>Security team</small></span>
            </button>
          </div>
        </header>
        <main className="main-content">
          {secondaryGroup && <nav className="secondary-tabs" aria-label={`${current.label} sections`}>
            {secondaryGroup.tabs.map((tab) => (
              <NavLink
                key={tab.to}
                to={tab.to}
                className={({ isActive }) => `secondary-tab ${isActive ? 'active' : ''}`}
                aria-current={location.pathname === tab.to ? 'page' : undefined}
              >
                {tab.label}
              </NavLink>
            ))}
          </nav>}
          <Outlet />
        </main>
      </div>
    </div>
  );
}
