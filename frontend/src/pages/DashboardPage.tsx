import React, { useEffect, useState } from 'react';
import { Box, Grid, Card, CardContent, Typography, CircularProgress } from '@mui/material';
import { apiClient } from '../api/client';
import { DashboardStats } from '../types/order.types';

const DashboardPage: React.FC = () => {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const res = await apiClient.get('/orders/stats');
        setStats(res.data.data);
      } catch (err) {
        console.error('Failed to fetch dashboard stats', err);
      } finally {
        setLoading(false);
      }
    };
    fetchStats();
  }, []);

  if (loading) return <CircularProgress />;

  const statCards = [
    { title: 'Total Orders', value: stats?.totalOrders || 0, color: 'primary.main' },
    { title: 'Draft', value: stats?.draftOrders || 0, color: 'text.secondary' },
    { title: 'Submitted', value: stats?.submittedOrders || 0, color: 'info.main' },
    { title: 'Completed', value: stats?.completedOrders || 0, color: 'success.main' },
    { title: 'Returned', value: stats?.returnedOrders || 0, color: 'warning.main' },
    { title: 'Rejected', value: stats?.rejectedOrders || 0, color: 'error.main' },
  ];

  return (
    <Box>
      <Typography variant="h4" sx={{ mb: 4, fontWeight: 'bold' }}>Dashboard Overview</Typography>
      <Grid container spacing={3}>
        {statCards.map((stat, idx) => (
          <Grid item xs={12} sm={6} md={4} key={idx}>
            <Card sx={{ height: '100%' }}>
              <CardContent>
                <Typography color="text.secondary" gutterBottom variant="subtitle1">
                  {stat.title}
                </Typography>
                <Typography variant="h3" component="div" sx={{ color: stat.color, fontWeight: 'bold' }}>
                  {stat.value}
                </Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
};

export default DashboardPage;
