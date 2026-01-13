import { apiSlice } from './apiSlice';

export interface DashboardStats {
    users: { total: number; trend: number };
    providers: { total: number; trend: number };
    services: { total: number; trend: number };
    orders: { total: number; trend: number };
}

export interface MonthlyOrderData {
    month: string;
    orders: number;
}

export interface RevenueTrendData {
    date: string;
    revenue: number;
}

export const adminApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getStats: builder.query<DashboardStats, void>({
            query: () => '/admin/stats',
            providesTags: ['Stats'],
        }),
        getMonthlyOrders: builder.query<MonthlyOrderData[], void>({
            query: () => '/admin/orders/monthly',
        }),
        getRevenueTrends: builder.query<RevenueTrendData[], void>({
            query: () => '/admin/revenue/trends',
        }),
    }),
});

export const {
    useGetStatsQuery,
    useGetMonthlyOrdersQuery,
    useGetRevenueTrendsQuery
} = adminApi;
