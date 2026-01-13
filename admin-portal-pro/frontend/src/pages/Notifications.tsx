import React, { useState } from 'react';
import {
    Typography,
    Box,
    Paper,
    Grid,
    TextField,
    Button,
    Stack,
    MenuItem,
    Snackbar,
    Alert
} from '@mui/material';
import { Send, History } from '@mui/icons-material';
import { DataGrid, GridColDef, GridRenderCellParams } from '@mui/x-data-grid';
import { useGetNotificationsQuery, useSendNotificationMutation, NotificationHistory } from '../store/api/notificationApi';

const NotificationsPage: React.FC = () => {
    const [formData, setFormData] = useState({ title: '', body: '', target: 'all' });
    const [showSuccess, setShowSuccess] = useState(false);

    const { data: history, isLoading } = useGetNotificationsQuery();
    const [sendNotification, { isLoading: isSending }] = useSendNotificationMutation();

    const handleSend = async (e: React.FormEvent) => {
        e.preventDefault();
        try {
            await sendNotification(formData).unwrap();
            setShowSuccess(true);
            setFormData({ title: '', body: '', target: 'all' });
        } catch (err) {
            console.error(err);
        }
    };

    const columns: GridColDef[] = [
        { field: 'id', headerName: 'ID', width: 70 },
        { field: 'title', headerName: 'Title', width: 200 },
        { field: 'body', headerName: 'Message', width: 350 },
        {
            field: 'target', headerName: 'Target Audience', width: 130, renderCell: (p: GridRenderCellParams) => (
                String(p.value).toUpperCase()
            )
        },
        { field: 'sentAt', headerName: 'Sent At', width: 180 },
    ];

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>Notification Management</Typography>

            <Grid container spacing={4}>
                <Grid item xs={12} md={5}>
                    <Paper sx={{ p: 4, borderRadius: 3 }}>
                        <Typography variant="h6" gutterBottom color="primary">Send Push Notification</Typography>
                        <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
                            Compose and send real-time push notifications to your users' devices via Firebase.
                        </Typography>
                        <form onSubmit={handleSend}>
                            <Stack spacing={3}>
                                <TextField
                                    fullWidth
                                    label="Notification Title"
                                    required
                                    value={formData.title}
                                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                                />
                                <TextField
                                    fullWidth
                                    multiline
                                    rows={4}
                                    label="Message Body"
                                    required
                                    value={formData.body}
                                    onChange={(e) => setFormData({ ...formData, body: e.target.value })}
                                />
                                <TextField
                                    fullWidth
                                    select
                                    label="Target Audience"
                                    value={formData.target}
                                    onChange={(e) => setFormData({ ...formData, target: e.target.value })}
                                >
                                    <MenuItem value="all">All Users</MenuItem>
                                    <MenuItem value="customers">Customers Only</MenuItem>
                                    <MenuItem value="providers">Service Providers Only</MenuItem>
                                </TextField>
                                <Button
                                    type="submit"
                                    variant="contained"
                                    size="large"
                                    startIcon={<Send />}
                                    disabled={isSending}
                                >
                                    {isSending ? 'Sending...' : 'Send Notification'}
                                </Button>
                            </Stack>
                        </form>
                    </Paper>
                </Grid>

                <Grid item xs={12} md={7}>
                    <Paper sx={{ p: 0, borderRadius: 3, overflow: 'hidden', height: 600 }}>
                        <Box sx={{ p: 3, bgcolor: 'background.paper', borderBottom: 1, borderColor: 'divider', display: 'flex', alignItems: 'center', gap: 1 }}>
                            <History color="action" />
                            <Typography variant="h6">Notification History</Typography>
                        </Box>
                        <DataGrid
                            rows={history || []}
                            columns={columns}
                            loading={isLoading}
                            pageSizeOptions={[10, 20]}
                            initialState={{ pagination: { paginationModel: { pageSize: 10 } } }}
                            sx={{ border: 'none' }}
                        />
                    </Paper>
                </Grid>
            </Grid>

            <Snackbar open={showSuccess} autoHideDuration={4000} onClose={() => setShowSuccess(false)}>
                <Alert severity="success" sx={{ width: '100%', borderRadius: 2 }}>
                    Notification has been queued and sent successfully!
                </Alert>
            </Snackbar>
        </Box>
    );
};

export default NotificationsPage;
