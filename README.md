# APS AGENCY – RUBBER DEALER

Modern Android application for **APS AGENCY** (Rubber Dealer, Contact: `8137085400`) built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Firebase Authentication**, and **Cloud Firestore**.

## Features
1. **Home Dashboard** – APS AGENCY branding, today's rubber rates, quick actions, and recent orders.
2. **Rubber Price** – Daily rates for **RSS 4**, **RSS 5**, and **Latex**, with Admin price updates.
3. **Rubber Selling** – Validated billing form with customer quick-select, rubber grade auto-pricing, and live total calculation (`Quantity × Price/kg`).
4. **Customer Management** – Search, payment status filter (`Paid`/`Pending`), purchase history, and customer creation.
5. **Orders** – `All`, `Pending`, and `Completed` tabs with order creation and completion tracking.
6. **Admin Panel** – Firebase Auth login, Daily Sales Report, rate management, and sample data sync.
7. **Contact Us** – Direct **Call Now** (`8137085400`) and **WhatsApp** contact buttons.

## Firebase Setup
1. Replace `app/google-services.json` with your project's `google-services.json` from Firebase Console (`com.apsagency.rubberdealer`).
2. Enable **Email/Password** and **Anonymous** providers in Firebase Authentication.
3. Deploy Firestore rules & indexes from `firebase/`:
   ```bash
   firebase deploy --only firestore
   ```
