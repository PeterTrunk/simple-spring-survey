<script lang="ts">
    import { refreshAll, goto } from '$app/navigation';
    import { api, ApiError } from '#lib/api.ts';
    import type { SurveySummaryDto, SurveyViewDto } from '#lib/types.ts';

    import { Plus, Lock, Link, Check, Power, PowerOff, Copy, Trash } from '@lucide/svelte';

    let { data } = $props();
    let error = $state<string | null>(null);
    let copied = $state<string | null>(null);

    const fmt = (iso: string | null) => (iso ? new Date(iso).toLocaleString('hu-HU') : '–');

    async function run(action: () => Promise<unknown>) {
        error = null;
        try {
            await action();
            await refreshAll(); // a load újrafut, a lista frissül
        } catch (e) {
            error = e instanceof ApiError ? e.message : 'Ismeretlen hiba';
        }
    }

    const toggle = (s: SurveySummaryDto) =>
        run(() => api(`/surveys/${s.id}/enabled`, 'PATCH', { enabled: !s.enabled }));

    const duplicate = (s: SurveySummaryDto) =>
        run(async () => {
            const copy = await api<SurveyViewDto>(`/surveys/${s.id}/duplicate`, 'POST');
            await goto(`/surveys/${copy.id}`);
        });

    const remove = (s: SurveySummaryDto) => {
        if (confirm(`Biztosan törlöd: „${s.title}”? A kitöltések is törlődnek.`)) {
            run(() => api(`/surveys/${s.id}`, 'DELETE'));
        }
    };

    async function copyLink(s: SurveySummaryDto) {
        await navigator.clipboard.writeText(`${location.origin}/s/${s.shareCode}`);
        copied = s.shareCode;
        setTimeout(() => (copied = null), 1500);
    }

    function status(s: SurveySummaryDto) {
        if (!s.enabled) return 'Letiltva';
        if (s.expired) return 'Lejárt';
        if (s.maxResponses !== null && s.responseCount >= s.maxResponses) return 'Betelt';
        return 'Nyitott';
    }
</script>

<div class="head">
    <h1>Saját kérdőíveim</h1>
    <a class="icon-btn" href="/surveys/new"><Plus size={16} /> Új kérdőív</a> <!-- TODO: új survey készítő oldal -->
</div>

{#if error}<p class="error">{error}</p>{/if}

{#if data.surveys.length === 0}
    <p>Még nincs kérdőíved. Hozz létre egyet!</p>
{:else}
    <table>
        <thead>
            <tr>
                <th>Cím</th>
                <th>Állapot</th>
                <th>Kitöltések</th>
                <th>Lejárat</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
            {#each data.surveys as s (s.id)}
                <tr>
                    <td>
                        <a href="/surveys/{s.id}">{s.title}</a>
                        {#if s.hasPassword}
                            <span class="lock" title="Jelszóval védett"><Lock size={14} /></span>
                        {/if}
                    </td>
                    <td>
                        <span class="badge" class:closed={status(s) !== 'Nyitott'}>{status(s)}</span>
                    </td>
                    <td>
                        <a href="/surveys/{s.id}/responses">
                            {s.responseCount}{s.maxResponses !== null ? ` / ${s.maxResponses}` : ''} <!-- TODO: adott survey kitöltései -->
                        </a>
                    </td>
                    <td>
                        {fmt(s.expiresAt)}
                    </td>
                    <td class="actions">
                        <button class="icon-btn" title="Link másolása" onclick={() => copyLink(s)}>
                            {#if copied === s.shareCode}
                                <Check size={16} />
                            {:else}
                                <Link size={16} />
                            {/if}
                        </button>

                        <button class="icon-btn" title={s.enabled ? 'Letiltás' : 'Engedélyezés'} onclick={() => toggle(s)}>
                            {#if s.enabled}
                                <PowerOff size={16} />
                            {:else}
                                <Power size={16} />
                            {/if}
                        </button>

                        <button class="icon-btn" title="Másolat készítése" onclick={() => duplicate(s)}>
                            <Copy size={16} />
                        </button>
                        
                        <button class="delete-btn" title="Törlés" onclick={() => remove(s)}>
                            <Trash size={16} />
                        </button>
                    </td>
                </tr>
            {/each}
        </tbody>
    </table>
{/if}

<style>
    .head {
        display: flex;
        justify-content: space-between;
        align-items: center;
    }

    table {
        width: 100%;
        border-collapse: collapse;
        background: white;
    }

    th, td {
        text-align: left;
        padding: 0.6rem;
        border-bottom: 1px solid #e3e6eb;
    }

    .actions {
        display: flex;
        gap: 0.3rem;
        flex-wrap: wrap;
    }

    .primary {
        background: #2f5bea;
        color: white;
        padding: 0.5rem 1rem;
        border-radius: 6px;
        text-decoration: none;
    }

    .delete-btn { 
        background: #b3261e;
        color: white;
        padding: 0.5rem 1rem;
        border-radius: 6px;
        text-decoration: none;
        cursor: pointer;
    }

    .delete-btn:hover {
       background: #f76d65 
    }

    .error { color: #b3261e; }

    .badge {
        padding: 0.15rem 0.5rem;
        border-radius: 999px;
        font-size: 0.85rem;
        background: #e8f5e9;
    }

    .lock {
        display: inline-flex;
        vertical-align: middle;
        margin-left: 0.25rem;
        color: #667;
    }

    .badge.closed { 
        background: #fdecea; 
    }
</style>
