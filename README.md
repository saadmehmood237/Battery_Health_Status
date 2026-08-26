# Battery Health

A simple Android app that shows live battery information on a single screen.

## Features
- Battery percentage with a circular progress indicator
- Battery health status (Good, Overheat, Dead, etc.)
- Charging status (Charging / Discharging / Full)
- Battery temperature and voltage
- Power source detection (USB / AC / Wireless / Not plugged)
- Battery icon changes automatically when the charger is plugged or unplugged

## Tech Stack
- Java
- Android SDK (BatteryManager, BroadcastReceiver)
- Material Components

## How It Works
The app registers a `BroadcastReceiver` for `ACTION_BATTERY_CHANGED` and updates the UI in real time whenever the battery status changes — no manual refresh needed.

## Screenshots
![Dashboard](screenshots/dashboard.jpeg)

## Setup
1. Clone the repo
2. Open in Android Studio
3. Run on an emulator or physical device
