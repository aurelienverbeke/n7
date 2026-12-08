<script lang="ts">
	import type { ParametresCreationCompte } from '$lib/backend';

	let user : string = $state("");
	let mdp : string = $state("");
	let nom : string = $state("");

	async function creationCompte() {
		console.log("test");
		
		let body : ParametresCreationCompte = {
			identifiant: user,
			mdp: mdp,
			nom: nom
		};

		console.log("test");
		
		// Envoi la requête de création de compte
		let res = await fetch('/auth/creer-compte', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json'
			},
			body: JSON.stringify(body)
		});

		console.log(res);

		// Si la création de compte échoue, on affiche une erreur
		if (!res.ok) {
			alert("Erreur lors de la création de compte");
		}
		else{
			window.location.href = '/connexion.html';
		}
	}
</script>

<style>
	.page-login {
		width: 360px;
		padding: 8% 0 0;
		margin: auto;
	}
	.form {
		position: relative;
		z-index: 1;
		background: #FFFFFF;
		max-width: 360px;
		margin: 0 auto 100px;
		padding: 45px;
		text-align: center;
		box-shadow: 0 0 20px 0 rgba(0, 0, 0, 0.2), 0 5px 5px 0 rgba(0, 0, 0, 0.24);
	}
	.form input {
		font-family: "Roboto", sans-serif;
		outline: 0;
		background: #f2f2f2;
		width: 100%;
		border: 0;
		margin: 0 0 15px;
		padding: 15px;
		box-sizing: border-box;
		font-size: 14px;
	}
	.form button {
		font-family: "Roboto", sans-serif;
		text-transform: uppercase;
		outline: 0;
		background: #3c2a2a;
		width: 100%;
		border: 0;
		padding: 15px;
		color: #FFFFFF;
		font-size: 14px;
		-webkit-transition: all 0.3 ease;
		transition: all 0.3 ease;
		cursor: pointer;
	}
	.form button:hover,.form button:active,.form button:focus {
		background: #3c2a2a;
	}
	.form .message {
		margin: 15px 0 0;
		color: #b3b3b3;
		font-size: 12px;
	}
	.form .message a {
		color: #3c2a2a;
		text-decoration: none;
	}
</style>

<div class="page-login">
	<div class="form">
		<form class="login-form">
			<input type="text" placeholder="Nom d'utilisateur" bind:value={user}/>
			<input type="text" placeholder="Nom" bind:value={nom}/>
			<input type="password" placeholder="Mot de passe" bind:value={mdp}/>
			<button type="button" onclick={creationCompte}>Créer un compte</button>
			<p class="message"><a href="/connexion.html">Se connecter</a></p>
		</form>
	</div>
</div>