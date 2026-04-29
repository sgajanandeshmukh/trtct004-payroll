/**
 * PayrollAnalytics.tsx — Analytics page with tabbed data views
 * Tabs: Labor Costs | Departments | Overtime | Error Rates
 * Each tab fetches its own endpoint and renders a data table. Includes CSV export.
 */

import React, { useEffect, useState, useCallback } from 'react';
import {
  Box, Button, CircularProgress, Paper, Snackbar, Alert, Tab, Tabs,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Typography, IconButton, Tooltip,
} from '@mui/material';
import DownloadIcon from '@mui/icons-material/Download';
import RefreshIcon from '@mui/icons-material/Refresh';
import BarChartIcon from '@mui/icons-material/BarChart';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(val);

// ──────────────────────────────── Types ────────────────────────────────

interface LaborCostRow {
  period: string;
  totalGrossPay: number;
  totalNetPay: number;
  totalTax: number;
  employeeCount: number;
}

interface DepartmentRow {
  department: string;
  grossPay: number;
  netPay: number;
  totalTax: number;
  headcount: number;
}

interface OvertimeRow {
  department: string;
  totalOvertimeHours: number;
  totalOvertimeCost: number;
  employeeCount: number;
}

interface ErrorRateRow {
  period: string;
  totalErrors: number;
  byProgram: Record<string, number>;
}

// ──────────────────────────────── Helpers ────────────────────────────────

function exportCSV(headers: string[], rows: string[][], filename: string) {
  const csvContent = [
    headers.join(','),
    ...rows.map(r => r.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(',')),
  ].join('\n');

  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = filename;
  link.click();
  URL.revokeObjectURL(link.href);
}

// ──────────────────────────────── Component ────────────────────────────────

export default function PayrollAnalytics() {
  const [tab, setTab] = useState(0);
  const [loading, setLoading] = useState(false);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'error' });

  // Data for each tab
  const [laborCosts, setLaborCosts] = useState<LaborCostRow[]>([]);
  const [departments, setDepartments] = useState<DepartmentRow[]>([]);
  const [overtime, setOvertime] = useState<OvertimeRow[]>([]);
  const [errorRates, setErrorRates] = useState<ErrorRateRow[]>([]);

  const tabEndpoints = [
    '/analytics/labor-costs',
    '/analytics/departments',
    '/analytics/overtime',
    '/analytics/error-rates',
  ];

  const loadTab = useCallback(async (tabIndex: number) => {
    setLoading(true);
    try {
      const res = await fetch(`${API}${tabEndpoints[tabIndex]}`);
      if (!res.ok) throw new Error('Failed to load');
      const data = await res.json();
      switch (tabIndex) {
        case 0: setLaborCosts(data); break;
        case 1: setDepartments(data); break;
        case 2: setOvertime(data); break;
        case 3: setErrorRates(data); break;
      }
    } catch {
      setSnackbar({ open: true, message: 'Failed to load analytics data', severity: 'error' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadTab(tab); }, [tab, loadTab]);

  const handleExportCSV = () => {
    switch (tab) {
      case 0:
        exportCSV(
          ['Period', 'Gross Pay', 'Net Pay', 'Total Tax', 'Employees'],
          laborCosts.map(r => [r.period, String(r.totalGrossPay), String(r.totalNetPay), String(r.totalTax), String(r.employeeCount)]),
          'labor-costs.csv',
        );
        break;
      case 1:
        exportCSV(
          ['Department', 'Gross Pay', 'Net Pay', 'Total Tax', 'Headcount'],
          departments.map(r => [r.department, String(r.grossPay), String(r.netPay), String(r.totalTax), String(r.headcount)]),
          'departments.csv',
        );
        break;
      case 2:
        exportCSV(
          ['Department', 'OT Hours', 'OT Cost', 'Employees'],
          overtime.map(r => [r.department, String(r.totalOvertimeHours), String(r.totalOvertimeCost), String(r.employeeCount)]),
          'overtime.csv',
        );
        break;
      case 3: {
        // Collect all unique program names from breakdowns
        const allPrograms = new Set<string>();
        errorRates.forEach(r => {
          if (r.byProgram) Object.keys(r.byProgram).forEach(k => allPrograms.add(k));
        });
        const programs = Array.from(allPrograms);
        exportCSV(
          ['Period', 'Total Errors', ...programs],
          errorRates.map(r => [r.period, String(r.totalErrors), ...programs.map(p => String(r.byProgram?.[p] ?? 0))]),
          'error-rates.csv',
        );
        break;
      }
    }
  };

  const renderEmptyState = () => (
    <Box sx={{ py: 6, textAlign: 'center' }}>
      <BarChartIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
      <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No data available</Typography>
      <Typography variant="body2" sx={{ color: '#64748b' }}>Run payroll to generate analytics data.</Typography>
    </Box>
  );

  // ──── Labor Costs Tab ────
  const renderLaborCosts = () => (
    <TableContainer>
      <Table size="small">
        <TableHead>
          <TableRow>
            {['Period', 'Gross Pay', 'Net Pay', 'Total Tax', 'Employees'].map(h => (
              <TableCell key={h} align={h === 'Period' ? 'left' : 'right'}>{h}</TableCell>
            ))}
          </TableRow>
        </TableHead>
        <TableBody>
          {laborCosts.length === 0 ? (
            <TableRow>
              <TableCell colSpan={5}>{renderEmptyState()}</TableCell>
            </TableRow>
          ) : (
            laborCosts.map((row, i) => (
              <TableRow key={i} hover sx={{
                '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                animation: 'fadeInUp 0.3s ease-out',
                animationDelay: `${i * 0.03}s`,
                animationFillMode: 'both',
              }}>
                <TableCell sx={{ fontWeight: 600, color: '#e2e8f0' }}>{row.period}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{formatCurrency(row.totalGrossPay)}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#34d399' }}>{formatCurrency(row.totalNetPay)}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#f87171' }}>{formatCurrency(row.totalTax)}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 600, color: '#818cf8' }}>{row.employeeCount}</TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </TableContainer>
  );

  // ──── Departments Tab ────
  const renderDepartments = () => (
    <TableContainer>
      <Table size="small">
        <TableHead>
          <TableRow>
            {['Department', 'Gross Pay', 'Net Pay', 'Total Tax', 'Headcount'].map(h => (
              <TableCell key={h} align={h === 'Department' ? 'left' : 'right'}>{h}</TableCell>
            ))}
          </TableRow>
        </TableHead>
        <TableBody>
          {departments.length === 0 ? (
            <TableRow>
              <TableCell colSpan={5}>{renderEmptyState()}</TableCell>
            </TableRow>
          ) : (
            departments.map((row, i) => (
              <TableRow key={i} hover sx={{
                '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                animation: 'fadeInUp 0.3s ease-out',
                animationDelay: `${i * 0.03}s`,
                animationFillMode: 'both',
              }}>
                <TableCell sx={{ fontWeight: 600, color: '#e2e8f0' }}>{row.department}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{formatCurrency(row.grossPay)}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#34d399' }}>{formatCurrency(row.netPay)}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#f87171' }}>{formatCurrency(row.totalTax)}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 600, color: '#818cf8' }}>{row.headcount}</TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </TableContainer>
  );

  // ──── Overtime Tab ────
  const renderOvertime = () => (
    <TableContainer>
      <Table size="small">
        <TableHead>
          <TableRow>
            {['Department', 'OT Hours', 'OT Cost', 'Employees'].map(h => (
              <TableCell key={h} align={h === 'Department' ? 'left' : 'right'}>{h}</TableCell>
            ))}
          </TableRow>
        </TableHead>
        <TableBody>
          {overtime.length === 0 ? (
            <TableRow>
              <TableCell colSpan={4}>{renderEmptyState()}</TableCell>
            </TableRow>
          ) : (
            overtime.map((row, i) => (
              <TableRow key={i} hover sx={{
                '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                animation: 'fadeInUp 0.3s ease-out',
                animationDelay: `${i * 0.03}s`,
                animationFillMode: 'both',
              }}>
                <TableCell sx={{ fontWeight: 600, color: '#e2e8f0' }}>{row.department}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#fbbf24' }}>{row.totalOvertimeHours.toFixed(2)}</TableCell>
                <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#f87171' }}>{formatCurrency(row.totalOvertimeCost)}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 600, color: '#818cf8' }}>{row.employeeCount}</TableCell>
              </TableRow>
            ))
          )}
        </TableBody>
      </Table>
    </TableContainer>
  );

  // ──── Error Rates Tab ────
  const renderErrorRates = () => {
    // Collect all unique program names
    const allPrograms = new Set<string>();
    errorRates.forEach(r => {
      if (r.byProgram) Object.keys(r.byProgram).forEach(k => allPrograms.add(k));
    });
    const programs = Array.from(allPrograms);

    return (
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Period</TableCell>
              <TableCell align="right">Total Errors</TableCell>
              {programs.map(p => (
                <TableCell key={p} align="right">{p}</TableCell>
              ))}
            </TableRow>
          </TableHead>
          <TableBody>
            {errorRates.length === 0 ? (
              <TableRow>
                <TableCell colSpan={2 + programs.length}>{renderEmptyState()}</TableCell>
              </TableRow>
            ) : (
              errorRates.map((row, i) => (
                <TableRow key={i} hover sx={{
                  '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                  animation: 'fadeInUp 0.3s ease-out',
                  animationDelay: `${i * 0.03}s`,
                  animationFillMode: 'both',
                }}>
                  <TableCell sx={{ fontWeight: 600, color: '#e2e8f0' }}>{row.period}</TableCell>
                  <TableCell align="right" sx={{ fontWeight: 700, color: row.totalErrors > 0 ? '#f87171' : '#34d399', fontFamily: 'monospace' }}>
                    {row.totalErrors}
                  </TableCell>
                  {programs.map(p => (
                    <TableCell key={p} align="right" sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>
                      {row.byProgram?.[p] ?? 0}
                    </TableCell>
                  ))}
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </TableContainer>
    );
  };

  const tabRenderers = [renderLaborCosts, renderDepartments, renderOvertime, renderErrorRates];

  return (
    <AppLayout title="Payroll Analytics" subtitle="Analyze labor costs, department breakdowns, and trends" showBack backTo="/payroll">
      {/* Toolbar */}
      <Box sx={{ display: 'flex', gap: 1.5, justifyContent: 'flex-end', mb: 2, animation: 'fadeInUp 0.4s ease-out' }}>
        <Tooltip title="Refresh">
          <IconButton onClick={() => loadTab(tab)} sx={{
            bgcolor: 'rgba(148,163,184,0.08)',
            border: '1px solid rgba(148,163,184,0.1)',
            '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' },
          }}>
            <RefreshIcon sx={{ color: '#94a3b8' }} />
          </IconButton>
        </Tooltip>
        <Button variant="outlined" startIcon={<DownloadIcon />} onClick={handleExportCSV}>
          Export CSV
        </Button>
      </Box>

      {/* Tabs + Content */}
      <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden', animation: 'fadeInUp 0.4s ease-out', animationDelay: '0.1s', animationFillMode: 'both' }}>
        <Tabs
          value={tab}
          onChange={(_, v) => setTab(v)}
          sx={{
            borderBottom: '1px solid rgba(148,163,184,0.08)',
            '& .MuiTab-root': {
              color: '#64748b',
              fontWeight: 600,
              fontSize: '0.82rem',
              textTransform: 'none',
              minHeight: 48,
              '&.Mui-selected': { color: '#818cf8' },
            },
            '& .MuiTabs-indicator': {
              backgroundColor: '#6366f1',
              height: 3,
              borderRadius: '3px 3px 0 0',
            },
          }}
        >
          <Tab label="Labor Costs" />
          <Tab label="Departments" />
          <Tab label="Overtime" />
          <Tab label="Error Rates" />
        </Tabs>

        {loading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
            <CircularProgress sx={{ color: '#6366f1' }} />
          </Box>
        ) : (
          tabRenderers[tab]()
        )}

        <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
          <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>
            {tab === 0 && `${laborCosts.length} period(s)`}
            {tab === 1 && `${departments.length} department(s)`}
            {tab === 2 && `${overtime.length} department(s)`}
            {tab === 3 && `${errorRates.length} period(s)`}
          </Typography>
        </Box>
      </Paper>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
