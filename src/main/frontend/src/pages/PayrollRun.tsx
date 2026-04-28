import React, { useState } from 'react';
import {
  Alert, Box, Button, Card, CardContent, Chip, CircularProgress,
  Divider, Grid, Snackbar, TextField, Typography
} from '@mui/material';
import PlayArrowIcon from '@mui/icons-material/PlayArrow';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import ErrorIcon from '@mui/icons-material/Error';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

interface RunResult {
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

export default function PayrollRun() {
  const today = new Date().toISOString().split('T')[0];
  const [payPeriodEndDate, setPayPeriodEndDate] = useState('');
  const [payDate, setPayDate] = useState(today);
  const [runMode, setRunMode] = useState('P');
  const [running, setRunning] = useState(false);
  const [result, setResult] = useState<RunResult | null>(null);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const handleRun = async () => {
    if (!payPeriodEndDate) {
      setSnackbar({ open: true, message: 'Please enter a Pay Period End Date', severity: 'error' });
      return;
    }
    setRunning(true);
    setResult(null);
    try {
      const res = await fetch(`${API}/run`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ payPeriodEndDate, payDate, runMode }),
      });
      const data: RunResult = await res.json();
      setResult(data);
      if (data.status === 'COMPLETE') {
        setSnackbar({ open: true, message: `Payroll complete — ${data.processedCount} record(s) posted`, severity: 'success' });
      } else {
        setSnackbar({ open: true, message: `Payroll ended with status: ${data.status}`, severity: 'error' });
      }
    } catch {
      setSnackbar({ open: true, message: 'Failed to trigger payroll run', severity: 'error' });
    } finally {
      setRunning(false);
    }
  };

  const statusChipSx = (s: string) => {
    if (s === 'COMPLETE') return { bgcolor: 'rgba(16,185,129,0.12)', color: '#34d399', border: '1px solid rgba(16,185,129,0.25)' };
    if (s === 'ABORTED') return { bgcolor: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: '1px solid rgba(245,158,11,0.25)' };
    if (s === 'FAILED') return { bgcolor: 'rgba(239,68,68,0.12)', color: '#f87171', border: '1px solid rgba(239,68,68,0.25)' };
    return {};
  };

  return (
    <AppLayout title="Run Payroll" subtitle="Trigger the payroll processing cycle" showBack backTo="/payroll">
      {/* Run Parameters */}
      <Card elevation={0} sx={{ mb: 3, borderRadius: 3 }}>
        <CardContent sx={{ p: 3 }}>
          <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 2, color: '#f1f5f9' }}>
            Payroll Run Parameters
          </Typography>
          <Grid container spacing={2} alignItems="center">
            <Grid item xs={12} sm={3}>
              <TextField label="Pay Period End Date" type="date" value={payPeriodEndDate}
                onChange={e => setPayPeriodEndDate(e.target.value)}
                size="small" fullWidth InputLabelProps={{ shrink: true }} />
            </Grid>
            <Grid item xs={12} sm={3}>
              <TextField label="Pay Date" type="date" value={payDate}
                onChange={e => setPayDate(e.target.value)}
                size="small" fullWidth InputLabelProps={{ shrink: true }} />
            </Grid>
            <Grid item xs={12} sm={2}>
              <TextField label="Run Mode" select value={runMode}
                onChange={e => setRunMode(e.target.value)}
                size="small" fullWidth SelectProps={{ native: true }}>
                <option value="P">Production</option>
                <option value="T">Test</option>
              </TextField>
            </Grid>
            <Grid item xs={12} sm={2}>
              <Button variant="contained"
                startIcon={running ? <CircularProgress size={16} color="inherit" /> : <PlayArrowIcon />}
                onClick={handleRun} disabled={running} fullWidth
                sx={{
                  height: 40,
                  background: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)',
                  boxShadow: '0 4px 15px rgba(139,92,246,0.4)',
                  '&:hover': {
                    background: 'linear-gradient(135deg, #7c3aed 0%, #8b5cf6 100%)',
                    boxShadow: '0 4px 20px rgba(139,92,246,0.5)',
                  },
                  '&.Mui-disabled': {
                    background: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)',
                    opacity: 0.6,
                  },
                }}>
                {running ? 'Running...' : 'Run Payroll'}
              </Button>
            </Grid>
          </Grid>
        </CardContent>
      </Card>

      {/* Results */}
      {result && (
        <Card elevation={0} sx={{ borderRadius: 3, animation: 'fadeInUp 0.4s ease-out' }}>
          <CardContent sx={{ p: 3 }}>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 2.5 }}>
              <Box sx={{
                width: 40, height: 40, borderRadius: '12px',
                background: result.status === 'COMPLETE'
                  ? 'linear-gradient(135deg, #10b981 0%, #34d399 100%)'
                  : 'linear-gradient(135deg, #ef4444 0%, #f87171 100%)',
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                boxShadow: result.status === 'COMPLETE' ? '0 4px 12px rgba(16,185,129,0.4)' : '0 4px 12px rgba(239,68,68,0.4)',
              }}>
                {result.status === 'COMPLETE'
                  ? <CheckCircleIcon sx={{ color: '#fff', fontSize: 22 }} />
                  : <ErrorIcon sx={{ color: '#fff', fontSize: 22 }} />}
              </Box>
              <Typography variant="h6" sx={{ fontWeight: 700, color: '#f1f5f9' }}>Run Result</Typography>
              <Chip label={result.status} size="small"
                sx={{ fontSize: '0.68rem', height: 22, borderRadius: '6px', ...statusChipSx(result.status) }} />
            </Box>

            {result.failureMessage && (
              <Alert severity="error" sx={{ mb: 2, borderRadius: 2 }}>{result.failureMessage}</Alert>
            )}

            <Divider sx={{ mb: 2, borderColor: 'rgba(148,163,184,0.08)' }} />

            <Grid container spacing={2}>
              {[
                { label: 'Pay Period', value: result.payPeriodEndDate },
                { label: 'Pay Date', value: result.payDate },
                { label: 'Records Processed', value: result.processedCount, color: '#34d399' },
                { label: 'Validation Errors', value: result.validationErrorCount, color: result.validationErrorCount > 0 ? '#f87171' : undefined },
              ].map(item => (
                <Grid item xs={6} sm={3} key={item.label}>
                  <Typography variant="caption" sx={{ color: '#94a3b8', textTransform: 'uppercase', letterSpacing: '0.06em', fontSize: '0.65rem', fontWeight: 600 }}>
                    {item.label}
                  </Typography>
                  <Typography sx={{ fontWeight: 700, color: item.color || '#e2e8f0' }}>{item.value}</Typography>
                </Grid>
              ))}
            </Grid>

            <Divider sx={{ my: 2.5, borderColor: 'rgba(148,163,184,0.08)' }} />

            {/* Financial Summary Cards */}
            <Grid container spacing={2}>
              {[
                { label: 'Total Gross Pay', value: result.totalGrossPay, bg: 'rgba(59,130,246,0.08)', border: 'rgba(59,130,246,0.2)', valueColor: '#60a5fa' },
                { label: 'Total Tax Withheld', value: result.totalTax, bg: 'rgba(239,68,68,0.08)', border: 'rgba(239,68,68,0.2)', valueColor: '#f87171' },
                { label: 'Total Net Pay', value: result.totalNetPay, bg: 'rgba(16,185,129,0.08)', border: 'rgba(16,185,129,0.2)', valueColor: '#34d399' },
              ].map(item => (
                <Grid item xs={12} sm={4} key={item.label}>
                  <Box sx={{
                    p: 2.5, borderRadius: 2,
                    bgcolor: item.bg,
                    border: `1px solid ${item.border}`,
                  }}>
                    <Typography variant="caption" sx={{ color: '#94a3b8', textTransform: 'uppercase', letterSpacing: '0.06em', fontSize: '0.63rem', fontWeight: 600 }}>
                      {item.label}
                    </Typography>
                    <Typography variant="h5" sx={{ fontWeight: 800, fontFamily: 'monospace', mt: 0.5, color: item.valueColor }}>
                      ${item.value.toFixed(2)}
                    </Typography>
                  </Box>
                </Grid>
              ))}
            </Grid>

            <Divider sx={{ my: 2.5, borderColor: 'rgba(148,163,184,0.08)' }} />

            <Grid container spacing={1}>
              {[
                { label: 'Valid Timecards', value: result.validCount },
                { label: 'Calc Errors', value: result.calcErrorCount },
                { label: 'Tax Errors', value: result.taxErrorCount },
                { label: 'Post Errors', value: result.postErrorCount },
              ].map(item => (
                <Grid item xs={6} sm={3} key={item.label}>
                  <Typography variant="caption" sx={{ color: '#94a3b8', textTransform: 'uppercase', letterSpacing: '0.06em', fontSize: '0.63rem', fontWeight: 600 }}>
                    {item.label}
                  </Typography>
                  <Typography sx={{ fontWeight: 700, color: item.value > 0 && item.label !== 'Valid Timecards' ? '#f87171' : '#e2e8f0' }}>
                    {item.value}
                  </Typography>
                </Grid>
              ))}
            </Grid>
          </CardContent>
        </Card>
      )}

      <Snackbar open={snackbar.open} autoHideDuration={5000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
