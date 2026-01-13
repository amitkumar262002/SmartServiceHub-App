import { apiSlice } from './apiSlice';

export interface User {
    id: number;
    name: string;
    email: string;
    role: string;
    status: string;
    joinedAt: string;
    avatar?: string;
    phone?: string;
}

export const userApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getUsers: builder.query<User[], string | void>({
            query: (search: string) => search ? `/users/?search=${search}` : '/users/',
            providesTags: ['User'],
        }),
        blockUser: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/users/${id}/block`,
                method: 'POST',
            }),
            invalidatesTags: ['User'],
        }),
        unblockUser: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/users/${id}/unblock`,
                method: 'POST',
            }),
            invalidatesTags: ['User'],
        }),
        deleteUser: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/users/${id}`,
                method: 'DELETE',
            }),
            invalidatesTags: ['User'],
        }),
    }),
});

export const {
    useGetUsersQuery,
    useBlockUserMutation,
    useUnblockUserMutation,
    useDeleteUserMutation
} = userApi;
