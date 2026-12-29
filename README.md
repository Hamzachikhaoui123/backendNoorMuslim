# NoorMuslim API 🕌

REST API developed with **Java 17 and Spring Boot** for the NoorMuslim mobile application.

The API provides nearby mosque discovery using the user's GPS coordinates and OpenStreetMap data.

## 🚀 Features

- **Nearby Mosques:** Find mosques based on latitude, longitude and search radius.
- **OpenStreetMap Integration:** Retrieve mosque data using the Overpass API.
- **Distance Calculation:** Calculate the distance between the user's location and nearby mosques.
- **Result Sorting:** Display mosques from nearest to farthest.
- **Caching:** Cache mosque search results for 24 hours.
- **Rate Limiting:** Limit API requests to protect the backend.
- **Input Validation:** Validate GPS coordinates and search radius.

## 🛠️ Technologies

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Validation
- Spring Cache
- Caffeine
- Bucket4j
- Maven
- OpenStreetMap / Overpass API
- Docker

## 📁 Project Structure

```text
src/main/java/com/mosques/firstApplication/
│
├── config/
│   ├── RestTemplateConfig.java
│   └── MosqueRateLimitFilter.java
│
├── controller/
│   └── MosqueController.java
│
├── service/
│   ├── MosqueService.java
│   └── MosqueCacheService.java
│
├── dto/
│   └── MosqueResponse.java
│
└── FirstApplication.java
```

## ⚙️ Getting Started

### Prerequisites

- Java 17
- Git
- Maven (or the included Maven Wrapper)

### Clone the repository

```bash
git clone YOUR_REPOSITORY_URL
cd firstApplication
```

### Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
./mvnw spring-boot:run
```

The API runs locally on:

```text
http://localhost:8080
```

## 🌍 API Endpoint

### Find Nearby Mosques

**GET** `/api/mosques/nearby`

Query parameters:

| Parameter | Description | Example |
|---|---|---|
| latitude | User latitude | 36.8065 |
| longitude | User longitude | 10.1815 |
| radius | Search radius in meters | 5000 |

Example request:

```http
GET http://localhost:8080/api/mosques/nearby?latitude=36.8065&longitude=10.1815&radius=5000
```

### Example JSON Response

```json
[
  {
    "id": 123456,
    "name": "Mosque Example",
    "type": "mosque",
    "latitude": 36.8065,
    "longitude": 10.1815,
    "address": "Tunisia",
    "distanceMeters": 250
  }
]
```

## 🔒 Security and Performance

- GPS coordinate validation.
- Request rate limiting.
- 24-hour in-memory cache.
- HTTPS recommended for production deployments.
- Public Overpass servers are subject to usage policies and availability.

**Note:** The current cache and rate limiter are in-memory and reset when the application restarts.

## ☁️ Deployment

The application can be containerized using Docker and deployed to platforms such as Render.

A `Dockerfile` is provided for deployment.

## 📱 Mobile Application

This backend is designed to work with the NoorMuslim React Native application.

Main integration:

```text
React Native App
       |
       v
Spring Boot REST API
       |
       v
OpenStreetMap Overpass API
       |
       v
Nearby Mosques
```

## 🗺️ Data Source

Mosque information is retrieved from [OpenStreetMap](https://www.openstreetmap.org/) through the [Overpass API](https://overpass-api.de/).

OpenStreetMap data is available under the Open Database License (ODbL).

## 👨‍💻 Project

**NoorMuslim API** — Backend for an Islamic mobile application.

Developed with Java and Spring Boot.
