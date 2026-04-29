/**
 * PayrollDashboard.tsx — Main /payroll page replacing PayrollMenu
 * Displays KPIs, payroll cycle status, timecard tracker, department costs, and quick actions.
 */

import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Box, Card, CardActionArea, CardContent, Chip, CircularProgress,
  Grid, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Typography, Tooltip,
} from '@mui/material';
import PeopleIcon from '@mui/icons-material/People';
import AttachMoneyIcon from '@mui/icons-material/AttachMoney';
import AccountBalanceWalletIcon from '@mui/icons-material/AccountBalanceWallet';
import FavoriteIcon from '@mui/icons-material/Favorite';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import PlayCircleOutlineIcon from '@mui/icons-material/PlayCircleOutline';
import ReceiptLongIcon from '@mui/icons-material/ReceiptLong';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import GavelIcon from '@mui/icons-material/Gavel';
import SettingsIcon from '@mui/icons-material/Settings';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import BarChartIcon from '@mui/icons-material/BarChart';
import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import PaymentsIcon from '@mui/icons-material/Payments';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

interface DashboardData {
  activeEmployees: number;
  totalGrossPay: number;
  totalNetPay: number;
  healthScore: number;
  lastRunDate: string;
  lastRunStatus: string;
  timecardCounts: Record<string, number>;
  departmentSummary: Array<{
    department: string;
    grossPay: number;
    netPay: number;
    headcount: number;
  }>;
}

const formatCurrency = (val: number) =>
  new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 0, maximumFractionDigits: 0 }).format(val);

const statusChipColors: Record<string, { bg: string; color: string; border: string }> = {
  RECEIVED:   { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
  VALIDATED:  { bg: 'rgba(6,182,212,0.12)',  color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  CALCULATED: { bg: 'rgba(99,102,241,0.12)', color: '#818cf8', border: 'rgba(99,102,241,0.25)' },
  POSTED:     { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
  INVALID:    { bg: 'rgba(239,68,68,0.12)',  color: '#f87171', border: 'rgba(239,68,68,0.25)' },
  COMPLETE:   { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
  IN_PROGRESS:{ bg: 'rgba(6,182,212,0.12)',  color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  FAILED:     { bg: 'rgba(239,68,68,0.12)',  color: '#f87171', border: 'rgba(239,68,68,0.25)' },
  SCHEDULED:  { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
};

const defaultChipStyle = { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' };

const kpiConfig = [
  {
    key: 'activeEmployees',
    label: 'Active Employees',
    icon: <PeopleIcon sx={{ fontSize: 24, color: '#fff' }} />,
    gradient: 'linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%)',
    glowColor: 'rgba(59,130,246,0.3)',
    format: (v: number) => v.toLocaleString(),
  },
  {
    key: 'totalGrossPay',
    label: 'Total Gross Pay',
    icon: <AttachMoneyIcon sx={{ fontSize: 24, color: '#fff' }} />,
    gradient: 'linear-gradient(135deg, #10b981 0%, #34d399 100%)',
    glowColor: 'rgba(16,185,129,0.3)',
    format: (v: number) => formatCurrency(v),
  },
  {
    key: 'totalNetPay',
    label: 'Total Net Pay',
    icon: <AccountBalanceWalletIcon sx={{ fontSize: 24, color: '#fff' }} />,
    gradient: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)',
    glowColor: 'rgba(139,92,246,0.3)',
    format: (v: number) => formatCurrency(v),
  },
  {
    key: 'healthScore',
    label: 'Health Score',
    icon: <FavoriteIcon sx={{ fontSize: 24, color: '#fff' }} />,
    gradient: 'linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%)',
    glowColor: 'rgba(245,158,11,0.3)',
    format: (v: number) => `${v}%`,
  },
];

const quickActions = [
  { title: 'Timecards', path: '/payroll/timecards', icon: <AccessTimeIcon />, gradient: 'linear-gradient(135deg, #10b981 0%, #34d399 100%)', glow: 'rgba(16,185,129,0.4)', adminOnly: false },
  { title: 'Employees', path: '/payroll/employees', icon: <PeopleIcon />, gradient: 'linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%)', glow: 'rgba(59,130,246,0.4)', adminOnly: false },
  { title: 'Run Payroll', path: '/payroll/run', icon: <PlayCircleOutlineIcon />, gradient: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)', glow: 'rgba(139,92,246,0.4)', adminOnly: true },
  { title: 'Pay Results', path: '/payroll/results', icon: <ReceiptLongIcon />, gradient: 'linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%)', glow: 'rgba(245,158,11,0.4)', adminOnly: false },
  { title: 'Error Log', path: '/payroll/errors', icon: <ErrorOutlineIcon />, gradient: 'linear-gradient(135deg, #ef4444 0%, #f87171 100%)', glow: 'rgba(239,68,68,0.4)', adminOnly: false },
  { title: 'Audit Trail', path: '/payroll/audit', icon: <GavelIcon />, gradient: 'linear-gradient(135deg, #06b6d4 0%, #22d3ee 100%)', glow: 'rgba(6,182,212,0.4)', adminOnly: false },
  { title: 'Tax Config', path: '/payroll/tax-config', icon: <SettingsIcon />, gradient: 'linear-gradient(135deg, #ec4899 0%, #f472b6 100%)', glow: 'rgba(236,72,153,0.4)', adminOnly: true },
  { title: 'Schedule', path: '/payroll/schedule', icon: <CalendarMonthIcon />, gradient: 'linear-gradient(135deg, #14b8a6 0%, #2dd4bf 100%)', glow: 'rgba(20,184,166,0.4)', adminOnly: false },
  { title: 'Analytics', path: '/payroll/analytics', icon: <BarChartIcon />, gradient: 'linear-gradient(135deg, #f97316 0%, #fb923c 100%)', glow: 'rgba(249,115,22,0.4)', adminOnly: false },
];

export default function PayrollDashboard() {
  const navigate = useNavigate();
  const [data, setData] = useState<DashboardData | null>(null);
  const [loading, setLoading] = useState(true);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'error' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/dashboard`);
      if (!res.ok) throw new Error('Failed to load');
      const raw = await res.json();
      setData({
        activeEmployees: raw.activeEmployeeCount ?? 0,
        totalGrossPay: raw.kpis?.totalGrossPay ?? 0,
        totalNetPay: raw.kpis?.totalNetPay ?? 0,
        healthScore: raw.healthScore ?? 0,
        lastRunDate: raw.lastRunDate ?? '-',
        lastRunStatus: raw.lastRunStatus ?? 'N/A',
        timecardCounts: raw.timecardStatusBreakdown ?? {},
        departmentSummary: raw.departmentCosts ?? [],
      });
    } catch {
      // If dashboard endpoint not available, build from existing data
      try {
        const [empRes, tcRes, phRes] = await Promise.all([
          fetch(`${API}/employees`).then(r => r.json()),
          fetch(`${API}/timecards`).then(r => r.json()),
          fetch(`${API}/results`).then(r => r.json()),
        ]);
        const activeEmployees = Array.isArray(empRes) ? empRes.filter((e: any) => e.employmentStatus === 'ACTIVE').length : 0;
        const totalGrossPay = Array.isArray(phRes) ? phRes.reduce((s: number, p: any) => s + (p.grossPay || 0), 0) : 0;
        const totalNetPay = Array.isArray(phRes) ? phRes.reduce((s: number, p: any) => s + (p.netPay || 0), 0) : 0;

        // Count timecards by status
        const timecardCounts: Record<string, number> = {};
        if (Array.isArray(tcRes)) {
          tcRes.forEach((tc: any) => {
            timecardCounts[tc.status] = (timecardCounts[tc.status] || 0) + 1;
          });
        }

        // Department summary from pay headers
        const deptMap: Record<string, { grossPay: number; netPay: number; headcount: Set<string> }> = {};
        if (Array.isArray(phRes)) {
          phRes.forEach((p: any) => {
            const dept = p.department || 'UNKNOWN';
            if (!deptMap[dept]) deptMap[dept] = { grossPay: 0, netPay: 0, headcount: new Set() };
            deptMap[dept].grossPay += p.grossPay || 0;
            deptMap[dept].netPay += p.netPay || 0;
            deptMap[dept].headcount.add(p.employeeId);
          });
        }
        const departmentSummary = Object.entries(deptMap).map(([department, d]) => ({
          department,
          grossPay: d.grossPay,
          netPay: d.netPay,
          headcount: d.headcount.size,
        }));

        const errRes = await fetch(`${API}/errors`).then(r => r.json()).catch(() => []);
        const errorCount = Array.isArray(errRes) ? errRes.length : 0;
        const totalTc = Array.isArray(tcRes) ? tcRes.length : 0;
        const healthScore = totalTc > 0 ? Math.round(((totalTc - errorCount) / totalTc) * 100) : 100;

        setData({
          activeEmployees,
          totalGrossPay,
          totalNetPay,
          healthScore: Math.max(0, Math.min(100, healthScore)),
          lastRunDate: Array.isArray(phRes) && phRes.length > 0 ? phRes[0].payDate || '-' : '-',
          lastRunStatus: Array.isArray(phRes) && phRes.length > 0 ? 'COMPLETE' : 'N/A',
          timecardCounts,
          departmentSummary,
        });
      } catch {
        setSnackbar({ open: true, message: 'Failed to load dashboard data', severity: 'error' });
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const visibleActions = quickActions;

  if (loading) {
    return (
      <AppLayout title="Payroll Processing" showBack={false}>
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 10 }}>
          <CircularProgress sx={{ color: '#6366f1' }} />
        </Box>
      </AppLayout>
    );
  }

  return (
    <AppLayout title="Payroll Processing" showBack={false}>
      {/* Hero */}
      <Box sx={{
        mt: 1, mb: 4, p: { xs: 4, sm: 5 },
        borderRadius: 4,
        background: 'rgba(30,41,59,0.5)',
        backdropFilter: 'blur(20px)',
        border: '1px solid rgba(148,163,184,0.08)',
        position: 'relative', overflow: 'hidden',
        animation: 'fadeInUp 0.4s ease-out',
      }}>
        <Box sx={{ position: 'absolute', top: -60, right: -60, width: 250, height: 250, borderRadius: '50%', background: 'radial-gradient(circle, rgba(139,92,246,0.15) 0%, transparent 70%)' }} />
        <Box sx={{ position: 'absolute', bottom: -40, left: '30%', width: 180, height: 180, borderRadius: '50%', background: 'radial-gradient(circle, rgba(59,130,246,0.1) 0%, transparent 70%)' }} />
        <Box sx={{ position: 'relative', display: 'flex', alignItems: 'center', gap: 2.5 }}>
          <Box sx={{
            width: 56, height: 56, borderRadius: '16px',
            background: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            boxShadow: '0 8px 25px rgba(139,92,246,0.4)',
            position: 'relative',
            '&::after': {
              content: '""', position: 'absolute', inset: -3,
              borderRadius: '19px',
              background: 'linear-gradient(135deg, rgba(139,92,246,0.3), rgba(167,139,250,0.3))',
              zIndex: -1, filter: 'blur(10px)',
            },
          }}>
            <PaymentsIcon sx={{ fontSize: 28, color: '#fff' }} />
          </Box>
          <Box>
            <Typography variant="h4" sx={{ fontWeight: 800, letterSpacing: '-0.03em', color: '#f1f5f9', fontSize: { xs: '1.5rem', sm: '1.85rem' } }}>
              HR Payroll Management
            </Typography>
            <Typography variant="body2" sx={{ color: '#64748b', mt: 0.5, fontSize: '0.9rem' }}>
              Dashboard overview of employees, timecards, and payroll processing
            </Typography>
          </Box>
        </Box>
      </Box>

      {/* KPI Cards */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {kpiConfig.map((kpi, index) => (
          <Grid item xs={12} sm={6} md={3} key={kpi.key}>
            <Card elevation={0} sx={{
              animation: 'fadeInUp 0.5s ease-out',
              animationDelay: `${index * 0.08}s`,
              animationFillMode: 'both',
              position: 'relative',
              overflow: 'visible',
              '&::before': {
                content: '""',
                position: 'absolute', inset: -1,
                borderRadius: '21px',
                background: kpi.gradient,
                opacity: 0.15,
                zIndex: -1,
                filter: 'blur(12px)',
                transition: 'opacity 0.3s',
              },
              '&:hover::before': {
                opacity: 0.3,
              },
            }}>
              <CardContent sx={{ p: 3 }}>
                <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', mb: 2 }}>
                  <Box sx={{
                    width: 44, height: 44, borderRadius: '12px',
                    background: kpi.gradient,
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    boxShadow: `0 4px 15px ${kpi.glowColor}`,
                  }}>
                    {kpi.icon}
                  </Box>
                </Box>
                <Typography variant="h4" sx={{ fontWeight: 800, color: '#f1f5f9', fontSize: '1.75rem', mb: 0.5 }}>
                  {data ? kpi.format((data as any)[kpi.key] ?? 0) : '-'}
                </Typography>
                <Typography variant="body2" sx={{ color: '#94a3b8', fontSize: '0.8rem', fontWeight: 500 }}>
                  {kpi.label}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>

      {/* Middle row: Payroll Cycle Status + Timecard Tracker */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {/* Payroll Cycle Status */}
        <Grid item xs={12} md={5}>
          <Card elevation={0} sx={{ height: '100%', animation: 'fadeInUp 0.5s ease-out', animationDelay: '0.3s', animationFillMode: 'both' }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" sx={{ fontWeight: 700, color: '#f1f5f9', mb: 2.5, fontSize: '1rem' }}>
                Payroll Cycle Status
              </Typography>
              <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Typography variant="body2" sx={{ color: '#94a3b8', fontWeight: 500 }}>Last Run Date</Typography>
                  <Typography variant="body1" sx={{ color: '#e2e8f0', fontWeight: 600, fontFamily: 'monospace', fontSize: '0.9rem' }}>
                    {data?.lastRunDate || '-'}
                  </Typography>
                </Box>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Typography variant="body2" sx={{ color: '#94a3b8', fontWeight: 500 }}>Status</Typography>
                  {data?.lastRunStatus ? (() => {
                    const style = statusChipColors[data.lastRunStatus] || defaultChipStyle;
                    return (
                      <Chip
                        label={data.lastRunStatus}
                        size="small"
                        sx={{
                          fontSize: '0.68rem', height: 24, borderRadius: '6px', fontWeight: 700,
                          bgcolor: style.bg, color: style.color, border: `1px solid ${style.border}`,
                        }}
                      />
                    );
                  })() : <Typography sx={{ color: '#64748b' }}>-</Typography>}
                </Box>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Timecard Tracker */}
        <Grid item xs={12} md={7}>
          <Card elevation={0} sx={{ height: '100%', animation: 'fadeInUp 0.5s ease-out', animationDelay: '0.35s', animationFillMode: 'both' }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" sx={{ fontWeight: 700, color: '#f1f5f9', mb: 2.5, fontSize: '1rem' }}>
                Timecard Tracker
              </Typography>
              {data?.timecardCounts && Object.keys(data.timecardCounts).length > 0 ? (
                <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 1.5 }}>
                  {Object.entries(data.timecardCounts).map(([status, count]) => {
                    const style = statusChipColors[status] || defaultChipStyle;
                    return (
                      <Tooltip key={status} title={`${count} timecards with status ${status}`}>
                        <Chip
                          label={`${status}: ${count}`}
                          size="small"
                          sx={{
                            fontSize: '0.72rem', height: 28, borderRadius: '8px', fontWeight: 700,
                            bgcolor: style.bg, color: style.color, border: `1px solid ${style.border}`,
                            px: 1,
                          }}
                        />
                      </Tooltip>
                    );
                  })}
                </Box>
              ) : (
                <Typography variant="body2" sx={{ color: '#64748b' }}>No timecards submitted yet.</Typography>
              )}
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Bottom row: Department Cost Summary + Quick Actions */}
      <Grid container spacing={3}>
        {/* Department Cost Summary */}
        <Grid item xs={12} md={5}>
          <Card elevation={0} sx={{ animation: 'fadeInUp 0.5s ease-out', animationDelay: '0.4s', animationFillMode: 'both' }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" sx={{ fontWeight: 700, color: '#f1f5f9', mb: 2, fontSize: '1rem' }}>
                Department Cost Summary
              </Typography>
              {data?.departmentSummary && data.departmentSummary.length > 0 ? (
                <TableContainer>
                  <Table size="small">
                    <TableHead>
                      <TableRow>
                        <TableCell>Department</TableCell>
                        <TableCell align="right">Gross</TableCell>
                        <TableCell align="right">Net</TableCell>
                        <TableCell align="right">HC</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {data.departmentSummary.map((dept, i) => (
                        <TableRow key={dept.department} sx={{
                          animation: 'fadeInUp 0.3s ease-out',
                          animationDelay: `${i * 0.05}s`,
                          animationFillMode: 'both',
                        }}>
                          <TableCell sx={{ fontWeight: 600, color: '#e2e8f0' }}>{dept.department}</TableCell>
                          <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{formatCurrency(dept.grossPay)}</TableCell>
                          <TableCell align="right" sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{formatCurrency(dept.netPay)}</TableCell>
                          <TableCell align="right" sx={{ fontWeight: 600, color: '#818cf8' }}>{dept.headcount}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              ) : (
                <Typography variant="body2" sx={{ color: '#64748b' }}>No department data available.</Typography>
              )}
            </CardContent>
          </Card>
        </Grid>

        {/* Quick Actions */}
        <Grid item xs={12} md={7}>
          <Card elevation={0} sx={{ animation: 'fadeInUp 0.5s ease-out', animationDelay: '0.45s', animationFillMode: 'both' }}>
            <CardContent sx={{ p: 3 }}>
              <Typography variant="h6" sx={{ fontWeight: 700, color: '#f1f5f9', mb: 2, fontSize: '1rem' }}>
                Quick Actions
              </Typography>
              <Grid container spacing={2}>
                {visibleActions.map((action, index) => (
                  <Grid item xs={6} sm={4} key={action.path}>
                    <Card elevation={0} sx={{
                      cursor: 'pointer',
                      transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                      animation: 'fadeInUp 0.4s ease-out',
                      animationDelay: `${0.5 + index * 0.05}s`,
                      animationFillMode: 'both',
                      '&:hover': {
                        transform: 'translateY(-4px)',
                        boxShadow: `0 12px 30px -8px ${action.glow}`,
                        borderColor: `${action.glow}`,
                        '& .action-icon': {
                          transform: 'scale(1.1)',
                        },
                        '& .action-arrow': {
                          transform: 'translateX(4px)',
                          opacity: 1,
                        },
                      },
                    }} onClick={() => navigate(action.path)}>
                      <CardContent sx={{ p: 2, '&:last-child': { pb: 2 } }}>
                        <Box className="action-icon" sx={{
                          width: 38, height: 38, borderRadius: '10px',
                          background: action.gradient,
                          display: 'flex', alignItems: 'center', justifyContent: 'center',
                          mb: 1.5,
                          boxShadow: `0 4px 12px ${action.glow}`,
                          transition: 'all 0.3s',
                          '& svg': { fontSize: 20, color: '#fff' },
                        }}>
                          {action.icon}
                        </Box>
                        <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                          <Typography sx={{ fontWeight: 700, fontSize: '0.8rem', color: '#f1f5f9' }}>
                            {action.title}
                          </Typography>
                          <ArrowForwardIcon className="action-arrow" sx={{ fontSize: 14, color: '#818cf8', opacity: 0.4, transition: 'all 0.25s' }} />
                        </Box>
                      </CardContent>
                    </Card>
                  </Grid>
                ))}
              </Grid>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
