<script lang="ts">
	import { get } from 'svelte/store';
	import { onMount } from 'svelte';
	import { tokenAuth } from '$lib/stores/auth';

	let inputId: HTMLInputElement;

	let parties = $state([]);

	async function chargerParties() {
		try {
			
			const token = get(tokenAuth);

			const res = await fetch('/partie/lister', {
				method: 'GET',
				headers: {
					'Authorization': `Bearer ${token}`
				}
			});
			console.log(token);

			if (res.ok) {
				parties = await res.json();
				console.log(parties);
			} else {
				console.error("Erreur chargement parties");
			}
		} catch (e) {
			console.error(e);
		}
	}
	
	onMount(() => {
		chargerParties();
	});

	async function creerPartie() {
		const token = get(tokenAuth);
		const res = await fetch('/partie/creer', {
			method: 'POST',
			headers: {
				'Authorization': `Bearer ${token}`
			}
		});
		console.log(res);
		if (res.ok) {
			const id = await res.json();
			window.location.href = `/plateau.html`;
		} else {
			console.error("Erreur création partie");
		}
	}


	async function rejoindrePartie() {
		const id = inputId.value.trim();
		if (!id) return;
		const token = get(tokenAuth);
		const res =fetch(`/partie/rejoindre?id_partie=${id}`, {
			method: 'POST',
			headers: {
				'Authorization': `Bearer ${token}`
			}
		});
		if (res.ok) {
			window.location.href = `/plateau.html`;
		} else {
			alert("Partie introuvable ou accès refusé.");
		}
	}

	async function deconnexion() {
		try {
			const res = await fetch('/auth/deconnexion', {
				method: 'GET',
				headers: {
					'Authorization': `Bearer ${$tokenAuth}`
				}
			});
			tokenAuth.logout();
			window.location.href = '/connexion.html';
		} catch (e) {
			tokenAuth.logout();
			window.location.href = '/connexion.html';
		}
	}
</script>

<style>
	* {
		box-sizing: border-box;
		margin: 0;
		padding: 0;
	}

	.page {
		min-height: 100vh;
		background: #f7f5f2;
		font-family: "Roboto", sans-serif;
	}

	/* ── Header ── */
	.header {
		background: #ffffff;
		border-bottom: 1px solid #e8e5e0;
		padding: 0 40px;
		height: 60px;
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.logo {
		display: flex;
		align-items: center;
		gap: 10px;
	}

	.logo-icon {
		width: 36px;
		height: 36px;
		background: #3c2a2a;
		border-radius: 6px;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.logo-text {
		font-size: 17px;
		font-weight: 500;
		color: #1a1a1a;
		letter-spacing: 0.3px;
	}

	.deconnexion-btn {
		font-family: "Roboto", sans-serif;
		background: none;
		border: 1px solid #d0cbc4;
		border-radius: 6px;
		padding: 6px 14px;
		font-size: 13px;
		color: #666;
		cursor: pointer;
		transition: background 0.15s, color 0.15s;
	}

	.deconnexion-btn:hover {
		background: #f2ede8;
		color: #3c2a2a;
		border-color: #3c2a2a;
	}

	/* ── Contenu principal ── */
	.main {
		max-width: 620px;
		margin: 0 auto;
		padding: 36px 20px;
		display: flex;
		flex-direction: column;
		gap: 28px;
	}

	.section-label {
		font-size: 11px;
		font-weight: 600;
		color: #a09890;
		letter-spacing: 1.2px;
		text-transform: uppercase;
		margin-bottom: 10px;
	}

	.card {
		background: white;
		border: 1px solid #e8e5e0;
		border-radius: 12px;
		box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
		overflow: hidden;
	}

	/* ── Boutons lignes ── */
	.card-row {
		font-family: "Roboto", sans-serif;
		width: 100%;
		background: none;
		border: none;
		border-bottom: 1px solid #f0ece8;
		padding: 14px 18px;
		font-size: 13px;
		color: #1a1a1a;
		cursor: pointer;
		display: flex;
		align-items: center;
		gap: 14px;
		transition: background 0.15s;
		text-align: left;
	}

	.card-row:last-child {
		border-bottom: none;
	}

	.card-row:hover {
		background: #faf7f4;
	}

	.row-icon {
		width: 32px;
		height: 32px;
		border-radius: 8px;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.row-icon.dark { background: #3c2a2a; }
	.row-icon.mid  { background: #7a5c3a; }

	.row-text .main-label {
		font-weight: 500;
		font-size: 13px;
		color: #1a1a1a;
	}

	.row-text .sub-label {
		font-size: 11px;
		color: #aaa;
		margin-top: 2px;
	}

	/* ── Saisie ID ── */
	.id-row {
		padding: 14px 18px;
		display: flex;
		gap: 8px;
		align-items: center;
	}

	.id-input {
		flex: 1;
		border: 1px solid #e0dbd5;
		border-radius: 7px;
		padding: 9px 12px;
		font-size: 12px;
		font-family: monospace;
		color: #333;
		background: #faf8f5;
		outline: none;
		letter-spacing: 0.5px;
	}

	.id-input:focus {
		border-color: #3c2a2a;
	}

	.id-btn {
		font-family: "Roboto", sans-serif;
		background: #3c2a2a;
		color: white;
		border: none;
		border-radius: 7px;
		padding: 9px 16px;
		font-size: 12px;
		cursor: pointer;
		font-weight: 500;
		white-space: nowrap;
		transition: opacity 0.15s;
	}

	.id-btn:hover {
		opacity: 0.85;
	}

	/* ── Badges parties ── */
	.partie-badge {
		margin-left: auto;
		font-size: 10px;
		background: #f0ece8;
		color: #7a5c3a;
		border-radius: 20px;
		padding: 3px 9px;
		font-weight: 500;
		white-space: nowrap;
	}

	.partie-badge.active {
		background: #e8f5e9;
		color: #388e3c;
	}
</style>

<div class="page">
	<!-- Header -->
	<header class="header">
		<div class="logo">
			<div class="logo-icon">
				<svg viewBox="0 0 40 40" width="26" height="26" fill="none" xmlns="http://www.w3.org/2000/svg">
					<rect x="5" y="28" width="30" height="5" rx="2" fill="white"/>
					<rect x="12" y="10" width="16" height="18" rx="1" fill="white"/>
					<rect x="12" y="22" width="16" height="3" fill="rgba(255,255,255,0.35)"/>
				</svg>
			</div>
			<span class="logo-text">Monopoly</span>
		</div>
		<button class="deconnexion-btn" onclick={deconnexion} type="button">Déconnexion</button>
	</header>

	<!-- Contenu -->
	<main class="main">

		<!-- Créer une partie -->
		<div>
			<div class="section-label">Nouvelle partie</div>
			<div class="card">
				<button class="card-row" onclick={creerPartie} type="button">
					<div class="row-icon dark">
						<svg viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
							<path d="M8 2v12M2 8h12" stroke="white" stroke-width="2" stroke-linecap="round"/>
						</svg>
					</div>
					<div class="row-text">
						<div class="main-label">Créer une nouvelle partie</div>
						<div class="sub-label">Vous serez l'hôte de la partie</div>
					</div>
				</button>
			</div>
		</div>

		<!-- Rejoindre via ID -->
		<div>
			<div class="section-label">Rejoindre via un identifiant</div>
			<div class="card">
				<div class="id-row">
					<input
						class="id-input"
						type="text"
						placeholder="Ex : a3f9c2…"
						bind:this={inputId}
					/>
					<button class="id-btn" onclick={rejoindrePartie} type="button">Rejoindre</button>
				</div>
			</div>
		</div>

		<!-- Mes parties en cours -->
		<div>
			<div class="section-label">Mes parties en cours</div>
			<div class="card">
				
			{#if parties.length === 0}
				<div class="card-row">
					<div class="row-text">
						<div class="main-label">Aucune partie en cours</div>
						<div class="sub-label">Créez ou rejoignez une partie</div>
					</div>
				</div>
			{:else}
				{#each parties as partie}
					<button
						class="card-row"
						type="button"
						onclick={() => window.location.href = `/plateau.html?id=${partie.id}`}
					>
						<div class="row-icon mid">
							<svg viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
								<circle cx="8" cy="8" r="6" stroke="white" stroke-width="1.5"/>
								<path d="M8 5v3.5l2.5 1.5" stroke="white" stroke-width="1.5" stroke-linecap="round"/>
							</svg>
						</div>

						<div class="row-text">
							<div class="main-label">
								Partie #{partie.id}
							</div>

							<div class="sub-label">
								{partie.nbJoueurs} joueurs · {partie.portefeuille}$
							</div>
						</div>

						<span class="partie-badge {partie.enCours ? 'active' : ''}">
							{partie.enCours ? 'En cours' : 'Terminée'}
						</span>
					</button>
				{/each}
			{/if}
			</div>
		</div>

	</main>
</div>