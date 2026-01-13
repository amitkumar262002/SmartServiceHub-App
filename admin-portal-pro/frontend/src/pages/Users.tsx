import React, { useState } from 'react';
import {
    Typography,
    Box,
    Paper,
    IconButton,
    Chip,
    Avatar,
    Tooltip,
    Stack,
    TextField,
    Drawer,
    Divider,
    List,
    ListItem,
    ListItemText
} from '@mui/material';
import {
    Block,
    CheckCircle,
    Delete,
    Visibility,
    Search
} from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import {
    useGetUsersQuery,
    useBlockUserMutation,
    useUnblockUserMutation,
    useDeleteUserMutation,
    User
} from '../store/api/userApi';

const Users: React.FC = () => {
    const [search, setSearch] = useState('');
    const [selectedUser, setSelectedUser] = useState<User | null>(null);
    const [isDrawerOpen, setIsDrawerOpen] = useState(false);

    const { data: users, isLoading } = useGetUsersQuery(search);
    const [blockUser] = useBlockUserMutation();
    const [unblockUser] = useUnblockUserMutation();
    const [deleteUser] = useDeleteUserMutation();

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'ID', width: 70 },
        {
            field: 'avatar', headerName: '', width: 60, renderCell: (params: GridRenderCellParams) => (
                <Avatar src={params.value} sx={{ width: 32, height: 32 }} />
            )
        },
        { field: 'name', headerName: 'Full Name', width: 200 },
        { field: 'email', headerName: 'Email Address', width: 220 },
        { field: 'role', headerName: 'Role', width: 120 },
        {
            field: 'status', headerName: 'Status', width: 120, renderCell: (params: GridRenderCellParams) => (
                <Chip
                    label={params.value}
                    color={params.value === 'active' ? 'success' : 'error'}
                    size="small"
                    variant="outlined"
                />
            )
        },
        {
            field: 'actions',
            headerName: 'Actions',
            width: 180,
            renderCell: (params: GridRenderCellParams) => (
                <Stack direction="row" spacing={1}>
                    <Tooltip title="View Details">
                        <IconButton size="small" onClick={() => { setSelectedUser(params.row); setIsDrawerOpen(true); }}>
                            <Visibility fontSize="small" />
                        </IconButton>
                    </Tooltip>
                    {params.row.status === 'active' ? (
                        <Tooltip title="Block User">
                            <IconButton size="small" color="warning" onClick={() => blockUser(params.row.id)}>
                                <Block fontSize="small" />
                            </IconButton>
                        </Tooltip>
                    ) : (
                        <Tooltip title="Unblock User">
                            <IconButton size="small" color="success" onClick={() => unblockUser(params.row.id)}>
                                <CheckCircle fontSize="small" />
                            </IconButton>
                        </Tooltip>
                    )}
                    <Tooltip title="Delete User">
                        <IconButton size="small" color="error" onClick={() => deleteUser(params.row.id)}>
                            <Delete fontSize="small" />
                        </IconButton>
                    </Tooltip>
                </Stack>
            )
        }
    ];

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>
                User Management
            </Typography>

            <Box sx={{ mb: 3, display: 'flex', gap: 2 }}>
                <TextField
                    placeholder="Search users..."
                    size="small"
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    InputProps={{
                        startAdornment: <Search sx={{ mr: 1, color: 'text.secondary' }} />
                    }}
                    sx={{ width: 300 }}
                />
            </Box>

            <Paper sx={{ height: 600, width: '100%', borderRadius: 3, overflow: 'hidden' }}>
                <DataGrid
                    rows={users || []}
                    columns={columns}
                    loading={isLoading}
                    pageSizeOptions={[10, 25, 50]}
                    initialState={{
                        pagination: { paginationModel: { pageSize: 10 } }
                    }}
                    disableRowSelectionOnClick
                    sx={{ border: 'none' }}
                />
            </Paper>

            <Drawer
                anchor="right"
                open={isDrawerOpen}
                onClose={() => setIsDrawerOpen(false)}
                PaperProps={{ sx: { width: 400, p: 3 } }}
            >
                {selectedUser && (
                    <Box>
                        <Typography variant="h5" fontWeight="bold" gutterBottom>User Details</Typography>
                        <Divider sx={{ my: 2 }} />
                        <Stack spacing={2} alignItems="center" sx={{ mb: 3 }}>
                            <Avatar src={selectedUser.avatar} sx={{ width: 100, height: 100 }} />
                            <Typography variant="h6">{selectedUser.name}</Typography>
                            <Chip label={selectedUser.role} color="primary" />
                        </Stack>
                        <List>
                            <ListItem>
                                <ListItemText primary="Email" secondary={selectedUser.email} />
                            </ListItem>
                            <ListItem>
                                <ListItemText primary="Status" secondary={selectedUser.status} />
                            </ListItem>
                            <ListItem>
                                <ListItemText primary="Joined At" secondary={selectedUser.joinedAt} />
                            </ListItem>
                        </List>
                    </Box>
                )}
            </Drawer>
        </Box>
    );
};

export default Users;
