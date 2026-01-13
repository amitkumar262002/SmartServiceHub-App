import React from 'react';
import {
    Typography,
    Box,
    Paper,
    Grid,
    Chip,
    Stack,
    Button,
    Card,
    CardContent,
    useTheme,
    Avatar,
    IconButton,
    Tooltip,
    CircularProgress
} from '@mui/material';
import {
    Download,
    AccountBalance,
    Timeline,
    PendingActions,
    Payment as PayoutIcon
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip as RechartsTooltip, ResponsiveContainer } from 'recharts';
import { useGetPayoutsQuery, useGetPaymentStatsQuery, useProcessPayoutMutation, Payout } from '../store/api/paymentApi';

const Payments: React.FC = () => {
    const theme = useTheme();
    const { data: payouts, isLoading: listLoading } = useGetPayoutsQuery();
    const { data: stats, isLoading: statsLoading } = useGetPaymentStatsQuery();
    const [processPayout, { isLoading: isProcessing }] = useProcessPayoutMutation();

    const handleProcessPayout = async (id: number) => {
        try {
            await processPayout(id).unwrap();
        } catch (err) {
            console.error(err);
        }
    };

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'ID', width: 70 },
        { field: 'provider', headerName: 'Provider', width: 200 },
        { field: 'totalEarnings', headerName: 'Total Earnings', width: 150, renderCell: (p: GridRenderCellParams) => `$${p.value}` },
        { field: 'commission', headerName: 'Commission', width: 130, renderCell: (p: GridRenderCellParams) => `$${p.value}` },
        { field: 'netPayout', headerName: 'Net Payout', width: 130, renderCell: (p: GridRenderCellParams) => `$${p.value}` },
        {
            field: 'status', headerName: 'Status', width: 120, renderCell: (params: GridRenderCellParams) => (
                <Chip label={params.value} color={params.value === 'paid' ? 'success' : 'warning'} size="small" />
            )
        },
        { field: 'transactionId', headerName: 'TX ID', width: 180, renderCell: (p: GridRenderCellParams) => p.value || '-' },
        {
            field: 'actions', headerName: 'Actions', width: 120, renderCell: (params: GridRenderCellParams) => (
                params.row.status === 'pending' && (
                    <Tooltip title="Process Razorpay Payout">
                        <IconButton color="secondary" onClick={() => handleProcessPayout(params.row.id)} disabled={isProcessing}>
                            <PayoutIcon />
                        </IconButton>
                    </Tooltip>
                )
            )
        }
    ];

    const chartData = [
        { name: 'Mon', commission: 400 },
        { name: 'Tue', commission: 300 },
        { name: 'Wed', commission: 600 },
        { name: 'Thu', commission: 800 },
        { name: 'Fri', commission: 500 },
        { name: 'Sat', commission: 900 },
        { name: 'Sun', commission: 700 },
    ];

    return (
        <Box>
            <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 4 }}>
                <Typography variant="h4" fontWeight="bold">Payments & Commission</Typography>
                <Button variant="outlined" startIcon={<Download />}>Export CSV</Button>
            </Stack>

            {statsLoading ? <CircularProgress /> : (
                <Grid container spacing={3} sx={{ mb: 4 }}>
                    <Grid item xs={12} md={4}>
                        <Card sx={{ borderRadius: 3 }}>
                            <CardContent>
                                <Stack direction="row" spacing={2} alignItems="center">
                                    <Avatar sx={{ bgcolor: 'success.light', color: 'success.main' }}><AccountBalance /></Avatar>
                                    <Box>
                                        <Typography variant="caption" color="text.secondary">Total Commission</Typography>
                                        <Typography variant="h5" fontWeight="bold">${stats?.totalCommission || 0}</Typography>
                                    </Box>
                                </Stack>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid item xs={12} md={4}>
                        <Card sx={{ borderRadius: 3 }}>
                            <CardContent>
                                <Stack direction="row" spacing={2} alignItems="center">
                                    <Avatar sx={{ bgcolor: 'warning.light', color: 'warning.main' }}><PendingActions /></Avatar>
                                    <Box>
                                        <Typography variant="caption" color="text.secondary">Pending Payouts</Typography>
                                        <Typography variant="h5" fontWeight="bold">${stats?.pendingPayouts || 0}</Typography>
                                    </Box>
                                </Stack>
                            </CardContent>
                        </Card>
                    </Grid>
                    <Grid item xs={12} md={4}>
                        <Card sx={{ borderRadius: 3 }}>
                            <CardContent>
                                <Stack direction="row" spacing={2} alignItems="center">
                                    <Avatar sx={{ bgcolor: 'info.light', color: 'info.main' }}><Timeline /></Avatar>
                                    <Box>
                                        <Typography variant="caption" color="text.secondary">Processed (MTD)</Typography>
                                        <Typography variant="h5" fontWeight="bold">${stats?.processedPayouts || 0}</Typography>
                                    </Box>
                                </Stack>
                            </CardContent>
                        </Card>
                    </Grid>
                </Grid>
            )}

            <Grid container spacing={3}>
                <Grid item xs={12} md={8}>
                    <Paper sx={{ height: 500, width: '100%', borderRadius: 3, overflow: 'hidden' }}>
                        <DataGrid
                            rows={payouts || []}
                            columns={columns}
                            loading={listLoading}
                            pageSizeOptions={[10]}
                            initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
                            sx={{ border: 'none' }}
                        />
                    </Paper>
                </Grid>
                <Grid item xs={12} md={4}>
                    <Paper sx={{ p: 3, borderRadius: 3, height: 500 }}>
                        <Typography variant="h6" fontWeight="bold" gutterBottom>Commission Trend</Typography>
                        <ResponsiveContainer width="100%" height="90%">
                            <AreaChart data={chartData}>
                                <CartesianGrid strokeDasharray="3 3" vertical={false} />
                                <XAxis dataKey="name" />
                                <YAxis />
                                <RechartsTooltip />
                                <Area type="monotone" dataKey="commission" stroke={theme.palette.primary.main} fill={theme.palette.primary.light} fillOpacity={0.3} />
                            </AreaChart>
                        </ResponsiveContainer>
                    </Paper>
                </Grid>
            </Grid>
        </Box>
    );
};

export default Payments;
