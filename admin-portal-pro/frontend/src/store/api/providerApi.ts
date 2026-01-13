import { apiSlice } from './apiSlice';

export interface Provider {
    id: number;
    name: string;
    email: string;
    status: string;
    rating: number;
    services: string[];
    risk?: string;
}

export const providerApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getProviders: builder.query<Provider[], void>({
            query: () => '/providers/',
            providesTags: ['Provider'],
        }),
        approveProvider: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/providers/${id}/approve`,
                method: 'POST',
            }),
            invalidatesTags: ['Provider'],
        }),
        rejectProvider: builder.mutation<void, { id: number; reason: string }>({
            query: ({ id, reason }: { id: number; reason: string }) => ({
                url: `/providers/${id}/reject`,
                method: 'POST',
                body: { reason },
            }),
            invalidatesTags: ['Provider'],
        }),
        suspendProvider: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/providers/${id}/suspend`,
                method: 'POST',
            }),
            invalidatesTags: ['Provider'],
        }),
    }),
});

export const {
    useGetProvidersQuery,
    useApproveProviderMutation,
    useRejectProviderMutation,
    useSuspendProviderMutation
} = providerApi;
