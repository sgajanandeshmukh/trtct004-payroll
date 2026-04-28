import React from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Card, CardActionArea, CardContent, Typography, Grid, Box
} from '@mui/material';
import PeopleIcon from '@mui/icons-material/People';
import AccessTimeIcon from '@mui/icons-material/AccessTime';
import PlayCircleOutlineIcon from '@mui/icons-material/PlayCircleOutline';
import ReceiptLongIcon from '@mui/icons-material/ReceiptLong';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import PaymentsIcon from '@mui/icons-material/Payments';
import ArrowForwardIcon from '@mui/icons-material/ArrowForward';
import AppLayout from '../components/AppLayout';

const menuItems = [
  {
    title: 'Employees',
    description: 'View employee master records, employment details, and YTD figures',
    icon: <PeopleIcon sx={{ fontSize: 28, color: '#fff' }} />,
    path: '/payroll/employees',
    gradient: 'linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%)',
    glowColor: 'rgba(59,130,246,0.4)',
    accentColor: '#3b82f6',
  },
  {
    title: 'Timecard Entry',
    description: 'Submit and manage employee timecards for a pay period',
    icon: <AccessTimeIcon sx={{ fontSize: 28, color: '#fff' }} />,
    path: '/payroll/timecards',
    gradient: 'linear-gradient(135deg, #10b981 0%, #34d399 100%)',
    glowColor: 'rgba(16,185,129,0.4)',
    accentColor: '#10b981',
  },
  {
    title: 'Run Payroll',
    description: 'Trigger the payroll processing cycle for a pay period',
    icon: <PlayCircleOutlineIcon sx={{ fontSize: 28, color: '#fff' }} />,
    path: '/payroll/run',
    gradient: 'linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%)',
    glowColor: 'rgba(139,92,246,0.4)',
    accentColor: '#8b5cf6',
  },
  {
    title: 'Pay Results',
    description: 'View pay headers with gross pay, taxes and net pay details',
    icon: <ReceiptLongIcon sx={{ fontSize: 28, color: '#fff' }} />,
    path: '/payroll/results',
    gradient: 'linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%)',
    glowColor: 'rgba(245,158,11,0.4)',
    accentColor: '#f59e0b',
  },
  {
    title: 'Error Log',
    description: 'View payroll validation and processing errors',
    icon: <ErrorOutlineIcon sx={{ fontSize: 28, color: '#fff' }} />,
    path: '/payroll/errors',
    gradient: 'linear-gradient(135deg, #ef4444 0%, #f87171 100%)',
    glowColor: 'rgba(239,68,68,0.4)',
    accentColor: '#ef4444',
  },
];

export default function PayrollMenu() {
  const navigate = useNavigate();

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
              Manage employees, timecards, and payroll processing
            </Typography>
          </Box>
        </Box>
      </Box>

      {/* Cards */}
      <Grid container spacing={3}>
        {menuItems.map((item, index) => (
          <Grid item xs={12} sm={6} md={4} key={item.path}>
            <Card
              elevation={0}
              sx={{
                height: '100%',
                transition: 'all 0.35s cubic-bezier(0.4, 0, 0.2, 1)',
                animation: 'fadeInUp 0.5s ease-out',
                animationDelay: `${index * 0.1}s`,
                animationFillMode: 'both',
                '&:hover': {
                  transform: 'translateY(-8px)',
                  boxShadow: `0 25px 50px -12px ${item.glowColor}`,
                  borderColor: `${item.accentColor}40`,
                  '& .card-icon': {
                    transform: 'scale(1.1)',
                    boxShadow: `0 8px 30px ${item.glowColor}`,
                  },
                  '& .card-arrow': {
                    transform: 'translateX(6px)',
                    color: item.accentColor,
                  },
                },
              }}
            >
              <CardActionArea onClick={() => navigate(item.path)} sx={{ height: '100%', p: 0.5 }}>
                <CardContent sx={{ p: 3.5 }}>
                  <Box className="card-icon" sx={{
                    width: 56, height: 56, borderRadius: '16px',
                    background: item.gradient,
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    mb: 3,
                    boxShadow: `0 6px 20px ${item.glowColor}`,
                    transition: 'all 0.35s cubic-bezier(0.4, 0, 0.2, 1)',
                  }}>
                    {item.icon}
                  </Box>
                  <Typography variant="h6" sx={{ fontWeight: 700, mb: 1, fontSize: '1.1rem', color: '#f1f5f9' }}>
                    {item.title}
                  </Typography>
                  <Typography variant="body2" sx={{ color: '#94a3b8', lineHeight: 1.7, mb: 2.5 }}>
                    {item.description}
                  </Typography>
                  <Box sx={{ display: 'flex', alignItems: 'center', fontWeight: 600, fontSize: '0.82rem', color: '#818cf8' }}>
                    Open
                    <ArrowForwardIcon className="card-arrow" sx={{ fontSize: 16, ml: 0.5, transition: 'all 0.25s' }} />
                  </Box>
                </CardContent>
              </CardActionArea>
            </Card>
          </Grid>
        ))}
      </Grid>
    </AppLayout>
  );
}
