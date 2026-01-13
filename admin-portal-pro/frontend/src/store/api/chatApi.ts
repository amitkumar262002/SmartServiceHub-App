import { apiSlice } from './apiSlice';

export interface ChatSession {
    orderId: string;
    customer: string;
    provider: string;
    lastMessage: string;
}

export interface ChatMessage {
    id: number;
    sender: string;
    text: string;
    time: string;
}

export const chatApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getActiveChats: builder.query<ChatSession[], void>({
            query: () => '/chats/',
        }),
        getChatMessages: builder.query<ChatMessage[], string>({
            query: (orderId: string) => `/chats/${orderId}`,
        }),
    }),
});

export const {
    useGetActiveChatsQuery,
    useGetChatMessagesQuery
} = chatApi;
