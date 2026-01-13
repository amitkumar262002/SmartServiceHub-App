import { apiSlice } from './apiSlice';

export interface Payout {
    id: number;
    provider: string;
    totalEarnings: number;
    commission: number;
    netPayout: number;
    status: string;
    transactionId?: string;
}

export interface PaymentStats {
    totalCommission: number;
    pendingPayouts: number;
    processedPayouts: number;
}

export const paymentApi = apiSlice.injectEndpoints({
    endpoints: (builder) => ({
        getPayouts: builder.query<Payout[], void>({
            query: () => '/payments/payouts',
        }),
        getPaymentStats: builder.query<PaymentStats, void>({
            query: () => '/payments/stats',
        }),
        processPayout: builder.mutation<void, number>({
            query: (id: number) => ({
                url: `/payments/payouts/${id}/process`,
                method: 'POST',
            }),
        }),
    }),
});

export const {
    useGetPayoutsQuery,
    useGetPaymentStatsQuery,
    useProcessPayoutMutation
} = paymentApi;
