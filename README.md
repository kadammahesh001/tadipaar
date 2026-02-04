# Tadipaar - Externment Monitoring System

**Tadipaar** is a secure, court-defensible monitoring system designed for the Pune Police. It tracks individuals served with externment orders ("Tadipari") to ensure compliance with geographic restrictions.

## 🚀 Features
*   **Secure Check-in**: Android app with CameraX-based facial capture and liveness checks (Blink/Smile challenges).
*   **Live Monitoring**: Real-time GPS tracking with "Heartbeat" mechanism.
*   **Security & Anti-Tamper**:
    *   **Device Binding**: Locks user account to a specific Android device ID.
    *   **Mock Location Detection**: Flags GPS spoofing apps.
*   **Admin Dashboard**: Web portal for officers to view live map status and receive alerts.
*   **Compliance**: Built with DPIA and Data Retention policies for DPDP Act 2023.

## 📂 Architecture
The project is organized into three main components:

*   `/backend` - **FastAPI (Python)**
    *   REST API, Geofencing Logic (Shapely), WebSocket Alerts.
*   `/android` - **Native Android (Kotlin)**
    *   Citizen App for check-ins and background tracking service.
*   `/web-admin` - **Next.js (React)**
    *   Officer Dashboard.

## 🛠️ Quick Start (Docker)

Ensure you have [Docker](https://www.docker.com/) and `docker-compose` installed.

1.  **Clone & Run**:
    ```bash
    git clone https://github.com/your-org/tadipaar.git
    cd tadipaar
    docker-compose up --build
    ```

2.  **Access Services**:
    *   **Backend API**: `http://localhost:8000/docs` (Swagger UI)
    *   **Admin Portal**: `http://localhost:3001`
    *   **Database**: `localhost:5432`

## 📱 Android Setup (Development)
1.  Open `/android` in **Android Studio**.
2.  Sync Gradle files.
3.  Run on an Emulator or Physical Device.
    *   *Note*: For local backend, ensure emulator can reach `10.0.2.2:8000`.

## 🔒 License & Compliance
This software is intended for Law Enforcement usage.
Refer to `DPIA_and_Retention_Policy.md` for data privacy details.
