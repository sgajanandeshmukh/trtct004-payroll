/**
 * PayrollCalendar.tsx — Payroll scheduling page
 * Fetches from GET /api/payroll/schedule, supports scheduling, executing, and cancelling runs.
 */

import React, { useEffect, useState } from 'react';
import {
  Box, Button, Chip, CircularProgress, Dialog, DialogActions, DialogContent,
  DialogTitle, IconButton, MenuItem, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, Tooltip, Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import RefreshIcon from '@mui/icons-material/Refresh';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import CancelIcon from '@mui/icons-material/Cancel';
import PreviewIcon from '@mui/icons-material/Preview';
import CalendarMonthIcon from '@mui/icons-material/CalendarMonth';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

interface ScheduleEntry {
  id?: number;
  payPeriodEnd: string;
  payDate: string;
  runMode: string;
  status: string;
  scheduledBy: string;
  executedAt: string;
  resultStatus: string;
  processedCount: number | null;
  errorCount: number | null;
  notes: string;
}

interface ScheduleForm {
  payPeriodEnd: string;
  payDate: string;
  runMode: string;
  notes: string;
}

const emptyForm: ScheduleForm = {
  payPeriodEnd: '',
  payDate: '',
  runMode: 'P',
  notes: '',
};

const statusStyles: Record<string, { bg: string; color: string; border: string }> = {
  SCHEDULED:   { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
  IN_PROGRESS: { bg: 'rgba(6,182,212,0.12)',  color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  COMPLETE:    { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
  COMPLETED:   { bg: 'rgba(16,185,129,0.15)', color: '#34d399', border: 'rgba(16,185,129,0.3)' },
  FAILED:      { bg: 'rgba(239,68,68,0.12)',  color: '#f87171', border: 'rgba(239,68,68,0.25)' },
  CANCELLED:   { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' },
};
const defaultStatusStyle = { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' };

export default function PayrollCalendar() {
  const isAdmin = true;
  const [entries, setEntries] = useState<ScheduleEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [form, setForm] = useState<ScheduleForm>(emptyForm);
  const [saving, setSaving] = useState(false);
  const [dryRunResult, setDryRunResult] = useState<any>(null);
  const [dryRunOpen, setDryRunOpen] = useState(false);
  const [dryRunLoading, setDryRunLoading] = useState(false);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/schedule`);
      if (!res.ok) throw new Error('Failed to load');
      setEntries(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load schedule', severity: 'error' });
      setEntries([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleSchedule = async () => {
    setSaving(true);
    try {
      const res = await fetch(`${API}/schedule`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          payPeriodEnd: form.payPeriodEnd,
          payDate: form.payDate,
          runMode: form.runMode,
          notes: form.notes,
        }),
      });
      if (!res.ok) throw new Error('Schedule failed');
      setSnackbar({ open: true, message: 'Payroll run scheduled', severity: 'success' });
      setDialogOpen(false);
      setForm(emptyForm);
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to schedule payroll run', severity: 'error' });
    } finally {
      setSaving(false);
    }
  };

  const handleExecute = async (entry: ScheduleEntry) => {
    try {
      const res = await fetch(`${API}/schedule/${entry.id}/execute`, { method: 'POST' });
      if (!res.ok) throw new Error('Execute failed');
      setSnackbar({ open: true, message: 'Payroll run execution started', severity: 'success' });
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to execute payroll run', severity: 'error' });
    }
  };

  const handleCancel = async (entry: ScheduleEntry) => {
    try {
      const res = await fetch(`${API}/schedule/${entry.id}`, { method: 'DELETE' });
      if (!res.ok) throw new Error('Cancel failed');
      setSnackbar({ open: true, message: 'Scheduled run cancelled', severity: 'success' });
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to cancel scheduled run', severity: 'error' });
    }
  };

  const handleDryRun = async (payPeriodEnd: string) => {
    setDryRunLoading(true);
    setDryRunOpen(true);
    setDryRunResult(null);
    try {
      const res = await fetch(`${API}/schedule/dry-run?payPeriodEndDate=${encodeURIComponent(payPeriodEnd)}`);
      if (!res.ok) throw new Error('Dry run failed');
      setDryRunResult(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Dry run failed', severity: 'error' });
      setDryRunOpen(false);
    } finally {
      setDryRunLoading(false);
    }
  };

  return (
    <AppLayout title="Payroll Calendar" subtitle="Schedule and manage payroll processing runs" showBack backTo="/payroll">
      {/* Toolbar */}
      <Box sx={{ display: 'flex', gap: 1.5, justifyContent: 'flex-end', mb: 2, animation: 'fadeInUp 0.4s ease-out' }}>
        <Tooltip title="Refresh">
          <IconButton onClick={load} sx={{
            bgcolor: 'rgba(148,163,184,0.08)',
            border: '1px solid rgba(148,163,184,0.1)',
            '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' },
          }}>
            <RefreshIcon sx={{ color: '#94a3b8' }} />
          </IconButton>
        </Tooltip>
        {isAdmin && (
          <Button variant="contained" startIcon={<AddIcon />} onClick={() => setDialogOpen(true)}>
            Schedule Run
          </Button>
        )}
      </Box>

      {/* Table */}
      {loading ? (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
          <CircularProgress sx={{ color: '#6366f1' }} />
        </Box>
      ) : (
        <Paper elevation={0} sx={{ borderRadius: 3, overflow: 'hidden', animation: 'fadeInUp 0.4s ease-out', animationDelay: '0.1s', animationFillMode: 'both' }}>
          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  {['Pay Period End', 'Pay Date', 'Run Mode', 'Status', 'Scheduled By', 'Executed At', 'Result', 'Notes', ...(isAdmin ? ['Actions'] : [])].map(h => (
                    <TableCell key={h}>{h}</TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {entries.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={isAdmin ? 9 : 8} align="center" sx={{ py: 6 }}>
                      <CalendarMonthIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                      <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No scheduled runs</Typography>
                      <Typography variant="body2" sx={{ color: '#64748b' }}>
                        {isAdmin ? 'Click "Schedule Run" to create one.' : 'No payroll runs have been scheduled yet.'}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  entries.map((entry, i) => {
                    const chipStyle = statusStyles[entry.status] || defaultStatusStyle;
                    const isScheduled = entry.status === 'SCHEDULED';
                    return (
                      <TableRow key={entry.id || i} hover sx={{
                        transition: 'background-color 0.15s',
                        '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                        animation: 'fadeInUp 0.3s ease-out',
                        animationDelay: `${i * 0.03}s`,
                        animationFillMode: 'both',
                      }}>
                        <TableCell sx={{ fontWeight: 600, color: '#e2e8f0', fontSize: '0.82rem' }}>
                          {entry.payPeriodEnd}
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>
                          {entry.payDate}
                        </TableCell>
                        <TableCell>
                          <Chip
                            label={entry.runMode === 'T' ? 'TEST' : 'PRODUCTION'}
                            size="small"
                            sx={{
                              fontSize: '0.65rem', height: 22, borderRadius: '6px', fontWeight: 700,
                              bgcolor: entry.runMode === 'T' ? 'rgba(245,158,11,0.12)' : 'rgba(99,102,241,0.12)',
                              color: entry.runMode === 'T' ? '#fbbf24' : '#818cf8',
                              border: `1px solid ${entry.runMode === 'T' ? 'rgba(245,158,11,0.25)' : 'rgba(99,102,241,0.25)'}`,
                            }}
                          />
                        </TableCell>
                        <TableCell>
                          <Chip label={entry.status} size="small" sx={{
                            fontSize: '0.65rem', height: 22, borderRadius: '6px', fontWeight: 700,
                            bgcolor: chipStyle.bg, color: chipStyle.color, border: `1px solid ${chipStyle.border}`,
                          }} />
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>
                          {entry.scheduledBy || '-'}
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.78rem', color: '#e2e8f0', whiteSpace: 'nowrap' }}>
                          {entry.executedAt || '-'}
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>
                          {entry.resultStatus ? `${entry.resultStatus} (${entry.processedCount ?? 0}/${entry.errorCount ?? 0} err)` : '-'}
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.82rem', color: '#94a3b8', maxWidth: 160, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {entry.notes || '-'}
                        </TableCell>
                        {isAdmin && (
                          <TableCell>
                            <Box sx={{ display: 'flex', gap: 0.5 }}>
                              {isScheduled && (
                                <>
                                  <Tooltip title="Execute">
                                    <IconButton size="small" onClick={() => handleExecute(entry)} sx={{
                                      bgcolor: 'rgba(16,185,129,0.08)',
                                      border: '1px solid rgba(16,185,129,0.15)',
                                      '&:hover': { bgcolor: 'rgba(16,185,129,0.16)' },
                                    }}>
                                      <PlayArrowIcon fontSize="small" sx={{ color: '#34d399' }} />
                                    </IconButton>
                                  </Tooltip>
                                  <Tooltip title="Cancel">
                                    <IconButton size="small" onClick={() => handleCancel(entry)} sx={{
                                      bgcolor: 'rgba(239,68,68,0.08)',
                                      border: '1px solid rgba(239,68,68,0.15)',
                                      '&:hover': { bgcolor: 'rgba(239,68,68,0.16)' },
                                    }}>
                                      <CancelIcon fontSize="small" sx={{ color: '#f87171' }} />
                                    </IconButton>
                                  </Tooltip>
                                </>
                              )}
                              <Tooltip title="Dry Run Preview">
                                <IconButton size="small" onClick={() => handleDryRun(entry.payPeriodEnd)} sx={{
                                  bgcolor: 'rgba(6,182,212,0.08)',
                                  border: '1px solid rgba(6,182,212,0.15)',
                                  '&:hover': { bgcolor: 'rgba(6,182,212,0.16)' },
                                }}>
                                  <PreviewIcon fontSize="small" sx={{ color: '#22d3ee' }} />
                                </IconButton>
                              </Tooltip>
                            </Box>
                          </TableCell>
                        )}
                      </TableRow>
                    );
                  })
                )}
              </TableBody>
            </Table>
          </TableContainer>
          <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
            <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{entries.length} schedule(s)</Typography>
          </Box>
        </Paper>
      )}

      {/* Schedule Run Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700, pb: 1, color: '#f1f5f9' }}>Schedule Payroll Run</DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
          <TextField
            label="Pay Period End Date"
            type="date"
            value={form.payPeriodEnd}
            onChange={e => setForm(f => ({ ...f, payPeriodEnd: e.target.value }))}
            size="small"
            fullWidth
            InputLabelProps={{ shrink: true }}
          />
          <TextField
            label="Pay Date"
            type="date"
            value={form.payDate}
            onChange={e => setForm(f => ({ ...f, payDate: e.target.value }))}
            size="small"
            fullWidth
            InputLabelProps={{ shrink: true }}
          />
          <TextField
            select
            label="Run Mode"
            value={form.runMode}
            onChange={e => setForm(f => ({ ...f, runMode: e.target.value }))}
            size="small"
            fullWidth
          >
            <MenuItem value="P">Production (P)</MenuItem>
            <MenuItem value="T">Test (T)</MenuItem>
          </TextField>
          <TextField
            label="Notes"
            value={form.notes}
            onChange={e => setForm(f => ({ ...f, notes: e.target.value }))}
            size="small"
            fullWidth
            multiline
            rows={2}
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => { setDialogOpen(false); setForm(emptyForm); }} sx={{ color: '#94a3b8' }}>Cancel</Button>
          <Button
            variant="contained"
            onClick={handleSchedule}
            disabled={saving || !form.payPeriodEnd || !form.payDate}
          >
            {saving ? <CircularProgress size={20} sx={{ color: '#fff' }} /> : 'Schedule'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Dry Run Preview Dialog */}
      <Dialog open={dryRunOpen} onClose={() => setDryRunOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle sx={{ fontWeight: 700, pb: 1, color: '#f1f5f9' }}>Dry Run Preview</DialogTitle>
        <DialogContent>
          {dryRunLoading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
              <CircularProgress sx={{ color: '#6366f1' }} />
            </Box>
          ) : dryRunResult ? (
            <Box sx={{ mt: 1 }}>
              <Typography variant="body2" sx={{ color: '#94a3b8', mb: 2 }}>
                Preview of payroll processing without committing changes:
              </Typography>
              <Paper elevation={0} sx={{ borderRadius: 2, overflow: 'hidden' }}>
                <TableContainer>
                  <Table size="small">
                    <TableBody>
                      {Object.entries(dryRunResult).map(([key, value]) => (
                        <TableRow key={key}>
                          <TableCell sx={{ fontWeight: 600, color: '#94a3b8', textTransform: 'capitalize', width: 200 }}>
                            {key.replace(/([A-Z])/g, ' $1').trim()}
                          </TableCell>
                          <TableCell sx={{ fontFamily: 'monospace', color: '#e2e8f0' }}>
                            {typeof value === 'object' && value !== null
                              ? Object.entries(value as Record<string, unknown>).map(([k, v]) => `${k}: ${v}`).join(', ')
                              : typeof value === 'number'
                                ? key.toLowerCase().includes('pay') || key.toLowerCase().includes('tax') || key.toLowerCase().includes('gross') || key.toLowerCase().includes('net')
                                  ? new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value)
                                  : value.toLocaleString()
                                : String(value ?? '-')}
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              </Paper>
            </Box>
          ) : (
            <Typography variant="body2" sx={{ color: '#64748b', py: 2 }}>No data returned.</Typography>
          )}
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setDryRunOpen(false)} sx={{ color: '#94a3b8' }}>Close</Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
