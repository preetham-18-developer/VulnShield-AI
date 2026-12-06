import { api, USE_MOCK_DATA } from './api';
import { assets, findings, plans, tasks, vulnerabilities } from './mockData';

const mockDelay = (value) => new Promise((resolve) => setTimeout(() => resolve(value), 350));

export async function getDashboard() {
  if (USE_MOCK_DATA) return mockDelay({ totalAssets: 128, totalVulnerabilities: 246, totalFindings: 184, openFindings: 92, criticalFindings: 18, highFindings: 34, openRemediationTasks: 27, overdueRemediationTasks: 5, averageRiskScore: 71.4, totalExpectedRiskReduction: 43.2 });
  const { data } = await api.get('/api/v1/dashboard/summary');
  return data;
}

export async function getAssets() {
  if (USE_MOCK_DATA) return mockDelay(assets);
  const { data } = await api.get('/api/v1/assets');
  return data;
}

export async function saveAsset(asset, id) {
  if (USE_MOCK_DATA) return mockDelay({ ...asset, id: id || Date.now() });
  const { data } = id
    ? await api.put(`/api/v1/assets/${id}`, asset)
    : await api.post('/api/v1/assets', asset);
  return data;
}

export async function deleteAsset(id) {
  if (USE_MOCK_DATA) return mockDelay(true);
  await api.delete(`/api/v1/assets/${id}`);
}

export async function getVulnerabilities() {
  if (USE_MOCK_DATA) return mockDelay(vulnerabilities);
  const { data } = await api.get('/api/v1/vulnerabilities');
  return data;
}

export async function getFindings() {
  if (USE_MOCK_DATA) return mockDelay(findings);
  const { data } = await api.get('/api/v1/findings');
  return data;
}

export async function runRiskCalculation(findingIds) {
  if (USE_MOCK_DATA) return mockDelay(findings.map((finding) => ({
    id: finding.id, findingId: finding.id, cveId: finding.cveId,
    cvssPoints: finding.cvss * 7.5, epssPoints: finding.epss * 12,
    kevPoints: finding.kev ? 18 : 0, assetCriticalityPoints: 18,
    internetExposurePoints: 12, totalScore: finding.riskScore,
    priority: finding.priority, scoreComplete: finding.cvss != null && finding.epss != null,
  })));
  const { data } = await api.post('/api/v1/risks/calculate', {
    findingIds: findingIds || null,
    recalculateExisting: true,
    calculationVersion: 'actual-backend',
  });
  return data;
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

export async function getRemediationTasks() {
  if (USE_MOCK_DATA) return mockDelay(tasks);
  return Promise.resolve([]);
}

export async function getRemediationPlans() {
  if (USE_MOCK_DATA) return mockDelay(plans);
  return Promise.resolve([]);
}

export async function submitVerification(payload) {
  if (USE_MOCK_DATA) return mockDelay({ id: Date.now(), ...payload, verifiedAt: new Date().toISOString() });
  const { data } = await api.post('/api/v1/verification', payload);
  return data;
}

export async function getVerification(taskId) {
  if (USE_MOCK_DATA) return mockDelay([]);
  const { data } = await api.get(`/api/v1/verification/tasks/${taskId}`);
  return data;
}

export async function importCsv(file, source) {
  if (USE_MOCK_DATA) return mockDelay({ id: Date.now(), source, fileName: file.name, status: 'QUEUED', totalRecords: 0, processedRecords: 0, successfulRecords: 0, failedRecords: 0 });
  const form = new FormData();
  form.append('file', file);
  const { data } = await api.post('/api/v1/imports', form, { params: { source, validateOnly: false } });
  return data;
}
