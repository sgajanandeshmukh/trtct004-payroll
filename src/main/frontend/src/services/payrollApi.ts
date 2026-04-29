/**
 * payrollApi.ts — Typed Axios API client for Payroll Processing System
 * Maps to Spring REST endpoints defined in payroll controllers.
 * Covers timecards, payroll runs, pay headers, errors, employees,
 * auth, dashboard, audit, tax config, scheduling, and analytics.
 */

import axios, { AxiosInstance, AxiosResponse } from 'axios';

// ─────────────────────────────────────────────────────────────────────────────
// Types
// ─────────────────────────────────────────────────────────────────────────────

export interface TimecardRequest {
  employeeId: string;
  payPeriodEndDate: string;
  regularHours: number;
  overtimeHours: number;
  holidayHours: number;
  sickHours: number;
  vacationHours: number;
  approvedBy: string;
}

export interface TimecardResponse {
  employeeId: string;
  employeeName?: string;
  payPeriodEndDate: string;
  regularHours: number;
  overtimeHours: number;
  holidayHours: number;
  sickHours: number;
  vacationHours: number;
  approvedBy: string;
  status: string;
}

export interface PayrollRunRequest {
  payPeriodEndDate: string;
  payDate: string;
  runMode: string;
}

export interface PayrollRunResult {
  status: string;
  payPeriodEndDate: string;
  payDate: string;
  validCount: number;
  validationErrorCount: number;
  calcErrorCount: number;
  taxErrorCount: number;
  postErrorCount: number;
  processedCount: number;
  failureMessage?: string;
  totalGrossPay: number;
  totalNetPay: number;
  totalTax: number;
}

export interface PayHeaderResponse {
  employeeId: string;
  employeeName: string;
  department?: string;
  payPeriodEndDate: string;
  payDate: string;
  regularHoursPaid: number;
  overtimeHoursPaid: number;
  payRate: number;
  grossPay: number;
  federalTax: number;
  stateTax: number;
  ficaTax: number;
  totalDeductions: number;
  netPay: number;
  status: string;
}

export interface PayrollErrorResponse {
  employeeId: string;
  programName: string;
  errorCode: string;
  errorDescription: string;
  errorDate: string;
  errorTime: string;
}

export interface EmployeeResponse {
  employeeId: string;
  employeeName: string;
  departmentCode?: string;
  employmentType: string;
  employmentStatus: string;
  hireDate: string;
  hourlyRate: number;
  payFrequency: string;
  ytdGross: number;
  ytdNetPay: number;
}

export interface DashboardSummary {
  activeEmployeeCount: number;
  totalEmployeeCount: number;
  timecardStatusBreakdown: Record<string, number>;
  kpis: {
    totalGrossPay: number;
    totalNetPay: number;
    totalTax: number;
    totalDeductions: number;
  };
  departmentCosts: Array<{
    department: string;
    grossPay: number;
    netPay: number;
    headcount: number;
  }>;
  recentErrors: Array<any>;
  healthScore: number;
  lastRunDate: string;
  lastRunStatus: string;
}

export interface AuditLogEntry {
  id: string;
  entityType: string;
  entityId: string;
  action: string;
  fieldName: string;
  oldValue: string;
  newValue: string;
  changedBy: string;
  changedAt: string;
}

export interface TaxConfigEntry {
  id: number;
  configKey: string;
  configValue: string;
  valueType: string;
  effectiveFrom: string;
  effectiveTo: string;
  description: string;
  hvId: string;
  createdBy: string;
}

export interface CalendarEntry {
  id: number;
  payPeriodEnd: string;
  payDate: string;
  runMode: string;
  status: string;
  scheduledBy: string;
  scheduledAt: string;
  executedAt: string;
  resultStatus: string;
  processedCount: number;
  errorCount: number;
  notes: string;
}

export interface LaborCostTrend {
  period: string;
  totalGrossPay: number;
  totalNetPay: number;
  totalTax: number;
  employeeCount: number;
}

export interface DepartmentComparison {
  department: string;
  grossPay: number;
  netPay: number;
  totalTax: number;
  headcount: number;
}

export interface OvertimeAnalysis {
  department: string;
  totalOvertimeHours: number;
  totalOvertimeCost: number;
  employeeCount: number;
}

export interface ErrorRate {
  period: string;
  totalErrors: number;
  byProgram: Record<string, number>;
}

// ─────────────────────────────────────────────────────────────────────────────
// API Client
// ─────────────────────────────────────────────────────────────────────────────

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

const apiClient: AxiosInstance = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

// ─────────────────────────────────────────────────────────────────────────────
// Timecard API
// ─────────────────────────────────────────────────────────────────────────────

export const timecardApi = {
  /** Get all timecards */
  getAll: (): Promise<AxiosResponse<TimecardResponse[]>> =>
    apiClient.get('/api/payroll/timecards'),

  /** Submit a new timecard */
  submit: (request: TimecardRequest): Promise<AxiosResponse<TimecardResponse>> =>
    apiClient.post('/api/payroll/timecards', request),

  /** Reset a timecard back to RECEIVED status */
  reset: (employeeId: string, payPeriodEndDate: string): Promise<AxiosResponse<TimecardResponse>> =>
    apiClient.put(`/api/payroll/timecards/${employeeId}/${payPeriodEndDate}/reset`),
};

// ─────────────────────────────────────────────────────────────────────────────
// Payroll Run API
// ─────────────────────────────────────────────────────────────────────────────

export const payrollRunApi = {
  /** Trigger a payroll processing run */
  run: (request: PayrollRunRequest): Promise<AxiosResponse<PayrollRunResult>> =>
    apiClient.post('/api/payroll/run', request),
};

// ─────────────────────────────────────────────────────────────────────────────
// Pay Header API
// ─────────────────────────────────────────────────────────────────────────────

export const payHeaderApi = {
  /** Get all pay headers (results) */
  getAll: (): Promise<AxiosResponse<PayHeaderResponse[]>> =>
    apiClient.get('/api/payroll/results'),
};

// ─────────────────────────────────────────────────────────────────────────────
// Error Log API
// ─────────────────────────────────────────────────────────────────────────────

export const errorLogApi = {
  /** Get all payroll errors */
  getAll: (): Promise<AxiosResponse<PayrollErrorResponse[]>> =>
    apiClient.get('/api/payroll/errors'),
};

// ─────────────────────────────────────────────────────────────────────────────
// Employee API
// ─────────────────────────────────────────────────────────────────────────────

export const employeeApi = {
  /** Get all employees */
  getAll: (): Promise<AxiosResponse<EmployeeResponse[]>> =>
    apiClient.get('/api/payroll/employees'),
};

// ─────────────────────────────────────────────────────────────────────────────
// Dashboard API
// ─────────────────────────────────────────────────────────────────────────────

export const dashboardApi = {
  getSummary: () => apiClient.get<DashboardSummary>('/api/payroll/dashboard'),
};

// ─────────────────────────────────────────────────────────────────────────────
// Audit API
// ─────────────────────────────────────────────────────────────────────────────

export const auditApi = {
  search: (params: { entityType?: string; entityId?: string; from?: string; to?: string }) =>
    apiClient.get<AuditLogEntry[]>('/api/payroll/audit', { params }),
  getRecent: () => apiClient.get<AuditLogEntry[]>('/api/payroll/audit/recent'),
};

// ─────────────────────────────────────────────────────────────────────────────
// Tax Config API
// ─────────────────────────────────────────────────────────────────────────────

export const taxConfigApi = {
  getAll: () => apiClient.get<TaxConfigEntry[]>('/api/payroll/tax-config'),
  getHistory: (key: string) => apiClient.get<TaxConfigEntry[]>(`/api/payroll/tax-config/${key}/history`),
  create: (data: Partial<TaxConfigEntry>) => apiClient.post<TaxConfigEntry>('/api/payroll/tax-config', data),
  update: (id: number, data: Partial<TaxConfigEntry>) => apiClient.put<TaxConfigEntry>(`/api/payroll/tax-config/${id}`, data),
};

// ─────────────────────────────────────────────────────────────────────────────
// Schedule API
// ─────────────────────────────────────────────────────────────────────────────

export const scheduleApi = {
  getAll: () => apiClient.get<CalendarEntry[]>('/api/payroll/schedule'),
  create: (data: any) => apiClient.post<CalendarEntry>('/api/payroll/schedule', data),
  cancel: (id: number) => apiClient.delete(`/api/payroll/schedule/${id}`),
  execute: (id: number) => apiClient.post(`/api/payroll/schedule/${id}/execute`),
  dryRun: (payPeriodEndDate: string) => apiClient.get('/api/payroll/schedule/dry-run', { params: { payPeriodEndDate } }),
};

// ─────────────────────────────────────────────────────────────────────────────
// Analytics API
// ─────────────────────────────────────────────────────────────────────────────

export const analyticsApi = {
  getLaborCosts: () => apiClient.get<LaborCostTrend[]>('/api/payroll/analytics/labor-costs'),
  getDepartments: (periodEnd?: string) => apiClient.get<DepartmentComparison[]>('/api/payroll/analytics/departments', { params: { periodEnd } }),
  getOvertime: () => apiClient.get<OvertimeAnalysis[]>('/api/payroll/analytics/overtime'),
  getErrorRates: () => apiClient.get<ErrorRate[]>('/api/payroll/analytics/error-rates'),
  exportCsv: (periodEnd?: string) => apiClient.get('/api/payroll/analytics/export/csv', { params: { periodEnd }, responseType: 'blob' }),
};

export default apiClient;
