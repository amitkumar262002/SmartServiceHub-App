import React from 'react';
import { Drawer, List, ListItem, ListItemButton, ListItemIcon, ListItemText, Box, Typography, styled, keyframes, Divider, Avatar } from '@mui/material';
import {
    Dashboard as DashboardIcon,
    People,
    Storefront,
    Handyman,
    ShoppingCart,
    Message,
    Payment,
    Notifications,
    Settings,
    PowerSettingsNew
} from '@mui/icons-material';
import { useNavigate, useLocation } from 'react-router-dom';
import { useSelector } from 'react-redux';
import { RootState } from '../store';

const drawerWidth = 240;

const neonGlow = keyframes`
    0%, 100% { text-shadow: 0 0 10px #ffd700, 0 0 20px #ffd700; }
    50% { text-shadow: 0 0 20px #ffd700, 0 0 30px #ffd700, 0 0 40px #ffed4e; }
`;

const CyberpunkDrawer = styled(Drawer)(({ theme }) => ({
    width: drawerWidth,
    flexShrink: 0,
    '& .MuiDrawer-paper': {
        width: drawerWidth,
        boxSizing: 'border-box',
        background: 'linear-gradient(180deg, #0a0a0a 0%, #1a1a2e 50%, #0a0a0a 100%)',
        borderRight: '1px solid rgba(255, 215, 0, 0.2)',
        boxShadow: '0 0 30px rgba(255, 215, 0, 0.1)',
    },
}));

const LogoSection = styled(Box)({
    padding: '20px 16px',
    display: 'flex',
    flexDirection: 'column',
    alignItems: 'center',
    gap: '8px',
    borderBottom: '1px solid rgba(255, 215, 0, 0.2)',
    marginBottom: '8px',
    background: 'transparent',
    '& .logo-container': {
        width: '100%',
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        padding: '12px',
        background: 'transparent',
        borderRadius: '12px',
        border: 'none',
    },
    '& .logo-img': {
        width: '100%',
        maxWidth: '180px',
        height: 'auto',
        objectFit: 'contain',
        filter: 'drop-shadow(0 0 15px rgba(16, 213, 194, 0.6))',
    },
    '& .brand-text': {
        background: 'linear-gradient(135deg, #ffd700 0%, #ffed4e 100%)',
        WebkitBackgroundClip: 'text',
        WebkitTextFillColor: 'transparent',
        fontWeight: 900,
        fontSize: '16px',
        letterSpacing: '2px',
        textTransform: 'uppercase',
        marginTop: '4px',
    }
});

const CyberpunkListItem = styled(ListItemButton)<{ active?: boolean }>(({ active }) => ({
    margin: '4px 8px',
    borderRadius: '12px',
    padding: '12px 16px',
    background: active
        ? 'linear-gradient(90deg, rgba(255, 215, 0, 0.15) 0%, rgba(16, 213, 194, 0.15) 100%)'
        : 'transparent',
    border: active ? '1px solid rgba(255, 215, 0, 0.4)' : '1px solid transparent',
    transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
    position: 'relative',
    overflow: 'hidden',
    '&::before': {
        content: '""',
        position: 'absolute',
        left: 0,
        top: 0,
        bottom: 0,
        width: '3px',
        background: active ? 'linear-gradient(180deg, #ffd700, #10d5c2)' : 'transparent',
        boxShadow: active ? '0 0 10px #ffd700' : 'none',
    },
    '&:hover': {
        background: 'linear-gradient(90deg, rgba(16, 213, 194, 0.1) 0%, rgba(255, 215, 0, 0.1) 100%)',
        borderColor: 'rgba(16, 213, 194, 0.4)',
        transform: 'translateX(4px)',
        '& .MuiListItemIcon-root': {
            color: '#10d5c2',
            transform: 'scale(1.1)',
        },
        '& .MuiListItemText-primary': {
            color: '#10d5c2',
        }
    },
    '& .MuiListItemIcon-root': {
        color: active ? '#ffd700' : 'rgba(255, 255, 255, 0.6)',
        minWidth: '40px',
        transition: 'all 0.3s ease',
    },
    '& .MuiListItemText-primary': {
        color: active ? '#ffd700' : 'rgba(255, 255, 255, 0.8)',
        fontWeight: active ? 700 : 500,
        fontSize: '14px',
        letterSpacing: '0.5px',
    }
}));

const LogoutButton = styled(Box)({
    position: 'absolute',
    bottom: '20px',
    left: '8px',
    right: '8px',
    padding: '12px 16px',
    borderRadius: '12px',
    background: 'linear-gradient(135deg, rgba(211, 47, 47, 0.2) 0%, rgba(244, 67, 54, 0.2) 100%)',
    border: '1px solid rgba(211, 47, 47, 0.4)',
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
    cursor: 'pointer',
    transition: 'all 0.3s ease',
    zIndex: 10,
    '&:hover': {
        background: 'linear-gradient(135deg, rgba(211, 47, 47, 0.3) 0%, rgba(244, 67, 54, 0.3) 100%)',
        borderColor: 'rgba(211, 47, 47, 0.6)',
        transform: 'translateY(-2px)',
        boxShadow: '0 4px 15px rgba(211, 47, 47, 0.3)',
    }
});

const UserProfile = styled(Box)({
    padding: '16px',
    margin: '8px',
    borderRadius: '12px',
    background: 'rgba(16, 213, 194, 0.05)',
    border: '1px solid rgba(16, 213, 194, 0.2)',
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
    marginBottom: '16px',
});

const Sidebar: React.FC = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const { user } = useSelector((state: RootState) => state.auth);

    const menuItems = [
        { text: 'Dashboard', icon: <DashboardIcon />, path: '/' },
        { text: 'User Control', icon: <People />, path: '/users' },
        { text: 'Providers', icon: <Storefront />, path: '/providers' },
        { text: 'Services', icon: <Handyman />, path: '/services' },
        { text: 'Orders', icon: <ShoppingCart />, path: '/orders' },
        { text: 'Chat', icon: <Message />, path: '/chat' },
        { text: 'Finance', icon: <Payment />, path: '/payments' },
        { text: 'Notifications', icon: <Notifications />, path: '/notifications' },
        { text: 'Settings', icon: <Settings />, path: '/settings' },
    ];

    const handleNavigation = (path: string) => {
        navigate(path);
    };

    const handleLogout = () => {
        // Logout logic here
        navigate('/login');
    };

    return (
        <CyberpunkDrawer variant="permanent" anchor="left">
            <LogoSection>
                <div className="logo-container">
                    <img src="/logo.png" alt="Enterprise Logo" className="logo-img" />
                </div>
                <Typography className="brand-text">
                    ENTERPRISE
                </Typography>
            </LogoSection>

            <UserProfile>
                <Avatar
                    sx={{
                        bgcolor: '#ffd700',
                        color: '#000',
                        fontWeight: 'bold',
                        width: 36,
                        height: 36
                    }}
                >
                    {user?.email?.charAt(0).toUpperCase() || 'A'}
                </Avatar>
                <Box>
                    <Typography
                        variant="body2"
                        sx={{
                            color: '#fff',
                            fontWeight: 600,
                            fontSize: '13px'
                        }}
                    >
                        {user?.name || 'SysAdmin'}
                    </Typography>
                    <Typography
                        variant="caption"
                        sx={{
                            color: '#10d5c2',
                            fontSize: '11px',
                            fontFamily: 'monospace'
                        }}
                    >
                        v2.0.1
                    </Typography>
                </Box>
            </UserProfile>

            <List sx={{ px: 0, pb: 2, overflowY: 'auto', flex: 1 }}>
                {menuItems.map((item) => (
                    <CyberpunkListItem
                        key={item.text}
                        active={location.pathname === item.path}
                        onClick={() => handleNavigation(item.path)}
                    >
                        <ListItemIcon>{item.icon}</ListItemIcon>
                        <ListItemText primary={item.text} />
                    </CyberpunkListItem>
                ))}

                {/* Terminate Session as last menu item */}
                <Box sx={{ mt: 2, px: 1 }}>
                    <Box
                        onClick={handleLogout}
                        sx={{
                            padding: '12px 16px',
                            borderRadius: '12px',
                            background: 'linear-gradient(135deg, rgba(211, 47, 47, 0.2) 0%, rgba(244, 67, 54, 0.2) 100%)',
                            border: '1px solid rgba(211, 47, 47, 0.4)',
                            display: 'flex',
                            alignItems: 'center',
                            gap: '12px',
                            cursor: 'pointer',
                            transition: 'all 0.3s ease',
                            '&:hover': {
                                background: 'linear-gradient(135deg, rgba(211, 47, 47, 0.3) 0%, rgba(244, 67, 54, 0.3) 100%)',
                                borderColor: 'rgba(211, 47, 47, 0.6)',
                                transform: 'translateY(-2px)',
                                boxShadow: '0 4px 15px rgba(211, 47, 47, 0.3)',
                            }
                        }}
                    >
                        <PowerSettingsNew sx={{ color: '#ff6b6b' }} />
                        <Typography
                            sx={{
                                color: '#ff6b6b',
                                fontWeight: 600,
                                fontSize: '14px',
                                letterSpacing: '0.5px'
                            }}
                        >
                            Terminate Session
                        </Typography>
                    </Box>
                </Box>
            </List>
        </CyberpunkDrawer>
    );
};

export default Sidebar;
