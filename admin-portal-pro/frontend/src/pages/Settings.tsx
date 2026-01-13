import React, { useState, useEffect, ChangeEvent } from 'react';
import {
    Typography,
    Box,
    Paper,
    Tabs,
    Tab,
    TextField,
    Button,
    Stack,
    Alert,
    List,
    ListItem,
    ListItemText,
    ListItemIcon,
    Divider,
    Snackbar,
    Grid
} from '@mui/material';
import {
    Settings as SettingsIcon,
    Category as CategoryIcon,
    Gavel,
    Save,
    Add,
    Payment
} from '@mui/icons-material';
import { useGetConfigQuery, useUpdateConfigMutation, useGetCategoriesQuery, useAddCategoryMutation, AppConfig, Category } from '../store/api/settingsApi';

interface TabPanelProps {
    children?: React.ReactNode;
    index: number;
    value: number;
}

function TabPanel(props: TabPanelProps) {
    const { children, value, index, ...other } = props;
    return (
        <div hidden={value !== index} {...other}>
            {value === index && <Box sx={{ p: 3 }}>{children}</Box>}
        </div>
    );
}

const Settings: React.FC = () => {
    const [tabValue, setTabValue] = useState(0);
    const [configForm, setConfigForm] = useState<Partial<AppConfig>>({});
    const [showSuccess, setShowSuccess] = useState(false);

    const { data: config } = useGetConfigQuery();
    const [updateConfig, { isLoading: isUpdating }] = useUpdateConfigMutation();
    const { data: categories } = useGetCategoriesQuery();

    useEffect(() => {
        if (config) setConfigForm(config);
    }, [config]);

    const handleConfigSave = async () => {
        try {
            await updateConfig(configForm).unwrap();
            setShowSuccess(true);
        } catch (err) {
            console.error(err);
        }
    };

    const handleInputChange = (field: keyof AppConfig) => (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const value = e.target.type === 'number' ? Number(e.target.value) : e.target.value;
        setConfigForm({ ...configForm, [field]: value });
    };

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>Settings Panel</Typography>

            <Paper sx={{ borderRadius: 3, overflow: 'hidden' }}>
                <Tabs
                    value={tabValue}
                    onChange={(_: React.SyntheticEvent, v: number) => setTabValue(v)}
                    sx={{ borderBottom: 1, borderColor: 'divider' }}
                >
                    <Tab icon={<SettingsIcon />} label="General" iconPosition="start" />
                    <Tab icon={<Payment />} label="Razorpay" iconPosition="start" />
                    <Tab icon={<CategoryIcon />} label="Categories" iconPosition="start" />
                    <Tab icon={<Gavel />} label="Legal" iconPosition="start" />
                </Tabs>

                {/* General Settings */}
                <TabPanel value={tabValue} index={0}>
                    <Stack spacing={3} sx={{ maxWidth: 600 }}>
                        <TextField
                            label="App Name"
                            value={configForm.app_name || ''}
                            onChange={handleInputChange('app_name')}
                        />
                        <TextField
                            label="Commission Percentage (%)"
                            type="number"
                            value={configForm.commission_percentage || ''}
                            onChange={handleInputChange('commission_percentage')}
                        />
                        <TextField
                            label="Support Email"
                            value={configForm.support_email || ''}
                            onChange={handleInputChange('support_email')}
                        />
                        <Button
                            variant="contained"
                            startIcon={<Save />}
                            onClick={handleConfigSave}
                            disabled={isUpdating}
                        >
                            Save General Settings
                        </Button>
                    </Stack>
                </TabPanel>

                {/* Razorpay Settings */}
                <TabPanel value={tabValue} index={1}>
                    <Stack spacing={3} sx={{ maxWidth: 600 }}>
                        <Alert severity="info">Configure your Razorpay API keys for payment processing and automated payouts.</Alert>
                        <TextField
                            label="Razorpay Key ID"
                            value={configForm.razorpay_key_id || ''}
                            onChange={handleInputChange('razorpay_key_id')}
                        />
                        <TextField
                            label="Razorpay Key Secret"
                            type="password"
                            value={configForm.razorpay_key_secret || ''}
                            onChange={handleInputChange('razorpay_key_secret')}
                        />
                        <Button
                            variant="contained"
                            startIcon={<Save />}
                            onClick={handleConfigSave}
                            color="secondary"
                            disabled={isUpdating}
                        >
                            Update Razorpay Keys
                        </Button>
                    </Stack>
                </TabPanel>

                {/* Categories */}
                <TabPanel value={tabValue} index={2}>
                    <Stack spacing={3}>
                        <Box>
                            <Typography variant="h6" gutterBottom>Service Categories</Typography>
                            <Grid container spacing={2}>
                                {categories?.map((cat: Category) => (
                                    <Grid item xs={12} sm={6} md={4} key={cat.id}>
                                        <Paper variant="outlined" sx={{ p: 2, display: 'flex', alignItems: 'center', gap: 2 }}>
                                            <CategoryIcon color="primary" />
                                            <Typography variant="body1" fontWeight="bold">{cat.name}</Typography>
                                        </Paper>
                                    </Grid>
                                ))}
                            </Grid>
                            <Button variant="outlined" startIcon={<Add />} sx={{ mt: 3 }}>Add New Category</Button>
                        </Box>
                    </Stack>
                </TabPanel>

                {/* Legal */}
                <TabPanel value={tabValue} index={3}>
                    <Stack spacing={4}>
                        <Box>
                            <Typography variant="h6" gutterBottom>Terms of Service</Typography>
                            <TextField
                                fullWidth
                                multiline
                                rows={8}
                                value={configForm.terms || ''}
                                onChange={handleInputChange('terms')}
                            />
                        </Box>
                        <Box>
                            <Typography variant="h6" gutterBottom>Privacy Policy</Typography>
                            <TextField
                                fullWidth
                                multiline
                                rows={8}
                                value={configForm.privacy || ''}
                                onChange={handleInputChange('privacy')}
                            />
                        </Box>
                        <Button variant="contained" startIcon={<Save />} onClick={handleConfigSave}>Save Legal Content</Button>
                    </Stack>
                </TabPanel>
            </Paper>

            <Snackbar open={showSuccess} autoHideDuration={3000} onClose={() => setShowSuccess(false)}>
                <Alert severity="success" sx={{ width: '100%' }}>Settings updated successfully!</Alert>
            </Snackbar>
        </Box>
    );
};

export default Settings;
