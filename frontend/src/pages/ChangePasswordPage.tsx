import React, { useState } from 'react';
import { 
  Box, Button, Card, CardContent, Divider, Grid, TextField, 
  Typography, Alert, Stack, CircularProgress 
} from '@mui/material';
import { Lock, Person, Email, Badge, Key } from '@mui/icons-material';
import { useAuth } from '../contexts/AuthContext';
import { apiClient } from '../api/client';

const ChangePasswordPage: React.FC = () => {
  const { user } = useAuth();
  
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handlePasswordChange = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    if (!currentPassword || !newPassword || !confirmPassword) {
      setError('All fields are required.');
      return;
    }

    if (newPassword.length < 8) {
      setError('New password must be at least 8 characters long.');
      return;
    }

    if (newPassword !== confirmPassword) {
      setError('New passwords do not match.');
      return;
    }

    setLoading(true);

    try {
      const res = await apiClient.post('/auth/change-password', {
        currentPassword,
        newPassword
      });

      if (res.data.success) {
        setSuccess('Password changed successfully!');
        setCurrentPassword('');
        setNewPassword('');
        setConfirmPassword('');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to change password. Please check your current password.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Box sx={{ maxWidth: 850, mx: 'auto', p: { xs: 0, md: 1 } }}>
      <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>
        Profile & Security
      </Typography>

      {error && <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 3 }} onClose={() => setSuccess('')}>{success}</Alert>}

      <Grid container spacing={3}>
        {/* User Profile Details */}
        <Grid item xs={12} md={5}>
          <Card sx={{ height: '100%' }}>
            <CardContent sx={{ p: 4 }}>
              <Box display="flex" flexDirection="column" alignItems="center" sx={{ mb: 3 }}>
                <Box 
                  sx={{ 
                    width: 80, 
                    height: 80, 
                    borderRadius: '50%', 
                    bgcolor: 'primary.main', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center',
                    mb: 2,
                    boxShadow: '0 8px 16px -4px rgba(99, 102, 241, 0.4)'
                  }}
                >
                  <Person sx={{ fontSize: 40, color: 'white' }} />
                </Box>
                <Typography variant="h5" fontWeight="bold">
                  {user?.fullName}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                  {user?.role === 'ADMIN' ? 'System Administrator' : user?.role === 'PURCHASER' ? 'Purchaser' : 'Order Creator'}
                </Typography>
              </Box>

              <Divider sx={{ my: 3 }} />

              <Stack spacing={2}>
                <Stack direction="row" spacing={2} alignItems="center">
                  <Badge color="action" />
                  <Box>
                    <Typography variant="caption" color="text.secondary" display="block">Username</Typography>
                    <Typography variant="body2" fontWeight={500}>{user?.username}</Typography>
                  </Box>
                </Stack>
                <Stack direction="row" spacing={2} alignItems="center">
                  <Email color="action" />
                  <Box>
                    <Typography variant="caption" color="text.secondary" display="block">Email Address</Typography>
                    <Typography variant="body2" fontWeight={500}>{user?.email}</Typography>
                  </Box>
                </Stack>
                <Stack direction="row" spacing={2} alignItems="center">
                  <Lock color="action" />
                  <Box>
                    <Typography variant="caption" color="text.secondary" display="block">Account Status</Typography>
                    <Typography variant="body2" fontWeight={500} color={user?.active ? 'success.main' : 'error.main'}>
                      {user?.active ? 'Active' : 'Disabled'}
                    </Typography>
                  </Box>
                </Stack>
              </Stack>
            </CardContent>
          </Card>
        </Grid>

        {/* Change Password Card */}
        <Grid item xs={12} md={7}>
          <Card>
            <CardContent sx={{ p: 4 }}>
              <Stack direction="row" spacing={1.5} alignItems="center" sx={{ mb: 3 }}>
                <Key color="primary" />
                <Typography variant="h6" fontWeight="bold">
                  Change Password
                </Typography>
              </Stack>
              
              <form onSubmit={handlePasswordChange}>
                <Stack spacing={3}>
                  <TextField
                    label="Current Password"
                    type="password"
                    fullWidth
                    required
                    value={currentPassword}
                    onChange={(e) => setCurrentPassword(e.target.value)}
                    disabled={loading}
                  />
                  <TextField
                    label="New Password"
                    type="password"
                    fullWidth
                    required
                    helperText="Password must be at least 8 characters long"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    disabled={loading}
                  />
                  <TextField
                    label="Confirm New Password"
                    type="password"
                    fullWidth
                    required
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    disabled={loading}
                  />
                  
                  <Button 
                    type="submit" 
                    variant="contained" 
                    color="primary"
                    size="large"
                    disabled={loading}
                    sx={{ alignSelf: 'flex-start', px: 4 }}
                  >
                    {loading ? <CircularProgress size={24} color="inherit" /> : 'Update Password'}
                  </Button>
                </Stack>
              </form>
            </CardContent>
          </Card>
        </Grid>
      </Grid>
    </Box>
  );
};

export default ChangePasswordPage;
