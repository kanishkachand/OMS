import React, { useState } from 'react';
import { 
  Box, Card, CardContent, Typography, TextField, Button, Alert, CircularProgress 
} from '@mui/material';
import { useForm } from 'react-hook-form';
import { useAuth } from '../contexts/AuthContext';
import { apiClient } from '../api/client';

const LoginPage: React.FC = () => {
  const { login } = useAuth();
  const { register, handleSubmit, formState: { errors } } = useForm();
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const onSubmit = async (data: any) => {
    setIsLoading(true);
    setError('');
    try {
      const response = await apiClient.post('/auth/login', data);
      if (response.data.success) {
        login(response.data.data.accessToken, response.data.data.user);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Login failed. Please check your credentials.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Box sx={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', bgcolor: 'background.default', p: 2 }}>
      <Card sx={{ maxWidth: 400, width: '100%', p: 2 }}>
        <CardContent>
          <Box sx={{ mb: 4, textAlign: 'center' }}>
            <Typography variant="h4" color="primary" fontWeight="bold" gutterBottom>OMS Pro</Typography>
            <Typography variant="body2" color="text.secondary">Enter your credentials to access your account</Typography>
          </Box>
          
          {error && <Alert severity="error" sx={{ mb: 3 }}>{error}</Alert>}
          
          <form onSubmit={handleSubmit(onSubmit)}>
            <TextField
              fullWidth label="Username" margin="normal" variant="outlined"
              {...register('username', { required: 'Username is required' })}
              error={!!errors.username} helperText={errors.username?.message as string}
            />
            <TextField
              fullWidth label="Password" type="password" margin="normal" variant="outlined"
              {...register('password', { required: 'Password is required' })}
              error={!!errors.password} helperText={errors.password?.message as string}
            />
            <Button
              type="submit" fullWidth variant="contained" color="primary" size="large"
              disabled={isLoading} sx={{ mt: 4, mb: 2 }}
            >
              {isLoading ? <CircularProgress size={24} color="inherit" /> : 'Sign In'}
            </Button>
          </form>
          <Box sx={{ mt: 3, textAlign: 'center' }}>
            <Typography variant="caption" color="text.secondary">
              Demo Credentials:<br />
              admin / password<br />
              creator / password<br />
              purchaser / password
            </Typography>
          </Box>
        </CardContent>
      </Card>
    </Box>
  );
};

export default LoginPage;
