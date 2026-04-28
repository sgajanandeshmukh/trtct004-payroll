import React, { useEffect, useState } from 'react';
import {
  Box, Chip, IconButton, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Tooltip, Typography
} from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import PeopleIcon from '@mui/icons-material/People';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

const typeLabel: Record<string, string> = { F: 'Full-Time', P: 'Part-Time', C: 'Contractor' };
const typeColor: Record<string, 'primary' | 'secondary' | 'default'> = { F: 'primary', P: 'secondary', C: 'default' };

const typeChipSx: Record<string, object> = {
  F: { bgcolor: 'rgba(99,102,241,0.12)', color: '#818cf8', border: '1px solid rgba(99,102,241,0.25)' },
  P: { bgcolor: 'rgba(139,92,246,0.12)', color: '#a78bfa', border: '1px solid rgba(139,92,246,0.25)' },
  C: { bgcolor: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: '1px solid rgba(148,163,184,0.25)' },
};

export default function EmployeeList() {
  const [employees, setEmployees] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/employees`);
      setEmployees(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load employees', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <AppLayout title="Employees" subtitle="Employee master records and YTD figures" showBack backTo="/payroll">
      <Box sx={{ display: 'flex', justifyContent: 'flex-end', mb: 2 }}>
        <Tooltip title="Refresh">
          <IconButton onClick={load} sx={{
            bgcolor: 'rgba(148,163,184,0.08)',
            border: '1px solid rgba(148,163,184,0.1)',
            color: '#94a3b8',
            '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' },
          }}>
            <RefreshIcon sx={{ color: '#94a3b8' }} />
          </IconButton>
        </Tooltip>
      </Box>

      <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden' }}>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                {['ID', 'Name', 'Dept', 'Type', 'Status', 'Hire Date', 'Rate/hr', 'Pay Freq', 'YTD Gross', 'YTD Net'].map(h => (
                  <TableCell key={h}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {loading ? (
                [...Array(5)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(10)].map((_, j) => <TableCell key={j}><Skeleton sx={{ borderRadius: 1 }} /></TableCell>)}
                  </TableRow>
                ))
              ) : employees.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={10} align="center" sx={{ py: 6 }}>
                    <PeopleIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: '#94a3b8' }}>No employees found</Typography>
                  </TableCell>
                </TableRow>
              ) : employees.map((e, i) => (
                <TableRow key={i} hover sx={{
                  transition: 'background-color 0.15s',
                  '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                  animation: 'fadeInUp 0.3s ease-out',
                  animationDelay: `${i * 0.03}s`,
                  animationFillMode: 'both',
                }}>
                  <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace' }}>{e.employeeId}</TableCell>
                  <TableCell sx={{ fontWeight: 500, color: '#e2e8f0' }}>{e.employeeName}</TableCell>
                  <TableCell sx={{ color: '#e2e8f0' }}>{e.departmentCode?.trim()}</TableCell>
                  <TableCell>
                    <Chip label={typeLabel[e.employmentType] || e.employmentType} size="small"
                      sx={{ fontSize: '0.68rem', height: 22, borderRadius: '6px', ...(typeChipSx[e.employmentType] || typeChipSx.C) }} />
                  </TableCell>
                  <TableCell>
                    <Chip label={e.employmentStatus === 'A' ? 'Active' : 'Inactive'} size="small"
                      sx={{
                        fontSize: '0.68rem', height: 22, borderRadius: '6px',
                        ...(e.employmentStatus === 'A'
                          ? { bgcolor: 'rgba(16,185,129,0.12)', color: '#34d399', border: '1px solid rgba(16,185,129,0.25)' }
                          : { bgcolor: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: '1px solid rgba(148,163,184,0.25)' }),
                      }} />
                  </TableCell>
                  <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>{e.hireDate}</TableCell>
                  <TableCell sx={{ fontFamily: 'monospace', fontWeight: 600, color: '#34d399' }}>${Number(e.hourlyRate).toFixed(2)}</TableCell>
                  <TableCell sx={{ color: '#e2e8f0' }}>{e.payFrequency === 'B' ? 'Bi-weekly' : e.payFrequency === 'W' ? 'Weekly' : e.payFrequency}</TableCell>
                  <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0', fontWeight: 700 }}>${Number(e.ytdGross || 0).toFixed(2)}</TableCell>
                  <TableCell sx={{ fontFamily: 'monospace', color: '#34d399', fontWeight: 700 }}>${Number(e.ytdNetPay || 0).toFixed(2)}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
        <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
          <Typography variant="caption" sx={{ color: '#94a3b8', fontWeight: 500 }}>{employees.length} employee(s)</Typography>
        </Box>
      </Paper>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
