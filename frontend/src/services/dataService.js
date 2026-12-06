import { api, ApiFeatureUnavailableError, USE_MOCK_DATA } from './api';
import { assets, findings, plans, tasks, vulnerabilities } from './mockData';

const mockDelay = (value) => new Promise((resolve) => setTimeout(() => resolve(value), 350));
const pendingGets = new Map();

function get(path, config) {
  const key = `${path}:${JSON.stringify(config?.params || {})}`;
  if (pendingGets.has(key)) return pendingGets.get(key);

  const request = api.get(path, config)
    .then(({ data }) => data)
    .finally(() => {
      if (pendingGets.get(key) === request) pendingGets.delete(key);
    });
  pendingGets.set(key, request);
  return request;
}

function normalizeFinding(finding) {
  if (finding.cveId) {
    return {
      ...finding,
      cvss: finding.cvss ?? finding.cvssScore ?? null,
      epss: finding.epss ?? finding.epssProbability ?? null,
      kev: finding.kev ?? finding.kevListed ?? false,
      confidence: finding.confidence ?? finding.matchConfidence ?? 'UNKNOWN',
    };
  }

  const asset = finding.asset || {};
  const vulnerability = finding.vulnerability || {};
  return {
    id: finding.id,
    findingId: finding.id,
    assetId: asset.id,
    assetName: asset.assetName || 'Unnamed asset',
    cveId: vulnerability.cveId || 'Unknown CVE',
    product: vulnerability.product || asset.product || '—',
    version: asset.version || '—',
    cvss: vulnerability.cvssScore ?? null,
    epss: vulnerability.epssProbability ?? null,
    kev: vulnerability.kevListed ?? false,
    confidence: finding.matchConfidence || 'UNKNOWN',
    status: finding.status || 'UNKNOWN',
    evidence: finding.matchEvidence || '',
  };
}

function normalizeTask(task) {
  return {
    ...task,
    planId: task.planId ?? task.plan?.id,
    planName: task.planName ?? task.plan?.planName,
    actionCode: task.actionCode ?? task.remediationAction?.actionCode,
    actionTitle: task.actionTitle ?? task.remediationAction?.title,
    description: task.shortDescription || task.description || task.remediationAction?.title || '—',
    assignedTeam: task.assignedTeam ?? task.team ?? '',
    dueAt: task.dueAt ?? task.dueDate ?? null,
    serviceNowSysId: task.serviceNowSysId ?? null,
  };
}

function normalizeVerification(record) {
  return {
    ...record,
    remediationTaskId: record.remediationTaskId ?? record.remediationTask?.id,
    findingId: record.findingId ?? record.finding?.id ?? null,
  };
}

export async function getDashboard() {
  if (USE_MOCK_DATA) return mockDelay({ totalAssets: 128, totalVulnerabilities: 246, totalFindings: 184, openFindings: 92, criticalFindings: 18, highFindings: 34, openRemediationTasks: 27, overdueRemediationTasks: 5, averageRiskScore: 71.4, totalExpectedRiskReduction: 43.2 });
  return get('/api/v1/dashboard/summary');
}

export async function getAssets() {
  if (USE_MOCK_DATA) return mockDelay(assets);
  return get('/api/v1/assets');
}

export async function saveAsset(asset, id) {
  if (USE_MOCK_DATA) return mockDelay({ ...asset, id: id || Date.now() });
  const payload = {
    assetTag: asset.assetTag,
    assetName: asset.assetName,
    hostname: asset.hostname,
    vendor: asset.vendor,
    product: asset.product,
    version: asset.version,
    criticality: asset.criticality,
    internetExposed: Boolean(asset.internetExposed),
    environment: asset.environment,
    ownerTeam: asset.ownerTeam,
    businessServiceId: asset.businessServiceId ? Number(asset.businessServiceId) : null,
  };
  const { data } = id
    ? await api.put(`/api/v1/assets/${id}`, payload)
    : await api.post('/api/v1/assets', payload);
  return data;
}

export async function deleteAsset(id) {
  if (USE_MOCK_DATA) return mockDelay(true);
  await api.delete(`/api/v1/assets/${id}`);
}

export async function getVulnerabilities() {
  if (USE_MOCK_DATA) return mockDelay(vulnerabilities);
  return get('/api/v1/vulnerabilities');
}

export async function getKevVulnerabilities() {
  if (USE_MOCK_DATA) return mockDelay(vulnerabilities.filter((item) => item.kevListed));
  return get('/api/v1/vulnerabilities/kev');
}

export async function getVulnerabilityByCve(cveId) {
  if (USE_MOCK_DATA) {
    const item = vulnerabilities.find((vulnerability) => vulnerability.cveId.toLowerCase() === cveId.toLowerCase());
    if (!item) throw new Error(`No demonstration vulnerability exists for ${cveId}.`);
    return mockDelay(item);
  }
  return get(`/api/v1/vulnerabilities/cve/${encodeURIComponent(cveId)}`);
}

export async function getFindings() {
  if (USE_MOCK_DATA) return mockDelay(findings);
  return (await get('/api/v1/findings')).map(normalizeFinding);
}

export async function runFindingMatching() {
  if (USE_MOCK_DATA) return mockDelay({ createdFindings: 0 });
  return api.post('/api/v1/findings/matching/run').then(({ data }) => data);
}

export async function runRiskCalculation(findingIds) {
  if (USE_MOCK_DATA) return mockDelay(findings.map((finding) => ({
    id: finding.id, findingId: finding.id, cveId: finding.cveId,
    cvssPoints: finding.cvss * 7.5, epssPoints: finding.epss * 12,
    kevPoints: finding.kev ? 18 : 0, assetCriticalityPoints: 18,
    internetExposurePoints: 12, totalScore: finding.riskScore,
    priority: finding.priority, scoreComplete: finding.cvss != null && finding.epss != null,
  })));
  const { data } = await api.post('/api/v1/risks/calculate', { findingIds: findingIds || null });
  return data;
}

export async function getRiskAssessments() {
  if (USE_MOCK_DATA) {
    return mockDelay(findings.map((finding) => ({
      id: finding.id,
      findingId: finding.id,
      cveId: finding.cveId,
      cvssPoints: null,
      epssPoints: null,
      kevPoints: null,
      assetCriticalityPoints: null,
      internetExposurePoints: null,
      totalScore: finding.riskScore,
      priority: finding.priority,
      scoreComplete: finding.cvss != null && finding.epss != null,
    })));
  }

  const priorities = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'INCOMPLETE'];
  const groups = await Promise.all(priorities.map((priority) => get(`/api/v1/risks/priority/${priority}`)));
  return groups.flat();
}

export async function runOptimization(payload) {
  if (USE_MOCK_DATA) return mockDelay({
    planId: 9003,
    planName: payload.planName,
    status: 'OPTIMIZED',
    availableEngineerHours: payload.availableEngineerHours,
    budgetLimit: payload.budgetLimit,
    downtimeLimitMinutes: payload.downtimeLimitMinutes,
    totalEstimatedHours: 18.5,
    totalEstimatedCost: 4200,
    totalEstimatedDowntimeMinutes: 180,
    expectedRiskReduction: 38.4,
    optimizationExplanation: 'Demonstration output only. No optimization was calculated by the frontend.',
    selectedActions: [
      { actionId: 1, actionCode: 'PATCH-EDGE', title: 'Patch internet-facing appliance', estimatedEngineerHours: 6, estimatedCost: 1400, estimatedDowntimeMinutes: 60, estimatedRiskReduction: 18 },
      { actionId: 2, actionCode: 'UPGRADE-RUNTIME', title: 'Upgrade container runtime', estimatedEngineerHours: 8, estimatedCost: 1800, estimatedDowntimeMinutes: 90, estimatedRiskReduction: 12.4 },
      { actionId: 3, actionCode: 'VERIFY-OPENSSH', title: 'Apply OpenSSH maintenance update', estimatedEngineerHours: 4.5, estimatedCost: 1000, estimatedDowntimeMinutes: 30, estimatedRiskReduction: 8 },
    ],
  });
  const { data } = await api.post('/api/v1/optimization/run', payload);
  return data;
}

export async function getRemediationPlan(planId) {
  if (USE_MOCK_DATA) {
    const plan = plans.find((item) => item.id === Number(planId));
    if (!plan) throw new Error(`No demonstration plan exists with ID ${planId}.`);
    return mockDelay({
      planId: plan.id,
      planName: plan.name,
      status: plan.status,
      totalEstimatedHours: plan.hours,
      totalEstimatedCost: plan.budget,
      expectedRiskReduction: plan.riskReduction,
      selectedActions: [],
      createdAt: plan.createdAt,
    });
  }
  return get(`/api/v1/optimization/plans/${planId}`);
}

export async function getRemediationTasks({ taskId, planId, team } = {}) {
  if (USE_MOCK_DATA) {
    const filtered = taskId ? tasks.filter((task) => String(task.id) === String(taskId))
      : planId ? []
        : team ? tasks.filter((task) => task.team?.toLowerCase() === team.toLowerCase())
          : tasks;
    return mockDelay(filtered.map(normalizeTask));
  }
  if (taskId) return normalizeTask(await get(`/api/v1/remediation/tasks/${taskId}`));
  if (planId) return (await get(`/api/v1/remediation/plans/${planId}/tasks`)).map(normalizeTask);
  if (team) return (await get(`/api/v1/remediation/teams/${encodeURIComponent(team)}`)).map(normalizeTask);
  throw new ApiFeatureUnavailableError(
    'The backend has no remediation-task listing endpoint. Search by task ID, plan ID, or assigned team.',
  );
}

export async function getRemediationPlans() {
  if (USE_MOCK_DATA) return mockDelay(plans);
  throw new ApiFeatureUnavailableError(
    'The backend has no remediation-plan listing endpoint. Retrieve a plan by its ID.',
  );
}

export async function updateRemediationTaskStatus(taskId, status) {
  if (USE_MOCK_DATA) return mockDelay(normalizeTask({ id: Number(taskId), status }));
  const { data } = await api.patch(`/api/v1/remediation/tasks/${taskId}/status`, null, { params: { status } });
  return normalizeTask(data);
}

export async function submitVerification(payload) {
  if (USE_MOCK_DATA) return mockDelay({ id: Date.now(), ...payload, verifiedAt: new Date().toISOString() });
  const { data } = await api.post('/api/v1/verification', payload);
  return normalizeVerification(data);
}

export async function getVerification(taskId) {
  if (USE_MOCK_DATA) return mockDelay([]);
  return (await get(`/api/v1/verification/tasks/${taskId}`)).map(normalizeVerification);
}

export async function getImportJob(jobId) {
  if (USE_MOCK_DATA) return mockDelay(null);
  return get(`/api/v1/imports/${jobId}`);
}

export async function importCsv(file, source) {
  if (USE_MOCK_DATA) return mockDelay({ id: Date.now(), source, fileName: file.name, status: 'QUEUED', totalRecords: 0, processedRecords: 0, successfulRecords: 0, failedRecords: 0 });
  const form = new FormData();
  form.append('file', file);
  const { data } = await api.post('/api/v1/imports', form, {
    params: { source, validateOnly: false },
    headers: { 'Content-Type': 'multipart/form-data' },
  });
  return data;
}
