<script lang="ts">
    import { Eye, Pencil } from '@lucide/svelte';

    let { data } = $props();

    const fmt = (iso: string) => new Date(iso).toLocaleString('hu-HU');
</script>

<h1>Kitöltéseim</h1>

{#if data.responses.length === 0}
    <p>Még nem töltöttél ki kérdőívet.</p>
{:else}
    <table>
        <thead>
            <tr>
                <th>Kérdőív</th>
                <th>Kitöltve</th>
                <th>Utoljára módosítva</th>
                <th></th>
            </tr>
        </thead>
        <tbody>
            {#each data.responses as r (r.id)}
                <tr>
                    <td>{r.surveyTitle}</td>
                    <td>{fmt(r.submittedAt)}</td>
                    <td>{r.updatedAt !== r.submittedAt ? fmt(r.updatedAt) : '–'}</td>
                    <td class="actions">
                        <a href="/responses/{r.id}" title="Megtekintés" class="icon-btn"><Eye size={16} /></a>
                        <a href="/s/{r.shareCode}" title="Szerkesztés" class="icon-btn"><Pencil size={16} /></a>
                    </td>
                </tr>
            {/each}
        </tbody>
    </table>
{/if}

<style>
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
        gap: 0.75rem;
    }
</style>
