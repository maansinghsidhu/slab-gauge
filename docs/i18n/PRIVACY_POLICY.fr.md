# Politique de Confidentialité — SlabGauge

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact :** maanindersinghsidhu@gmail.com

## 1. Mesures de cartes locales
SlabGauge effectue tous les calculs de centrage des bords à 4 axes, l'évaluation des défauts de coins et de surface, les calculs de ROI et le stockage Room localement sur votre appareil. Aucun compte ni connexion Internet n'est requis pour les fonctionnalités principales.

## 2. Accès à la caméra et aux photos
L'accès à la caméra (`android.permission.CAMERA`) et les images du sélecteur de photos sont utilisés strictement pour afficher votre carte sélectionnée dans le canevas de centrage laser à 4 axes. Les images restent sur l'appareil à moins que vous ne lanciez explicitement le triage IA Pro des parallèles et des coins.

## 3. Connexion Google optionnelle, Synchro Cloud & Gemini AI (Pro)
Si vous choisissez de vous connecter avec Google et d'utiliser la synchronisation cloud SlabGauge Pro, les entrées de votre classeur sont stockées dans votre base de données Cloud Firestore privée (`fleet-03-maani` / `slab-gauge`). Lorsque vous déclenchez le triage IA, le cadre de la carte sélectionnée et vos notes optionnelles sont envoyés à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour identifier les variantes parallèles et les risques de surface/coins.

## 4. Abonnements et facturation
Les abonnements in-app et les déblocages à vie sont traités en toute sécurité par Google Play Billing. SlabGauge ne collecte ni ne stocke jamais de numéros de carte de paiement.

## 5. Suppression des données
Vous pouvez supprimer des cartes individuelles ou des journaux ROI dans l'application à tout moment, ou contacter maanindersinghsidhu@gmail.com pour toute demande de suppression de compte et de données cloud.
