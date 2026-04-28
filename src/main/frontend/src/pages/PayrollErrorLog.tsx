import React, { useEffect, useState } from 'react';
import {
  Box, Chip, IconButton, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Tooltip, Typography
} from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

const programColor: Record<string, 'default' | 'warning' | 'error' | 'info'> = {
  PAYVAL: 'warning',
  PAYCALC: 'error',
  PAYTAX: 'info',
  PAYRPT: 'default',
};

const programChipStyles: Record<string, { bg: string; color: string; border: string }> = {
  PAYVAL: { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
  PAYCALC: { bg: 'rgba(239,68,68,0.12)', color: '#f87171', border: 'rgba(239,68,68,0.25)' },
  PAYTAX: { bg: 'rgba(6,182,212,0.12)', color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  PAYRPT: { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' },
};

export default function PayrollErrorLog() {
  const [errors, setErrors] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/errors`);
      setErrors(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load error log', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  return (
    <AppLayout title="Payroll Error Log" subtitle="Validation and processing errors from payroll runs" showBack backTo="/payroll">
      <Box sx={{ display: 'flex', justifyContent: 'flex-end', mb: 2 }}>
        <Tooltip title="Refresh">
          <IconButton onClick={load} sx={{
            bgcolor: 'rgba(148,163,184,0.08)',
            border: '1px solid rgba(148,163,184,0.1)',
            color: '#94a3b8',
            '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' },
          }}>
            <RefreshIcon />
          </IconButton>
        </Tooltip>
      </Box>

      <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden' }}>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                {['#', 'Employee ID', 'Program', 'Error Code', 'Description', 'Error Date', 'Error Time'].map(h => (
                  <TableCell key={h}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {loading ? (
                [...Array(3)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(7)].map((_, j) => <TableCell key={j}><Skeleton sx={{ borderRadius: 1 }} /></TableCell>)}
                  </TableRow>
                ))
              ) : errors.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={7} align="center" sx={{ py: 6 }}>
                    <Box sx={{
                      width: 64, height: 64, borderRadius: '50%',
                      background: 'linear-gradient(135deg, #10b981 0%, #34d399 100%)',
                      display: 'flex', alignItems: 'center', justifyContent: 'center',
                      mx: 'auto', mb: 2,
                      boxShadow: '0 4px 15px rgba(16,185,129,0.4)',
                    }}>
                      <CheckCircleOutlineIcon sx={{ fontSize: 32, color: '#fff' }} />
                    </Box>
                    <Typography variant="h6" sx={{ color: '#34d399', fontWeight: 700, mb: 0.5 }}>
                      No errors found
                    </Typography>
                    <Typography variant="body2" sx={{ color: '#94a3b8' }}>
                      Clean payroll run — no validation or processing errors detected.
                    </Typography>
                  </TableCell>
                </TableRow>
              ) : (
                errors.map((e, i) => {
                  const chipStyle = programChipStyles[e.programName] || programChipStyles.PAYRPT;
                  return (
                    <TableRow key={i} hover sx={{
                      bgcolor: i % 2 === 0 ? 'rgba(239,68,68,0.02)' : 'transparent',
                      transition: 'background-color 0.15s',
                      '&:hover': { bgcolor: 'rgba(239,68,68,0.04)' },
                      animation: 'fadeInUp 0.3s ease-out',
                      animationDelay: `${i * 0.03}s`,
                      animationFillMode: 'both',
                    }}>
                      <TableCell sx={{ color: '#64748b', fontWeight: 600 }}>{i + 1}</TableCell>
                      <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace' }}>{e.employeeId}</TableCell>
                      <TableCell>
                        <Chip label={e.programName} size="small" color={programColor[e.programName] || 'default'}
                          sx={{
                            fontSize: '0.68rem',
                            height: 22,
                            borderRadius: '6px',
                            bgcolor: chipStyle.bg,
                            color: chipStyle.color,
                            border: `1px solid ${chipStyle.border}`,
                          }} />
                      </TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', color: '#f87171', fontWeight: 600 }}>{e.errorCode}</TableCell>
                      <TableCell sx={{ fontWeight: 500, color: '#e2e8f0' }}>{e.errorDescription}</TableCell>
                      <TableCell sx={{ fontSize: '0.82rem' }}>{e.errorDate}</TableCell>
                      <TableCell sx={{ fontSize: '0.82rem' }}>{e.errorTime}</TableCell>
                    </TableRow>
                  );
                })
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
          <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{errors.length} error(s)</Typography>
        </Box>
      </Paper>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
