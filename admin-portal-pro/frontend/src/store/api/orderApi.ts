import { apiSlice } from './apiSlice';

export interface OrderTimelineEvent {
    status: string;
    time: string;
    desc: string;
}

export interface Order {
    id: string;
    customer: string;
    service: string;
    provider: string;
    amount: number;
    status: string;
    createdAt: string;
    timeline: OrderTimelineEvent[];
}

export const orderApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getOrders: builder.query<Order[], void>({
            query: () => '/orders/',
            providesTags: ['Order'],
        }),
        assignOrder: builder.mutation<void, { id: string; providerId: number }>({
            query: ({ id, providerId }: { id: string; providerId: number }) => ({
                url: `/orders/${id}/assign`,
                method: 'POST',
                body: { providerId },
            }),
            invalidatesTags: ['Order'],
        }),
        cancelOrder: builder.mutation<void, string>({
            query: (id: string) => ({
                url: `/orders/${id}/cancel`,
                method: 'POST',
            }),
            invalidatesTags: ['Order'],
        }),
    }),
});

export const {
    useGetOrdersQuery,
    useAssignOrderMutation,
    useCancelOrderMutation
} = orderApi;
