import React, { useEffect, useState } from 'react';
import {
  Box, Chip, IconButton, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Tooltip, Typography
} from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import ReceiptLongIcon from '@mui/icons-material/ReceiptLong';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

const statusChipStyles: Record<string, { bg: string; color: string; border: string }> = {
  OPEN: { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' },
  CALCULATED: { bg: 'rgba(6,182,212,0.12)', color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  POSTED: { bg: 'rgba(16,185,129,0.12)', color: '#34d399', border: 'rgba(16,185,129,0.25)' },
};

const fmt = (v: number | null) => v != null ? `$${Number(v).toFixed(2)}` : '-';

export default function PayHeaderList() {
  const [headers, setHeaders] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/results`);
      setHeaders(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load pay results', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const totalGross = headers.reduce((s, h) => s + Number(h.grossPay || 0), 0);
  const totalNet = headers.reduce((s, h) => s + Number(h.netPay || 0), 0);

  return (
    <AppLayout title="Pay Results" subtitle="Employee pay headers — gross pay, taxes and net pay" showBack backTo="/payroll">
      <Box sx={{ display: 'flex', justifyContent: 'flex-end', mb: 2 }}>
        <Tooltip title="Refresh">
          <IconButton onClick={load} sx={{ bgcolor: 'rgba(148,163,184,0.08)', border: '1px solid rgba(148,163,184,0.1)', color: '#94a3b8', '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' } }}>
            <RefreshIcon />
          </IconButton>
        </Tooltip>
      </Box>

      <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden' }}>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                {['Employee', 'Name', 'Dept', 'Pay Period', 'Pay Date', 'Reg Hrs', 'OT Hrs', 'Rate', 'Gross Pay', 'Fed Tax', 'State Tax', 'FICA', 'Deductions', 'Net Pay', 'Status'].map(h => (
                  <TableCell key={h} sx={{ whiteSpace: 'nowrap' }}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {loading ? (
                [...Array(3)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(15)].map((_, j) => <TableCell key={j}><Skeleton sx={{ borderRadius: 1 }} /></TableCell>)}
                  </TableRow>
                ))
              ) : headers.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={15} align="center" sx={{ py: 6 }}>
                    <ReceiptLongIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No pay results yet</Typography>
                    <Typography variant="body2" sx={{ color: '#94a3b8' }}>Run payroll to generate pay headers.</Typography>
                  </TableCell>
                </TableRow>
              ) : (
                headers.map((h, i) => (
                  <TableRow key={i} hover sx={{
                    transition: 'background-color 0.15s',
                    '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                    animation: 'fadeInUp 0.3s ease-out',
                    animationDelay: `${i * 0.03}s`,
                    animationFillMode: 'both',
                  }}>
                    <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace' }}>{h.employeeId}</TableCell>
                    <TableCell sx={{ fontWeight: 500, color: '#e2e8f0' }}>{h.employeeName}</TableCell>
                    <TableCell>{h.department?.trim()}</TableCell>
                    <TableCell sx={{ fontSize: '0.82rem' }}>{h.payPeriodEndDate}</TableCell>
                    <TableCell sx={{ fontSize: '0.82rem' }}>{h.payDate}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace' }}>{h.regularHoursPaid}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace' }}>{h.overtimeHoursPaid}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{fmt(h.payRate)}</TableCell>
                    <TableCell sx={{ fontWeight: 700, fontFamily: 'monospace', color: '#e2e8f0' }}>{fmt(h.grossPay)}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace', color: '#f87171' }}>{fmt(h.federalTax)}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace', color: '#f87171' }}>{fmt(h.stateTax)}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace', color: '#f87171' }}>{fmt(h.ficaTax)}</TableCell>
                    <TableCell sx={{ fontFamily: 'monospace', color: '#f87171' }}>{fmt(h.totalDeductions)}</TableCell>
                    <TableCell sx={{ fontWeight: 700, fontFamily: 'monospace', color: '#34d399' }}>{fmt(h.netPay)}</TableCell>
                    <TableCell>
                      {(() => {
                        const chipStyle = statusChipStyles[h.status] || statusChipStyles.OPEN;
                        return (
                          <Chip label={h.status} size="small"
                            sx={{ fontSize: '0.68rem', height: 22, borderRadius: '6px', bgcolor: chipStyle.bg, color: chipStyle.color, border: `1px solid ${chipStyle.border}` }} />
                        );
                      })()}
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <Box sx={{
          px: 2.5, py: 1.5,
          borderTop: '1px solid rgba(148,163,184,0.08)',
          display: 'flex',
          gap: 4,
          flexWrap: 'wrap',
        }}>
          <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{headers.length} record(s)</Typography>
          <Typography variant="caption" sx={{ fontWeight: 700 }}>
            Total Gross: <Box component="span" sx={{ color: '#e2e8f0', fontFamily: 'monospace' }}>${totalGross.toFixed(2)}</Box>
          </Typography>
          <Typography variant="caption" sx={{ fontWeight: 700 }}>
            Total Net: <Box component="span" sx={{ color: '#34d399', fontFamily: 'monospace' }}>${totalNet.toFixed(2)}</Box>
          </Typography>
        </Box>
      </Paper>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
