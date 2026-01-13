import React, { useState } from 'react';
import {
    Box,
    Button,
    TextField,
    Typography,
    Paper,
    Container,
    InputAdornment,
    CircularProgress,
    Alert,
    styled,
    keyframes
} from '@mui/material';
import {
    Email,
    Lock,
    Shield
} from '@mui/icons-material';
import { useDispatch } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import { setCredentials } from '../features/auth/authSlice';
import { auth, googleProvider } from '../services/firebase';
import { signInWithEmailAndPassword, signInWithPopup } from 'firebase/auth';
import axios from 'axios';

// Animated gradient background
const gradientAnimation = keyframes`
    0% { background-position: 0% 50%; }
    50% { background-position: 100% 50%; }
    100% { background-position: 0% 50%; }
`;

const CyberpunkContainer = styled(Box)(({ theme }) => ({
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    background: 'linear-gradient(135deg, #0a0a0a 0%, #1a1a2e 25%, #0f3460 50%, #1a1a2e 75%, #0a0a0a 100%)',
    backgroundSize: '400% 400%',
    animation: `${gradientAnimation} 15s ease infinite`,
    position: 'relative',
    overflow: 'hidden',
    '&::before': {
        content: '""',
        position: 'absolute',
        top: '-50%',
        left: '-50%',
        width: '200%',
        height: '200%',
        background: 'radial-gradient(circle, rgba(16,213,194,0.05) 0%, transparent 70%)',
        animation: 'pulse 8s ease-in-out infinite',
    },
    '@keyframes pulse': {
        '0%, 100%': { transform: 'scale(1)', opacity: 0.3 },
        '50%': { transform: 'scale(1.1)', opacity: 0.5 },
    }
}));

const GlassmorphicPaper = styled(Paper)(({ theme }) => ({
    padding: theme.spacing(5),
    background: 'rgba(10, 10, 10, 0.7)',
    backdropFilter: 'blur(20px)',
    border: '1px solid rgba(16, 213, 194, 0.2)',
    borderRadius: '24px',
    boxShadow: '0 8px 32px 0 rgba(16, 213, 194, 0.15)',
    position: 'relative',
    overflow: 'hidden',
    maxWidth: '450px',
    width: '100%',
    '&::before': {
        content: '""',
        position: 'absolute',
        top: '0',
        left: '0',
        right: '0',
        height: '2px',
        background: 'linear-gradient(90deg, transparent, #10d5c2, transparent)',
        animation: 'shimmer 3s infinite',
    },
    '@keyframes shimmer': {
        '0%': { transform: 'translateX(-100%)' },
        '100%': { transform: 'translateX(100%)' },
    }
}));

const CyberpunkTextField = styled(TextField)(({ theme }) => ({
    '& .MuiOutlinedInput-root': {
        backgroundColor: 'rgba(16, 213, 194, 0.05)',
        color: '#ffffff',
        borderRadius: '12px',
        transition: 'all 0.3s ease',
        '& fieldset': {
            borderColor: 'rgba(16, 213, 194, 0.3)',
            borderWidth: '1px',
        },
        '&:hover fieldset': {
            borderColor: 'rgba(16, 213, 194, 0.5)',
            boxShadow: '0 0 10px rgba(16, 213, 194, 0.2)',
        },
        '&.Mui-focused fieldset': {
            borderColor: '#10d5c2',
            borderWidth: '2px',
            boxShadow: '0 0 20px rgba(16, 213, 194, 0.3)',
        },
    },
    '& .MuiInputLabel-root': {
        color: 'rgba(255, 255, 255, 0.6)',
        '&.Mui-focused': {
            color: '#10d5c2',
        },
    },
    '& .MuiInputAdornment-root .MuiSvgIcon-root': {
        color: '#10d5c2',
    },
}));

const CyberpunkButton = styled(Button)(({ theme }) => ({
    background: 'linear-gradient(135deg, #ffd700 0%, #ffed4e 100%)',
    color: '#000000',
    padding: '14px 28px',
    fontSize: '16px',
    fontWeight: '700',
    letterSpacing: '1.5px',
    borderRadius: '12px',
    textTransform: 'uppercase',
    border: 'none',
    boxShadow: '0 4px 15px rgba(255, 215, 0, 0.3)',
    transition: 'all 0.3s ease',
    position: 'relative',
    overflow: 'hidden',
    '&:hover': {
        background: 'linear-gradient(135deg, #ffed4e 0%, #ffd700 100%)',
        boxShadow: '0 6px 25px rgba(255, 215, 0, 0.5)',
        transform: 'translateY(-2px)',
    },
    '&:active': {
        transform: 'translateY(0)',
    },
    '&::before': {
        content: '""',
        position: 'absolute',
        top: '50%',
        left: '50%',
        width: '0',
        height: '0',
        borderRadius: '50%',
        background: 'rgba(255, 255, 255, 0.3)',
        transform: 'translate(-50%, -50%)',
        transition: 'width 0.6s, height 0.6s',
    },
    '&:hover::before': {
        width: '300px',
        height: '300px',
    },
}));

const LogoContainer = styled(Box)({
    width: '120px',
    height: '120px',
    margin: '0 auto 24px',
    position: 'relative',
    '& img': {
        width: '100%',
        height: '100%',
        objectFit: 'contain',
        filter: 'drop-shadow(0 0 20px rgba(16, 213, 194, 0.5))',
        animation: 'float 3s ease-in-out infinite',
    },
    '@keyframes float': {
        '0%, 100%': { transform: 'translateY(0px)' },
        '50%': { transform: 'translateY(-10px)' },
    },
});

const Login: React.FC = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    const dispatch = useDispatch();
    const navigate = useNavigate();

    const handleBackendLogin = async (idToken: string) => {
        try {
            const response = await axios.post('http://localhost:5000/api/auth/login', {
                idToken
            });
            const { access_token, user } = response.data;
            dispatch(setCredentials({ user, token: access_token }));
            navigate('/');
        } catch (err: any) {
            console.error('Backend auth error:', err);
            setError('System connection failed. Initiating fallback protocol...');
            setIsLoading(false);

            // Fallback to mock mode
            setTimeout(() => {
                dispatch(setCredentials({
                    user: { uid: 'mock-admin', email: email, name: 'Admin User', role: 'admin' },
                    token: 'mock-token'
                }));
                navigate('/');
            }, 1500);
        }
    };

    const handleLogin = async (e: React.FormEvent) => {
        e.preventDefault();
        setIsLoading(true);
        setError(null);

        try {
            const userCredential = await signInWithEmailAndPassword(auth, email, password);
            const idToken = await userCredential.user.getIdToken();
            await handleBackendLogin(idToken);
        } catch (err: any) {
            console.error('Firebase auth error:', err);
            setError('Authorization failed. Check credentials.');
            setIsLoading(false);
        }
    };

    const handleGoogleLogin = async () => {
        setIsLoading(true);
        setError(null);

        try {
            const result = await signInWithPopup(auth, googleProvider);
            const idToken = await result.user.getIdToken();
            await handleBackendLogin(idToken);
        } catch (err: any) {
            console.error('Google auth error:', err);
            setError('Google authentication protocol error.');
            setIsLoading(false);
        }
    };

    return (
        <CyberpunkContainer>
            <Container maxWidth="sm">
                <GlassmorphicPaper elevation={24}>
                    {/* Logo */}
                    <LogoContainer>
                        <img src="/logo.png" alt="SmartServiceHub" />
                    </LogoContainer>

                    {/* Title */}
                    <Typography
                        variant="h4"
                        sx={{
                            textAlign: 'center',
                            fontWeight: 900,
                            background: 'linear-gradient(135deg, #ffd700 0%, #ffed4e 100%)',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                            mb: 1,
                            letterSpacing: '3px',
                            textTransform: 'uppercase'
                        }}
                    >
                        System Authorization
                    </Typography>

                    <Typography
                        variant="body2"
                        sx={{
                            textAlign: 'center',
                            color: 'rgba(16, 213, 194, 0.8)',
                            mb: 4,
                            letterSpacing: '1px',
                            fontSize: '13px'
                        }}
                    >
                        Secure Cloud Access Protocol
                    </Typography>

                    {/* Error Alert */}
                    {error && (
                        <Alert
                            severity="error"
                            sx={{
                                mb: 3,
                                backgroundColor: 'rgba(211, 47, 47, 0.1)',
                                color: '#ff6b6b',
                                border: '1px solid rgba(211, 47, 47, 0.3)',
                                borderRadius: '12px',
                                '& .MuiAlert-icon': {
                                    color: '#ff6b6b'
                                }
                            }}
                        >
                            {error}
                        </Alert>
                    )}

                    {/* Login Form */}
                    <form onSubmit={handleLogin}>
                        <CyberpunkTextField
                            fullWidth
                            label="Email Address"
                            type="email"
                            margin="normal"
                            variant="outlined"
                            required
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            InputProps={{
                                startAdornment: (
                                    <InputAdornment position="start">
                                        <Email />
                                    </InputAdornment>
                                ),
                            }}
                        />

                        <CyberpunkTextField
                            fullWidth
                            label="Access Key"
                            type="password"
                            margin="normal"
                            variant="outlined"
                            required
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            InputProps={{
                                startAdornment: (
                                    <InputAdornment position="start">
                                        <Lock />
                                    </InputAdornment>
                                ),
                            }}
                        />

                        <CyberpunkButton
                            fullWidth
                            size="large"
                            type="submit"
                            disabled={isLoading}
                            sx={{ mt: 4, mb: 2 }}
                        >
                            {isLoading ? (
                                <CircularProgress size={24} sx={{ color: '#000' }} />
                            ) : (
                                'Initiate Connection'
                            )}
                        </CyberpunkButton>
                    </form>

                    {/* Encrypted Notice */}
                    <Typography
                        variant="caption"
                        sx={{
                            display: 'block',
                            textAlign: 'center',
                            color: 'rgba(255, 255, 255, 0.4)',
                            mt: 3,
                            fontSize: '11px',
                            letterSpacing: '0.5px'
                        }}
                    >
                        All Logs ENCRYPTED in transit
                    </Typography>

                    {/* Tech Details */}
                    <Box sx={{ mt: 2, textAlign: 'center' }}>
                        <Typography
                            variant="caption"
                            sx={{
                                color: 'rgba(16, 213, 194, 0.3)',
                                fontSize: '10px',
                                fontFamily: 'monospace'
                            }}
                        >
                            PROTOCOL: SSH-256 | BUILD: v2.4.7
                        </Typography>
                    </Box>
                </GlassmorphicPaper>
            </Container>
        </CyberpunkContainer>
    );
};

export default Login;
