export const vulnerabilities = [
  { id: 101, cveId: 'CVE-2024-3094', description: 'Supply-chain compromise in XZ Utils affected versions.', cvssScore: 10, epssProbability: 0.82, kevListed: true, cvssSeverity: 'CRITICAL', primaryCwe: 'CWE-506', vendorProject: 'XZ Utils', product: 'liblzma', requiredAction: 'Revert affected package versions and rebuild from trusted source.' },
  { id: 102, cveId: 'CVE-2024-6387', description: 'Remote code execution condition in OpenSSH server.', cvssScore: 8.1, epssProbability: 0.74, kevListed: true, cvssSeverity: 'HIGH', primaryCwe: 'CWE-362', vendorProject: 'OpenSSH', product: 'sshd', requiredAction: 'Apply vendor security updates.' },
  { id: 103, cveId: 'CVE-2023-46805', description: 'Authentication bypass in Ivanti Connect Secure appliances.', cvssScore: 9.1, epssProbability: 0.68, kevListed: true, cvssSeverity: 'CRITICAL', primaryCwe: 'CWE-287', vendorProject: 'Ivanti', product: 'Connect Secure', requiredAction: 'Upgrade to fixed appliance release.' },
  { id: 104, cveId: 'CVE-2024-21626', description: 'Container escape through working directory handling.', cvssScore: 8.6, epssProbability: 0.43, kevListed: false, cvssSeverity: 'HIGH', primaryCwe: 'CWE-403', vendorProject: 'containerd', product: 'runc', requiredAction: 'Update runtime packages.' },
  { id: 105, cveId: 'CVE-2023-4911', description: 'Buffer overflow in glibc dynamic loader.', cvssScore: 7.8, epssProbability: 0.31, kevListed: false, cvssSeverity: 'HIGH', primaryCwe: 'CWE-120', vendorProject: 'GNU', product: 'glibc', requiredAction: 'Install security updates.' },
];

export const assets = [
  { id: 1, assetTag: 'PRD-API-01', assetName: 'Payments API Cluster', hostname: 'payments.internal', vendor: 'Kubernetes', product: 'Container platform', version: '1.29', criticality: 'CRITICAL', internetExposed: true, environment: 'Production', ownerTeam: 'Payments Platform', assetStatus: 'ACTIVE' },
  { id: 2, assetTag: 'PRD-WEB-04', assetName: 'Customer Portal', hostname: 'portal.example.com', vendor: 'NGINX', product: 'NGINX', version: '1.24.0', criticality: 'HIGH', internetExposed: true, environment: 'Production', ownerTeam: 'Web Experience', assetStatus: 'ACTIVE' },
  { id: 3, assetTag: 'DEV-RUN-02', assetName: 'Developer Build Runners', hostname: 'runner-02.dev', vendor: 'GitLab', product: 'Runner', version: '16.11', criticality: 'MEDIUM', internetExposed: false, environment: 'Development', ownerTeam: 'Developer Productivity', assetStatus: 'ACTIVE' },
  { id: 4, assetTag: 'OPS-VPN-01', assetName: 'Remote Access Gateway', hostname: 'vpn.example.com', vendor: 'Ivanti', product: 'Connect Secure', version: '22.4R1', criticality: 'CRITICAL', internetExposed: true, environment: 'Production', ownerTeam: 'Network Security', assetStatus: 'ACTIVE' },
];

export const findings = [
  { id: 501, cveId: 'CVE-2024-3094', assetName: 'Payments API Cluster', product: 'liblzma', version: '5.6.1', cvss: 10, epss: 0.82, kev: true, riskScore: 96, priority: 'CRITICAL', confidence: 'CONFIRMED', status: 'OPEN', evidence: 'Vendor, product, and package version match verified advisory evidence.' },
  { id: 502, cveId: 'CVE-2024-6387', assetName: 'Remote Access Gateway', product: 'OpenSSH', version: '9.2p1', cvss: 8.1, epss: 0.74, kev: true, riskScore: 88, priority: 'CRITICAL', confidence: 'CONFIRMED', status: 'IN_REMEDIATION', evidence: 'Detected package version falls within the affected CPE range.' },
  { id: 503, cveId: 'CVE-2023-46805', assetName: 'Remote Access Gateway', product: 'Connect Secure', version: '22.4R1', cvss: 9.1, epss: 0.68, kev: true, riskScore: 91, priority: 'CRITICAL', confidence: 'CONFIRMED', status: 'OPEN', evidence: 'Exact appliance model and version match CISA KEV metadata.' },
  { id: 504, cveId: 'CVE-2024-21626', assetName: 'Developer Build Runners', product: 'runc', version: '1.1.11', cvss: 8.6, epss: 0.43, kev: false, riskScore: 72, priority: 'HIGH', confidence: 'POTENTIAL', status: 'OPEN', evidence: 'Product match is strong, but runtime build provenance requires review.' },
];

export const tasks = [
  { id: 7001, cveId: 'CVE-2024-3094', assetName: 'Payments API Cluster', team: 'Payments Platform', priority: 'CRITICAL', dueDate: '2026-12-08', approval: 'Awaiting Approval', status: 'Awaiting Approval' },
  { id: 7002, cveId: 'CVE-2023-46805', assetName: 'Remote Access Gateway', team: 'Network Security', priority: 'CRITICAL', dueDate: '2026-12-07', approval: 'Approved', status: 'In Progress' },
  { id: 7003, cveId: 'CVE-2024-21626', assetName: 'Developer Build Runners', team: 'Developer Productivity', priority: 'HIGH', dueDate: '2026-12-12', approval: 'Pending', status: 'Open' },
  { id: 7004, cveId: 'CVE-2023-4911', assetName: 'Customer Portal', team: 'Web Experience', priority: 'HIGH', dueDate: '2026-12-15', approval: 'Approved', status: 'Verification Pending' },
];

export const plans = [
  { id: 9001, name: 'Internet-edge containment', createdAt: '2026-12-05', actions: 4, riskReduction: 38.4, hours: 18.5, budget: 4200, status: 'SUBMITTED' },
  { id: 9002, name: 'Critical production stabilization', createdAt: '2026-12-04', actions: 6, riskReduction: 52.1, hours: 27, budget: 6800, status: 'OPTIMIZED' },
];
