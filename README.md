# VoiceTP

Plugin Paper pour déplacer un joueur depuis un salon vocal Discord autorisé vers un salon de modération, puis le ramener dans son salon précédent. L’association entre le pseudo Minecraft et le compte Discord est définie par l’administrateur du serveur.

## Installation

1. Installer le JDK 21 et Gradle 8.8. Exécuter `gradle shadowJar` à la racine du projet.
2. Copier le JAR produit dans `build/libs/` vers le dossier `plugins/` de Paper 1.21.10.
3. Démarrer une première fois pour générer `plugins/VoiceTP/config.yml`. Le plugin se désactive si la configuration est incomplète.
4. Dans ce fichier local, renseigner le serveur Discord, le salon de modération, les salons généraux et les associations de joueurs en suivant l’exemple. Utiliser des identifiants numériques.
5. Inviter le bot sur le serveur Discord avec les permissions nécessaires pour accéder aux salons et déplacer les membres. Définir la variable d’environnement `VOICETP_DISCORD_TOKEN` pour le processus Paper, puis redémarrer.

Conserver le jeton et les associations de comptes hors du dépôt.

## Utilisation

La permission `voicetp.use` est accordée par défaut aux opérateurs. La commande `/voice micro` fournit l’objet de modération. Utiliser cet objet sur un joueur ou exécuter `/voice vocal <joueur>` pour basculer entre le salon autorisé et le salon de modération. Le salon de départ est mémorisé en mémoire vive pendant la session du serveur.
