import { api } from '#lib/api.ts';
import type { MyResponseSummaryDto } from '#lib/types.ts';

export const load = async () => ({
    responses: await api<MyResponseSummaryDto[]>('/responses/mine')
});
