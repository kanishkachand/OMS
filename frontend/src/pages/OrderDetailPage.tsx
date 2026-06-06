import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { 
  Box, Button, Card, CardContent, Chip, Divider, Grid, IconButton, 
  Table, TableBody, TableCell, TableContainer, TableHead, TableRow, 
  Typography, CircularProgress, Alert, Stack, Dialog, DialogTitle, 
  DialogContent, DialogContentText, DialogActions, TextField, Paper 
} from '@mui/material';
import { 
  ArrowBack, Edit, Delete, Send, RotateLeft, 
  CheckCircle, Cancel, Undo, History, Person, Event, Receipt 
} from '@mui/icons-material';
import { apiClient } from '../api/client';
import { useAuth } from '../contexts/AuthContext';
import { Order, OrderStatus } from '../types/order.types';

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
  SUBMITTED: 'Submitted for Purchaser Review',
  COMPLETED: 'Completed',
  REJECTED: 'Rejected',
  RETURNED_FOR_CHANGES: 'Returned for Revisions',
  EXPIRED: 'Expired'
};

const OrderDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [order, setOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState(true);
  const [actionLoading, setActionLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Dialog states
  const [openDelete, setOpenDelete] = useState(false);
  const [openComplete, setOpenComplete] = useState(false);
  const [openReject, setOpenReject] = useState(false);
  const [openReturn, setOpenReturn] = useState(false);

  // Form states for dialogs
  const [txnRef, setTxnRef] = useState('');
  const [rejectionReason, setRejectionReason] = useState('');
  const [returnReason, setReturnReason] = useState('');

  const fetchOrderDetails = async () => {
    setLoading(true);
    setError('');
    try {
      const res = await apiClient.get(`/orders/${id}`);
      if (res.data.success) {
        setOrder(res.data.data);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to load order details.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrderDetails();
  }, [id]);

  const handleCreatorSubmit = async () => {
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.post(`/orders/${id}/submit`);
      if (res.data.success) {
        setSuccess('Order submitted successfully!');
        setOrder(res.data.data);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to submit order.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleCreatorReopen = async () => {
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.post(`/orders/${id}/reopen`);
      if (res.data.success) {
        setSuccess('Order reopened. You can now edit and resubmit.');
        setOrder(res.data.data);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to reopen order.');
    } finally {
      setActionLoading(false);
    }
  };

  const handleCreatorDelete = async () => {
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.delete(`/orders/${id}`);
      if (res.data.success) {
        setSuccess('Order deleted successfully.');
        setTimeout(() => navigate('/orders'), 1000);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to delete order.');
      setActionLoading(false);
      setOpenDelete(false);
    }
  };

  const handlePurchaserComplete = async () => {
    if (!txnRef.trim()) return;
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.post(`/orders/${id}/complete`, { transactionReference: txnRef.trim() });
      if (res.data.success) {
        setSuccess('Order marked as Completed successfully.');
        setOrder(res.data.data);
        setOpenComplete(false);
        setTxnRef('');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to complete order.');
    } finally {
      setActionLoading(false);
    }
  };

  const handlePurchaserReject = async () => {
    if (!rejectionReason.trim()) return;
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.post(`/orders/${id}/reject`, { reason: rejectionReason.trim() });
      if (res.data.success) {
        setSuccess('Order rejected successfully.');
        setOrder(res.data.data);
        setOpenReject(false);
        setRejectionReason('');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to reject order.');
    } finally {
      setActionLoading(false);
    }
  };

  const handlePurchaserReturn = async () => {
    if (!returnReason.trim()) return;
    setActionLoading(true);
    setError('');
    try {
      const res = await apiClient.post(`/orders/${id}/return`, { reason: returnReason.trim() });
      if (res.data.success) {
        setSuccess('Order returned for revisions.');
        setOrder(res.data.data);
        setOpenReturn(false);
        setReturnReason('');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to return order.');
    } finally {
      setActionLoading(false);
    }
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
        <CircularProgress />
      </Box>
    );
  }

  if (!order) {
    return (
      <Box p={4}>
        <Alert severity="error">Order not found.</Alert>
        <Button startIcon={<ArrowBack />} onClick={() => navigate('/orders')} sx={{ mt: 2 }}>
          Back to Orders
        </Button>
      </Box>
    );
  }

  const isCreator = user?.role === 'CREATOR';
  const isPurchaser = user?.role === 'PURCHASER';
  const isOwner = order.creatorId === user?.id;

  return (
    <Box sx={{ width: '100%', p: { xs: 0, md: 1 } }}>
      <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 4 }}>
        <IconButton onClick={() => navigate('/orders')} color="inherit">
          <ArrowBack />
        </IconButton>
        <Typography variant="h5" fontWeight="bold">
          Order Details
        </Typography>
      </Stack>

      {error && <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 3 }} onClose={() => setSuccess('')}>{success}</Alert>}

      <Grid container spacing={3}>
        {/* Left Column: Details and Items */}
        <Grid item xs={12} md={8}>
          <Stack spacing={3}>
            {/* Header Details Card */}
            <Card>
              <CardContent sx={{ p: 3 }}>
                <Box display="flex" justifyContent="space-between" alignItems="flex-start" flexWrap="wrap" gap={2} sx={{ mb: 2 }}>
                  <Typography variant="h5" fontWeight="bold" color="text.primary">
                    {order.title}
                  </Typography>
                  <Chip 
                    label={statusLabels[order.status]} 
                    color={statusColors[order.status]} 
                    sx={{ fontWeight: 'bold', fontSize: '0.9rem', px: 1 }}
                  />
                </Box>

                <Typography variant="body1" color="text.secondary" sx={{ mb: 3, whiteSpace: 'pre-wrap' }}>
                  {order.description || <i>No description provided.</i>}
                </Typography>

                <Divider sx={{ my: 2 }} />

                <Grid container spacing={2}>
                  <Grid item xs={12} sm={6}>
                    <Stack direction="row" spacing={1.5} alignItems="center">
                      <Person color="action" />
                      <Box>
                        <Typography variant="caption" color="text.secondary" display="block">Creator</Typography>
                        <Typography variant="body2" fontWeight={500}>
                          {order.creatorName} ({order.creatorUsername})
                        </Typography>
                      </Box>
                    </Stack>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Stack direction="row" spacing={1.5} alignItems="center">
                      <Event color="action" />
                      <Box>
                        <Typography variant="caption" color="text.secondary" display="block">Expiry Date</Typography>
                        <Typography variant="body2" fontWeight={500} color={order.status === 'EXPIRED' ? 'error.main' : 'text.primary'}>
                          {order.expiryDate}
                        </Typography>
                      </Box>
                    </Stack>
                  </Grid>
                  <Grid item xs={12} sm={6}>
                    <Stack direction="row" spacing={1.5} alignItems="center">
                      <Event color="action" />
                      <Box>
                        <Typography variant="caption" color="text.secondary" display="block">Created At</Typography>
                        <Typography variant="body2" fontWeight={500}>
                          {new Date(order.createdAt).toLocaleString()}
                        </Typography>
                      </Box>
                    </Stack>
                  </Grid>
                  {order.submittedAt && (
                    <Grid item xs={12} sm={6}>
                      <Stack direction="row" spacing={1.5} alignItems="center">
                        <Event color="action" />
                        <Box>
                          <Typography variant="caption" color="text.secondary" display="block">Submitted At</Typography>
                          <Typography variant="body2" fontWeight={500}>
                            {new Date(order.submittedAt).toLocaleString()}
                          </Typography>
                        </Box>
                      </Stack>
                    </Grid>
                  )}
                </Grid>

                {/* Purchaser Action Details */}
                {(order.transactionReference || order.rejectionReason) && (
                  <>
                    <Divider sx={{ my: 2 }} />
                    <Paper variant="outlined" sx={{ p: 2, bgcolor: 'background.default', borderStyle: 'dashed' }}>
                      {order.transactionReference && (
                        <Stack direction="row" spacing={1.5} alignItems="center">
                          <Receipt color="success" />
                          <Box>
                            <Typography variant="caption" color="text.secondary" display="block">Offline Transaction Reference</Typography>
                            <Typography variant="subtitle2" color="success.main" fontWeight="bold">
                              {order.transactionReference}
                            </Typography>
                          </Box>
                        </Stack>
                      )}
                      {order.rejectionReason && (
                        <Box>
                          <Typography variant="caption" color="text.secondary" display="block">
                            {order.status === 'RETURNED_FOR_CHANGES' ? 'Revision Notes' : 'Rejection Reason'}
                          </Typography>
                          <Typography variant="body2" color="error.main" fontWeight={500}>
                            {order.rejectionReason}
                          </Typography>
                        </Box>
                      )}
                    </Paper>
                  </>
                )}
              </CardContent>
            </Card>

            {/* Items Table Card */}
            <Card>
              <CardContent sx={{ p: 3 }}>
                <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                  Requested Items
                </Typography>
                <TableContainer>
                  <Table>
                    <TableHead sx={{ bgcolor: 'background.paper' }}>
                      <TableRow>
                        <TableCell sx={{ fontWeight: 'bold' }}>Item Name</TableCell>
                        <TableCell sx={{ fontWeight: 'bold' }} align="right">Quantity</TableCell>
                      </TableRow>
                    </TableHead>
                    <TableBody>
                      {order.items.map((item, idx) => (
                        <TableRow key={item.id || idx}>
                          <TableCell>{item.itemName}</TableCell>
                          <TableCell align="right" sx={{ fontWeight: 500 }}>{item.quantity}</TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </TableContainer>
              </CardContent>
            </Card>
          </Stack>
        </Grid>

        {/* Right Column: Actions and History */}
        <Grid item xs={12} md={4}>
          <Stack spacing={3}>
            {/* Quick Actions Card */}
            <Card>
              <CardContent sx={{ p: 3 }}>
                <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                  Actions
                </Typography>
                
                <Stack spacing={2}>
                  {/* Creator Actions */}
                  {isCreator && isOwner && (
                    <>
                      {order.status === 'DRAFT' && (
                        <>
                          <Button 
                            variant="contained" 
                            color="primary" 
                            startIcon={<Send />} 
                            onClick={handleCreatorSubmit}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Submit Order
                          </Button>
                          <Button 
                            variant="outlined" 
                            color="primary" 
                            startIcon={<Edit />} 
                            onClick={() => navigate(`/orders/new?id=${order.id}`)}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Edit Request
                          </Button>
                          <Button 
                            variant="outlined" 
                            color="error" 
                            startIcon={<Delete />} 
                            onClick={() => setOpenDelete(true)}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Delete Draft
                          </Button>
                        </>
                      )}

                      {order.status === 'RETURNED_FOR_CHANGES' && (
                        <Button 
                          variant="contained" 
                          color="warning" 
                          startIcon={<RotateLeft />} 
                          onClick={handleCreatorReopen}
                          disabled={actionLoading}
                          fullWidth
                        >
                          Reopen for Editing
                        </Button>
                      )}

                      {!order.status.includes('DRAFT') && order.status !== 'RETURNED_FOR_CHANGES' && (
                        <Typography variant="body2" color="text.secondary" align="center">
                          Submitted request is locked and cannot be edited.
                        </Typography>
                      )}
                    </>
                  )}

                  {/* Purchaser Actions */}
                  {isPurchaser && (
                    <>
                      {order.status === 'SUBMITTED' ? (
                        <>
                          <Button 
                            variant="contained" 
                            color="success" 
                            startIcon={<CheckCircle />} 
                            onClick={() => setOpenComplete(true)}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Mark Completed
                          </Button>
                          <Button 
                            variant="outlined" 
                            color="warning" 
                            startIcon={<Undo />} 
                            onClick={() => setOpenReturn(true)}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Return for Changes
                          </Button>
                          <Button 
                            variant="outlined" 
                            color="error" 
                            startIcon={<Cancel />} 
                            onClick={() => setOpenReject(true)}
                            disabled={actionLoading}
                            fullWidth
                          >
                            Reject Request
                          </Button>
                        </>
                      ) : (
                        <Typography variant="body2" color="text.secondary" align="center">
                          No actions available for status: <b>{order.status}</b>.
                        </Typography>
                      )}
                    </>
                  )}

                  {/* Neither creator nor purchaser */}
                  {!isCreator && !isPurchaser && (
                    <Typography variant="body2" color="text.secondary" align="center">
                      Only creators and purchasers can operate on requests.
                    </Typography>
                  )}
                </Stack>
              </CardContent>
            </Card>

            {/* Timeline History Card */}
            <Card>
              <CardContent sx={{ p: 3 }}>
                <Stack direction="row" alignItems="center" spacing={1} sx={{ mb: 3 }}>
                  <History />
                  <Typography variant="h6" fontWeight="bold">
                    Activity History
                  </Typography>
                </Stack>
                
                <Box sx={{ pl: 1 }}>
                  {order.statusHistory && order.statusHistory.length > 0 ? (
                    order.statusHistory.map((history, idx) => (
                      <Box 
                        key={history.id} 
                        sx={{ 
                          borderLeft: idx < order.statusHistory.length - 1 ? '2px solid' : 'none', 
                          borderColor: 'divider', 
                          pb: idx < order.statusHistory.length - 1 ? 3 : 0,
                          pl: 2,
                          position: 'relative'
                        }}
                      >
                        {/* Dot indicator */}
                        <Box 
                          sx={{ 
                            position: 'absolute', 
                            left: -6, 
                            top: 4, 
                            width: 10, 
                            height: 10, 
                            borderRadius: '50%', 
                            bgcolor: 'primary.main' 
                          }} 
                        />
                        <Typography variant="subtitle2" fontWeight="bold" sx={{ lineHeight: 1.2 }}>
                          {statusLabels[history.toStatus] || history.toStatus}
                        </Typography>
                        <Typography variant="caption" color="text.secondary" display="block">
                          By {history.changedByUsername} • {new Date(history.createdAt).toLocaleString()}
                        </Typography>
                        {history.reason && (
                          <Typography 
                            variant="body2" 
                            sx={{ 
                              mt: 0.5, 
                              p: 1, 
                              bgcolor: 'background.default', 
                              borderRadius: 1,
                              borderLeft: '3px solid',
                              borderColor: 'text.secondary',
                              fontSize: '0.85rem'
                            }}
                          >
                            {history.reason}
                          </Typography>
                        )}
                      </Box>
                    ))
                  ) : (
                    <Typography variant="body2" color="text.secondary">No history log available.</Typography>
                  )}
                </Box>
              </CardContent>
            </Card>
          </Stack>
        </Grid>
      </Grid>

      {/* creator: DELETE DRAFT DIALOG */}
      <Dialog open={openDelete} onClose={() => setOpenDelete(false)}>
        <DialogTitle>Delete Request Draft?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Are you sure you want to permanently delete this request draft? This action cannot be undone.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDelete(false)} disabled={actionLoading}>Cancel</Button>
          <Button onClick={handleCreatorDelete} color="error" variant="contained" disabled={actionLoading}>Delete</Button>
        </DialogActions>
      </Dialog>

      {/* purchaser: MARK COMPLETED DIALOG */}
      <Dialog open={openComplete} onClose={() => setOpenComplete(false)}>
        <DialogTitle>Complete Request</DialogTitle>
        <DialogContent>
          <DialogContentText sx={{ mb: 2 }}>
            To complete this order request, please input the offline transaction / reference number for the procurement.
          </DialogContentText>
          <TextField
            label="Transaction Reference"
            placeholder="e.g. TXN-1004928"
            fullWidth
            required
            autoFocus
            value={txnRef}
            onChange={(e) => setTxnRef(e.target.value)}
            disabled={actionLoading}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenComplete(false)} disabled={actionLoading}>Cancel</Button>
          <Button 
            onClick={handlePurchaserComplete} 
            color="success" 
            variant="contained" 
            disabled={actionLoading || !txnRef.trim()}
          >
            Mark Completed
          </Button>
        </DialogActions>
      </Dialog>

      {/* purchaser: REJECT DIALOG */}
      <Dialog open={openReject} onClose={() => setOpenReject(false)}>
        <DialogTitle>Reject Procurement Request</DialogTitle>
        <DialogContent>
          <DialogContentText sx={{ mb: 2 }}>
            Provide a reason or reject note for locking and terminating this request.
          </DialogContentText>
          <TextField
            label="Rejection Reason"
            placeholder="e.g., Budget exceeded for current quarter"
            fullWidth
            required
            autoFocus
            multiline
            rows={2}
            value={rejectionReason}
            onChange={(e) => setRejectionReason(e.target.value)}
            disabled={actionLoading}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenReject(false)} disabled={actionLoading}>Cancel</Button>
          <Button 
            onClick={handlePurchaserReject} 
            color="error" 
            variant="contained" 
            disabled={actionLoading || !rejectionReason.trim()}
          >
            Reject Order
          </Button>
        </DialogActions>
      </Dialog>

      {/* purchaser: RETURN FOR CHANGES DIALOG */}
      <Dialog open={openReturn} onClose={() => setOpenReturn(false)}>
        <DialogTitle>Return for Revisions</DialogTitle>
        <DialogContent>
          <DialogContentText sx={{ mb: 2 }}>
            Provide comments indicating what details the creator needs to amend before this request can be processed.
          </DialogContentText>
          <TextField
            label="Revision Instructions"
            placeholder="e.g. Please change quantity of paper rims to 5 due to stock limits"
            fullWidth
            required
            autoFocus
            multiline
            rows={2}
            value={returnReason}
            onChange={(e) => setReturnReason(e.target.value)}
            disabled={actionLoading}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenReturn(false)} disabled={actionLoading}>Cancel</Button>
          <Button 
            onClick={handlePurchaserReturn} 
            color="warning" 
            variant="contained" 
            disabled={actionLoading || !returnReason.trim()}
          >
            Return Request
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default OrderDetailPage;
