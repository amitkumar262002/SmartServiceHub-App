import React, { useState } from 'react';
import {
    Typography,
    Box,
    Paper,
    IconButton,
    Chip,
    Tooltip,
    Stack,
    Rating,
    Button,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField
} from '@mui/material';
import {
    CheckCircle,
    Cancel,
    Block,
    Warning
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import {
    useGetProvidersQuery,
    useApproveProviderMutation,
    useRejectProviderMutation,
    useSuspendProviderMutation,
    Provider
} from '../store/api/providerApi';

const Providers: React.FC = () => {
    const [rejectId, setRejectId] = useState<number | null>(null);
    const [reason, setReason] = useState('');

    const { data: providers, isLoading } = useGetProvidersQuery();
    const [approve] = useApproveProviderMutation();
    const [reject] = useRejectProviderMutation();
    const [suspend] = useSuspendProviderMutation();

    const handleReject = async () => {
        if (rejectId) {
            await reject({ id: rejectId, reason }).unwrap();
            setRejectId(null);
            setReason('');
        }
    };

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'ID', width: 70 },
        { field: 'name', headerName: 'Provider Name', width: 200 },
        {
            field: 'rating', headerName: 'Rating', width: 140, renderCell: (p: GridRenderCellParams) => (
                <Rating value={p.value} readOnly size="small" precision={0.5} />
            )
        },
        {
            field: 'status', headerName: 'Status', width: 130, renderCell: (params: GridRenderCellParams) => (
                <Chip
                    label={params.value}
                    color={params.value === 'verified' ? 'success' : params.value === 'pending' ? 'warning' : 'error'}
                    size="small"
                />
            )
        },
        {
            field: 'risk', headerName: 'Risk Level', width: 120, renderCell: (params: GridRenderCellParams) => (
                <Chip
                    label={params.value || 'Low'}
                    color={params.value === 'High' ? 'error' : 'success'}
                    size="small"
                    icon={params.value === 'High' ? <Warning /> : undefined}
                />
            )
        },
        {
            field: 'actions',
            headerName: 'Actions',
            width: 200,
            renderCell: (params: GridRenderCellParams) => (
                <Stack direction="row" spacing={1}>
                    {params.row.status === 'pending' && (
                        <>
                            <Tooltip title="Approve">
                                <IconButton size="small" color="success" onClick={() => approve(params.row.id)}>
                                    <CheckCircle fontSize="small" />
                                </IconButton>
                            </Tooltip>
                            <Tooltip title="Reject">
                                <IconButton size="small" color="error" onClick={() => setRejectId(params.row.id)}>
                                    <Cancel fontSize="small" />
                                </IconButton>
                            </Tooltip>
                        </>
                    )}
                    {params.row.status === 'verified' && (
                        <Tooltip title="Suspend">
                            <IconButton size="small" color="warning" onClick={() => suspend(params.row.id)}>
                                <Block fontSize="small" />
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
                Provider Management
            </Typography>

            <Paper sx={{ height: 600, width: '100%', borderRadius: 3, overflow: 'hidden' }}>
                <DataGrid
                    rows={providers || []}
                    columns={columns}
                    loading={isLoading}
                    pageSizeOptions={[10, 25]}
                    initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
                    disableRowSelectionOnClick
                    sx={{ border: 'none' }}
                />
            </Paper>

            <Dialog open={!!rejectId} onClose={() => setRejectId(null)}>
                <DialogTitle>Reject Provider Application</DialogTitle>
                <DialogContent>
                    <Typography variant="body2" sx={{ mb: 2 }}>Please provide a reason for rejection.</Typography>
                    <TextField
                        fullWidth
                        multiline
                        rows={3}
                        label="Reason"
                        value={reason}
                        onChange={(e) => setReason(e.target.value)}
                    />
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setRejectId(null)}>Cancel</Button>
                    <Button onClick={handleReject} color="error" variant="contained">Confirm Rejection</Button>
                </DialogActions>
            </Dialog>
        </Box>
    );
};

export default Providers;
