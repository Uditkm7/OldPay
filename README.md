# UpiGetway (Android)

Native Android (Kotlin + Jetpack Compose + Material 3 + Room) rewrite of **UditTechz UpiGetway** — a UPI Payment Gateway, Dynamic QR Code Generator, Merchant Connector, Wallet Payout, and Developer API Manager.

## Key Features
- **Landing & Auth**: Disclaimer notice, merchant overview & pricing preview, mobile + password login (with 3-attempt lockout & ban handling), full KYC registration (PAN, Aadhaar, PIN), and password recovery.
- **Dashboard**: Wallet balance badge, compliance notice, live announcement ticker, Gateway Health / Used Transactions / Plan Expiry / Plan Status KPI cards, quick actions, and recent orders.
- **UPI Merchant Settings**: Add and verify HDFC Vyapar, PhonePe, Paytm, BharatPe, and Google Pay Business accounts.
- **Transactions & Live UPI QR Checkout**: Create payment orders, generate scannable `upi://pay` QR codes natively with ZXing, launch UPI apps via Android Intent, filter orders, verify 12-digit UTRs, and simulate payment callbacks.
- **Wallet & Payouts**: Top-up wallet (₹50 min with 2% gateway charge preview), request UPI/Bank payouts (₹10 min with IFSC), and track payout reports.
- **Developer Hub & Admin**: Regenerate API tokens, configure webhook callback URLs, inspect Create Order / Check Order Status / Payout API docs & SDKs, manage subscription plans, and administer merchant users (for Admin role).

## Demo Credentials
- **Merchant User**: `9876543210` / `demo1234`
- **Admin User**: `9999999999` / `admin1234`
