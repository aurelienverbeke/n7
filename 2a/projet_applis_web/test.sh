curl -v http://localhost:8080/test/test

printf "\n\n"

curl -v -X POST -H "Content-Type: application/json" -d '{"nom":"John","identifiant":"john","mdp":"password"}' http://localhost:8080/auth/creer-compte

printf "\n\n"

curl -v http://localhost:8080/test/test

printf "\n\n"

token=$(curl -X POST -H "Content-Type: application/json" -d '{"identifiant":"john","mdp":"password"}' http://localhost:8080/auth/connexion)

printf "$token\n\n"

curl -H "Authorization: Bearer $token" http://localhost:8080/test/test

printf "\n\n"

curl -v -H "Authorization: Bearer caca" http://localhost:8080/test/test

printf "\n\n"

curl -v http://localhost:8080/auth/deconnexion

printf "\n\n"

curl -v -H "Authorization: Bearer $token" http://localhost:8080/auth/deconnexion

printf "\n\n"

curl -v -H "Authorization: Bearer $token" http://localhost:8080/test/test

printf "\n\n"