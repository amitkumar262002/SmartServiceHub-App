import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { ThemeProvider } from '@mui/material/styles';
import { useSelector } from 'react-redux';
import { RootState } from './store';
import { lightTheme, darkTheme } from './theme/theme';
import MainLayout from './layouts/MainLayout';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import Users from './pages/Users';
import Providers from './pages/Providers';
import Services from './pages/Services';
import Orders from './pages/Orders';
import ChatMonitoring from './pages/ChatMonitoring';
import Payments from './pages/Payments';
import Notifications from './pages/Notifications';
import Settings from './pages/Settings';

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const { isAuthenticated } = useSelector((state: RootState) => state.auth);
    return isAuthenticated ? <>{children}</> : <Navigate to="/login" />;
};

function App() {
    const mode = useSelector((state: RootState) => state.theme.mode);

    return (
        <ThemeProvider theme={mode === 'light' ? lightTheme : darkTheme}>
            <Router>
                <Routes>
                    <Route path="/login" element={<Login />} />

                    <Route path="/" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Dashboard />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/users" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Users />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/providers" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Providers />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/services" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Services />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/orders" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Orders />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/chat" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <ChatMonitoring />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/payments" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Payments />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/notifications" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Notifications />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    <Route path="/settings" element={
                        <ProtectedRoute>
                            <MainLayout>
                                <Settings />
                            </MainLayout>
                        </ProtectedRoute>
                    } />

                    {/* Fallback */}
                    <Route path="*" element={<Navigate to="/" />} />
                </Routes>
            </Router>
        </ThemeProvider>
    );
}

export default App;
