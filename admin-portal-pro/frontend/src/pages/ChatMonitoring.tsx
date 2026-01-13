import React, { useState } from 'react';
import {
    Typography,
    Box,
    Paper,
    Grid,
    List,
    ListItem,
    ListItemText,
    ListItemAvatar,
    Avatar,
    Divider,
    Stack,
    IconButton,
    Tooltip
} from '@mui/material';
import {
    Chat as ChatIcon,
    Flag,
    Info,
    ChevronRight
} from '@mui/icons-material';
import {
    useGetActiveChatsQuery,
    useGetChatMessagesQuery,
    ChatSession,
    ChatMessage
} from '../store/api/chatApi';

const ChatMonitoring: React.FC = () => {
    const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);

    const { data: activeChats } = useGetActiveChatsQuery();
    const { data: messages } = useGetChatMessagesQuery(selectedOrderId || '', { skip: !selectedOrderId });

    return (
        <Box>
            <Typography variant="h4" fontWeight="bold" sx={{ mb: 4 }}>
                Chat Monitoring
            </Typography>

            <Grid container spacing={3} sx={{ height: 'calc(100vh - 200px)' }}>
                {/* Chat List */}
                <Grid item xs={12} md={4}>
                    <Paper sx={{ height: '100%', overflow: 'hidden', display: 'flex', flexDirection: 'column', borderRadius: 3 }}>
                        <Box sx={{ p: 2, bgcolor: 'primary.main', color: 'white' }}>
                            <Typography variant="h6">Active Conversations</Typography>
                        </Box>
                        <List sx={{ flexGrow: 1, overflow: 'auto' }}>
                            {activeChats?.map((chat: ChatSession) => (
                                <React.Fragment key={chat.orderId}>
                                    <ListItem
                                        button
                                        selected={selectedOrderId === chat.orderId}
                                        onClick={() => setSelectedOrderId(chat.orderId)}
                                    >
                                        <ListItemAvatar>
                                            <Avatar sx={{ bgcolor: 'secondary.main' }}>{chat.customer[0]}</Avatar>
                                        </ListItemAvatar>
                                        <ListItemText
                                            primary={chat.orderId}
                                            secondary={`${chat.customer} & ${chat.provider}`}
                                        />
                                        <ChevronRight />
                                    </ListItem>
                                    <Divider variant="inset" component="li" />
                                </React.Fragment>
                            ))}
                        </List>
                    </Paper>
                </Grid>

                {/* Message Viewer */}
                <Grid item xs={12} md={8}>
                    <Paper sx={{ height: '100%', display: 'flex', flexDirection: 'column', borderRadius: 3, overflow: 'hidden' }}>
                        {selectedOrderId ? (
                            <>
                                <Box sx={{ p: 2, borderBottom: 1, borderColor: 'divider', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                    <Box>
                                        <Typography variant="h6">{selectedOrderId}</Typography>
                                        <Typography variant="caption" color="text.secondary">Admin View (Read-only)</Typography>
                                    </Box>
                                    <Stack direction="row" spacing={1}>
                                        <Tooltip title="Report Abuse">
                                            <IconButton color="error"><Flag /></IconButton>
                                        </Tooltip>
                                        <Tooltip title="Booking Details">
                                            <IconButton><Info /></IconButton>
                                        </Tooltip>
                                    </Stack>
                                </Box>
                                <Box sx={{ flexGrow: 1, p: 3, overflow: 'auto', bgcolor: 'background.default' }}>
                                    <Stack spacing={2}>
                                        {messages?.map((msg: ChatMessage) => (
                                            <Box
                                                key={msg.id}
                                                sx={{
                                                    alignSelf: msg.sender === 'customer' ? 'flex-start' : 'flex-end',
                                                    maxWidth: '70%'
                                                }}
                                            >
                                                <Typography variant="caption" sx={{ ml: 1, mb: 0.5, display: 'block' }}>
                                                    {msg.sender.toUpperCase()} • {msg.time}
                                                </Typography>
                                                <Paper
                                                    sx={{
                                                        p: 2,
                                                        bgcolor: msg.sender === 'customer' ? 'background.paper' : 'primary.main',
                                                        color: msg.sender === 'customer' ? 'text.primary' : 'white',
                                                        borderRadius: msg.sender === 'customer' ? '0 12px 12px 12px' : '12px 0 12px 12px'
                                                    }}
                                                >
                                                    <Typography variant="body2">{msg.text}</Typography>
                                                </Paper>
                                            </Box>
                                        ))}
                                    </Stack>
                                </Box>
                            </>
                        ) : (
                            <Box sx={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100%', textAlign: 'center', p: 5 }}>
                                <Box>
                                    <ChatIcon sx={{ fontSize: 60, color: 'text.disabled', mb: 2 }} />
                                    <Typography variant="h6" color="text.secondary">Select a conversation to monitor</Typography>
                                </Box>
                            </Box>
                        )}
                    </Paper>
                </Grid>
            </Grid>
        </Box>
    );
};

export default ChatMonitoring;
