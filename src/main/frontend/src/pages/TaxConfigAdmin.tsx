/**
 * TaxConfigAdmin.tsx — Tax configuration management page
 * CRUD for tax configuration entries with admin-only edit/create.
 */

import React, { useEffect, useState } from 'react';
import {
  Box, Button, Chip, CircularProgress, Dialog, DialogActions, DialogContent,
  DialogTitle, IconButton, Paper, Skeleton, Snackbar, Alert,
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  TextField, Tooltip, Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import EditIcon from '@mui/icons-material/Edit';
import RefreshIcon from '@mui/icons-material/Refresh';
import SettingsIcon from '@mui/icons-material/Settings';
import AppLayout from '../components/AppLayout';

const API = '/api/payroll';

interface TaxConfig {
  id?: number;
  configKey: string;
  value: string;
  effectiveFrom: string;
  effectiveTo: string;
  description: string;
  hvId: string;
}

const emptyConfig: TaxConfig = {
  configKey: '',
  value: '',
  effectiveFrom: '',
  effectiveTo: '',
  description: '',
  hvId: '',
};

export default function TaxConfigAdmin() {
  const isAdmin = true;
  const [configs, setConfigs] = useState<TaxConfig[]>([]);
  const [loading, setLoading] = useState(true);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editItem, setEditItem] = useState<TaxConfig>(emptyConfig);
  const [isEditing, setIsEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({ open: false, message: '', severity: 'success' });

  const load = async () => {
    setLoading(true);
    try {
      const res = await fetch(`${API}/tax-config`);
      if (!res.ok) throw new Error('Failed to load');
      setConfigs(await res.json());
    } catch {
      setSnackbar({ open: true, message: 'Failed to load tax configuration', severity: 'error' });
      setConfigs([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const openCreate = () => {
    setEditItem({ ...emptyConfig });
    setIsEditing(false);
    setDialogOpen(true);
  };

  const openEdit = (cfg: TaxConfig) => {
    setEditItem({ ...cfg });
    setIsEditing(true);
    setDialogOpen(true);
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      const url = isEditing
        ? `${API}/tax-config/${editItem.id || editItem.configKey}`
        : `${API}/tax-config`;
      const method = isEditing ? 'PUT' : 'POST';

      const res = await fetch(url, {
        method,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(editItem),
      });
      if (!res.ok) throw new Error('Save failed');
      setSnackbar({ open: true, message: isEditing ? 'Configuration updated' : 'Configuration created', severity: 'success' });
      setDialogOpen(false);
      load();
    } catch {
      setSnackbar({ open: true, message: 'Failed to save configuration', severity: 'error' });
    } finally {
      setSaving(false);
    }
  };

  const handleFieldChange = (field: keyof TaxConfig, value: string) => {
    setEditItem(prev => ({ ...prev, [field]: value }));
  };

  return (
    <AppLayout title="Tax Configuration" subtitle="Manage payroll tax configuration parameters" showBack backTo="/payroll">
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
          <Button variant="contained" startIcon={<AddIcon />} onClick={openCreate}>
            Add Config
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
                  {['Config Key', 'Value', 'Effective From', 'Effective To', 'Description', 'HV-ID', ...(isAdmin ? [''] : [])].map(h => (
                    <TableCell key={h}>{h}</TableCell>
                  ))}
                </TableRow>
              </TableHead>
              <TableBody>
                {configs.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={isAdmin ? 7 : 6} align="center" sx={{ py: 6 }}>
                      <SettingsIcon sx={{ fontSize: 48, color: '#64748b', mb: 2 }} />
                      <Typography variant="h6" sx={{ color: '#94a3b8', mb: 0.5 }}>No tax configurations found</Typography>
                      <Typography variant="body2" sx={{ color: '#64748b' }}>
                        {isAdmin ? 'Click "Add Config" to create one.' : 'No configurations have been set up yet.'}
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  configs.map((cfg, i) => (
                    <TableRow key={cfg.configKey + '-' + i} hover sx={{
                      transition: 'background-color 0.15s',
                      '&:hover': { bgcolor: 'rgba(99,102,241,0.04)' },
                      animation: 'fadeInUp 0.3s ease-out',
                      animationDelay: `${i * 0.03}s`,
                      animationFillMode: 'both',
                    }}>
                      <TableCell sx={{ fontWeight: 700, color: '#818cf8', fontFamily: 'monospace', fontSize: '0.82rem' }}>
                        {cfg.configKey}
                      </TableCell>
                      <TableCell sx={{ fontWeight: 600, color: '#e2e8f0', fontFamily: 'monospace' }}>
                        {cfg.value}
                      </TableCell>
                      <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>
                        {cfg.effectiveFrom || '-'}
                      </TableCell>
                      <TableCell sx={{ fontSize: '0.82rem', color: '#e2e8f0' }}>
                        {cfg.effectiveTo || '-'}
                      </TableCell>
                      <TableCell sx={{ color: '#94a3b8', fontSize: '0.82rem', maxWidth: 200 }}>
                        {cfg.description || '-'}
                      </TableCell>
                      <TableCell sx={{ fontFamily: 'monospace', fontSize: '0.78rem', color: '#e2e8f0' }}>
                        {cfg.hvId || '-'}
                      </TableCell>
                      {isAdmin && (
                        <TableCell>
                          <Tooltip title="Edit">
                            <IconButton size="small" onClick={() => openEdit(cfg)} sx={{
                              bgcolor: 'rgba(99,102,241,0.08)',
                              border: '1px solid rgba(99,102,241,0.15)',
                              '&:hover': { bgcolor: 'rgba(99,102,241,0.16)' },
                            }}>
                              <EditIcon fontSize="small" sx={{ color: '#818cf8' }} />
                            </IconButton>
                          </Tooltip>
                        </TableCell>
                      )}
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </TableContainer>
          <Box sx={{ px: 2.5, py: 1.5, borderTop: '1px solid rgba(148,163,184,0.08)' }}>
            <Typography variant="caption" sx={{ color: '#64748b', fontWeight: 500 }}>{configs.length} configuration(s)</Typography>
          </Box>
        </Paper>
      )}

      {/* Create / Edit Dialog */}
      <Dialog open={dialogOpen} onClose={() => setDialogOpen(false)} maxWidth="sm" fullWidth>
        <DialogTitle sx={{ fontWeight: 700, pb: 1, color: '#f1f5f9' }}>
          {isEditing ? 'Edit Tax Configuration' : 'Add Tax Configuration'}
        </DialogTitle>
        <DialogContent sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 2 }}>
          <TextField
            label="Config Key"
            value={editItem.configKey}
            onChange={e => handleFieldChange('configKey', e.target.value)}
            size="small"
            fullWidth
            disabled={isEditing}
          />
          <TextField
            label="Value"
            value={editItem.value}
            onChange={e => handleFieldChange('value', e.target.value)}
            size="small"
            fullWidth
          />
          <Box sx={{ display: 'flex', gap: 2 }}>
            <TextField
              label="Effective From"
              type="date"
              value={editItem.effectiveFrom}
              onChange={e => handleFieldChange('effectiveFrom', e.target.value)}
              size="small"
              fullWidth
              InputLabelProps={{ shrink: true }}
            />
            <TextField
              label="Effective To"
              type="date"
              value={editItem.effectiveTo}
              onChange={e => handleFieldChange('effectiveTo', e.target.value)}
              size="small"
              fullWidth
              InputLabelProps={{ shrink: true }}
            />
          </Box>
          <TextField
            label="Description"
            value={editItem.description}
            onChange={e => handleFieldChange('description', e.target.value)}
            size="small"
            fullWidth
            multiline
            rows={2}
          />
          <TextField
            label="HV-ID"
            value={editItem.hvId}
            onChange={e => handleFieldChange('hvId', e.target.value)}
            size="small"
            fullWidth
          />
        </DialogContent>
        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={() => setDialogOpen(false)} sx={{ color: '#94a3b8' }}>Cancel</Button>
          <Button
            variant="contained"
            onClick={handleSave}
            disabled={saving || !editItem.configKey || !editItem.value}
          >
            {saving ? <CircularProgress size={20} sx={{ color: '#fff' }} /> : isEditing ? 'Update' : 'Create'}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar open={snackbar.open} autoHideDuration={4000} onClose={() => setSnackbar(s => ({ ...s, open: false }))}>
        <Alert severity={snackbar.severity} sx={{ borderRadius: 2, boxShadow: '0 8px 24px rgba(0,0,0,0.4)' }}>{snackbar.message}</Alert>
      </Snackbar>
    </AppLayout>
  );
}
