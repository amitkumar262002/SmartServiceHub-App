import { apiSlice } from './apiSlice';

export interface Service {
    id: number;
    name: string;
    category: string;
    price: number;
    status: string;
    isFeatured: boolean;
}

export const serviceApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getServices: builder.query<Service[], void>({
            query: () => '/services/',
            providesTags: ['Service'],
        }),
        approveService: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/services/${id}/approve`,
                method: 'POST',
            }),
            invalidatesTags: ['Service'],
        }),
        rejectService: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/services/${id}/reject`,
                method: 'POST',
            }),
            invalidatesTags: ['Service'],
        }),
        toggleFeatured: builder.mutation<void, { id: number; isFeatured: boolean }>({
            query: ({ id, isFeatured }: { id: number; isFeatured: boolean }) => ({
                url: `/services/${id}/featured`,
                method: 'POST',
                body: { isFeatured },
            }),
            invalidatesTags: ['Service'],
        }),
    }),
});

export const {
    useGetServicesQuery,
    useApproveServiceMutation,
    useRejectServiceMutation,
    useToggleFeaturedMutation
} = serviceApi;
