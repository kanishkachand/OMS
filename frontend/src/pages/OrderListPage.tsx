import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  Box, Button, Card, CardContent, Chip, InputAdornment, Tab, Tabs, 
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, 
  TablePagination, TextField, Typography, CircularProgress, Alert, Stack 
} from '@mui/material';
import { Search, Add, Refresh, ShoppingBag } from '@mui/icons-material';
import { apiClient } from '../api/client';
import { useAuth } from '../contexts/AuthContext';
import { OrderSummary, OrderStatus } from '../types/order.types';

const statusColors: Record<OrderStatus, "default" | "primary" | "secondary" | "error" | "info" | "success" | "warning"> = {
  DRAFT: 'default',
  SUBMITTED: 'info',
  COMPLETED: 'success',
  REJECTED: 'error',
  RETURNED_FOR_CHANGES: 'warning',
  EXPIRED: 'secondary'
};

const statusLabels: Record<OrderStatus, string> = {
  DRAFT: 'Draft',
  SUBMITTED: 'Submitted',
  COMPLETED: 'Completed',
  REJECTED: 'Rejected',
  RETURNED_FOR_CHANGES: 'Returned',
  EXPIRED: 'Expired'
};

const OrderListPage: React.FC = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [orders, setOrders] = useState<OrderSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Search and Filters
  const [search, setSearch] = useState('');
  const [selectedStatus, setSelectedStatus] = useState<string>('ALL');
  
  // Pagination
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [totalElements, setTotalElements] = useState(0);

  const fetchOrders = async () => {
    setLoading(true);
    setError('');
    try {
      const params: any = {
        page: page,
        size: rowsPerPage,
        sort: 'createdAt,desc'
      };

      if (selectedStatus !== 'ALL') {
        params.status = selectedStatus;
      }
      if (search.trim()) {
        params.search = search.trim();
      }

      const res = await apiClient.get('/orders', { params });
      if (res.data.success) {
        setOrders(res.data.data.content);
        setTotalElements(res.data.data.totalElements);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load orders.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, [page, rowsPerPage, selectedStatus]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    fetchOrders();
  };

  const handleTabChange = (_: React.SyntheticEvent, newValue: string) => {
    setSelectedStatus(newValue);
    setPage(0);
  };

  const handleChangePage = (_: any, newPage: number) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event: React.ChangeEvent<HTMLInputElement>) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  // Define tabs depending on role
  const isCreator = user?.role === 'CREATOR';

  const tabOptions = [
    { value: 'ALL', label: 'All Orders' },
    ...(isCreator ? [{ value: 'DRAFT', label: 'Drafts' }] : []),
    { value: 'SUBMITTED', label: 'Submitted' },
    { value: 'COMPLETED', label: 'Completed' },
    { value: 'RETURNED_FOR_CHANGES', label: 'Returned' },
    { value: 'REJECTED', label: 'Rejected' },
    { value: 'EXPIRED', label: 'Expired' }
  ];

  return (
    <Box sx={{ width: '100%', p: { xs: 0, md: 1 } }}>
      <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" alignItems={{ xs: 'flex-start', sm: 'center' }} spacing={2} sx={{ mb: 4 }}>
        <Typography variant="h4" fontWeight="bold">
          Office Supply Orders
        </Typography>
        <Stack direction="row" spacing={2} sx={{ width: { xs: '100%', sm: 'auto' } }}>
          <Button 
            variant="outlined" 
            startIcon={<Refresh />} 
            onClick={fetchOrders}
            disabled={loading}
          >
            Refresh
          </Button>
          {isCreator && (
            <Button 
              variant="contained" 
              color="primary" 
              startIcon={<Add />}
              onClick={() => navigate('/orders/new')}
            >
              New Order
            </Button>
          )}
        </Stack>
      </Stack>

      <Card sx={{ mb: 4 }}>
        <Tabs 
          value={selectedStatus} 
          onChange={handleTabChange}
          indicatorColor="primary"
          textColor="primary"
          variant="scrollable"
          scrollButtons="auto"
          sx={{ borderBottom: 1, borderColor: 'divider', px: 2 }}
        >
          {tabOptions.map((tab) => (
            <Tab key={tab.value} value={tab.value} label={tab.label} />
          ))}
        </Tabs>
        
        <CardContent sx={{ py: 3 }}>
          <form onSubmit={handleSearchSubmit}>
            <TextField
              placeholder="Search by title, description or creator name..."
              fullWidth
              size="small"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              InputProps={{
                startAdornment: (
                  <InputAdornment position="start">
                    <Search />
                  </InputAdornment>
                ),
                endAdornment: search && (
                  <Button size="small" onClick={() => { setSearch(''); setPage(0); setTimeout(fetchOrders, 0); }}>
                    Clear
                  </Button>
                )
              }}
            />
          </form>
        </CardContent>
      </Card>

      {error && <Alert severity="error" sx={{ mb: 3 }}>{error}</Alert>}

      <TableContainer component={Card}>
        {loading ? (
          <Box display="flex" justifyContent="center" alignItems="center" minHeight="300px">
            <CircularProgress />
          </Box>
        ) : orders.length === 0 ? (
          <Box sx={{ textAlign: 'center', py: 8 }}>
            <ShoppingBag sx={{ fontSize: 60, color: 'text.secondary', mb: 2 }} />
            <Typography variant="h6" color="text.secondary">No orders found</Typography>
            <Typography variant="body2" color="text.secondary">Try adjusting your filters or search query.</Typography>
          </Box>
        ) : (
          <>
            <Table sx={{ minWidth: 650 }}>
              <TableHead sx={{ bgcolor: 'background.paper' }}>
                <TableRow>
                  <TableCell sx={{ fontWeight: 'bold' }}>Title</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Creator</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Items</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Expiry Date</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Status</TableCell>
                  <TableCell sx={{ fontWeight: 'bold' }}>Created At</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {orders.map((order) => (
                  <TableRow 
                    key={order.id} 
                    hover 
                    onClick={() => navigate(`/orders/${order.id}`)}
                    sx={{ cursor: 'pointer', '&:last-child td, &:last-child th': { border: 0 } }}
                  >
                    <TableCell sx={{ fontWeight: 500 }}>{order.title}</TableCell>
                    <TableCell>{order.creatorName} ({order.creatorUsername})</TableCell>
                    <TableCell>{order.itemCount} items</TableCell>
                    <TableCell>{order.expiryDate}</TableCell>
                    <TableCell>
                      <Chip 
                        label={statusLabels[order.status]} 
                        color={statusColors[order.status]} 
                        size="small" 
                        sx={{ fontWeight: 'bold' }}
                      />
                    </TableCell>
                    <TableCell>{new Date(order.createdAt).toLocaleDateString()}</TableCell>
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
    </Box>
  );
};

export default OrderListPage;
