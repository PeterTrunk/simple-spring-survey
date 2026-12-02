<script lang="ts">
  import { page } from '$app/state';
</script>

<h1>Hiba történt</h1>
<p>{page.error?.message ?? 'Ismeretlen hiba'}</p>
<p><a href="/surveys">Vissza a kérdőíveimhez</a></p>
