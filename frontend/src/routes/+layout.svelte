<script lang="ts">
  import { page } from '$app/state';
  import { auth, logout } from '#lib/auth.svelte.ts';
  import { LogOut } from '@lucide/svelte';

  let { children } = $props();

  const isActive = (path: string) => page.url.pathname.startsWith(path);
</script>

<header>
  <a class="brand" href="/surveys">SSS</a>
  <nav>
    <a href="/surveys" class:active={isActive('/surveys')}>Saját kérdőíveim</a>
    <a href="/responses" class:active={isActive('/responses')}>Kitöltéseim</a>
  </nav>

  <span class="user">Bejelentkezve: {auth.username}</span>

  <button class="logout-btn" onclick={logout}>
    <LogOut size={16} /> Kijelentkezés
  </button>
</header>

<main>
  {@render children()}
</main>

<style>
  :global(body) {
    margin: 0;
    font-family: system-ui, sans-serif;
    background: #f6f7f9;
    color: #1d2330;
  }

  :global(.icon-btn) {
    background: #2f5bea;
    color: white;
    padding: 0.5rem 1rem;
    border-radius: 6px;
    text-decoration: none;
    display: inline-flex;
    align-items: center;
    gap: 0.35rem;
    border-radius: 6px;
    cursor: pointer;
  }

  :global(.icon-btn:hover) {
    background: #00c8ff;
  }

  :global(.icon-btn.danger) {
    color: #b3261e;
  }

  :global(.primary) {
    display: inline-flex;
    align-items: center;
    gap: 0.35rem;
  }

  header {
    display: flex;
    align-items: center;
    gap: 1.5rem;
    padding: 0.75rem 1.5rem;
    background: white;
    border-bottom: 1px solid #e3e6eb;
  }

  .brand {
    font-weight: 700;
    font-size: 1.25rem;
    text-decoration: none;
    color: inherit;
  }

  nav {
    display: flex;
    gap: 1rem;
    flex: 1;
  }
  nav a {
    color: #445;
    text-decoration: none;
    padding: 0.25rem 0;
  }

  nav a.active {
    color: #2f5bea;
    border-bottom: 2px solid #2f5bea;
  }

  .user {
    color: #667;
  }

  .logout-btn {
    background: #2f5bea;
    padding: 0.5rem 1rem;
    border-radius: 6px;
    text-decoration: none;
    cursor: pointer;
  }

  .logout-btn:hover {
    background: #00c8ff;
  }

  main {
    max-width: 960px;
    margin: 2rem auto;
    padding: 0 1rem;
  }
</style>
