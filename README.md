<div align="center">
  # 🚗 AutoAid

  *An On-Road Vehicle Breakdown Assistance System powered by OpenStreetMap.*

  [![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
  [![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
  [![OSM](https://img.shields.io/badge/OpenStreetMap-7EBC6F?style=for-the-badge&logo=openstreetmap&logoColor=white)](https://www.openstreetmap.org/)
</div>

---

AutoAid is a location-based Android application designed to assist users during unexpected vehicle breakdowns by providing real-time access to essential nearby services such as hospitals, police stations, garages, and petrol pumps. Traditional methods of seeking help are often time-consuming; AutoAid bridges this gap using a cost-effective, map-integrated UI.

## ✨ Features

- 📍 **Automated Location Support:** Fetches and displays your current coordinates accurately on the map.
- 🔧 **Service Categories:** Instantly find nearby mechanics, garages, towing services, or tire repair.
- 🚑 **Emergency Access:** Rapidly locate nearby hospitals and police stations during critical situations.
- 🗺️ **Open-Source Mapping:** Integrates OpenStreetMap (OSM) and the Overpass API for cost-effective, accurate geospatial data retrieval without relying on paid APIs.
- 📱 **Interactive UI:** Smooth navigation with MVVM architecture, ensuring high responsiveness.

## 📸 Screenshots

Here is a look at the system in action (extracted from the project report):

| Home & Map View | Finding Garages |
| :---: | :---: |
| <img src="assets/images/placeholder.png" width="400" alt="Map View"> | <img src="assets/images/placeholder.png" width="400" alt="Finding Garages"> |

| Emergency Services | Service Details |
| :---: | :---: |
| <img src="assets/images/placeholder.png" width="400" alt="Emergency Services"> | <img src="assets/images/placeholder.png" width="400" alt="Service Details"> |

*(Note: Replace the placeholder images with actual screenshots in the `assets/images` directory).*

## 🛠️ Architecture

- **Platform:** Native Android (Java)
- **Architecture Pattern:** MVVM (Model-View-ViewModel) for clean separation of concerns.
- **Mapping & Geospatial Data:** OpenStreetMap (OSM) integrated via `osmdroid`, coupled with the Overpass API to query nearby service nodes (hospitals, garages).
- **Backend/Database:** Firebase Realtime Database / Firestore (for user and service provider data).

## ⚙️ Local Setup Instructions

1. Clone this repository: `git clone https://github.com/ritesh-0608/AutoAid-Vehicle-Support.git`
2. Open the project in **Android Studio**.
3. Ensure that your device or emulator has internet access, as the app relies on OSM and Overpass API for real-time map data.
4. Sync the project with Gradle to download dependencies (like `osmdroid`).
5. Build and run the application.

---
<div align="center">
  <i>Engineered with ❤️ by Gaurav, Krish, Divyansh & Ritesh.</i>
</div>
