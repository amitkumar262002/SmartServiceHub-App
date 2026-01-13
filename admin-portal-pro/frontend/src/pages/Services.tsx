import React from 'react';
import {
    Typography,
    Box,
    Paper,
    IconButton,
    Chip,
    Stack,
    Tooltip
} from '@mui/material';
import {
    CheckCircle,
    Cancel,
    Edit,
    Star,
    StarBorder
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import {
    useGetServicesQuery,
    useApproveServiceMutation,
    useRejectServiceMutation,
    useToggleFeaturedMutation,
    Service
} from '../store/api/serviceApi';

const Services: React.FC = () => {
    const { data: services, isLoading } = useGetServicesQuery();
    const [approveService] = useApproveServiceMutation();
    const [rejectService] = useRejectServiceMutation();
    const [toggleFeatured] = useToggleFeaturedMutation();

    const handleFeaturedToggle = async (id: number, current: boolean) => {
        await toggleFeatured({ id, isFeatured: !current });
    };

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'ID', width: 70 },
        { field: 'name', headerName: 'Service Name', width: 220 },
        { field: 'category', headerName: 'Category', width: 150 },
        { field: 'price', headerName: 'Base Price', width: 120, renderCell: (params: GridRenderCellParams) => `$${params.value}` },
        {
            field: 'status', headerName: 'Status', width: 130, renderCell: (params: GridRenderCellParams) => (
                <Chip
                    label={String(params.value)}
                    color={params.value === 'approved' ? 'success' : params.value === 'pending' ? 'warning' : 'error'}
                    size="small"
                />
            )
        },
        {
            field: 'isFeatured', headerName: 'Featured', width: 120, renderCell: (params: GridRenderCellParams) => (
                <IconButton onClick={() => handleFeaturedToggle(params.row.id as number, params.value as boolean)}>
                    {params.value ? <Star color="warning" /> : <StarBorder />}
                </IconButton>
            )
        },
        {
            field: 'actions',
            headerName: 'Actions',
            width: 200,
            renderCell: (params: GridRenderCellParams) => (
                <Stack direction="row" spacing={1}>
                    <Tooltip title="Edit">
                        <IconButton size="small"><Edit fontSize="small" /></IconButton>
                    </Tooltip>
                    {params.row.status === 'pending' && (
                        <>
                            <Tooltip title="Approve">
                                <IconButton size="small" color="success" onClick={() => approveService(params.row.id as number)}>
                                    <CheckCircle fontSize="small" />
                                </IconButton>
                            </Tooltip>
                            <Tooltip title="Reject">
                                <IconButton size="small" color="error" onClick={() => rejectService(params.row.id as number)}>
                                    <Cancel fontSize="small" />
                                </IconButton>
                            </Tooltip>
                        </>
                    )}
                </Stack>
            )
        }
    ];

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>
                Service Management
            </Typography>

            <Paper sx={{ height: 600, width: '100%', borderRadius: 3, overflow: 'hidden' }}>
                <DataGrid
                    rows={services || []}
                    columns={columns}
                    loading={isLoading}
                    pageSizeOptions={[10, 25]}
                    initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
                    disableRowSelectionOnClick
                    sx={{ border: 'none' }}
                />
            </Paper>
        </Box>
    );
};

export default Services;
