/**
 * AuditLog.tsx — Audit trail search page
 * Fetches from GET /api/payroll/audit with query params.
 */

import React, { useEffect, useState, useCallback } from 'react';
import {
  Box, Button, Chip, CircularProgress, IconButton, MenuItem, Paper, Skeleton,
  Snackbar, Alert, Table, TableBody, TableCell, TableContainer, TableHead,
  TableRow, TextField, Tooltip, Typography,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import RefreshIcon from '@mui/icons-material/Refresh';
import FilterListIcon from '@mui/icons-material/FilterList';
import GavelIcon from '@mui/icons-material/Gavel';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

const ENTITY_TYPES = ['ALL', 'TIMECARD', 'PAYHEADER', 'PAYROLL_RUN', 'TAX_CONFIG'];

const entityChipStyles: Record<string, { bg: string; color: string; border: string }> = {
  TIMECARD:    { bg: 'rgba(245,158,11,0.12)', color: '#fbbf24', border: 'rgba(245,158,11,0.25)' },
  PAYHEADER:   { bg: 'rgba(6,182,212,0.12)',  color: '#22d3ee', border: 'rgba(6,182,212,0.25)' },
  PAYROLL_RUN: { bg: 'rgba(139,92,246,0.12)', color: '#a78bfa', border: 'rgba(139,92,246,0.25)' },
  TAX_CONFIG:  { bg: 'rgba(236,72,153,0.12)', color: '#f472b6', border: 'rgba(236,72,153,0.25)' },
};
const defaultChip = { bg: 'rgba(148,163,184,0.12)', color: '#94a3b8', border: 'rgba(148,163,184,0.25)' };

interface AuditEntry {
  timestamp: string;
  entityType: string;
  entityId: string;
  action: string;
  field: string;
  oldValue: string;
  newValue: string;
  changedBy: string;
}

export default function AuditLog() {
  const [entries, setEntries] = useState<AuditEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'error' });

  // Filter state
  const [entityType, setEntityType] = useState('ALL');
  const [entityId, setEntityId] = useState('');
  const [dateFrom, setDateFrom] = useState('');
  const [dateTo, setDateTo] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const params = new URLSearchParams();
      if (entityType !== 'ALL') params.append('entityType', entityType);
      if (entityId) params.append('entityId', entityId);
      if (dateFrom) params.append('from', dateFrom);
      if (dateTo) params.append('to', dateTo);

      const qs = params.toString();
      const res = await fetch(`${API}/audit${qs ? '?' + qs : ''}`);
      if (!res.ok) throw new Error('Failed to load');
      setEntries(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load audit log', severity: 'error' });
      setEntries([]);
    } finally {
      setLoading(false);
    }
  }, [entityType, entityId, dateFrom, dateTo]);

  useEffect(() => { load(); }, []);

  const handleSearch = () => load();

  return (
    <AppLayout title="Audit Trail" subtitle="Track changes across payroll entities" showBack backTo="/payroll">
      {/* Filter Bar */}
      <Paper elevation={0} sx={{ borderRadius: 3, p: 2.5, mb: 3, animation: 'fadeInUp 0.4s ease-out' }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 2 }}>
          <FilterListIcon sx={{ color: '#818cf8', fontSize: 20 }} />
          <Typography variant="subtitle2" sx={{ color: '#94a3b8', textTransform: 'uppercase', fontSize: '0.7rem', letterSpacing: '0.08em' }}>
            Filters
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2, alignItems: 'flex-end' }}>
          <TextField
            select
            label="Entity Type"
            value={entityType}
            onChange={e => setEntityType(e.target.value)}
            size="small"
            sx={{ minWidth: 160 }}
          >
            {ENTITY_TYPES.map(t => (
              <MenuItem key={t} value={t}>{t}</MenuItem>
            ))}
          </TextField>
          <TextField
            label="Entity ID"
            value={entityId}
            onChange={e => setEntityId(e.target.value)}
            size="small"
            sx={{ minWidth: 140 }}
            placeholder="e.g. EMP001"
          />
          <TextField
            label="From"
            type="date"
            value={dateFrom}
            onChange={e => setDateFrom(e.target.value)}
            size="small"
            InputLabelProps={{ shrink: true }}
            sx={{ minWidth: 150 }}
          />
          <TextField
            label="To"
            type="date"
            value={dateTo}
            onChange={e => setDateTo(e.target.value)}
            size="small"
            InputLabelProps={{ shrink: true }}
            sx={{ minWidth: 150 }}
          />
          <Button variant="contained" startIcon={<SearchIcon />} onClick={handleSearch} sx={{ height: 40 }}>
            Search
          </Button>
          <Tooltip title="Refresh">
            <IconButton onClick={load} sx={{
              bgcolor: 'rgba(148,163,184,0.08)',
              border: '1px solid rgba(148,163,184,0.1)',
              '&:hover': { bgcolor: 'rgba(148,163,184,0.16)' },
            }}>
              <RefreshIcon sx={{ color: '#94a3b8' }} />
            </IconButton>
          </Tooltip>
        </Box>
      </Paper>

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
                  {['Timestamp', 'Entity Type', 'Entity ID', 'Action', 'Field', 'Old Value', 'New Value', 'Changed By'].map(h => (
                    <TableCell key={h}>{h}</TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {entries.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={8} align="center" sx={{ py: 6 }}>
                      <GavelIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                      <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No audit entries found</Typography>
                      <Typography variant="body2" sx={{ color: '#64748b' }}>Adjust filters or try a broader search.</Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  entries.map((entry, i) => {
                    const chipStyle = entityChipStyles[entry.entityType] || defaultChip;
                    return (
                      <TableRow key={i} hover sx={{
                        transition: 'background-color 0.15s',
                        '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                        animation: 'fadeInUp 0.3s ease-out',
                        animationDelay: `${i * 0.03}s`,
                        animationFillMode: 'both',
                      }}>
                        <TableCell sx={{ fontSize: '0.78rem', color: '#e2e8f0', whiteSpace: 'nowrap' }}>
                          {entry.timestamp}
                        </TableCell>
                        <TableCell>
                          <Chip label={entry.entityType} size="small" sx={{
                            fontSize: '0.65rem', height: 22, borderRadius: '6px', fontWeight: 700,
                            bgcolor: chipStyle.bg, color: chipStyle.color, border: `1px solid ${chipStyle.border}`,
                          }} />
                        </TableCell>
                        <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace', fontSize: '0.82rem' }}>
                          {entry.entityId}
                        </TableCell>
                        <TableCell sx={{ fontWeight: 600, color: '#e2e8f0', fontSize: '0.82rem' }}>
                          {entry.action}
                        </TableCell>
                        <TableCell sx={{ color: '#94a3b8', fontSize: '0.82rem' }}>
                          {entry.field || '-'}
                        </TableCell>
                        <TableCell sx={{ fontFamily: 'monospace', fontSize: '0.78rem', color: '#f87171', maxWidth: 160, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {entry.oldValue || '-'}
                        </TableCell>
                        <TableCell sx={{ fontFamily: 'monospace', fontSize: '0.78rem', color: '#34d399', maxWidth: 160, overflow: 'hidden', textOverflow: 'ellipsis' }}>
                          {entry.newValue || '-'}
                        </TableCell>
                        <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0', fontWeight: 500 }}>
                          {entry.changedBy}
                        </TableCell>
                      </TableRow>
                    );
                  })
                )}
              </TableBody>
            </Table>
          </TableContainer>
          <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
            <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{entries.length} entry(ies)</Typography>
          </Box>
        </Paper>
      )}

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
