# Informativa sulla privacy — SlabGauge

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** maanindersinghsidhu@gmail.com

## 1. Misurazioni delle Carte in Modalità Locale
SlabGauge esegue tutti i calcoli di centraggio dei bordi a 4 assi, la valutazione dei difetti di angoli/superficie, i calcoli ROI e l'archiviazione nel raccoglitore Room localmente sul tuo dispositivo. Non è richiesto alcun account o connessione internet per le funzioni principali.

## 2. Accesso a Fotocamera & Foto
L'accesso alla fotocamera (`android.permission.CAMERA`) e le immagini del selettore foto vengono utilizzati rigorosamente per visualizzare la carta selezionata all'interno del Canvas di centraggio laser a 4 assi. Le immagini rimangono sul dispositivo a meno che tu non esegua esplicitamente il Triage Pro AI parallele & angoli.

## 3. Accesso Google Opzionale, Cloud Sync & Logica AI Gemini (Pro)
Se scegli di accedere con Google e utilizzare la sincronizzazione cloud di SlabGauge Pro, le voci del tuo raccoglitore vengono memorizzate nel tuo database privato e isolato Cloud Firestore (`fleet-03-maani` / `slab-gauge`). Quando attivi il Triage AI, il fotogramma della carta selezionata e le tue note opzionali vengono inviati a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per identificare varianti parallele e rischi di superficie/angoli.

## 4. Abbonamenti & Fatturazione
Gli abbonamenti in-app e gli sblocchi a vita sono elaborati in modo sicuro da Google Play Billing. SlabGauge non raccoglie né memorizza mai i numeri di carta di pagamento.

## 5. Cancellazione dei Dati
Puoi eliminare le singole carte o i log ROI all'interno dell'app in qualsiasi momento, oppure contattare maanindersinghsidhu@gmail.com per richieste di cancellazione dell'account e dei dati cloud.
