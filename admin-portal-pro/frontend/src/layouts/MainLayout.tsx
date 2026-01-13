import React from 'react';
import {
    Box,
    CssBaseline,
    AppBar,
    Toolbar,
    Typography,
    IconButton,
    InputBase,
    Badge,
    Avatar,
    styled,
    alpha
} from '@mui/material';
import {
    Search as SearchIcon,
    Notifications,
    Brightness4,
    Brightness7
} from '@mui/icons-material';
import Sidebar from './Sidebar';
import { useDispatch, useSelector } from 'react-redux';
import { RootState } from '../store';
import { toggleTheme } from '../store/themeSlice';

const CyberpunkAppBar = styled(AppBar)(({ theme }) => ({
    zIndex: theme.zIndex.drawer + 1,
    background: 'linear-gradient(90deg, rgba(10, 10, 10, 0.95) 0%, rgba(26, 26, 46, 0.95) 100%)',
    backdropFilter: 'blur(20px)',
    borderBottom: '2px solid rgba(255, 215, 0, 0.2)',
    boxShadow: '0 4px 30px rgba(255, 215, 0, 0.1)',
}));

const SearchBox = styled('div')(({ theme }) => ({
    position: 'relative',
    borderRadius: '12px',
    backgroundColor: 'rgba(16, 213, 194, 0.05)',
    border: '1px solid rgba(16, 213, 194, 0.3)',
    '&:hover': {
        backgroundColor: 'rgba(16, 213, 194, 0.1)',
        borderColor: 'rgba(16, 213, 194, 0.5)',
    },
    marginLeft: 0,
    width: '100%',
    [theme.breakpoints.up('sm')]: {
        marginLeft: theme.spacing(1),
        width: 'auto',
    },
    transition: 'all 0.3s ease',
}));

const SearchIconWrapper = styled('div')(({ theme }) => ({
    padding: theme.spacing(0, 2),
    height: '100%',
    position: 'absolute',
    pointerEvents: 'none',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    color: '#10d5c2',
}));

const StyledInputBase = styled(InputBase)(({ theme }) => ({
    color: '#fff',
    width: '100%',
    '& .MuiInputBase-input': {
        padding: theme.spacing(1, 1, 1, 0),
        paddingLeft: `calc(1em + ${theme.spacing(4)})`,
        transition: theme.transitions.create('width'),
        width: '100%',
        [theme.breakpoints.up('sm')]: {
            width: '30ch',
            '&:focus': {
                width: '40ch',
            },
        },
        fontSize: '14px',
    },
}));

const CyberpunkIconButton = styled(IconButton)({
    color: 'rgba(255, 255, 255, 0.8)',
    marginLeft: '8px',
    transition: 'all 0.3s ease',
    '&:hover': {
        color: '#10d5c2',
        background: 'rgba(16, 213, 194, 0.1)',
        transform: 'scale(1.1)',
    }
});

const MainLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const dispatch = useDispatch();
    const mode = useSelector((state: RootState) => state.theme.mode);
    const { user } = useSelector((state: RootState) => state.auth);

    return (
        <Box sx={{ display: 'flex', backgroundColor: '#0a0a0a', minHeight: '100vh' }}>
            <CssBaseline />

            <CyberpunkAppBar position="fixed">
                <Toolbar sx={{ justifyContent: 'space-between' }}>
                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, flex: 1 }}>
                        <Typography
                            variant="body2"
                            sx={{
                                color: 'rgba(255, 255, 255, 0.6)',
                                fontSize: '12px',
                                fontFamily: 'monospace',
                                display: { xs: 'none', md: 'block' }
                            }}
                        >
                            Search System Logs...
                        </Typography>
                        <SearchBox>
                            <SearchIconWrapper>
                                <SearchIcon />
                            </SearchIconWrapper>
                            <StyledInputBase
                                placeholder="Search System Logs..."
                                inputProps={{ 'aria-label': 'search' }}
                            />
                        </SearchBox>
                    </Box>

                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <CyberpunkIconButton
                            onClick={() => dispatch(toggleTheme())}
                            sx={{
                                position: 'relative',
                                '&::after': {
                                    content: '""',
                                    position: 'absolute',
                                    inset: -2,
                                    borderRadius: '50%',
                                    padding: '2px',
                                    background: mode === 'dark'
                                        ? 'linear-gradient(135deg, #ffd700, #10d5c2)'
                                        : 'linear-gradient(135deg, #818cf8, #f472b6)',
                                    WebkitMask: 'linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0)',
                                    WebkitMaskComposite: 'xor',
                                    maskComposite: 'exclude',
                                    opacity: 0.6,
                                }
                            }}
                            title={mode === 'dark' ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
                        >
                            {mode === 'dark' ? <Brightness7 /> : <Brightness4 />}
                        </CyberpunkIconButton>

                        <CyberpunkIconButton>
                            <Badge
                                badgeContent={3}
                                sx={{
                                    '& .MuiBadge-badge': {
                                        bgcolor: '#ffd700',
                                        color: '#000',
                                        fontWeight: 'bold',
                                        fontSize: '10px'
                                    }
                                }}
                            >
                                <Notifications />
                            </Badge>
                        </CyberpunkIconButton>

                        <Avatar
                            sx={{
                                bgcolor: '#ffd700',
                                color: '#000',
                                fontWeight: 'bold',
                                width: 36,
                                height: 36,
                                border: '2px solid rgba(255, 215, 0, 0.4)',
                                cursor: 'pointer',
                                transition: 'all 0.3s ease',
                                ml: 1,
                                '&:hover': {
                                    transform: 'scale(1.1)',
                                    boxShadow: '0 0 20px rgba(255, 215, 0, 0.6)'
                                }
                            }}
                        >
                            {user?.email?.charAt(0).toUpperCase() || 'AD'}
                        </Avatar>
                    </Box>
                </Toolbar>
            </CyberpunkAppBar>

            <Sidebar />

            <Box
                component="main"
                sx={{
                    flexGrow: 1,
                    p: 2,
                    pt: 10,
                    pl: '250px', // 240px sidebar + 10px gap
                    minHeight: '100vh',
                    height: '100vh',
                    width: '100%',
                    overflowY: 'auto',
                    overflowX: 'hidden',
                    background: 'linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 50%, #0f3460 100%)',
                    backgroundSize: '400% 400%',
                    animation: 'gradientShift 15s ease infinite',
                    position: 'relative',
                    '&::before': {
                        content: '""',
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: 'radial-gradient(circle at 50% 50%, rgba(16, 213, 194, 0.03) 0%, transparent 50%)',
                        pointerEvents: 'none',
                    },
                    '@keyframes gradientShift': {
                        '0%, 100%': { backgroundPosition: '0% 50%' },
                        '50%': { backgroundPosition: '100% 50%' },
                    },
                    // Custom scrollbar
                    '&::-webkit-scrollbar': {
                        width: '8px',
                    },
                    '&::-webkit-scrollbar-track': {
                        background: 'rgba(10, 10, 10, 0.5)',
                    },
                    '&::-webkit-scrollbar-thumb': {
                        background: 'linear-gradient(180deg, #ffd700, #10d5c2)',
                        borderRadius: '4px',
                        '&:hover': {
                            background: 'linear-gradient(180deg, #ffed4e, #00ff88)',
                        }
                    }
                }}
            >
                {children}
            </Box>
        </Box>
    );
};

export default MainLayout;
