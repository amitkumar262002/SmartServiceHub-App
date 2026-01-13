import React, { useState } from 'react';
import {
    Typography,
    Box,
    Paper,
    IconButton,
    Chip,
    Stack,
    Tooltip,
    Drawer,
    Divider,
    Stepper,
    Step,
    StepLabel,
    Button,
    Grid
} from '@mui/material';
import {
    Visibility,
    Cancel as CancelIcon,
    PersonAdd,
    History
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import {
    useGetOrdersQuery,
    useCancelOrderMutation,
    Order
} from '../store/api/orderApi';

const Orders: React.FC = () => {
    const [selectedOrder, setSelectedOrder] = useState<Order | null>(null);
    const [isDrawerOpen, setIsDrawerOpen] = useState(false);

    const { data: orders, isLoading } = useGetOrdersQuery();
    const [cancelOrder] = useCancelOrderMutation();

    const getStatusColor = (status: string) => {
        switch (status) {
            case 'completed': return 'success';
            case 'ongoing': return 'info';
            case 'pending': return 'warning';
            case 'cancelled': return 'error';
            default: return 'default';
        }
    };

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'Order ID', width: 130 },
        { field: 'customer', headerName: 'Customer', width: 150 },
        { field: 'service', headerName: 'Service', width: 180 },
        { field: 'provider', headerName: 'Provider', width: 180 },
        { field: 'amount', headerName: 'Amount', width: 100, renderCell: (params: GridRenderCellParams) => `$${params.value}` },
        {
            field: 'status', headerName: 'Status', width: 120, renderCell: (params: GridRenderCellParams) => (
                <Chip label={String(params.value)} color={getStatusColor(String(params.value)) as any} size="small" />
            )
        },
        { field: 'createdAt', headerName: 'Date', width: 150 },
        {
            field: 'actions',
            headerName: 'Actions',
            width: 150,
            renderCell: (params: GridRenderCellParams) => (
                <Stack direction="row" spacing={1}>
                    <Tooltip title="View Details">
                        <IconButton size="small" onClick={() => { setSelectedOrder(params.row as Order); setIsDrawerOpen(true); }}>
                            <Visibility fontSize="small" />
                        </IconButton>
                    </Tooltip>
                    {params.row.status === 'pending' && (
                        <Tooltip title="Cancel Order">
                            <IconButton size="small" color="error" onClick={() => cancelOrder(params.row.id as string)}>
                                <CancelIcon fontSize="small" />
                            </IconButton>
                        </Tooltip>
                    )}
                </Stack>
            )
        }
    ];

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>
                Order Management
            </Typography>

            <Paper sx={{ height: 600, width: '100%', borderRadius: 3, overflow: 'hidden' }}>
                <DataGrid
                    rows={orders || []}
                    columns={columns}
                    loading={isLoading}
                    pageSizeOptions={[10, 25]}
                    initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
                    disableRowSelectionOnClick
                    sx={{ border: 'none' }}
                />
            </Paper>

            <Drawer
                anchor="right"
                open={isDrawerOpen}
                onClose={() => setIsDrawerOpen(false)}
                PaperProps={{ sx: { width: 500, p: 3 } }}
            >
                {selectedOrder && (
                    <Box>
                        <Typography variant="h5" fontWeight="bold" gutterBottom>
                            Order Details - {selectedOrder.id}
                        </Typography>
                        <Divider sx={{ my: 2 }} />

                        <Stack spacing={3}>
                            <Box>
                                <Typography variant="subtitle2" color="text.secondary">Order Status</Typography>
                                <Chip label={selectedOrder.status} color={getStatusColor(selectedOrder.status) as any} sx={{ mt: 1 }} />
                            </Box>

                            <Grid container spacing={2}>
                                <Grid item xs={6}>
                                    <Typography variant="subtitle2" color="text.secondary">Customer</Typography>
                                    <Typography variant="body1" fontWeight="medium">{selectedOrder.customer}</Typography>
                                </Grid>
                                <Grid item xs={6}>
                                    <Typography variant="subtitle2" color="text.secondary">Provider</Typography>
                                    <Typography variant="body1" fontWeight="medium">{selectedOrder.provider || 'Unassigned'}</Typography>
                                </Grid>
                            </Grid>

                            <Box>
                                <Typography variant="h6" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                    <History fontSize="small" color="primary" /> Order Timeline
                                </Typography>
                                <Stepper orientation="vertical" sx={{ mt: 2 }}>
                                    {selectedOrder.timeline.map((event, index) => (
                                        <Step active key={index}>
                                            <StepLabel
                                                optional={<Typography variant="caption">{event.time}</Typography>}
                                            >
                                                <Typography variant="body2" fontWeight="bold">{event.status.toUpperCase()}</Typography>
                                                <Typography variant="caption" color="text.secondary">{event.desc}</Typography>
                                            </StepLabel>
                                        </Step>
                                    ))}
                                </Stepper>
                            </Box>

                            {selectedOrder.status === 'pending' && (
                                <Button variant="contained" startIcon={<PersonAdd />} fullWidth>
                                    Manually Assign Provider
                                </Button>
                            )}
                        </Stack>
                    </Box>
                )}
            </Drawer>
        </Box>
    );
};

export default Orders;
