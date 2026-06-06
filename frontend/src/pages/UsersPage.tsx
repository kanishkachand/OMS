import React, { useEffect, useState } from 'react';
import { 
  Box, Button, Card, CardContent, Dialog, DialogTitle, DialogContent, 
  DialogActions, IconButton, Table, TableBody, TableCell, 
  TableContainer, TableHead, TableRow, TablePagination, TextField, 
  Typography, Switch, CircularProgress, Alert, Stack, Select, MenuItem, 
  InputLabel, FormControl, Tooltip, Chip, DialogContentText 
} from '@mui/material';
import { Search, Add, Refresh, VpnKey, SupervisedUserCircle } from '@mui/icons-material';
import { apiClient } from '../api/client';
import { User, UserRole } from '../types/user.types';

const roleLabels: Record<UserRole, string> = {
  ADMIN: 'System Admin',
  CREATOR: 'Order Creator',
  PURCHASER: 'Purchaser'
};

const UsersPage: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Pagination / Search
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [totalElements, setTotalElements] = useState(0);

  // Modal Dialogs
  const [openCreate, setOpenCreate] = useState(false);
  const [openReset, setOpenReset] = useState(false);
  const [selectedUser, setSelectedUser] = useState<User | null>(null);

  // Forms
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [fullName, setFullName] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState<UserRole>('CREATOR');
  const [newPassword, setNewPassword] = useState('');

  const [actionLoading, setActionLoading] = useState(false);

  const fetchUsers = async () => {
    setLoading(true);
    setError('');
    try {
      const params = {
        search: search.trim() || undefined,
        page: page,
        size: rowsPerPage,
        sort: 'createdAt,desc'
      };
      const res = await apiClient.get('/admin/users', { params });
      if (res.data.success) {
        setUsers(res.data.data.content);
        setTotalElements(res.data.data.totalElements);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load users list.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, [page, rowsPerPage]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    fetchUsers();
  };

  const handleToggleActive = async (userId: string) => {
    setError('');
    setSuccess('');
    try {
      const res = await apiClient.patch(`/admin/users/${userId}/toggle-active`);
      if (res.data.success) {
        setUsers(users.map(u => u.id === userId ? res.data.data : u));
        setSuccess(`User active status updated successfully!`);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to toggle user active status.');
    }
  };

  const handleCreateUser = async () => {
    if (!username.trim() || !email.trim() || !fullName.trim() || !password.trim()) {
      setError('All fields are required.');
      return;
    }
    setActionLoading(true);
    setError('');
    setSuccess('');

    try {
      const res = await apiClient.post('/admin/users', {
        username: username.trim(),
        email: email.trim(),
        fullName: fullName.trim(),
        password: password.trim(),
        role
      });
      if (res.data.success) {
        setSuccess('New user account created successfully!');
        setOpenCreate(false);
        // Clear fields
        setUsername('');
        setEmail('');
        setFullName('');
        setPassword('');
        setRole('CREATOR');
        fetchUsers();
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create user account.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleResetPassword = async () => {
    if (!newPassword.trim() || !selectedUser) return;
    if (newPassword.trim().length < 8) {
      setError('Password must be at least 8 characters long.');
      return;
    }
    setActionLoading(true);
    setError('');
    setSuccess('');

    try {
      const res = await apiClient.post(`/admin/users/${selectedUser.id}/reset-password`, {
        newPassword: newPassword.trim()
      });
      if (res.data.success) {
        setSuccess(`Password for "${selectedUser.username}" reset successfully!`);
        setOpenReset(false);
        setNewPassword('');
        setSelectedUser(null);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to reset password.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleChangePage = (_: any, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  return (
    <Box sx={{ width: '100%', p: { xs: 0, md: 1 } }}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ xs: 'flex-start', sm: 'center' }} spacing={2} sx={{ mb: 4 }}>
        <Typography variant="h4" fontWeight="bold">
          User Directory
        </Typography>
        <Stack direction="row" spacing={2} sx={{ width: { xs: '100%', sm: 'auto' } }}>
          <Button startIcon={<Refresh />} onClick={fetchUsers} disabled={loading} variant="outlined">
            Refresh
          </Button>
          <Button startIcon={<Add />} onClick={() => setOpenCreate(true)} variant="contained" color="primary">
            Create User
          </Button>
        </Stack>
      </Stack>

      {error && <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 3 }} onClose={() => setSuccess('')}>{success}</Alert>}

      <Card sx={{ mb: 4 }}>
        <CardContent sx={{ py: 3 }}>
          <form onSubmit={handleSearchSubmit}>
            <TextField
              placeholder="Search users by full name or username..."
              fullWidth
              size="small"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              InputProps={{
                startAdornment: (
                  <Search sx={{ mr: 1, color: 'text.secondary' }} />
                ),
                endAdornment: search && (
                  <Button size="small" onClick={() => { setSearch(''); setPage(0); setTimeout(fetchUsers, 0); }}>
                    Clear
                  </Button>
                )
              }}
            />
          </form>
        </CardContent>
      </Card>

      <TableContainer component={Card}>
        {loading ? (
          <Box display="flex" justifyContent="center" alignItems="center" minHeight="300px">
            <CircularProgress />
          </Box>
        ) : users.length === 0 ? (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <SupervisedUserCircle sx={{ fontSize: 60, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" color="text.secondary">No users found</Typography>
          </Box>
        ) : (
          <>
            <Table sx={{ minWidth: 650 }}>
              <TableHead sx={{ bgcolor: 'background.paper' }}>
                <TableRow>
                  <TableCell sx={{ fontWeight: 'bold' }}>Full Name</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Username</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Email</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Role</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Active</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }} align="right">Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {users.map((userRow) => (
                  <TableRow key={userRow.id} hover sx={{ '&:last-child td, &:last-child th': { border: 0 } }}>
                    <TableCell sx={{ fontWeight: 500 }}>{userRow.fullName}</TableCell>
                    <TableCell>{userRow.username}</TableCell>
                    <TableCell>{userRow.email}</TableCell>
                    <TableCell>
                      <Chip 
                        label={roleLabels[userRow.role] || userRow.role} 
                        color={userRow.role === 'ADMIN' ? 'secondary' : userRow.role === 'PURCHASER' ? 'primary' : 'default'}
                        size="small"
                      />
                    </TableCell>
                    <TableCell>
                      <Switch 
                        checked={userRow.active} 
                        onChange={() => handleToggleActive(userRow.id)} 
                        color="success"
                      />
                    </TableCell>
                    <TableCell align="right">
                      <Tooltip title="Reset Password">
                        <IconButton 
                          onClick={() => { setSelectedUser(userRow); setOpenReset(true); }}
                          color="info" 
                          size="small"
                        >
                          <VpnKey />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
            <TablePagination
              rowsPerPageOptions={[5, 10, 25]}
              component="div"
              count={totalElements}
              rowsPerPage={rowsPerPage}
              page={page}
              onPageChange={handleChangePage}
              onRowsPerPageChange={handleChangeRowsPerPage}
            />
          </>
        )}
      </TableContainer>

      {/* CREATE USER DIALOG */}
      <Dialog open={openCreate} onClose={() => setOpenCreate(false)} maxWidth="sm" fullWidth>
        <DialogTitle>Create User Account</DialogTitle>
        <DialogContent>
          <Stack spacing={2.5} sx={{ mt: 1 }}>
            <TextField
              label="Username"
              fullWidth
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              disabled={actionLoading}
            />
            <TextField
              label="Full Name"
              fullWidth
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              disabled={actionLoading}
            />
            <TextField
              label="Email Address"
              type="email"
              fullWidth
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={actionLoading}
            />
            <TextField
              label="Initial Password"
              type="password"
              fullWidth
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={actionLoading}
            />
            <FormControl fullWidth>
              <InputLabel>User Role</InputLabel>
              <Select
                value={role}
                label="User Role"
                onChange={(e) => setRole(e.target.value as UserRole)}
                disabled={actionLoading}
              >
                <MenuItem value="CREATOR">Creator (Raises Requests)</MenuItem>
                <MenuItem value="PURCHASER">Purchaser (Approves & Rejects)</MenuItem>
                <MenuItem value="ADMIN">System Admin (Manages Users)</MenuItem>
              </Select>
            </FormControl>
          </Stack>
        </DialogContent>
        <DialogActions sx={{ p: 3 }}>
          <Button onClick={() => setOpenCreate(false)} disabled={actionLoading}>Cancel</Button>
          <Button onClick={handleCreateUser} variant="contained" disabled={actionLoading}>Create User</Button>
        </DialogActions>
      </Dialog>

      {/* RESET PASSWORD DIALOG */}
      <Dialog open={openReset} onClose={() => { setOpenReset(false); setSelectedUser(null); }}>
        <DialogTitle>Reset Password</DialogTitle>
        <DialogContent>
          <DialogContentText sx={{ mb: 2 }}>
            Reset password for user <b>{selectedUser?.username}</b>.
          </DialogContentText>
          <TextField
            label="New Password"
            type="password"
            fullWidth
            autoFocus
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            disabled={actionLoading}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => { setOpenReset(false); setSelectedUser(null); }} disabled={actionLoading}>Cancel</Button>
          <Button 
            onClick={handleResetPassword} 
            color="primary" 
            variant="contained" 
            disabled={actionLoading || !newPassword.trim()}
          >
            Reset Password
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default UsersPage;
