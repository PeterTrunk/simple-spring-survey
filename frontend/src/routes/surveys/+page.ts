import { api } from '#lib/api.ts';
import type { SurveySummaryDto } from '#lib/types.ts';

export const load = async () => ({
    surveys: await api<SurveySummaryDto[]>('/surveys')
});
