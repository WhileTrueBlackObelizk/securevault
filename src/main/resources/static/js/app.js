/**
 * SecureVault — Frontend Application
 * Communicates with the Spring Boot REST API via JWT-authenticated fetch calls.
 */
(() => {
    'use strict';

    // ── State ──────────────────────────────────────────────────────
    let token    = localStorage.getItem('sv_token');
    let username = localStorage.getItem('sv_user');

    // ── DOM refs ───────────────────────────────────────────────────
    const $  = (s) => document.querySelector(s);
    const $$ = (s) => document.querySelectorAll(s);

    const authScreen   = $('#auth-screen');
    const vaultScreen  = $('#vault-screen');
    const loginForm    = $('#login-form');
    const registerForm = $('#register-form');
    const entryForm    = $('#entry-form');
    const modalOverlay = $('#modal-overlay');
    const entriesGrid  = $('#entries-grid');
    const emptyState   = $('#empty-state');
    const toastEl      = $('#toast');

    // ── API helper ─────────────────────────────────────────────────
    async function api(path, { method = 'GET', body } = {}) {
        const headers = { 'Content-Type': 'application/json' };
        if (token) headers['Authorization'] = `Bearer ${token}`;

        const res = await fetch(`/api${path}`, {
            method,
            headers,
            body: body ? JSON.stringify(body) : undefined,
        });

        if (res.status === 204) return null;

        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Request failed');
        return data;
    }

    // ── Toast ──────────────────────────────────────────────────────
    function toast(msg, type = 'success') {
        toastEl.textContent = msg;
        toastEl.className = `toast ${type} visible`;
        setTimeout(() => toastEl.classList.remove('visible'), 3000);
    }

    // ── Screen switching ───────────────────────────────────────────
    function showVault() {
        authScreen.classList.remove('active');
        vaultScreen.classList.add('active');
        $('#user-greeting').textContent = `Hello, ${username}`;
        loadEntries();
    }

    function showAuth() {
        vaultScreen.classList.remove('active');
        authScreen.classList.add('active');
        token = null;
        username = null;
        localStorage.removeItem('sv_token');
        localStorage.removeItem('sv_user');
    }

    // ── Auth tabs ──────────────────────────────────────────────────
    $$('.auth-tabs .tab').forEach(tab => {
        tab.addEventListener('click', () => {
            $$('.auth-tabs .tab').forEach(t => t.classList.remove('active'));
            tab.classList.add('active');

            const target = tab.dataset.tab;
            loginForm.classList.toggle('active', target === 'login');
            registerForm.classList.toggle('active', target === 'register');
        });
    });

    // ── Login ──────────────────────────────────────────────────────
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const errEl = $('#login-error');
        errEl.textContent = '';

        try {
            const data = await api('/auth/login', {
                method: 'POST',
                body: {
                    username: $('#login-username').value.trim(),
                    password: $('#login-password').value,
                },
            });
            token = data.token;
            username = data.username;
            localStorage.setItem('sv_token', token);
            localStorage.setItem('sv_user', username);
            toast('Vault unlocked');
            showVault();
        } catch (err) {
            errEl.textContent = err.message;
        }
    });

    // ── Register ───────────────────────────────────────────────────
    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const errEl = $('#register-error');
        errEl.textContent = '';

        try {
            const data = await api('/auth/register', {
                method: 'POST',
                body: {
                    username: $('#reg-username').value.trim(),
                    email:    $('#reg-email').value.trim(),
                    password: $('#reg-password').value,
                },
            });
            token = data.token;
            username = data.username;
            localStorage.setItem('sv_token', token);
            localStorage.setItem('sv_user', username);
            toast('Vault created');
            showVault();
        } catch (err) {
            errEl.textContent = err.message;
        }
    });

    // ── Logout ─────────────────────────────────────────────────────
    $('#logout-btn').addEventListener('click', () => {
        showAuth();
        toast('Signed out', 'success');
    });

    // ── Load entries ───────────────────────────────────────────────
    let allEntries = [];

    async function loadEntries(category = '') {
        try {
            const path = category ? `/vault?category=${category}` : '/vault';
            allEntries = await api(path);
            renderEntries(allEntries);
        } catch {
            toast('Failed to load entries', 'error');
        }
    }

    function renderEntries(entries) {
        entriesGrid.innerHTML = '';
        emptyState.classList.toggle('visible', entries.length === 0);

        entries.forEach(entry => {
            const card = document.createElement('div');
            card.className = 'entry-card';
            card.addEventListener('click', () => openEditModal(entry));

            const masked = '•'.repeat(Math.min(entry.content.length, 24));
            const dateStr = new Date(entry.updatedAt).toLocaleDateString('en-US', {
                month: 'short', day: 'numeric', year: 'numeric',
            });

            let urlHtml = '';
            if (entry.url) {
                try {
                    const host = new URL(entry.url).hostname;
                    urlHtml = `<a class="entry-card-url" href="${entry.url}" target="_blank" rel="noopener" onclick="event.stopPropagation()">
                        <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>
                        ${host}
                    </a>`;
                } catch { /* ignore invalid URLs */ }
            }

            card.innerHTML = `
                <div class="entry-card-header">
                    <span class="entry-card-title">${escapeHtml(entry.title)}</span>
                    <span class="entry-card-category" data-cat="${entry.category}">${entry.category}</span>
                </div>
                <div class="entry-card-preview">${masked}</div>
                <div class="entry-card-meta">
                    <span>${dateStr}</span>
                    ${urlHtml}
                </div>
            `;
            entriesGrid.appendChild(card);
        });
    }

    // ── Category filters ───────────────────────────────────────────
    $$('.chip').forEach(chip => {
        chip.addEventListener('click', () => {
            $$('.chip').forEach(c => c.classList.remove('active'));
            chip.classList.add('active');
            loadEntries(chip.dataset.category);
        });
    });

    // ── Modal ──────────────────────────────────────────────────────
    function openModal() {
        modalOverlay.classList.add('active');
    }

    function closeModal() {
        modalOverlay.classList.remove('active');
        entryForm.reset();
        $('#entry-id').value = '';
        $('#delete-entry-btn').style.display = 'none';
        $('#modal-title').textContent = 'New Entry';
    }

    $('#add-entry-btn').addEventListener('click', () => {
        closeModal();  // reset
        openModal();
    });

    $('#modal-close').addEventListener('click', closeModal);
    $('#cancel-modal').addEventListener('click', closeModal);

    modalOverlay.addEventListener('click', (e) => {
        if (e.target === modalOverlay) closeModal();
    });

    function openEditModal(entry) {
        $('#modal-title').textContent = 'Edit Entry';
        $('#entry-id').value       = entry.id;
        $('#entry-title').value    = entry.title;
        $('#entry-category').value = entry.category;
        $('#entry-url').value      = entry.url || '';
        $('#entry-content').value  = entry.content;
        $('#delete-entry-btn').style.display = 'inline-flex';
        openModal();
    }

    // ── Save entry ─────────────────────────────────────────────────
    entryForm.addEventListener('submit', async (e) => {
        e.preventDefault();

        const id = $('#entry-id').value;
        const body = {
            title:    $('#entry-title').value.trim(),
            category: $('#entry-category').value,
            url:      $('#entry-url').value.trim() || null,
            content:  $('#entry-content').value,
        };

        try {
            if (id) {
                await api(`/vault/${id}`, { method: 'PUT', body });
                toast('Entry updated');
            } else {
                await api('/vault', { method: 'POST', body });
                toast('Entry created');
            }
            closeModal();
            loadEntries();
        } catch (err) {
            toast(err.message, 'error');
        }
    });

    // ── Delete entry ───────────────────────────────────────────────
    $('#delete-entry-btn').addEventListener('click', async () => {
        const id = $('#entry-id').value;
        if (!id) return;
        if (!confirm('Delete this entry permanently?')) return;

        try {
            await api(`/vault/${id}`, { method: 'DELETE' });
            toast('Entry deleted');
            closeModal();
            loadEntries();
        } catch (err) {
            toast(err.message, 'error');
        }
    });

    // ── Utilities ──────────────────────────────────────────────────
    function escapeHtml(str) {
        const div = document.createElement('div');
        div.textContent = str;
        return div.innerHTML;
    }

    // ── Keyboard shortcut ──────────────────────────────────────────
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') closeModal();
    });

    // ── Init ───────────────────────────────────────────────────────
    if (token && username) {
        showVault();
    }
})();
