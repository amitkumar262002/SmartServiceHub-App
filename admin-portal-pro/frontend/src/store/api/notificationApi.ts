import { apiSlice } from './apiSlice';

export interface NotificationHistory {
    id: number;
    title: string;
    body: string;
    target: string;
    sentAt: string;
}

export const notificationApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getNotifications: builder.query<NotificationHistory[], void>({
            query: () => '/notifications/',
            providesTags: ['Stats'],
        }),
        sendNotification: builder.mutation<void, { title: string; body: string; target: string }>({
            query: (body: { title: string; body: string; target: string }) => ({
                url: '/notifications/send',
                method: 'POST',
                body,
            }),
        }),
    }),
});

export const {
    useGetNotificationsQuery,
    useSendNotificationMutation
} = notificationApi;
