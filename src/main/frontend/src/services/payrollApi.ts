/**
 * payrollApi.ts — Typed Axios API client for Payroll Processing System
 * Maps to Spring REST endpoints defined in payroll controllers.
 * Covers timecards, payroll runs, pay headers, errors, and employees.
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

export default apiClient;
