import { apiSlice } from './apiSlice';

export interface AppConfig {
    commission_percentage: number;
    app_name: string;
    support_email: string;
    terms: string;
    privacy: string;
    razorpay_key_id?: string;
    razorpay_key_secret?: string;
}

export interface Category {
    id: number;
    name: string;
    icon?: string;
}

export const settingsApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getConfig: builder.query<AppConfig, void>({
            query: () => '/settings/config',
        }),
        updateConfig: builder.mutation<void, Partial<AppConfig>>({
            query: (body: Partial<AppConfig>) => ({
                url: '/settings/config',
                method: 'POST',
                body,
            }),
        }),
        getCategories: builder.query<Category[], void>({
            query: () => '/settings/categories',
        }),
        addCategory: builder.mutation<Category, { name: string; icon?: string }>({
            query: (body: { name: string; icon?: string }) => ({
                url: '/settings/categories',
                method: 'POST',
                body,
            }),
        }),
    }),
});

export const {
    useGetConfigQuery,
    useUpdateConfigMutation,
    useGetCategoriesQuery,
    useAddCategoryMutation
} = settingsApi;
