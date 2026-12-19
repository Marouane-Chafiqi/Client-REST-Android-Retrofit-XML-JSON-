# TP 10 - Client REST Android (Retrofit, JSON & XML)

## Pre-requis
- Android Studio (Giraffe / Hedgehog ou plus recent), JDK 17 (inclus dans Android Studio)
- Le backend **ms-banque** lance sur le port 8082 (mvn spring-boot:run)

## Lancer
1. Android Studio > File > Open > dossier `restclient`
2. Attendre le "Gradle Sync" (internet requis la 1ere fois)
3. Creer/lancer un emulateur (Device Manager) puis Run

## Reseau
- Emulateur : l'app appelle http://10.0.2.2:8082/ (= localhost du PC)
- Telephone reel : remplace BASE_URL dans config/RetrofitClient.java par http://<IP-DU-PC>:8082/
  et ajoute cette IP dans res/xml/network_security_config.xml
  (PC et telephone sur le meme Wi-Fi, pare-feu autorisant le port 8082)

## Fonctionnalites
- Liste des comptes en JSON (Gson) ou XML (Simple XML) via le choix en haut
- Ajout (bouton +), modification (Edit), suppression (Delete)

## ScreenShots
<img width="340" height="435" alt="Capture d&#39;écran 2026-12-19 161127" src="https://github.com/user-attachments/assets/8411f31a-5f7c-4024-a054-1935b04bbda6" />
<img width="213" height="400" alt="Capture d&#39;écran 2026-12-19 161251" src="https://github.com/user-attachments/assets/a6ff19df-b5d1-4d98-8970-8590cb81fc0f" />
