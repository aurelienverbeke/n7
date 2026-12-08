

<style>
	*, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }

	:global(body) {
		font-family: 'Roboto Condensed', sans-serif;
		background: #e8dcc8;
		color: #3c2a2a;
		padding: 2rem;
		user-select: none;
	}

	h1.page-title {
		text-align: center;
		font-size: 1.4rem;
		font-weight: 700;
		letter-spacing: 0.15em;
		text-transform: uppercase;
		margin-bottom: 2rem;
		color: #3c2a2a;
	}

	.filter-bar {
		display: flex;
		flex-wrap: wrap;
		gap: 0.5rem;
		justify-content: center;
		margin-bottom: 2rem;
	}

	.filter-btn {
		font-family: 'Roboto Condensed', sans-serif;
		font-size: 0.7rem;
		font-weight: 700;
		letter-spacing: 0.1em;
		text-transform: uppercase;
		padding: 0.35rem 0.85rem;
		border-radius: 999px;
		border: 2px solid transparent;
		cursor: pointer;
		transition: opacity 0.2s, transform 0.1s;
		color: #fff;
	}
	.filter-btn:hover { opacity: 0.85; }
	.filter-btn.active { border-color: #3c2a2a; transform: scale(1.05); }
	.filter-btn[data-color="all"]			 { background: #3c2a2a; }
	.filter-btn[data-color="brown"]		 { background: rgb(134,74,24); }
	.filter-btn[data-color="lightBlue"] { background: #85929b; }
	.filter-btn[data-color="purple"]		{ background: #89657f; }
	.filter-btn[data-color="orange"]		{ background: #e08f60; }
	.filter-btn[data-color="red"]			 { background: #ea6661; }
	.filter-btn[data-color="yellow"]		{ background: #efc76f; color: #3c2a2a; }
	.filter-btn[data-color="green"]		 { background: #90ae96; }
	.filter-btn[data-color="blue"]			{ background: #60789c; }
	.filter-btn[data-color="railroad"]	{ background: #4a4a4a; }
	.filter-btn[data-color="utility"]	 { background: #2d7a9a; }

	.cards-grid {
		display: flex;
		flex-wrap: wrap;
		gap: 1.25rem;
		justify-content: center;
	}

	
</style>

<script>
	// Données constantes (peuvent être déplacées dans un fichier .js à part)
	const M = (n) => 'Ⓜ' + n;
	
	const PROPERTIES = [
		{ name: "Mediterranean Avenue", color: "brown", price: 60, rents: [2, 10, 30, 90, 160, 250], house: 50, mortgage: 30 },
		{ name: "Baltic Avenue", color: "brown", price: 60, rents: [4, 20, 60, 180, 320, 450], house: 50, mortgage: 30 },
		{ name: "Oriental Avenue", color: "lightBlue", price: 100, rents: [6, 30, 90, 270, 400, 550], house: 50, mortgage: 50 },
		{ name: "Vermont Avenue", color: "lightBlue", price: 100, rents: [6, 30, 90, 270, 400, 550], house: 50, mortgage: 50 },
		{ name: "Connecticut Avenue", color: "lightBlue", price: 120, rents: [8, 40, 100, 300, 450, 600], house: 50, mortgage: 60 },
		{ name: "St. Charles Place", color: "purple", price: 140, rents: [10, 50, 150, 450, 625, 750], house: 100, mortgage: 70 },
		{ name: "States Avenue", color: "purple", price: 140, rents: [10, 50, 150, 450, 625, 750], house: 100, mortgage: 70 },
		{ name: "Virginia Avenue", color: "purple", price: 160, rents: [12, 60, 180, 500, 700, 900], house: 100, mortgage: 80 },
		{ name: "St. James Place", color: "orange", price: 180, rents: [14, 70, 200, 550, 750, 950], house: 100, mortgage: 90 },
		{ name: "Tennessee Avenue", color: "orange", price: 180, rents: [14, 70, 200, 550, 750, 950], house: 100, mortgage: 90 },
		{ name: "New York Avenue", color: "orange", price: 200, rents: [16, 80, 220, 600, 800, 1000], house: 100, mortgage: 100 },
		{ name: "Kentucky Avenue", color: "red", price: 220, rents: [18, 90, 250, 700, 875, 1050], house: 150, mortgage: 110 },
		{ name: "Indiana Avenue", color: "red", price: 220, rents: [18, 90, 250, 700, 875, 1050], house: 150, mortgage: 110 },
		{ name: "Illinois Avenue", color: "red", price: 240, rents: [20, 100, 300, 750, 925, 1100], house: 150, mortgage: 120 },
		{ name: "Atlantic Avenue", color: "yellow", price: 260, rents: [22, 110, 330, 800, 975, 1150], house: 150, mortgage: 130 },
		{ name: "Ventnor Avenue", color: "yellow", price: 260, rents: [22, 110, 330, 800, 975, 1150], house: 150, mortgage: 130 },
		{ name: "Marvin Gardens", color: "yellow", price: 280, rents: [24, 120, 360, 850, 1025, 1200], house: 150, mortgage: 140 },
		{ name: "Pacific Avenue", color: "green", price: 300, rents: [26, 130, 390, 900, 1100, 1275], house: 200, mortgage: 150 },
		{ name: "North Carolina Avenue", color: "green", price: 300, rents: [26, 130, 390, 900, 1100, 1275], house: 200, mortgage: 150 },
		{ name: "Pennsylvania Avenue", color: "green", price: 320, rents: [28, 150, 450, 1000, 1200, 1400], house: 200, mortgage: 160 },
		{ name: "Park Place", color: "blue", price: 350, rents: [35, 175, 500, 1100, 1300, 1500], house: 200, mortgage: 175 },
		{ name: "Boardwalk", color: "blue", price: 400, rents: [50, 200, 600, 1400, 1700, 2000], house: 200, mortgage: 200 },
	];

	const RAILROADS = ["Reading Railroad", "Pennsylvania Railroad", "B & O Railroad", "Short Line Railroad"];
	const UTILITIES = [
		{ name: "Electric Company", type: "electric", mortgage: 75 },
		{ name: "Water Works", type: "water", mortgage: 75 }
	];

	const RENT_LABELS = ["Loyer", "1 Maison", "2 Maisons", "3 Maisons", "4 Maisons", "Hôtel"];
	const FILTERS = ["all", "brown", "lightBlue", "purple", "orange", "red", "yellow", "green", "blue", "railroad", "utility"];

	// --- Logique Svelte 5 ---
	let activeFilter = $state("all");

	// On combine tout dans une liste dérivée pour le rendu
	const allCards = [
		...PROPERTIES.map(p => ({ ...p, type: 'property' })),
		...RAILROADS.map(r => ({ name: r, type: 'railroad', color: 'railroad' })),
		...UTILITIES.map(u => ({ ...u, color: 'utility' }))
	];

	const filteredCards = $derived(
		activeFilter === "all" ? allCards : allCards.filter(c => c.color === activeFilter)
	);
</script>

<h1 class="page-title">Property Cards</h1>

<div class="filter-bar">
	{#each FILTERS as color}
		<button 
			class="filter-btn {activeFilter === color ? 'active' : ''}" 
			data-color={color}
			onclick={() => {activeFilter = color}}
		>
			{color}
		</button>
	{/each}
</div>

<div class="cards-grid">
	{#each filteredCards as card}
		<div class="card" data-color={card.color}>
			<div class="card-band band-{card.color}">
				{#if card.type === 'railroad'}
					<svg class="band-svg" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="3" width="16" height="12" rx="3"/><line x1="4" y1="9" x2="20" y2="9"/><line x1="9" y1="3" x2="9" y2="9"/><line x1="15" y1="3" x2="15" y2="9"/><circle cx="8.5" cy="12" r="1" fill="#fff" stroke="none"/><circle cx="15.5" cy="12" r="1" fill="#fff" stroke="none"/><path d="M7 15l-2 4M17 15l2 4M6 19h12"/></svg>
				{:else if card.type === 'electric'}
					<svg class="band-svg" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M13 2L4.5 13H12L11 22l8.5-11H12L13 2z" fill="rgba(255,255,255,0.3)"/></svg>
				{:else if card.type === 'water'}
					<svg class="band-svg" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2C7 9 5 13 5 16a7 7 0 0 0 14 0c0-3-2-7-7-14z" fill="rgba(255,255,255,0.3)"/><path d="M9.5 17.5a3 3 0 0 0 4 0"/></svg>
				{/if}
			</div>

			<div class="card-body">
				<div class="card-name">{card.name.toUpperCase()}</div>
				<div class="card-subtitle">Titre de propriété</div>
				<div class="divider"></div>

				{#if card.type === 'property'}
					<table class="rent-table"><tbody><tr><td>Prix</td><td>{M(card.price)}</td></tr></tbody></table>
					<div class="divider"></div>
					<table class="rent-table">
						<tbody>
						{#each card.rents as rent, i}
							<tr class={i === 0 ? 'highlight' : ''}>
								<td>{RENT_LABELS[i]}</td>
								<td>{M(rent)}</td>
							</tr>
						{/each}
						</tbody>
					</table>
					<div class="divider"></div>
					<table class="rent-table"><tbody>
						<tr><td>Prix des maisons</td><td>{M(card.house)} chacun</td></tr>
						<tr><td>Prix des hôtels</td><td>{M(card.house)} chacun<br/>(+ 4 maisons)</td></tr>
					</tbody></table>
					<div class="card-footer">Hypothèque <strong>{M(card.mortgage)}</strong></div>

				{:else if card.type === 'railroad'}
					<table class="rent-table"><tbody><tr><td>Prix</td><td>{M(200)}</td></tr></tbody></table>
					<div class="divider"></div>
					<table class="rent-table"><tbody>
						<tr class="highlight"><td>1 gare</td><td>{M(25)}</td></tr>
						<tr><td>2 gares</td><td>{M(50)}</td></tr>
						<tr><td>3 gares</td><td>{M(100)}</td></tr>
						<tr><td>4 gares</td><td>{M(200)}</td></tr>
					</tbody></table>
					<div class="card-footer">Hypothèque <strong>{M(100)}</strong></div>

				{:else}
					<table class="rent-table"><tbody><tr><td>Prix</td><td>{M(150)}</td></tr></tbody></table>
					<div class="divider"></div>
					<div class="card-note">
						Si on possède <strong>1</strong> service public :<br>
						<strong>4×</strong> le total des dés
					</div>
					<div class="divider" style="opacity:0.15"></div>
					<div class="card-note">
						Si on possède <strong>2</strong> services publics :<br>
						<strong>10×</strong> le total des dés
					</div>
					<div class="card-footer">Hypothèque <strong>{M(card.mortgage)}</strong></div>
				{/if}
			</div>
		</div>
	{/each}
</div>