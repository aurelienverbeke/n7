<script>
	import { onMount } from 'svelte';

	var TAILLE_BASE_PX = 808;
	var MARGE = 0.92;

	let de1 = $state(4); 
	let de2 = $state(6);

	let joueurLocal = $state(0);

	let portefeuilles = $state([
		{ joueur : 0, argent: 1500 },
		{ joueur : 1, argent: 1500 },
		{ joueur : 2, argent: 1500 }]);

	let pions = $state([
		{ x: 500, y: 500 ,nom : "Joueur 0", color: "#3c2a2a"},
		{ x: 500, y: 500 ,nom : "Joueur 1", color: "#4A90E2"},
		{ x: 500, y: 500 ,nom : "Joueur 2", color: "#7ED321"},
		{ x: 500, y: 500 ,nom : "Joueur 3", color: "#F5A623"},
	]);

	let proprietes = $state(["PLACE DE LA BOURSE","FAUBOURG SAINT-HONORE","AVENUE HENRI-MARTIN","BOULEVARD MALESHERBES","AVENUE MATIGNON","RUE LAFAYETTE","AVENUE MATIGNON"]);
	let couleursproprietes = $state(["#85929b","#85929b","#e08f60","#e08f60","#e08f60","#ea6661","#ea6661"]);
	
	function redimensionner() {
		var disponible = Math.min(window.innerWidth, window.innerHeight) * MARGE;
		var echelle = disponible / TAILLE_BASE_PX;
		var plateau = document.getElementById('plateau-jeu'); // Sélecteur mis à jour
		if (plateau) {
			plateau.style.transform = 'scale(' + echelle + ')';
		}
	}

	function recupListeProprietes() {
		// Récupérer tous les éléments avec la classe "case"
		const cases = document.querySelectorAll('.case');
		const proprietes = [];

		cases.forEach((caseElement) => {
			const caseNumero = caseElement.getAttribute('data-case');
			if (caseNumero) {
				proprietes.push(caseNumero);
			}
		});

		console.log("Liste des propriétés :", proprietes);
		return proprietes;
	}

	function recupNbJoueurs(nb) {
		console.log("Nombre de joueurs sélectionné :", nb);
		return nb; 
	}
	let nbJoueurs = recupNbJoueurs(4);
	let elements = Array(nbJoueurs).fill(0);


	function placerPion(caseNumero,nbJoueur) {
		//let ppion = { x: 225, y: 258 }; // Réinitialisation des coordonnées du pion

		const caseElement =
			document.querySelector(`[data-case="${caseNumero}"]`);

		console.log("caseElement =", caseElement);

		if (!caseElement) return;

		const rect = caseElement.getBoundingClientRect();

		console.log("rect =", rect);
		// traitement des coins 
		if (caseNumero == 0) {
			pions[nbJoueur].x = 750;
			pions[nbJoueur].y = 750;
			console.log("premier if");
		}
		if (1 <= caseNumero && caseNumero < 10) {
			pions[nbJoueur].x = 707- 63*(caseNumero%10);
			pions[nbJoueur].y = 750;
		}
		else if (caseNumero == 10) {
			pions[nbJoueur].x = 5;
			pions[nbJoueur].y = 707;
		}
		else if (11 <= caseNumero && caseNumero < 20) {
			pions[nbJoueur].x = 30;
			pions[nbJoueur].y = 707 - 61*(caseNumero%10) ;
		}
		else if (caseNumero == 20) {
			pions[nbJoueur].x = 30;
			pions[nbJoueur].y = 30;
		}
		else if (21 <= caseNumero && caseNumero < 30) {
			pions[nbJoueur].x = 83 + 63*(caseNumero%10);
			pions[nbJoueur].y = 30;
		}
		else if (caseNumero == 30) {
			pions[nbJoueur].x = 707;
			pions[nbJoueur].y = 30;
		}
		else if (31 <= caseNumero && caseNumero < 40) {
			pions[nbJoueur].x = 707;
			pions[nbJoueur].y = 85 + 61*(caseNumero%10);
		}
		console.log("pion n°", nbJoueur, ":", pions[nbJoueur].x, pions[nbJoueur].y );

	}

	

	
	onMount(() => {
		redimensionner();
		window.addEventListener('resize', redimensionner);
		//placerPion(18, 0);
		console.log("liste pions =", pions);
		placerPion(37, 0);
		placerPion(30, 1);
		placerPion(31, 2);
		placerPion(32, 3); 

		// Connexion au serveur WebSocket
		let stompClient = null;

		function connect() {
			const socket = new window.SockJS("http://localhost:8080/ws");
			stompClient = window.Stomp.over(socket);

			stompClient.connect({}, function () {
				// abonnement serveur → client
				stompClient.subscribe("/topic/messages", function (msg) {
					const data = JSON.parse(msg.body);
					showMessage(data);
				});
			});
		}

		function sendMessage() {
			const payload = {
			texte: "Hello serveur "
			};

			// lient → serveur
			stompClient.send("/app/hello", {}, JSON.stringify(payload));
		}

		function showMessage(msg) {
			const li = document.createElement("li");
			li.innerText = JSON.stringify(msg);
			document.getElementById("messages").appendChild(li);
		}

		connect();

		return () => {
			window.removeEventListener('resize', redimensionner);
		};
	});
</script>

<svelte:window on:keydown={() => {
}} />


<div class = "bandeau-joueur"> 
  <div class="bandeau-joueur-portefeuille" > 
	Joueur n° {joueurLocal} :
	 <span class="barre">M</span>  {portefeuilles[joueurLocal].argent}  
		</div>


  <div class="bandeau-joueur-propriete"  > 
	  {#each proprietes as prop, i}
	  <div class = "ligne-propriete">
	  <span class = "carre-couleur" style="background-color: {couleursproprietes[i]};"></span>
	  <span>{prop}</span>
		</div>
		{/each}
  </div>
</div>


<div id="plateau-jeu" class="conteneur etape-0">

	{#each pions as ppion}
		<div class="pion" style:left={ppion.x}px style:top={ppion.y}px style:background={ppion.color}>
		{ppion.nom}
		</div>
		
	{/each}

	<div class="des" style:left=400px style:top=200px>
		<div class="de">{de1}</div>
		<div class="de">{de2}</div>
	</div>

	<div class="coin">
		<div class="parc-gratuit" data-case="20">
			<h2>PARC</h2>
			<img src="/images/parking.svg" class="voiture-parc" />
			<h2>GRATUIT</h2>
		</div>
	</div>

	<div class="rangee-jeu haut">
		<div class="rangee">
			<div class="case" data-case="29">
				<div class="propriete jaune"></div>
				<h3>RUE<br />LAFAYETTE</h3>
				<h3><span class="barre">M</span>280</h3>
			</div>
			<div class="case" data-case="28">
				<h3 class="compagnie">COMPAGNIE DE<br />DISTRIBUTION<br />DES EAUX</h3>
				<img class="gare-icone" src="/images/robinet.svg" />
				<h3><span class="barre">M</span>260</h3>
			</div>
			<div class="case" data-case="27">
				<div class="propriete jaune"></div>
				<h3>PLACE DE<br />LA BOURSE</h3>
				<h3><span class="barre">M</span>150</h3>
			</div>
			<div class="case" data-case="26">
				<div class="propriete jaune"></div>
				<h3>FAUBOURG<br />SAINT-HONORE</h3>
				<h3><span class="barre">M</span>260</h3>
			</div>
			<div class="case" data-case="25">
				<h3>GARE<br />DU NORD</h3>
				<img class="gare-icone" src="/images/train.svg" />
				<h3><span class="barre">M</span>200</h3>
			</div>
			<div class="case" data-case="24">
				<div class="propriete rouge"></div>
				<h3>AVENUE<br />HENRI-MARTIN</h3>
				<h3><span class="barre">M</span>240</h3>
			</div>
			<div class="case" data-case="23">
				<div class="propriete rouge"></div>
				<h3>BOULEVARD<br />MALESHERBES</h3>
				<h3><span class="barre">M</span>220</h3>
			</div>
			<div class="case" data-case="22">
				<h3>CHANCE</h3>
				<img class="chance" src="/images/chance.svg" />
			</div>
			<div class="case" data-case="21">
				<div class="propriete rouge"></div>
				<h3>AVENUE<br />MATIGNON</h3>
				<h3><span class="barre">M</span>200</h3>
			</div>
		</div>
	</div>

	<div class="coin">
		<div class="aller-prison" data-case="30">
			<h2>ALLEZ EN</h2>
			<img class="policier" src="/images/policier.svg" />
			<h2>PRISON</h2>
		</div>
	</div>

	<div class="rangee-jeu gauche">
		<div class="rangee">
			<div class="case" 	data-case="19">
				<div class="propriete orange"></div>
				<h3>PLACE PIGALLE</h3>
				<h3><span class="barre">M</span>200</h3>
			</div>
			<div class="case" data-case="18">
				<div class="propriete orange"></div>
				<h3>BOULEVARD<br />SAINT-MICHEL</h3>
				<h3><span class="barre">M</span>180</h3>
			</div>
			<div class="case" data-case="17">
				<h3>CAISSE DE<br />COMMUNAUTÉ</h3>
				<img class="caisse" src="/images/coffre.svg" alt="Caisse de Communauté" />
			</div>
			<div class="case" data-case="16">
				<div class="propriete orange"></div>
				<h3>AVENUE<br />MOZART</h3>
				<h3><span class="barre">M</span>180</h3>
			</div>
			<div class="case" data-case="15">
				<h3>GARE<br />DE LYON</h3>
				<img class="gare-icone" src="/images/train.svg" alt="Gare Montparnasse" />
				<h3><span class="barre">M</span>200</h3>
			</div>
			<div class="case" data-case="14">
				<div class="propriete violet"></div>
				<h3>RUE DE<br />PARADIS</h3>
				<h3><span class="barre">M</span>160</h3>
			</div>
			<div class="case" data-case="13">
				<div class="propriete violet"></div>
				<h3>AVENUE DE<br />NEUILLY</h3>
				<h3><span class="barre">M</span>140</h3>
			</div>
			<div class="case" data-case="12">
				<h3 class="compagnie">COMPAGNIE DE<br />DISTRIBUTION<br />D'ELECTRICITE</h3>
				<img class="electricite" src="/images/ampoule.svg" alt="Compagnie d'Électricité" />
				<h3><span class="barre">M</span>150</h3>
			</div>
			<div class="case">
				<div class="propriete violet" data-case="11"></div>
				<h3>BOULEVARD DE<br />LA VILLETTE</h3>
				<h3><span class="barre">M</span>140</h3>
			</div>
		</div>
	</div>

	<div class="centre">
		<div class="haut">
			<div class="etui-carte">
				<h1>CAISSE DE COMMUNAUTÉ</h1>
				<div class="cartes-caisse"></div>
			</div>
		</div>
		<div>
			<img class="logo" src="/images/logo_monopoly_transparent.svg" />
		</div>
		<div class="bas">
			<div></div>
			<div class="etui-carte">
				<h1>CHANCE</h1>
				<div class="cartes-chance"></div>
			</div>
		</div>
	</div>

	<div class="rangee-jeu droite">
		<div class="rangee">
			<div class="case" data-case="39">
				<div class="propriete bleu"></div>
				<h3>RUE DE LA PAIX</h3>
				<h3><span class="barre">M</span>400</h3>
			</div>
			<div class="case" data-case="38">
				<h2>TAXE DE<br />LUXE</h2>
				<img class="luxe" src="/images/bague.svg" alt="Taxe de Luxe" />
			</div>
			<div class="case" data-case="37">
				<div class="propriete bleu"></div>
				<h3>AVENUE DES<br />CHAMPS-ÉLYSÉES</h3>
				<h3><span class="barre">M</span>350</h3>
			</div>
			<div class="case" data-case="36">
				<h3>CHANCE</h3>
				<img class="chance" src="/images/chance.svg" alt="Chance" />
			</div>
			<div class="case" data-case="35">
				<h3>GARE<br />SAINT-LAZARE</h3>
				<img class="gare-icone" src="/images/train.svg" alt="Gare de Lyon" />
				<h3><span class="barre">M</span>200</h3>
			</div>
			<div class="case" data-case="34">
				<div class="propriete vert"></div>
				<h3>BOULEVARD<br />DES CAPUCINES</h3>
				<h3><span class="barre">M</span>320</h3>
			</div>
			<div class="case" data-case="33">
				<h3>CAISSE DE<br />COMMUNAUTÉ</h3>
				<img class="caisse" src="/images/coffre.svg" alt="Caisse de Communauté" />
			</div>
			<div class="case" data-case="32">
				<div class="propriete vert"></div>
				<h3>AVENUE<br />FOCH</h3>
				<h3><span class="barre">M</span>300</h3>
			</div>
			<div class="case" data-case = "31">
				<div class="propriete vert"></div>
				<h3>AVENUE DE<br />BRETEUIL</h3>
				<h3><span class="barre">M</span>300</h3>
			</div>
		</div>
	</div>

	<div class="coin prison" data-case = "10">
		<h1 class="h1-tourne">SIMPLE</h1>
		<div class="bloc-prison">
			<img class="prisonnier" src="/images/prisonnier.svg" alt="En Prison" />
		</div>
		<h1 class="visite">VISITE</h1>
	</div>

	<div class="rangee-jeu bas">
		<div class="rangee">
			<div class="case" data-case = "9">
				<div class="propriete bleu-clair"></div>
				<h3>AVENUE DE<br />LA REPUBLIQUE</h3>
				<h3><span class="barre">M</span>100</h3>
			</div>
			<div class="case" data-case = "8">
				<div class="propriete bleu-clair"></div>
				<h3>RUE DE<br />COURCELLES</h3>
				<h3><span class="barre">M</span>100</h3>
			</div>
			<div class="case" data-case = "7">
				<h3>CHANCE</h3>
				<img class="chance" src="/images/chance.svg" />
			</div>
			<div class="case" data-case = "6">
				<div class="propriete bleu-clair"></div>
				<h3>RUE DE<br />VAUGIRARD</h3>
				<h3><span class="barre">M</span>100</h3>
			</div>
			<div class="case" data-case = "5"	>
				<h3>GARE<br />MONTPARNASSE</h3>
				<img class="gare-icone" src="/images/train.svg" />
				<h3><span class="barre">M</span>200</h3>
			</div>
			<div class="case" data-case = "4">
				<h2>IMPÔTS SUR<br />LE REVENU</h2>
				<img class="revenu" src="/images/diamant.svg" />
				<h3></h3>
			</div>
			<div class="case" data-case = "3">
				<div class="propriete marron"></div>
				<h3>RUE<br />LECOURBE</h3>
				<h3><span class="barre">M</span>60</h3>
			</div>
			<div class="case" data-case = "2">
				<h3>CAISSE DE<br />COMMUNAUTÉ</h3>
				<img class="caisse" src="/images/coffre.svg" alt="Caisse de Communauté" />
			</div>
			<div class="case" data-case = "1">
				<div class="propriete marron"></div>
				<h3>BOULEVARD<br />DE BELLEVILLE</h3>
				<h3><span class="barre">M</span>60</h3>
			</div>
		</div>
	</div>
	
	<div class="coin depart" data-case = "0">
		<div class="debut">
			<h3>RECEVEZ<br /><span class="barre">M</span>200 EN<br />PASSANT</h3>
			<img class="svg-depart" src="/images/go.svg" />
		</div>
	</div> 
	
	

	
</div>
<style>
	:global(html) {
		height: 100%;
	}

	/* Style de base pour tout le document */
	:global(body) {
		text-align: center;
		font-family: 'Roboto Condensed', sans-serif;
		color: #3c2a2a;
		-webkit-user-select: none;
		-moz-user-select: none;
		-ms-user-select: none;
		user-select: none;
		/* Centre le plateau dans la fenêtre */
		display: flex;
		align-items: center;
		justify-content: center;
		width: 100vw;
		height: 100vh;
		margin: 0;
		padding: 0;
		box-sizing: border-box;
		overflow: hidden;
	}

	/* BALISES DE TITRE */
	h1 { font-size: 1em; }
	h2 { font-size: 0.75em; }
	h3 { font-size: 0.5em; padding: 0.5em; }

	cite {
		display: inline-block;
		width: 35%;
		font-size: 0.3em;
	}

	/* -------------------------------------------------------
		CONTENEUR PRINCIPAL
		Le plateau est conçu en em à taille naturelle (scale 1).
		Le JS calcule et applique le scale adapté à la fenêtre.
		transform-origin: center center est indispensable.
	------------------------------------------------------- */
	.conteneur {
		/* On retire le margin auto vertical : le flex du body centre */
		margin: 0 auto;
		display: grid;
		grid-template-columns: 7em 36em 7em;
		grid-template-rows: 7em 36em 7em;
		background-color: #3c2a2a;
		padding: 0.5em;
		width: 50.5em;
		height: 50.5em;
		grid-gap: 0.2em;
		border-radius: 0.4em;
		position : relative;

		/* Point d'origine de l'échelle : centre absolu */
		transform-origin: center center;

		/* Valeur par défaut remplacée immédiatement par le JS */
		transform: scale(0.5);
	}
	.pion {
		position: absolute;
		width: 20px;
		height: 20px;
		border-radius: 50%;
		z-index: 1000;
		transition: 0.3s;
	}
	.des {
		position: absolute;
		left: 400px;
		top: 400px;
		display: flex;
		gap: 20px;
	}

	.de {
		width: 80px;
		height: 80px;

		border: 2px solid black;
		border-radius: 10px;
		font-size: 30px;
		display: flex;
		justify-content: center;
		align-items: center;

		font-weight: bold;

		background-color: white;
	}

	.bandeau-joueur {
		font-family: 'Roboto Condensed', sans-serif;
		background: #f3e7cd;
		color:#3c2a2a;

		padding: 10px 20px;

		display: flex;
		align-items: flex-start; /* important */
		gap: 24px;

		border-radius: 0.4em;
		margin-bottom: 8px;
		margin-left: 10px;
	}
	.bandeau-joueur-portefeuille{
		border-radius: 12px;
		background: #3c2a2a;
		color: #f3e7cd;

		padding: 4px 10px;

		flex-shrink: 0; /* évite qu'il rétrécisse */
	}

	.bandeau-joueur-propriete {
		display: flex;
		flex-direction: column;
		align-items: flex-start;
	}

	.ligne-propriete {
		display: flex;
		align-items: center;
		gap: 8px; /* espace entre carré et texte */
		margin-bottom: 4px;
	}

	.carre-couleur {
		width: 20px;
		height: 20px;
		display: inline-block;
	}

	/* Classes de rotation (conservées pour la logique de jeu) */
	.etape-0	 { transition: 1s ease-out; }
	.etape-90	{ transform: rotate(90deg);	transition: 1s ease-in-out; }
	.etape-180 { transform: rotate(180deg); transition: 1s ease-in-out; }
	.etape-270 { transform: rotate(270deg); transition: 1s ease-in-out; }
	.etape-360 { transform: rotate(360deg); transition: 1s ease-in-out; }

	/* Note : quand le JS applique l'échelle en ligne, il écrase ces classes.
		Si vous utilisez les rotations, combinez-les dans le JS :
		plateau.style.transform = 'rotate(Xdeg) scale(' + echelle + ')'; */

	/* Couleur de fond des cellules */
	.coin,
	.rangee-jeu,
	.centre {
		background-color: #f3e7cd;
	}

	/* Styles généraux des cases */
	.chance { margin: 0.5em auto; }

	.gare-icone {
		margin: 1.25em auto;
		width: 3.25em;
	}

	.parc-gratuit {
		transform: rotate(135deg);
		margin: -1em 0 0 0;
		padding: 0.25em;
	}

	.case.non-taxe {
		text-align: center;
		display: grid;
		grid-template-rows: 2em auto;
	}

	.centre {
		display: grid;
		grid-template-rows: 45% auto 35%;
		text-align: center;
	}

	.centre .haut {
		display: grid;
		grid-template-columns: 20% 80%;
	}

	/* Chance et Caisse de communauté */
	.cartes-caisse {
		border-width: 5px;
		border-style: solid;
		border-image: url(/images/border2.png) 20 round;
		width: 9em;
		height: 7em;
	}

	.centre .bas {
		display: grid;
		grid-template-columns: 80% 20%;
	}

	.haut .etui-carte {
		width: 9.5em;
		transform: rotate(135deg);
		transform-origin: center;
		text-align: center;
		margin: 0 0 2.4em 2.1em;
	}

	.bas .etui-carte {
		width: 9.5em;
		transform: rotate(-45deg);
		transform-origin: bottom left;
		text-align: center;
		margin: 2em 0 0 0.5em;
	}

	.etui-carte-chance,
	h1 { margin: 0em; }

	.cartes-chance {
		border-width: 5px;
		border-style: solid;
		border-image: url(/images/border2.png) 20 round;
		padding: 0;
		margin: 0;
		width: 9em;
		height: 7em;
	}

	.logo { width: 75%; }

	/* COULEURS DES PROPRIÉTÉS */
	.propriete { border-bottom: 0.2em solid #3c2a2a; }

	.rouge			{ background-color: #ea6661; }
	.jaune			{ background-color: #efc76f; }
	.vert			 { background-color: #90ae96; }
	.bleu			 { background-color: #60789c; }
	.marron		 { background-color: #864a18; }
	.violet		 { background-color: #89657f; }
	.bleu-clair { background-color: #85929b; }
	.orange		 { background-color: #e08f60; }

	/* ICÔNES ET PROPRIÉTÉS DES IMAGES */
	.electricite {
		margin: 0.75em auto 0 auto;
		padding: 0;
		width: 2.5em;
	}

	.luxe {
		margin: 1em auto 0 auto;
		padding: 0;
		width: 3em;
	}

	.revenu {
		margin: 2em auto 0 auto;
		padding: 0;
		width: 0.75em;
	}

	.chance {
		margin: 0.25em auto 0 auto;
		padding: 0;
		width: 2em;
	}

	.caisse {
		margin: 1.5em auto 0 auto;
		padding: 0;
		width: 3.25em;
	}

	.aller-prison {
		margin: -0.3em;
		transform: rotate(225deg);
	}

	.policier {
		display: block;
		margin: -0.25em auto -0.5em auto;
		padding: 0;
		width: 4.5em;
	}

	.prisonnier {
		margin: 1em auto;
		width: 4em;
		transform: rotate(45deg);
	}

	.voiture-parc {
		margin: 0 auto;
		width: 4em;
	}

	.debut {
		margin: -1.25em -1em 0 0;
		transform: rotate(-45deg);
	}

	.svg-depart {
		margin: -0.25em 2.25em 0.75em 0;
		width: 6em;
	}

	/* PROPRIÉTÉS DE BASE DES RANGÉES */
	.rangee {
		width: 36em;
		height: 7em;
		display: grid;
		grid-template-columns: repeat(9, 4em);
	}

	.rangee .case {
		text-align: center;
		display: grid;
		grid-template-rows: 1.5em 3.5em 0.5em;
	}

	.rangee .case:nth-child(n + 2) {
		border-left: 0.15em solid #3c2a2a;
	}

	.rangee-jeu.haut { transform: rotate(180deg); }

	.rangee-jeu.gauche .rangee {
		transform: rotate(90deg);
		transform-origin: 0 0;
		margin-left: 7em;
	}

	.rangee-jeu.droite .rangee {
		transform: rotate(-90deg);
		transform-origin: 0 0;
		margin-top: 36em;
	}

	/* PROPRIÉTÉS DE LA GRILLE PRISON */
	.prison {
		display: grid;
		grid-template-rows: 80% 20%;
		grid-template-columns: 20% 80%;
		grid-gap: 0.001em;
	}

	.bloc-prison {
		background-color: #df7042;
		border-left: 0.2em solid #3c2a2a;
		border-bottom: 0.2em solid #3c2a2a;
	}

	.prison .h1-tourne {
		transform: rotate(90deg);
		transform-origin: 0 0;
		margin: 1.25em 2.25em 2.25em 1.25em;
	}

	.prison .visite {
		display: block;
		margin: 0 auto 0 auto;
		grid-column: 2 / span 1;
		grid-row: 2;
	}

	.barre { text-decoration: line-through; }

	.compagnie {
		margin-block-start: 0.3em;
	}
</style>

