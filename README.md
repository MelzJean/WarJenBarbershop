# WarJen Barbershop

Android app for **WarJen Barbershop**, built with Kotlin and Jetpack Compose, supporting **Customer**, **Barber**, **Co-Admin**, and **Admin** workflows.

## Features

- **Customer Experience**
  - Quick onboarding with **First Name & Last Name** (duplicate-name check via Supabase, persistent session until log out).
  - Discover **Men's Cut Styles** and **Women's Cut Styles** with style details and descriptions.
  - **Walk-In Queue** status pinned at the top with one-tap **Join / Leave Queue** and live sync.
  - View **Active Barbers** (clocked-in barbers only), book appointments (**Now** or scheduled date/time), reschedule/cancel, and rate completed cuts.
  - **Want the App?** QR code in Settings linking to GitHub Releases.

- **Admin, Co-Admin & Barber Experience**
  - Live **Agenda** with Today / Calendar views, walk-in logger, in-chair notes, and cash checkout (`HH:mm:ss` / 12-hour timestamps).
  - **Queue Sheet** with one-tap **Seat** (moves customer into agenda) and **Remove**.
  - **Customer** directory tab with tappable per-customer cut history (style, date, 12-hour time, price, and status).
  - **Shop** tab with walk-in queue toggle, **Active Chair Roster** (online status + star ratings), service menu, and **Haircut Gallery** upload/delete.
  - **Role & Staff Access** to promote/demote Barbers or Co-Admin and remove old device profiles.
  - **Available as Barber** toggle in Station Settings so Admin/Co-Admin can switch between working as a barber or Admin-only mode.

## Tech Stack

- **UI:** Jetpack Compose (Material 3, adaptive phone & tablet layouts)
- **Architecture:** Clean modular layers (`core/`, `domain/`, `data/`, `feature/`, `ui/navigation/`)
- **Backend:**
  - **Supabase** (PostgREST & Storage): `user_profiles`, `appointments`, `client_profiles`, `ledger_transactions`, `shop_services`, `haircut_gallery`
  - **Firebase Realtime Database**: live walk-in queue, chair status, and staff clock-in logs

## Download

Latest APK releases are published on [GitHub Releases](https://github.com/MelzJean/WarJenBarbershop/releases/latest).

## Developer

**Melanio Casipong**
