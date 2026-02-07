# 👨‍🍳 Christ Canteen - Vendor Dashboard (Kitchen Display System)

> **Hackathon Project:** A high-efficiency Kitchen Display System (KDS) designed to manage peak-hour student orders instantly.

## 📱 Project Overview
The **Christ Canteen Vendor App** replaces traditional printed tickets with a real-time digital dashboard. It acts as the "Command Center" for the kitchen staff, allowing them to see incoming orders instantly, prioritize them by wait time, and notify students with a single tap.

This system is built for **speed and simplicity**, ensuring kitchen staff can process 100+ orders during a 20-minute break without confusion.

## ✨ Key Features

### 1. 📟 Real-Time Kitchen Display (KDS)
* **Instant Order Injection:** Orders placed by students appear on the screen **milliseconds** later via Firebase Cloud Firestore listeners.
* **Auto-Sorting (FIFO):** The system automatically prioritizes the "Oldest" orders at the top, ensuring fairness and reducing student complaints.
* **Status Coding:** Visual cues distinguish between *New Orders* (White) and *Ready Orders* (Green) for quick scanning.

### 2. ⚡ One-Tap Status Updates
* **Simplified Workflow:** Kitchen staff move orders through the lifecycle with single buttons:
    * **"ACCEPT"**: Moves order to *Preparing* (Notifies student: "We are cooking").
    * **"MARK READY"**: Moves order to *Ready* (Notifies student: "Come pick up token #45").
* **Queue Clearing:** Once picked up, orders are removed from the active view to keep the dashboard clean.

### 3. 🔔 Congestion Management
* **Late Pickup Flagging:** Identifies orders that have been sitting on the counter too long, allowing staff to move them to the "Holding Area" to free up counter space.
* **Load Balancing:** Helps staff visualize the current "Rush Intensity" by showing the total active queue count.

### 4. 🔒 Secure & Isolated
* **Vendor ID Locking:** The app is hardcoded to receive orders only for specific outlets (e.g., "Mingos"), preventing cross-outlet confusion.
* **Crash-Resilient:** Uses local caching to ensure no orders are lost even if the canteen Wi-Fi flickers.

---

## 🛠️ Tech Stack
* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose (Material3 Design)
* **Backend:** Firebase Firestore (Real-time updates)
* **Architecture:** Event-Driven Architecture (Firestore Snapshots)
* **Hardware:** Optimized for Tablet / Landscape Mode usage

---

## 🚀 How to Run This Project

### Prerequisites
* Android Studio Hedgehog or later.
* A Tablet or Large-Screen Emulator (recommended).

### Installation Steps
1.  **Clone the Repository**
    ```bash
    git clone [https://github.com/YourUsername/Canteen_Vendor.git](https://github.com/YourUsername/Canteen_Vendor.git)
    ```
2.  **Add Firebase Configuration**
    * **Crucial:** Use the *same* `google-services.json` file as the Student App to ensure they share the same database.
    * Place it in the `app/` directory.
3.  **Sync & Run**
    * Select a Tablet Emulator (e.g., Pixel C) for the best experience.
    * Click **Run**.

---

## 📸 Screenshots
| Active Orders (Rush) | Order Details | Status Update |
|:---:|:---:|:---:|
| *(Add Screenshot)* | *(Add Screenshot)* | *(Add Screenshot)* |

---

## 🔮 Future Roadmap
* [ ] **Inventory Sync:** Automatically disable menu items on the Student App when stock runs low.
* [ ] **Analytics Dashboard:** End-of-day reports showing "Busiest Hour" and "Top Selling Items."
* [ ] **Thermal Printer Integration:** Bluetooth printing for physical receipts (optional).

---

**Made with ❤️ for Christ University Hackathon**
