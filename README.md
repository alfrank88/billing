# ISP Billing & NOC Management (Android)

Native Android application rewritten in **Kotlin** and **Jetpack Compose** (Material Design 3) from `alfrank88/barnet-billing`.

## Ported Features

- **5 Role Portals**:
  - **Customer Portal**: Subscription overview, suspension alerts, unpaid invoice summary, TR-069 ONT management (Wi-Fi SSID/password update, reboot, latency check), QRIS bill payment with unique codes, PPOB & wallet top-up, support tickets, and profile.
  - **Agent & Reseller Portal**: Wallet balance & deposits, hotspot voucher sales with commission calculation, PPOB catalog (mobile credit, data plans, electricity tokens), customer bill payment, and receipt history.
  - **Field Collector Portal**: Field billing list with status filters, cash collection submission with approval workflow, remittance ledger, GIS fiber route map, and profile.
  - **Field Technician Portal**: SPK ticket queue (claim, start, resolve with notes), new field customer installation, MikroTik PPPoE/hotspot status & suspend/restore control, OLT/ODP/TR-069 map, and attendance check-in.
  - **Admin & Cashier Console**: Executive NOC dashboard, subscriber CRUD & suspend/defer controls, monthly bulk invoice generator (intro promo cycles, first-invoice proration, VAT & USO taxes), internet plan CRUD, hotspot voucher batch generator, collector approval queue, tickets, cash-in & expense finance ledger, network routers/OLT/ODP GIS map, team management, warehouse inventory, ISP/server/thermal printer settings, and audit trail logs.
- **Public Quick Bill Check**: Instant bill lookup and QRIS payment from the login screen without signing in.
- **Offline-First Local Database**: Powered by **Room** pre-seeded with ISP data and **DataStore Preferences**, plus server URL ping test via OkHttp.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose (`@Serializable` type-safe routes)
- Room Database + KSP + DataStore Preferences
- ZXing Core (QRIS QR generation) + OkHttp
