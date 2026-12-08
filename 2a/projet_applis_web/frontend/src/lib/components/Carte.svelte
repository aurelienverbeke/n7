<script lang="ts">
        import type { ParametresCarte } from "$lib/types";

        let props : {parametres : ParametresCarte } = $props();

        const M = (n : number) => 'Ⓜ' + n;
</script>

<style>
        .card {
		width: 160px;
		background: #f3e7cd;
		border: 2px solid #3c2a2a;
		border-radius: 6px;
		overflow: hidden;
		display: flex;
		flex-direction: column;
		transition: transform 0.2s, box-shadow 0.2s;
		cursor: default;
	}
	.card:hover {
		transform: translateY(-4px) scale(1.03);
		box-shadow: 0 8px 20px rgba(60,42,42,0.25);
		z-index: 2;
	}
	.card.hidden { display: none; }

	.card-band {
		height: 44px;
		display: flex;
		align-items: center;
		justify-content: center;
		border-bottom: 2px solid #3c2a2a;
	}
	.band-brown		 { background: rgb(134,74,24); }
	.band-lightBlue { background: #85929b; }
	.band-purple		{ background: #89657f; }
	.band-orange		{ background: #e08f60; }
	.band-red			 { background: #ea6661; }
	.band-yellow		{ background: #efc76f; }
	.band-green		 { background: #90ae96; }
	.band-blue			{ background: #60789c; }
	.band-railroad	{ background: #4a4a4a; }
	.band-utility	 { background: #2d7a9a; }

	.band-svg {
		width: 26px;
		height: 26px;
	}

	.card-body {
		flex: 1;
		display: flex;
		flex-direction: column;
		padding: 0.5rem 0.6rem 0.6rem;
	}

	.card-name {
		font-size: 0.62rem;
		font-weight: 700;
		text-align: center;
		text-transform: uppercase;
		letter-spacing: 0.05em;
		line-height: 1.3;
		margin-bottom: 0.35rem;
		min-height: 2.2em;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.card-subtitle {
		font-size: 0.5rem;
		text-align: center;
		text-transform: uppercase;
		letter-spacing: 0.08em;
		color: #3c2a2a;
		margin-bottom: 0.5rem;
	}

	.divider {
		height: 1px;
		background: #3c2a2a;
		margin: 0.3rem 0;
		opacity: 0.35;
	}

	.rent-table {
		width: 100%;
		font-size: 0.5rem;
		border-collapse: collapse;
	}
	.rent-table tr td { padding: 0.12rem 0; line-height: 1.4; }
	.rent-table td:first-child { text-align: left; color: #5a3e3e; }
	.rent-table td:last-child	{ text-align: right; font-weight: 700; }
	.rent-table tr.highlight td { color: #3c2a2a; }

	.card-note {
		font-size: 0.47rem;
		line-height: 1.6;
		color: #5a3e3e;
		text-align: center;
		padding: 0.1rem 0;
	}
	.card-note strong { font-weight: 700; color: #3c2a2a; }

	.card-footer {
		font-size: 0.45rem;
		text-align: center;
		text-transform: uppercase;
		letter-spacing: 0.06em;
		margin-top: auto;
		padding-top: 0.4rem;
		color: #5a3e3e;
	}
	.card-footer strong { font-weight: 700; }
</style>

<div class="card" data-color={props.parametres.couleur}>
        <div class="card-band" style={`background: ${props.parametres.couleur}`}></div>

        <div class="card-body">
                <div class="card-name">{props.parametres.nom.toUpperCase()}</div>
                <div class="card-subtitle">Titre de propriété</div>
                <div class="divider"></div>

                {#if props.parametres.type === "propriete"}
                        <table class="rent-table"><tbody><tr><td>Prix</td><td>{M(props.parametres.prix)}</td></tr></tbody></table>
                        <div class="divider"></div>
                        <table class="rent-table">
                                <tbody>
                                <tr>
                                        <td>Loyer</td>
                                        <td>{M(props.parametres.loyers[0])}</td>
                                </tr>
                                <tr>
                                        <td>1 maison</td>
                                        <td>{M(props.parametres.loyers[1])}</td>
                                </tr>
                                <tr>
                                        <td>2 maisons</td>
                                        <td>{M(props.parametres.loyers[2])}</td>
                                </tr>
                                <tr>
                                        <td>3 maisons</td>
                                        <td>{M(props.parametres.loyers[3])}</td>
                                </tr>
                                <tr>
                                        <td>Hôtel</td>
                                        <td>{M(props.parametres.loyers[4])}</td>
                                </tr>
                                </tbody>
                        </table>
                        <div class="divider"></div>
                        <table class="rent-table">
				<tbody>
                                <tr><td>Prix des maisons</td><td>{M(props.parametres.prixMaison!)} chacun</td></tr>
                                <tr><td>Prix des hôtels</td><td>{M(props.parametres.prixHotel!)} chacun<br/>(+ 4 maisons)</td></tr>
                        	</tbody>
			</table>
                        <div class="card-footer">Hypothèque <strong>{M(props.parametres.prixHypotheque)}</strong></div>

                {:else if props.parametres.type === "gare"}
                        <table class="rent-table"><tbody><tr><td>Prix</td><td>{M(PRIX_GARE)}</td></tr></tbody></table>
                        <div class="divider"></div>
                        <table class="rent-table"><tbody>
                                <tr class="highlight"><td>1 gare</td><td>{M(props.parametres.loyers[0])}</td></tr>
                                <tr><td>2 gares</td><td>{M(props.parametres.loyers[1])}</td></tr>
                                <tr><td>3 gares</td><td>{M(props.parametres.loyers[2])}</td></tr>
                                <tr><td>4 gares</td><td>{M(props.parametres.loyers[3])}</td></tr>
                        </tbody></table>
                        <div class="card-footer">Hypothèque <strong>{M(props.parametres.prixHypotheque)}</strong></div>

                {:else}
                        <table class="rent-table"><tbody><tr><td>Prix</td><td>{M(props.parametres.prix)}</td></tr></tbody></table>
                        <div class="divider"></div>
                        <div class="card-note">
                                Si on possède <strong>1</strong> service public :<br>
                                <strong>{props.parametres.loyers[0]}×</strong> le total des dés
                        </div>
                        <div class="divider" style="opacity:0.15"></div>
                        <div class="card-note">
                                Si on possède <strong>2</strong> services publics :<br>
                                <strong>{props.parametres.loyers[1]}×</strong> le total des dés
                        </div>
                        <div class="card-footer">Hypothèque <strong>{M(props.parametres.prixHypotheque)}</strong></div>
                {/if}
        </div>
</div>