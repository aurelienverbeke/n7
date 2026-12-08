<style>
	@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@300;400;700&family=Playfair+Display:wght@400;700&display=swap');

	* {
		margin: 0;
		padding: 0;
		box-sizing: border-box;
	}

	body {
		font-family: "Roboto", sans-serif;
	}

	.page-accueil {
		min-height: 100vh;
		background: #f5f0e8;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		position: relative;
		overflow: hidden;
	}

	.page-accueil::before {
		content: '';
		position: absolute;
		inset: 0;
		background:
			radial-gradient(ellipse at 20% 50%, rgba(60, 42, 42, 0.08) 0%, transparent 60%),
			radial-gradient(ellipse at 80% 20%, rgba(60, 42, 42, 0.05) 0%, transparent 50%);
		pointer-events: none;
	}

	.hero {
		position: relative;
		z-index: 1;
		display: flex;
		flex-direction: column;
		align-items: center;
		text-align: center;
		padding: 60px 40px;
		animation: fadeInUp 0.8s ease both;
	}

	.logo-area {
		margin-bottom: 48px;
	}

	.logo-icon {
		width: 64px;
		height: 64px;
		background: #3c2a2a;
		border-radius: 2px;
		margin: 0 auto 20px;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8px 32px rgba(60, 42, 42, 0.5);
	}

	.logo-icon svg {
		width: 32px;
		height: 32px;
		fill: #fff;
		opacity: 0.9;
	}

	.site-title {
		font-family: "Playfair Display", serif;
		font-size: 42px;
		font-weight: 700;
		color: #3c2a2a;
		letter-spacing: 2px;
		line-height: 1.1;
		margin-bottom: 12px;
		text-transform: uppercase;
	}

	.site-subtitle {
		font-family: "Roboto", sans-serif;
		font-size: 14px;
		font-weight: 300;
		color: #a08878;
		letter-spacing: 3px;
		text-transform: uppercase;
	}

	.card {
		position: relative;
		z-index: 1;
		background: #FFFFFF;
		width: 360px;
		padding: 45px;
		text-align: center;
		box-shadow: 0 0 20px 0 rgba(60, 42, 42, 0.15), 0 5px 5px 0 rgba(60, 42, 42, 0.1);
		animation: fadeInUp 0.8s 0.15s ease both;
	}

	.card-title {
		font-family: "Playfair Display", serif;
		font-size: 22px;
		font-weight: 400;
		color: #1a1a1a;
		margin-bottom: 8px;
	}

	.card-desc {
		font-size: 13px;
		color: #999;
		margin-bottom: 32px;
		line-height: 1.5;
	}

	.btn {
		font-family: "Roboto", sans-serif;
		text-transform: uppercase;
		outline: 0;
		width: 100%;
		border: 0;
		padding: 15px;
		font-size: 14px;
		font-weight: 400;
		cursor: pointer;
		letter-spacing: 1px;
		text-decoration: none;
		display: block;
		transition: opacity 0.2s ease, transform 0.1s ease;
	}

	.btn:active {
		transform: scale(0.99);
	}

	.btn-primary {
		background: #3c2a2a;
		color: #FFFFFF;
		margin-bottom: 12px;
	}

	.btn-primary:hover {
		opacity: 0.88;
	}

	.btn-secondary {
		background: transparent;
		color: #3c2a2a;
		border: 1.5px solid #3c2a2a;
	}

	.btn-secondary:hover {
		background: #3c2a2a;
		color: #fff;
	}

	.divider {
		display: flex;
		align-items: center;
		gap: 12px;
		margin: 20px 0;
	}

	.divider-line {
		flex: 1;
		height: 1px;
		background: #e8e8e8;
	}

	.divider-text {
		font-size: 11px;
		color: #bbb;
		text-transform: uppercase;
		letter-spacing: 1px;
	}

	.footer-note {
		position: relative;
		z-index: 1;
		margin-top: 28px;
		font-size: 11px;
		color: #a08878;
		letter-spacing: 0.5px;
		animation: fadeInUp 0.8s 0.3s ease both;
	}

	@keyframes fadeInUp {
		from {
			opacity: 0;
			transform: translateY(20px);
		}
		to {
			opacity: 1;
			transform: translateY(0);
		}
	}
</style>

<div class="page-accueil">
	<div class="hero">
		<div class="logo-area">
			<div class="logo-icon">
				<!-- Chapeau haut-de-forme Monopoly -->
				<svg viewBox="0 0 40 40" width="36" height="36" xmlns="http://www.w3.org/2000/svg" fill="none">
					<rect x="5" y="28" width="30" height="5" rx="2" fill="white"/>
					<rect x="12" y="10" width="16" height="18" rx="1" fill="white"/>
					<rect x="12" y="22" width="16" height="3" fill="rgba(255,255,255,0.35)"/>
				</svg>
			</div>
			<h1 class="site-title">Monopoly</h1>
			<p class="site-subtitle">Bienvenue</p>
		</div>
	</div>

	<div class="card">
		<h2 class="card-title">Accès à votre espace</h2>
		<p class="card-desc">Connectez-vous à votre compte ou créez-en un nouveau pour commencer.</p>

		<a href="/connexion" class="btn btn-primary">Se connecter</a>

		<div class="divider">
			<span class="divider-line"></span>
			<span class="divider-text">ou</span>
			<span class="divider-line"></span>
		</div>

		<a href="/creation-compte" class="btn btn-secondary">Créer un compte</a>
	</div>

	<p class="footer-note">© 2026 — Monopoly</p>
</div>
