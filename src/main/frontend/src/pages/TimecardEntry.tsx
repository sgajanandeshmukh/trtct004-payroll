import React, { useEffect, useState } from 'react';
import {
  Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle,
  IconButton, InputAdornment, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, Tooltip, Typography
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import RefreshIcon from '@mui/icons-material/Refresh';
import ReplayIcon from '@mui/icons-material/Replay';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import AppLayout from '../components/AppLayout';
import { useForm, Controller } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';

const API = '/api/payroll';

const timecardSchema = z.object({
  employeeId: z.string().min(1, 'Employee ID required').max(6),
  payPeriodEndDate: z.string().min(1, 'Pay period end date required'),
  regularHours: z.preprocess(v => Number(v), z.number().min(0).max(80)),
  overtimeHours: z.preprocess(v => Number(v), z.number().min(0).max(40)),
  holidayHours: z.preprocess(v => Number(v), z.number().min(0)),
  sickHours: z.preprocess(v => Number(v), z.number().min(0)),
  vacationHours: z.preprocess(v => Number(v), z.number().min(0)),
  approvedBy: z.string().min(1, 'Approver ID required').max(6),
});

type TimecardForm = {
  employeeId: string;
  payPeriodEndDate: string;
  regularHours: number;
  overtimeHours: number;
  holidayHours: number;
  sickHours: number;
  vacationHours: number;
  approvedBy: string;
};

const statusStyles: Record<string, { bg: string; color: string; border: string }> = {
  RECEIVED: { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
  VALIDATED: { bg: 'rgba(6,182,212,0.12)', color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  CALCULATED: { bg: 'rgba(16,185,129,0.12)', color: '#34d399', border: 'rgba(16,185,129,0.25)' },
  POSTED: { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
  INVALID: { bg: 'rgba(239,68,68,0.12)', color: '#f87171', border: 'rgba(239,68,68,0.25)' },
};

export default function TimecardEntry() {
  const [timecards, setTimecards] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const { control, handleSubmit, reset, formState: { errors } } = useForm<TimecardForm>({
    resolver: zodResolver(timecardSchema) as any,
    defaultValues: { regularHours: 40, overtimeHours: 0, holidayHours: 0, sickHours: 0, vacationHours: 0 },
  });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/timecards`);
      setTimecards(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load timecards', severity: 'error' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const resetTimecard = async (employeeId: string, payPeriodEndDate: string) => {
    try {
      const res = await fetch(`${API}/timecards/${employeeId}/${payPeriodEndDate}/reset`, { method: 'PUT' });
      if (!res.ok) throw new Error();
      setSnackbar({ open: true, message: 'Timecard reset to RECEIVED', severity: 'success' });
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to reset timecard', severity: 'error' });
    }
  };

  const onSubmit = async (data: TimecardForm) => {
    try {
      const res = await fetch(`${API}/timecards`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data),
      });
      if (!res.ok) throw new Error();
      setSnackbar({ open: true, message: 'Timecard submitted successfully', severity: 'success' });
      setDialogOpen(false);
      reset();
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to submit timecard', severity: 'error' });
    }
  };

  return (
    <AppLayout title="Timecard Entry" subtitle="Submit and manage employee timecards" showBack backTo="/payroll">
      {/* Toolbar */}
      <Box sx={{ display: 'flex', gap: 1.5, justifyContent: 'flex-end', mb: 2 }}>
        <Tooltip title="Refresh">
          <IconButton onClick={load} sx={{ bgcolor: 'rgba(148,163,184,0.08)', border: '1px solid rgba(148,163,184,0.1)', '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' } }}>
            <RefreshIcon sx={{ color: '#94a3b8' }} />
          </IconButton>
        </Tooltip>
        <Button variant="contained" startIcon={<AddIcon />} onClick={() => setDialogOpen(true)}>
          Submit Timecard
        </Button>
      </Box>

      {/* Table */}
      <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden' }}>
        <TableContainer>
          <Table size="small">
            <TableHead>
              <TableRow>
                {['Employee ID', 'Name', 'Pay Period End', 'Reg Hrs', 'OT Hrs', 'Other Hrs', 'Approved By', 'Status', ''].map(h => (
                  <TableCell key={h}>{h}</TableCell>
                ))}
              </TableRow>
            </TableHead>
            <TableBody>
              {loading ? (
                [...Array(3)].map((_, i) => (
                  <TableRow key={i}>
                    {[...Array(9)].map((_, j) => <TableCell key={j}><Skeleton sx={{ borderRadius: 1 }} /></TableCell>)}
                  </TableRow>
                ))
              ) : timecards.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={9} align="center" sx={{ py: 6 }}>
                    <AccessTimeIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                    <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No timecards found</Typography>
                    <Typography variant="body2" sx={{ color: '#94a3b8' }}>Submit a timecard to get started.</Typography>
                  </TableCell>
                </TableRow>
              ) : (
                timecards.map((tc, i) => {
                  const chipStyle = statusStyles[tc.status] || { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' };
                  return (
                    <TableRow key={i} hover sx={{
                      transition: 'background-color 0.15s',
                      '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                      animation: 'fadeInUp 0.3s ease-out',
                      animationDelay: `${i * 0.03}s`,
                      animationFillMode: 'both',
                    }}>
                      <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace' }}>{tc.employeeId}</TableCell>
                      <TableCell sx={{ fontWeight: 500, color: '#e2e8f0' }}>{tc.employeeName || '-'}</TableCell>
                      <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>{tc.payPeriodEndDate}</TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{tc.regularHours}</TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>{tc.overtimeHours}</TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>
                        {(Number(tc.holidayHours || 0) + Number(tc.sickHours || 0) + Number(tc.vacationHours || 0)).toFixed(2)}
                      </TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', fontSize: '0.82rem', color: '#e2e8f0' }}>{tc.approvedBy}</TableCell>
                      <TableCell>
                        <Chip label={tc.status} size="small"
                          sx={{
                            fontSize: '0.68rem',
                            height: 22,
                            borderRadius: '6px',
                            bgcolor: chipStyle.bg,
                            color: chipStyle.color,
                            border: `1px solid ${chipStyle.border}`,
                          }} />
                      </TableCell>
                      <TableCell>
                        {tc.status !== 'RECEIVED' && (
                          <Tooltip title="Reset to RECEIVED for re-processing">
                            <IconButton size="small" onClick={() => resetTimecard(tc.employeeId, tc.payPeriodEndDate)}
                              sx={{ bgcolor: 'rgba(148,163,184,0.08)', border: '1px solid rgba(148,163,184,0.1)', '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' } }}>
                              <ReplayIcon fontSize="small" sx={{ color: '#94a3b8' }} />
                            </IconButton>
                          </Tooltip>
                        )}
                      </TableCell>
                    </TableRow>
                  );
                })
              )}
            </TableBody>
          </Table>
        </TableContainer>
        <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
          <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{timecards.length} timecard(s)</Typography>
        </Box>
      </Paper>

      {/* Submit Timecard Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700, pb: 1, color: '#f1f5f9' }}>Submit Timecard</DialogTitle>
        <form onSubmit={handleSubmit(onSubmit)}>
          <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 1 }}>
            <Box sx={{ display: 'flex', gap: 2 }}>
              <Controller name="employeeId" control={control} render={({ field }) => (
                <TextField {...field} label="Employee ID" size="small" fullWidth error={!!errors.employeeId} helperText={errors.employeeId?.message} inputProps={{ maxLength: 6 }} />
              )} />
              <Controller name="approvedBy" control={control} render={({ field }) => (
                <TextField {...field} label="Approved By" size="small" fullWidth error={!!errors.approvedBy} helperText={errors.approvedBy?.message} inputProps={{ maxLength: 6 }} />
              )} />
            </Box>
            <Controller name="payPeriodEndDate" control={control} render={({ field }) => (
              <TextField {...field} label="Pay Period End Date" type="date" size="small" fullWidth InputLabelProps={{ shrink: true }} error={!!errors.payPeriodEndDate} helperText={errors.payPeriodEndDate?.message} />
            )} />
            <Box sx={{ display: 'flex', gap: 2 }}>
              <Controller name="regularHours" control={control} render={({ field }) => (
                <TextField {...field} label="Regular Hours" type="number" size="small" fullWidth InputProps={{ endAdornment: <InputAdornment position="end">hrs</InputAdornment> }} error={!!errors.regularHours} helperText={errors.regularHours?.message} />
              )} />
              <Controller name="overtimeHours" control={control} render={({ field }) => (
                <TextField {...field} label="Overtime Hours" type="number" size="small" fullWidth InputProps={{ endAdornment: <InputAdornment position="end">hrs</InputAdornment> }} error={!!errors.overtimeHours} helperText={errors.overtimeHours?.message} />
              )} />
            </Box>
            <Box sx={{ display: 'flex', gap: 2 }}>
              <Controller name="holidayHours" control={control} render={({ field }) => (
                <TextField {...field} label="Holiday Hours" type="number" size="small" fullWidth />
              )} />
              <Controller name="sickHours" control={control} render={({ field }) => (
                <TextField {...field} label="Sick Hours" type="number" size="small" fullWidth />
              )} />
              <Controller name="vacationHours" control={control} render={({ field }) => (
                <TextField {...field} label="Vacation Hours" type="number" size="small" fullWidth />
              )} />
            </Box>
          </DialogContent>
          <DialogActions sx={{ px: 3, pb: 2 }}>
            <Button onClick={() => { setDialogOpen(false); reset(); }} sx={{ color: '#94a3b8' }}>Cancel</Button>
            <Button type="submit" variant="contained">Submit</Button>
          </DialogActions>
        </form>
      </Dialog>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
