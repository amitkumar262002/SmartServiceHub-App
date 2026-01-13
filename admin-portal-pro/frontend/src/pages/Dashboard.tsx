import React, { useState, useEffect } from 'react';
import {
    Typography,
    Grid,
    Paper,
    Box,
    LinearProgress,
    Chip,
    useTheme,
    styled,
    keyframes,
    Card,
    CardContent,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Avatar,
    IconButton,
    Button,
    Select,
    MenuItem,
    FormControl,
    InputLabel,
    TextField,
    Stack,
    Tooltip,
    Badge,
    Divider
} from '@mui/material';
import {
    People,
    TrendingUp,
    TrendingDown,
    Storefront,
    ShoppingCart,
    AttachMoney,
    Speed,
    CheckCircle,
    Warning,
    Refresh,
    Visibility,
    Download,
    FilterList,
    CalendarToday,
    Analytics,
    ShowChart,
    PieChart,
    Assignment,
    LocalShipping,
    Payment,
    Timer,
    Security,
    Cloud,
    Memory,
    Storage
} from '@mui/icons-material';
import {
    BarChart,
    Bar,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip as RechartsTooltip,
    ResponsiveContainer,
    LineChart,
    Line,
    AreaChart,
    Area,
    PieChart as RechartsPieChart,
    Pie,
    Cell,
    RadialBarChart,
    RadialBar,
    Legend,
    ComposedChart
} from 'recharts';
import {
    useGetStatsQuery,
    useGetMonthlyOrdersQuery,
    useGetRevenueTrendsQuery
} from '../store/api/adminApi';

// Animations
const glow = keyframes`
    0%, 100% { box-shadow: 0 0 10px rgba(255, 215, 0, 0.3); }
    50% { box-shadow: 0 0 20px rgba(255, 215, 0, 0.6); }
`;

const pulse = keyframes`
    0%, 100% { opacity: 1; }
    50% { opacity: 0.6; }
`;

const slideIn = keyframes`
    from { transform: translateX(-20px); opacity: 0; }
    to { transform: translateX(0); opacity: 1; }
`;

// Styled Components
const CyberpunkCard = styled(Card)(({ theme }) => ({
    background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.9) 0%, rgba(20, 20, 30, 0.9) 100%)',
    backdropFilter: 'blur(10px)',
    border: '1px solid rgba(255, 215, 0, 0.2)',
    borderRadius: '16px',
    boxShadow: '0 8px 32px 0 rgba(0, 0, 0, 0.37)',
    transition: 'all 0.3s ease',
    position: 'relative',
    overflow: 'hidden',
    '&:hover': {
        borderColor: 'rgba(255, 215, 0, 0.5)',
        boxShadow: '0 8px 40px 0 rgba(255, 215, 0, 0.3)',
        transform: 'translateY(-4px)',
    },
    '&::before': {
        content: '""',
        position: 'absolute',
        top: 0,
        left: 0,
        right: 0,
        height: '2px',
        background: 'linear-gradient(90deg, transparent, #ffd700, transparent)',
    }
}));

const StatCard = styled(Box)(({ theme }) => ({
    background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.95) 0%, rgba(26, 26, 46, 0.95) 100%)',
    backdropFilter: 'blur(15px)',
    border: '1px solid rgba(16, 213, 194, 0.3)',
    borderRadius: '20px',
    padding: theme.spacing(3),
    position: 'relative',
    overflow: 'hidden',
    transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
    animation: `${slideIn} 0.6s ease-out`,
    '&:hover': {
        borderColor: 'rgba(16, 213, 194, 0.6)',
        transform: 'translateY(-6px) scale(1.02)',
        boxShadow: '0 12px 40px rgba(16, 213, 194, 0.25)',
    },
    '&::after': {
        content: '""',
        position: 'absolute',
        bottom: 0,
        left: 0,
        right: 0,
        height: '3px',
        background: 'linear-gradient(90deg, transparent, #10d5c2, transparent)',
        opacity: 0.5,
    }
}));

const GlowingText = styled(Typography)(({ color }: { color?: string }) => ({
    background: color || 'linear-gradient(135deg, #ffd700 0%, #ffed4e 100%)',
    WebkitBackgroundClip: 'text',
    WebkitTextFillColor: 'transparent',
    fontWeight: 'bold',
    textShadow: `0 0 20px ${color || 'rgba(255, 215, 0, 0.5)'}`,
}));

const SystemHealthBar = styled(Box)(({ status }: { status: number }) => ({
    height: '8px',
    borderRadius: '4px',
    background: 'rgba(255, 255, 255, 0.1)',
    overflow: 'hidden',
    position: 'relative',
    '& .fill': {
        height: '100%',
        width: `${status}%`,
        background: status >= 90
            ? 'linear-gradient(90deg, #00ff88, #10d5c2)'
            : status >= 70
                ? 'linear-gradient(90deg, #ffd700, #ffed4e)'
                : 'linear-gradient(90deg, #ff4444, #ff6b6b)',
        boxShadow: `0 0 10px ${status >= 90 ? '#00ff88' : status >= 70 ? '#ffd700' : '#ff4444'}`,
        transition: 'width 1s ease-out',
    }
}));

const ActivityLog = styled(TableRow)(({ theme }) => ({
    background: 'rgba(10, 10, 10, 0.5)',
    borderBottom: '1px solid rgba(255, 215, 0, 0.1)',
    transition: 'all 0.3s ease',
    '&:hover': {
        background: 'rgba(16, 213, 194, 0.05)',
        borderLeft: '3px solid #10d5c2',
    },
    '& td': {
        color: '#e0e0e0',
        borderBottom: 'none',
        padding: '12px 16px',
    }
}));

interface DashboardProps { }

const Dashboard: React.FC<DashboardProps> = () => {
    const theme = useTheme();
    const { data: stats, isLoading: statsLoading, refetch: refetchStats } = useGetStatsQuery();
    const { data: monthlyOrders } = useGetMonthlyOrdersQuery();
    const { data: revenueTrends } = useGetRevenueTrendsQuery();

    const [systemHealth, setSystemHealth] = useState([
        { name: 'Core Server 01', status: 96 },
        { name: 'DB Cluster Alpha', status: 88 },
        { name: 'Edge Gateway', status: 100 }
    ]);

    const [realtimeMetrics, setRealtimeMetrics] = useState<number[]>([]);

    // Simulate real-time data updates
    useEffect(() => {
        const interval = setInterval(() => {
            setRealtimeMetrics(prev => {
                const newMetrics = [...prev, Math.floor(Math.random() * 100) + 50];
                return newMetrics.slice(-14); // Keep last 14 data points
            });
        }, 2000);

        return () => clearInterval(interval);
    }, []);

    const performanceData = realtimeMetrics.length > 0
        ? realtimeMetrics.map((val, i) => ({ time: i, value: val }))
        : Array.from({ length: 14 }, (_, i) => ({
            time: i,
            value: Math.floor(Math.random() * 100) + 50
        }));

    const activityLogs = [
        { id: 1, time: '15:12:04', event: 'User Auth: NEXUS-9122 Authorized', status: 'SUCCESS' },
        { id: 2, time: '15:10:15', event: 'Order #442 deployed to Provider Stream', status: 'SECURE' },
        { id: 3, time: '15:08:55', event: 'System Scan: No anomalies detected', status: 'STABLE' },
        { id: 4, time: '15:05:32', event: 'Payment Gateway: Transaction #8821 verified', status: 'SUCCESS' },
        { id: 5, time: '15:02:18', event: 'Firebase Auth: Session renewed', status: 'OK' },
    ];

    const StatCardComponent = ({
        title,
        value,
        trend,
        icon,
        color,
        subtitle
    }: {
        title: string;
        value: number | string;
        trend: number;
        icon: React.ReactNode;
        color: string;
        subtitle?: string;
    }) => (
        <StatCard>
            <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2.5 }}>
                <Box sx={{ flex: 1 }}>
                    <Typography
                        variant="caption"
                        sx={{
                            color: 'rgba(255, 255, 255, 0.6)',
                            textTransform: 'uppercase',
                            letterSpacing: '1.5px',
                            fontSize: '11px',
                            fontWeight: 600,
                            display: 'block',
                            mb: 1.5
                        }}
                    >
                        {title}
                    </Typography>
                    <GlowingText variant="h3" sx={{ mt: 0, fontSize: '2.8rem', lineHeight: 1 }}>
                        {typeof value === 'number' ? value.toLocaleString() : value}
                    </GlowingText>
                    {subtitle && (
                        <Typography
                            variant="caption"
                            sx={{
                                color: 'rgba(255, 255, 255, 0.4)',
                                fontSize: '10px',
                                display: 'block',
                                mt: 0.5
                            }}
                        >
                            {subtitle}
                        </Typography>
                    )}
                </Box>
                <Avatar
                    sx={{
                        bgcolor: `${color}.dark`,
                        color: `${color}.light`,
                        width: 60,
                        height: 60,
                        boxShadow: `0 0 25px rgba(16, 213, 194, 0.5)`,
                        '& svg': { fontSize: 28 }
                    }}
                >
                    {icon}
                </Avatar>
            </Box>
            <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 2 }}>
                {(trend || 0) >= 0 ? (
                    <TrendingUp sx={{ color: '#00ff88', fontSize: 22 }} />
                ) : (
                    <TrendingDown sx={{ color: '#ff4444', fontSize: 22 }} />
                )}
                <Typography
                    variant="body2"
                    sx={{
                        color: (trend || 0) >= 0 ? '#00ff88' : '#ff4444',
                        fontWeight: 700,
                        fontSize: '15px'
                    }}
                >
                    {Math.abs(trend || 0)}%
                </Typography>
                <Typography
                    variant="caption"
                    sx={{
                        color: 'rgba(255, 255, 255, 0.4)',
                        fontSize: '12px'
                    }}
                >
                    vs last period
                </Typography>
            </Box>
        </StatCard>
    );

    // Chart Colors
    const COLORS = ['#ffd700', '#10d5c2', '#ff6b6b', '#00ff88', '#818cf8', '#f472b6'];

    // Sample data for advanced analytics
    const orderStatusData = [
        { name: 'Completed', value: 450, color: '#00ff88' },
        { name: 'In Progress', value: 156, color: '#ffd700' },
        { name: 'Pending', value: 89, color: '#818cf8' },
        { name: 'Cancelled', value: 23, color: '#ff6b6b' }
    ];

    const serviceCategoryData = [
        { category: 'Plumbing', orders: 145, revenue: 28400 },
        { category: 'Electrical', orders: 120, revenue: 24800 },
        { category: 'Cleaning', orders: 98, revenue: 15600 },
        { category: 'Carpentry', orders: 87, revenue: 19200 },
        { category: 'Painting', orders: 76, revenue: 17800 },
        { category: 'AC Repair', orders: 92, revenue: 22100 }
    ];

    const hourlyPerformance = Array.from({ length: 24 }, (_, i) => ({
        hour: `${i}:00`,
        orders: Math.floor(Math.random() * 50) + 10,
        revenue: Math.floor(Math.random() * 5000) + 1000
    }));

    const providerPerformance = [
        { name: 'Top Tier', value: 95, fill: '#00ff88' },
        { name: 'High', value: 78, fill: '#10d5c2' },
        { name: 'Medium', value: 56, fill: '#ffd700' },
        { name: 'Low', value: 34, fill: '#ff6b6b' }
    ];

    return (
        <Box sx={{ p: 0, maxWidth: '100%', overflow: 'hidden' }}>
            {/* Enhanced Header */}
            <Box sx={{
                display: 'flex',
                flexDirection: { xs: 'column', md: 'row' },
                justifyContent: 'space-between',
                alignItems: { xs: 'flex-start', md: 'center' },
                mb: 4,
                gap: 2
            }}>
                <Box sx={{ flex: 1 }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, mb: 1 }}>
                        <GlowingText variant="h3" sx={{ mb: 0 }}>
                            SYSTEM OVERVIEW
                        </GlowingText>
                    </Box>
                    <Box
                        sx={{
                            color: '#10d5c2',
                            letterSpacing: '1px',
                            display: 'flex',
                            alignItems: 'center',
                            gap: 1,
                            flexWrap: 'wrap',
                            fontSize: '14px'
                        }}
                    >
                        <Security sx={{ fontSize: 16 }} />
                        Enterprise Network Status:
                        <Chip
                            label="ONLINE"
                            size="small"
                            sx={{
                                bgcolor: 'rgba(0, 255, 136, 0.2)',
                                color: '#00ff88',
                                fontWeight: 'bold',
                                animation: `${pulse} 2s infinite`,
                                borderRadius: '6px',
                                fontSize: '11px'
                            }}
                        />
                        <Chip
                            label={`Last Updated: ${new Date().toLocaleTimeString()}`}
                            size="small"
                            sx={{
                                bgcolor: 'rgba(255, 215, 0, 0.1)',
                                color: '#ffd700',
                                fontSize: '10px'
                            }}
                        />
                    </Box>
                </Box>

                {/* Filter Controls */}
                <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ minWidth: { xs: '100%', md: 'auto' } }}>
                    <FormControl size="small" sx={{ minWidth: 140 }}>
                        <InputLabel sx={{ color: '#10d5c2' }}>Time Range</InputLabel>
                        <Select
                            defaultValue="7d"
                            label="Time Range"
                            sx={{
                                color: '#fff',
                                '.MuiOutlinedInput-notchedOutline': { borderColor: '#10d5c2' },
                                '&:hover .MuiOutlinedInput-notchedOutline': { borderColor: '#ffd700' },
                                '&.Mui-focused .MuiOutlinedInput-notchedOutline': { borderColor: '#ffd700' }
                            }}
                        >
                            <MenuItem value="24h">Last 24 Hours</MenuItem>
                            <MenuItem value="7d">Last 7 Days</MenuItem>
                            <MenuItem value="30d">Last 30 Days</MenuItem>
                            <MenuItem value="90d">Last 90 Days</MenuItem>
                            <MenuItem value="1y">Last Year</MenuItem>
                        </Select>
                    </FormControl>

                    <Button
                        startIcon={<FilterList />}
                        variant="outlined"
                        sx={{
                            color: '#10d5c2',
                            borderColor: '#10d5c2',
                            '&:hover': {
                                bgcolor: 'rgba(16, 213, 194, 0.1)',
                                borderColor: '#10d5c2'
                            }
                        }}
                    >
                        Filters
                    </Button>

                    <Button
                        startIcon={<Download />}
                        variant="outlined"
                        sx={{
                            color: '#ffd700',
                            borderColor: '#ffd700',
                            '&:hover': {
                                bgcolor: 'rgba(255, 215, 0, 0.1)',
                                borderColor: '#ffed4e'
                            }
                        }}
                    >
                        Export
                    </Button>

                    <Tooltip title="Refresh Data">
                        <IconButton
                            onClick={() => refetchStats()}
                            sx={{
                                color: '#ffd700',
                                border: '1px solid #ffd700',
                                '&:hover': {
                                    bgcolor: 'rgba(255, 215, 0, 0.1)',
                                }
                            }}
                        >
                            <Refresh />
                        </IconButton>
                    </Tooltip>
                </Stack>
            </Box>


            {/* Enhanced Stats Grid */}
            <Grid container spacing={3} sx={{ mb: 4 }}>
                <Grid item xs={12} sm={6} lg={3}>
                    <StatCardComponent
                        title="Total Users"
                        value={stats?.users.total || 12482}
                        trend={stats?.users.trend || 14}
                        icon={<People fontSize="large" />}
                        color="primary"
                        subtitle="Active customers"
                    />
                </Grid>
                <Grid item xs={12} sm={6} lg={3}>
                    <StatCardComponent
                        title="Active Providers"
                        value={stats?.providers.total || 842}
                        trend={stats?.providers.trend || 8}
                        icon={<Storefront fontSize="large" />}
                        color="secondary"
                        subtitle="Online & verified"
                    />
                </Grid>
                <Grid item xs={12} sm={6} lg={3}>
                    <StatCardComponent
                        title="Total Orders"
                        value={stats?.orders.total || 718}
                        trend={stats?.orders.trend || -3}
                        icon={<ShoppingCart fontSize="large" />}
                        color="warning"
                        subtitle="This month"
                    />
                </Grid>
                <Grid item xs={12} sm={6} lg={3}>
                    <CyberpunkCard sx={{ p: 3, borderColor: 'rgba(255, 215, 0, 0.4)', height: '100%' }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2.5 }}>
                            <Box sx={{ flex: 1 }}>
                                <Typography
                                    variant="caption"
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.6)',
                                        textTransform: 'uppercase',
                                        letterSpacing: '1.5px',
                                        fontSize: '11px',
                                        fontWeight: 600,
                                        display: 'block',
                                        mb: 1.5
                                    }}
                                >
                                    Monthly Revenue
                                </Typography>
                                <GlowingText variant="h3" sx={{ mt: 0, fontSize: '2.8rem', lineHeight: 1 }}>
                                    ${(84200).toLocaleString()}
                                </GlowingText>
                                <Typography
                                    variant="caption"
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.4)',
                                        fontSize: '10px',
                                        display: 'block',
                                        mt: 0.5
                                    }}
                                >
                                    Gross earnings
                                </Typography>
                            </Box>
                            <Avatar
                                sx={{
                                    bgcolor: 'rgba(255, 215, 0, 0.2)',
                                    color: '#ffd700',
                                    width: 60,
                                    height: 60,
                                    boxShadow: `0 0 25px rgba(255, 215, 0, 0.5)`,
                                    '& svg': { fontSize: 28 }
                                }}
                            >
                                <AttachMoney fontSize="large" />
                            </Avatar>
                        </Box>
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1, mt: 2 }}>
                            <TrendingUp sx={{ color: '#00ff88', fontSize: 22 }} />
                            <Typography sx={{ color: '#00ff88', fontWeight: 700, fontSize: '15px' }}>22%</Typography>
                            <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.4)', fontSize: '12px' }}>
                                vs last period
                            </Typography>
                        </Box>
                    </CyberpunkCard>
                </Grid>
            </Grid>

            {/* Secondary Metrics */}
            <Grid container spacing={3} sx={{ mb: 4 }}>
                <Grid item xs={12} sm={6} md={3}>
                    <Box
                        sx={{
                            p: 2.5,
                            background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.9), rgba(20, 20, 30, 0.9))',
                            border: '1px solid rgba(0, 255, 136, 0.3)',
                            borderRadius: '16px',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                borderColor: 'rgba(0, 255, 136, 0.6)',
                                transform: 'translateY(-2px)'
                            }
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 1.5 }}>
                            <Avatar sx={{ bgcolor: 'rgba(0, 255, 136, 0.2)', color: '#00ff88', width: 40, height: 40 }}>
                                <CheckCircle />
                            </Avatar>
                            <Box>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', fontSize: '10px' }}>
                                    Completion Rate
                                </Typography>
                                <Typography variant="h5" sx={{ color: '#00ff88', fontWeight: 700 }}>
                                    94.2%
                                </Typography>
                            </Box>
                        </Box>
                        <LinearProgress
                            variant="determinate"
                            value={94.2}
                            sx={{
                                height: 6,
                                borderRadius: 3,
                                bgcolor: 'rgba(0, 255, 136, 0.1)',
                                '& .MuiLinearProgress-bar': {
                                    bgcolor: '#00ff88',
                                    boxShadow: '0 0 10px #00ff88'
                                }
                            }}
                        />
                    </Box>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Box
                        sx={{
                            p: 2.5,
                            background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.9), rgba(20, 20, 30, 0.9))',
                            border: '1px solid rgba(129, 140, 248, 0.3)',
                            borderRadius: '16px',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                borderColor: 'rgba(129, 140, 248, 0.6)',
                                transform: 'translateY(-2px)'
                            }
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 1.5 }}>
                            <Avatar sx={{ bgcolor: 'rgba(129, 140, 248, 0.2)', color: '#818cf8', width: 40, height: 40 }}>
                                <Timer />
                            </Avatar>
                            <Box>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', fontSize: '10px' }}>
                                    Avg Response
                                </Typography>
                                <Typography variant="h5" sx={{ color: '#818cf8', fontWeight: 700 }}>
                                    12min
                                </Typography>
                            </Box>
                        </Box>
                        <LinearProgress
                            variant="determinate"
                            value={75}
                            sx={{
                                height: 6,
                                borderRadius: 3,
                                bgcolor: 'rgba(129, 140, 248, 0.1)',
                                '& .MuiLinearProgress-bar': {
                                    bgcolor: '#818cf8',
                                    boxShadow: '0 0 10px #818cf8'
                                }
                            }}
                        />
                    </Box>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Box
                        sx={{
                            p: 2.5,
                            background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.9), rgba(20, 20, 30, 0.9))',
                            border: '1px solid rgba(244, 114, 182, 0.3)',
                            borderRadius: '16px',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                borderColor: 'rgba(244, 114, 182, 0.6)',
                                transform: 'translateY(-2px)'
                            }
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 1.5 }}>
                            <Avatar sx={{ bgcolor: 'rgba(244, 114, 182, 0.2)', color: '#f472b6', width: 40, height: 40 }}>
                                <LocalShipping />
                            </Avatar>
                            <Box>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', fontSize: '10px' }}>
                                    In Progress
                                </Typography>
                                <Typography variant="h5" sx={{ color: '#f472b6', fontWeight: 700 }}>
                                    156
                                </Typography>
                            </Box>
                        </Box>
                        <LinearProgress
                            variant="determinate"
                            value={62}
                            sx={{
                                height: 6,
                                borderRadius: 3,
                                bgcolor: 'rgba(244, 114, 182, 0.1)',
                                '& .MuiLinearProgress-bar': {
                                    bgcolor: '#f472b6',
                                    boxShadow: '0 0 10px #f472b6'
                                }
                            }}
                        />
                    </Box>
                </Grid>

                <Grid item xs={12} sm={6} md={3}>
                    <Box
                        sx={{
                            p: 2.5,
                            background: 'linear-gradient(135deg, rgba(10, 10, 10, 0.9), rgba(20, 20, 30, 0.9))',
                            border: '1px solid rgba(16, 213, 194, 0.3)',
                            borderRadius: '16px',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                borderColor: 'rgba(16, 213, 194, 0.6)',
                                transform: 'translateY(-2px)'
                            }
                        }}
                    >
                        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 1.5 }}>
                            <Avatar sx={{ bgcolor: 'rgba(16, 213, 194, 0.2)', color: '#10d5c2', width: 40, height: 40 }}>
                                <Payment />
                            </Avatar>
                            <Box>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)', fontSize: '10px' }}>
                                    Avg Order Value
                                </Typography>
                                <Typography variant="h5" sx={{ color: '#10d5c2', fontWeight: 700 }}>
                                    $117
                                </Typography>
                            </Box>
                        </Box>
                        <LinearProgress
                            variant="determinate"
                            value={85}
                            sx={{
                                height: 6,
                                borderRadius: 3,
                                bgcolor: 'rgba(16, 213, 194, 0.1)',
                                '& .MuiLinearProgress-bar': {
                                    bgcolor: '#10d5c2',
                                    boxShadow: '0 0 10px #10d5c2'
                                }
                            }}
                        />
                    </Box>
                </Grid>
            </Grid>

            {/* Charts Section */}
            <Grid container spacing={3} sx={{ mb: 4 }}>
                {/* Network Performance */}
                <Grid item xs={12} lg={8}>
                    <CyberpunkCard sx={{ p: 3, height: '400px' }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
                            <GlowingText variant="h6">
                                NETWORK PERFORMANCE
                            </GlowingText>
                            <Chip
                                label="Last 24 Hours"
                                size="small"
                                sx={{
                                    bgcolor: 'rgba(16, 213, 194, 0.1)',
                                    color: '#10d5c2',
                                    border: '1px solid rgba(16, 213, 194, 0.3)'
                                }}
                            />
                        </Box>
                        <ResponsiveContainer width="100%" height="85%">
                            <BarChart data={monthlyOrders}>
                                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255, 215, 0, 0.1)" />
                                <XAxis
                                    dataKey="month"
                                    stroke="#ffd700"
                                    style={{ fontSize: '12px' }}
                                />
                                <YAxis stroke="#ffd700" style={{ fontSize: '12px' }} />
                                <RechartsTooltip
                                    contentStyle={{
                                        backgroundColor: 'rgba(10, 10, 10, 0.95)',
                                        border: '1px solid #ffd700',
                                        borderRadius: '8px',
                                        color: '#fff'
                                    }}
                                />
                                <Bar
                                    dataKey="orders"
                                    fill="url(#goldGradient)"
                                    radius={[8, 8, 0, 0]}
                                />
                                <defs>
                                    <linearGradient id="goldGradient" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="0%" stopColor="#ffd700" stopOpacity={1} />
                                        <stop offset="100%" stopColor="#ffed4e" stopOpacity={0.8} />
                                    </linearGradient>
                                </defs>
                            </BarChart>
                        </ResponsiveContainer>
                    </CyberpunkCard>
                </Grid>

                {/* System Health */}
                <Grid item xs={12} lg={4}>
                    <CyberpunkCard sx={{ p: 3, height: '400px' }}>
                        <GlowingText variant="h6" sx={{ mb: 3 }}>
                            SYSTEM HEALTH
                        </GlowingText>
                        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
                            {systemHealth.map((item, index) => (
                                <Box key={index}>
                                    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                                        <Typography
                                            variant="body2"
                                            sx={{
                                                color: 'rgba(255, 255, 255, 0.8)',
                                                fontWeight: 500
                                            }}
                                        >
                                            {item.name}
                                        </Typography>
                                        <Typography
                                            variant="body2"
                                            sx={{
                                                color: item.status >= 90 ? '#00ff88' : '#ffd700',
                                                fontWeight: 'bold'
                                            }}
                                        >
                                            {item.status}%
                                        </Typography>
                                    </Box>
                                    <SystemHealthBar status={item.status}>
                                        <div className="fill" />
                                    </SystemHealthBar>
                                </Box>
                            ))}
                        </Box>

                        {/* Real-time Performance Graph */}
                        <Box sx={{ mt: 4 }}>
                            <Typography
                                variant="caption"
                                sx={{
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    display: 'block',
                                    mb: 1
                                }}
                            >
                                Real-time Metrics
                            </Typography>
                            <ResponsiveContainer width="100%" height={120}>
                                <AreaChart data={performanceData}>
                                    <defs>
                                        <linearGradient id="realtimeGradient" x1="0" y1="0" x2="0" y2="1">
                                            <stop offset="0%" stopColor="#10d5c2" stopOpacity={0.6} />
                                            <stop offset="100%" stopColor="#10d5c2" stopOpacity={0.1} />
                                        </linearGradient>
                                    </defs>
                                    <Area
                                        type="monotone"
                                        dataKey="value"
                                        stroke="#10d5c2"
                                        fill="url(#realtimeGradient)"
                                        strokeWidth={2}
                                    />
                                </AreaChart>
                            </ResponsiveContainer>
                        </Box>
                    </CyberpunkCard>
                </Grid>
            </Grid>

            {/* Advanced Analytics Section */}
            <Grid container spacing={3} sx={{ mb: 4 }}>
                {/* Service Category Performance */}
                <Grid item xs={12} lg={6}>
                    <CyberpunkCard sx={{ p: 3, height: '450px' }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
                            <Box>
                                <GlowingText variant="h6">
                                    SERVICE CATEGORY ANALYTICS
                                </GlowingText>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.5)', fontSize: '11px' }}>
                                    Orders & Revenue by Service Type
                                </Typography>
                            </Box>
                            <ShowChart sx={{ color: '#10d5c2', fontSize: 28 }} />
                        </Box>
                        <ResponsiveContainer width="100%" height="85%">
                            <ComposedChart data={serviceCategoryData}>
                                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255, 215, 0, 0.1)" />
                                <XAxis
                                    dataKey="category"
                                    stroke="#ffd700"
                                    angle={-15}
                                    textAnchor="end"
                                    height={80}
                                    style={{ fontSize: '11px' }}
                                />
                                <YAxis yAxisId="left" stroke="#10d5c2" style={{ fontSize: '12px' }} />
                                <YAxis yAxisId="right" orientation="right" stroke="#ffd700" style={{ fontSize: '12px' }} />
                                <RechartsTooltip
                                    contentStyle={{
                                        backgroundColor: 'rgba(10, 10, 10, 0.95)',
                                        border: '1px solid #10d5c2',
                                        borderRadius: '8px',
                                        color: '#fff'
                                    }}
                                />
                                <Legend
                                    wrapperStyle={{ fontSize: '12px' }}
                                    iconType="circle"
                                />
                                <Bar yAxisId="left" dataKey="orders" fill="#10d5c2" radius={[6, 6, 0, 0]} name="Orders" />
                                <Line
                                    yAxisId="right"
                                    type="monotone"
                                    dataKey="revenue"
                                    stroke="#ffd700"
                                    strokeWidth={3}
                                    dot={{ fill: '#ffd700', r: 4 }}
                                    name="Revenue ($)"
                                />
                            </ComposedChart>
                        </ResponsiveContainer>
                    </CyberpunkCard>
                </Grid>

                {/* Order Status Distribution */}
                <Grid item xs={12} sm={6} lg={3}>
                    <CyberpunkCard sx={{ p: 3, height: '450px' }}>
                        <Box sx={{ mb: 2 }}>
                            <GlowingText variant="h6">
                                ORDER STATUS
                            </GlowingText>
                            <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.5)', fontSize: '11px' }}>
                                Distribution
                            </Typography>
                        </Box>
                        <ResponsiveContainer width="100%" height="70%">
                            <RechartsPieChart>
                                <Pie
                                    data={orderStatusData}
                                    cx="50%"
                                    cy="50%"
                                    innerRadius={60}
                                    outerRadius={90}
                                    fill="#8884d8"
                                    paddingAngle={5}
                                    dataKey="value"
                                    label={({ name, percent }) => `${(percent * 100).toFixed(0)}%`}
                                    labelLine={{ stroke: '#ffd700', strokeWidth: 1 }}
                                >
                                    {orderStatusData.map((entry, index) => (
                                        <Cell key={`cell-${index}`} fill={entry.color} />
                                    ))}
                                </Pie>
                                <RechartsTooltip
                                    contentStyle={{
                                        backgroundColor: 'rgba(10, 10, 10, 0.95)',
                                        border: '1px solid #ffd700',
                                        borderRadius: '8px',
                                        color: '#fff'
                                    }}
                                />
                            </RechartsPieChart>
                        </ResponsiveContainer>
                        <Box sx={{ mt: 2 }}>
                            {orderStatusData.map((item, idx) => (
                                <Box key={idx} sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                                        <Box sx={{ width: 12, height: 12, bgcolor: item.color, borderRadius: '3px' }} />
                                        <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.7)', fontSize: '11px' }}>
                                            {item.name}
                                        </Typography>
                                    </Box>
                                    <Typography variant="caption" sx={{ color: item.color, fontWeight: 600, fontSize: '11px' }}>
                                        {item.value}
                                    </Typography>
                                </Box>
                            ))}
                        </Box>
                    </CyberpunkCard>
                </Grid>

                {/* Provider Performance */}
                <Grid item xs={12} sm={6} lg={3}>
                    <CyberpunkCard sx={{ p: 3, height: '450px' }}>
                        <Box sx={{ mb: 2 }}>
                            <GlowingText variant="h6">
                                PROVIDER INDEX
                            </GlowingText>
                            <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.5)', fontSize: '11px' }}>
                                Performance Ratings
                            </Typography>
                        </Box>
                        <ResponsiveContainer width="100%" height="75%">
                            <RadialBarChart
                                cx="50%"
                                cy="50%"
                                innerRadius="20%"
                                outerRadius="100%"
                                data={providerPerformance}
                                startAngle={180}
                                endAngle={0}
                            >
                                <RadialBar
                                    background
                                    dataKey="value"
                                    cornerRadius={10}
                                />
                                <Legend
                                    iconSize={10}
                                    layout="vertical"
                                    verticalAlign="bottom"
                                    align="center"
                                    wrapperStyle={{ fontSize: '11px', paddingTop: '10px' }}
                                />
                                <RechartsTooltip
                                    contentStyle={{
                                        backgroundColor: 'rgba(10, 10, 10, 0.95)',
                                        border: '1px solid #10d5c2',
                                        borderRadius: '8px',
                                        color: '#fff'
                                    }}
                                />
                            </RadialBarChart>
                        </ResponsiveContainer>
                    </CyberpunkCard>
                </Grid>
            </Grid>

            {/* Hourly Performance Charts */}
            <Grid container spacing={3} sx={{ mb: 4 }}>
                <Grid item xs={12}>
                    <CyberpunkCard sx={{ p: 3 }}>
                        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3, flexWrap: 'wrap', gap: 2 }}>
                            <Box>
                                <GlowingText variant="h6">
                                    24-HOUR PERFORMANCE METRICS
                                </GlowingText>
                                <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.5)', fontSize: '11px' }}>
                                    Hourly Orders & Revenue Breakdown
                                </Typography>
                            </Box>
                            <Stack direction="row" spacing={1}>
                                <Chip
                                    icon={<Assignment sx={{ fontSize: 16, color: '#10d5c2 !important' }} />}
                                    label="Orders"
                                    size="small"
                                    sx={{
                                        bgcolor: 'rgba(16, 213, 194, 0.15)',
                                        color: '#10d5c2',
                                        border: '1px solid rgba(16, 213, 194, 0.3)',
                                        fontSize: '11px'
                                    }}
                                />
                                <Chip
                                    icon={<AttachMoney sx={{ fontSize: 16, color: '#ffd700 !important' }} />}
                                    label="Revenue"
                                    size="small"
                                    sx={{
                                        bgcolor: 'rgba(255, 215, 0, 0.15)',
                                        color: '#ffd700',
                                        border: '1px solid rgba(255, 215, 0, 0.3)',
                                        fontSize: '11px'
                                    }}
                                />
                            </Stack>
                        </Box>
                        <ResponsiveContainer width="100%" height={300}>
                            <ComposedChart data={hourlyPerformance}>
                                <defs>
                                    <linearGradient id="colorOrders" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="0%" stopColor="#10d5c2" stopOpacity={0.6} />
                                        <stop offset="100%" stopColor="#10d5c2" stopOpacity={0.1} />
                                    </linearGradient>
                                    <linearGradient id="colorRevenue" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="0%" stopColor="#ffd700" stopOpacity={0.6} />
                                        <stop offset="100%" stopColor="#ffd700" stopOpacity={0.1} />
                                    </linearGradient>
                                </defs>
                                <CartesianGrid strokeDasharray="3 3" stroke="rgba(255, 255, 255, 0.05)" />
                                <XAxis
                                    dataKey="hour"
                                    stroke="#ffd700"
                                    style={{ fontSize: '11px' }}
                                    interval={1}
                                />
                                <YAxis yAxisId="left" stroke="#10d5c2" style={{ fontSize: '11px' }} />
                                <YAxis yAxisId="right" orientation="right" stroke="#ffd700" style={{ fontSize: '11px' }} />
                                <RechartsTooltip
                                    contentStyle={{
                                        backgroundColor: 'rgba(10, 10, 10, 0.95)',
                                        border: '1px solid #ffd700',
                                        borderRadius: '8px',
                                        color: '#fff',
                                        fontSize: '12px'
                                    }}
                                />
                                <Area
                                    yAxisId="left"
                                    type="monotone"
                                    dataKey="orders"
                                    stroke="#10d5c2"
                                    fill="url(#colorOrders)"
                                    strokeWidth={2}
                                />
                                <Line
                                    yAxisId="right"
                                    type="monotone"
                                    dataKey="revenue"
                                    stroke="#ffd700"
                                    strokeWidth={2}
                                    dot={{ fill: '#ffd700', r: 3 }}
                                />
                            </ComposedChart>
                        </ResponsiveContainer>
                    </CyberpunkCard>
                </Grid>
            </Grid>

            {/* Activity Logs */}
            <CyberpunkCard>
                <Box sx={{ p: 3, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <GlowingText variant="h6">
                        SYSTEM ACTIVITY LOGS
                    </GlowingText>
                    <Button
                        variant="text"
                        sx={{ color: '#10d5c2' }}
                        endIcon={<Visibility />}
                    >
                        View All
                    </Button>
                </Box>
                <TableContainer>
                    <Table>
                        <TableHead>
                            <TableRow sx={{ borderBottom: '1px solid rgba(255, 215, 0, 0.2)' }}>
                                <TableCell sx={{ color: '#ffd700', fontWeight: 'bold', fontSize: '12px' }}>
                                    TIMESTAMP
                                </TableCell>
                                <TableCell sx={{ color: '#ffd700', fontWeight: 'bold', fontSize: '12px' }}>
                                    IDENTIFIER
                                </TableCell>
                                <TableCell sx={{ color: '#ffd700', fontWeight: 'bold', fontSize: '12px' }}>
                                    ACTION
                                </TableCell>
                                <TableCell sx={{ color: '#ffd700', fontWeight: 'bold', fontSize: '12px' }}>
                                    STATUS
                                </TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {activityLogs.map((log) => (
                                <ActivityLog key={log.id}>
                                    <TableCell>
                                        <Typography
                                            variant="caption"
                                            sx={{
                                                fontFamily: 'monospace',
                                                color: '#10d5c2'
                                            }}
                                        >
                                            {log.time}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        <Typography variant="caption" sx={{ color: 'rgba(255, 255, 255, 0.6)' }}>
                                            SYS-{String(log.id).padStart(4, '0')}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        <Typography variant="body2" sx={{ fontSize: '13px' }}>
                                            {log.event}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        <Chip
                                            label={log.status}
                                            size="small"
                                            sx={{
                                                bgcolor: log.status === 'SUCCESS' || log.status === 'OK'
                                                    ? 'rgba(0, 255, 136, 0.15)'
                                                    : 'rgba(255, 215, 0, 0.15)',
                                                color: log.status === 'SUCCESS' || log.status === 'OK'
                                                    ? '#00ff88'
                                                    : '#ffd700',
                                                border: `1px solid ${log.status === 'SUCCESS' || log.status === 'OK' ? '#00ff88' : '#ffd700'}`,
                                                fontWeight: 'bold',
                                                fontSize: '10px'
                                            }}
                                        />
                                    </TableCell>
                                </ActivityLog>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            </CyberpunkCard>
        </Box>
    );
};

export default Dashboard;
