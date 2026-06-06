import React, { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { 
  Box, Button, Card, CardContent, Divider, Grid, IconButton, 
  TextField, Typography, Alert, CircularProgress, Stack 
} from '@mui/material';
import { Add, Delete, Save, Send, ArrowBack } from '@mui/icons-material';
import { apiClient } from '../api/client';
import { OrderItem } from '../types/order.types';

const CreateOrderPage: React.FC = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const editId = searchParams.get('id');

  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [expiryDate, setExpiryDate] = useState('');
  const [items, setItems] = useState<OrderItem[]>([{ itemName: '', quantity: 1 }]);
  
  const [loading, setLoading] = useState(false);
  const [fetching, setFetching] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Fetch existing order details for editing
  useEffect(() => {
    if (editId) {
      const fetchOrder = async () => {
        setFetching(true);
        try {
          const res = await apiClient.get(`/orders/${editId}`);
          if (res.data.success) {
            const order = res.data.data;
            if (order.status !== 'DRAFT' && order.status !== 'RETURNED_FOR_CHANGES') {
              setError('Only draft or returned orders can be edited.');
              return;
            }
            setTitle(order.title);
            setDescription(order.description || '');
            // Format expiryDate to YYYY-MM-DD
            if (order.expiryDate) {
              setExpiryDate(order.expiryDate);
            }
            setItems(order.items.map((i: any) => ({ itemName: i.itemName, quantity: i.quantity })));
          }
        } catch (err: any) {
          setError(err.response?.data?.message || 'Failed to load order details.');
        } finally {
          setFetching(false);
        }
      };
      fetchOrder();
    } else {
      // Set default expiry date to 7 days from now
      const defaultDate = new Date();
      defaultDate.setDate(defaultDate.getDate() + 7);
      setExpiryDate(defaultDate.toISOString().split('T')[0]);
    }
  }, [editId]);

  const handleAddItem = () => {
    setItems([...items, { itemName: '', quantity: 1 }]);
  };

  const handleRemoveItem = (index: number) => {
    if (items.length === 1) return;
    const newItems = [...items];
    newItems.splice(index, 1);
    setItems(newItems);
  };

  const handleItemChange = (index: number, field: keyof OrderItem, value: any) => {
    const newItems = [...items];
    newItems[index] = {
      ...newItems[index],
      [field]: value
    };
    setItems(newItems);
  };

  const validateForm = () => {
    if (!title.trim()) return 'Title is required.';
    if (!expiryDate) return 'Expiry date is required.';
    
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const selectedDate = new Date(expiryDate);
    if (selectedDate < today) {
      return 'Expiry date cannot be in the past.';
    }

    if (items.length === 0) return 'At least one item must be added.';
    
    // Check for empty item names and quantity limits
    const itemNames = new Set<string>();
    for (let i = 0; i < items.length; i++) {
      const item = items[i];
      if (!item.itemName.trim()) {
        return `Item #${i + 1} name is required.`;
      }
      if (item.quantity < 1) {
        return `Item #${i + 1} quantity must be at least 1.`;
      }
      const lowerName = item.itemName.trim().toLowerCase();
      if (itemNames.has(lowerName)) {
        return `Duplicate item name found: "${item.itemName}". Each item name must be unique within the order.`;
      }
      itemNames.add(lowerName);
    }
    return '';
  };

  const handleSave = async (submitAfterSave: boolean) => {
    const validationError = validateForm();
    if (validationError) {
      setError(validationError);
      return;
    }

    setLoading(true);
    setError('');
    setSuccess('');

    const payload = {
      title: title.trim(),
      description: description.trim(),
      expiryDate,
      items: items.map(item => ({
        itemName: item.itemName.trim(),
        quantity: Number(item.quantity)
      }))
    };

    try {
      let orderId = editId;
      if (editId) {
        // Update Order
        const res = await apiClient.put(`/orders/${editId}`, payload);
        if (res.data.success) {
          setSuccess('Draft order updated successfully!');
        }
      } else {
        // Create Order
        const res = await apiClient.post('/orders', payload);
        if (res.data.success) {
          orderId = res.data.data.id;
          setSuccess('Draft order created successfully!');
        }
      }

      if (submitAfterSave && orderId) {
        // Submit Order
        const resSubmit = await apiClient.post(`/orders/${orderId}/submit`);
        if (resSubmit.data.success) {
          setSuccess('Order saved and submitted successfully!');
          setTimeout(() => navigate(`/orders/${orderId}`), 1500);
          return;
        }
      }

      // Redirect back to list on normal save
      setTimeout(() => navigate('/orders'), 1500);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to save order. Make sure there are no duplicate items across submitted orders.');
    } finally {
      setLoading(false);
    }
  };

  if (fetching) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box sx={{ maxWidth: 800, mx: 'auto', p: { xs: 1, sm: 2 } }}>
      <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 4 }}>
        <IconButton onClick={() => navigate(-1)} color="inherit">
          <ArrowBack />
        </IconButton>
        <Typography variant="h4" fontWeight="bold">
          {editId ? 'Edit Draft Order' : 'Create New Request'}
        </Typography>
      </Stack>

      {error && <Alert severity="error" sx={{ mb: 3 }} onClose={() => setError('')}>{error}</Alert>}
      {success && <Alert severity="success" sx={{ mb: 3 }}>{success}</Alert>}

      <Card>
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={3}>
            <TextField
              label="Request Title"
              placeholder="e.g. Office Stationery Supplies Q3"
              fullWidth
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              disabled={loading}
              required
            />
            
            <TextField
              label="Description / Purpose"
              placeholder="Provide context for this request (optional)"
              multiline
              rows={3}
              fullWidth
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              disabled={loading}
            />

            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="Expiry Date"
                  type="date"
                  fullWidth
                  InputLabelProps={{ shrink: true }}
                  value={expiryDate}
                  onChange={(e) => setExpiryDate(e.target.value)}
                  disabled={loading}
                  required
                />
              </Grid>
            </Grid>

            <Divider sx={{ my: 2 }} />

            <Box>
              <Typography variant="h6" fontWeight="bold" sx={{ mb: 2 }}>
                Requested Items
              </Typography>
              
              {items.map((item, idx) => (
                <Grid container spacing={2} alignItems="center" key={idx} sx={{ mb: 2 }}>
                  <Grid item xs={8} sm={9}>
                    <TextField
                      label="Item Name"
                      placeholder="e.g., A4 Paper Rim, Ballpoint Pens (Blue)"
                      fullWidth
                      value={item.itemName}
                      onChange={(e) => handleItemChange(idx, 'itemName', e.target.value)}
                      disabled={loading}
                      required
                    />
                  </Grid>
                  <Grid item xs={3} sm={2}>
                    <TextField
                      label="Qty"
                      type="number"
                      fullWidth
                      value={item.quantity}
                      onChange={(e) => handleItemChange(idx, 'quantity', Math.max(1, parseInt(e.target.value) || 1))}
                      disabled={loading}
                      required
                      inputProps={{ min: 1 }}
                    />
                  </Grid>
                  <Grid item xs={1} sx={{ textAlign: 'center' }}>
                    <IconButton 
                      onClick={() => handleRemoveItem(idx)} 
                      color="error" 
                      disabled={items.length === 1 || loading}
                    >
                      <Delete />
                    </IconButton>
                  </Grid>
                </Grid>
              ))}

              <Button 
                startIcon={<Add />} 
                onClick={handleAddItem}
                variant="outlined"
                sx={{ mt: 1 }}
                disabled={loading}
              >
                Add Item
              </Button>
            </Box>

            <Divider sx={{ my: 2 }} />

            <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} justifyContent="flex-end">
              <Button
                variant="outlined"
                startIcon={<Save />}
                onClick={() => handleSave(false)}
                disabled={loading}
              >
                Save as Draft
              </Button>
              <Button
                variant="contained"
                color="primary"
                startIcon={<Send />}
                onClick={() => handleSave(true)}
                disabled={loading}
              >
                Submit to Purchaser
              </Button>
            </Stack>
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
};

export default CreateOrderPage;
