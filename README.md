# Location-Based Memo App

A sophisticated Android application that demonstrates location-based memo creation and geofencing capabilities. This project showcases a **mixed architecture approach**, combining traditional Android patterns with modern Clean Architecture principles.

## 🏗️ Architecture Overview

### Mixed Architecture Approach

This project employs a **mixed architecture pattern** as a real-world example of how modern development practices are integrated into existing codebases. As commonly happens in professional environments, complete architectural refactoring isn't always feasible, so we've adopted a hybrid approach:

> **"I decided to have my code in Clean Architecture and Repository pattern but as we can't refactor the existing code in the real world, so I have mixed architecture"**

### Architecture Patterns Used

#### **Legacy Architecture (Existing Code)**
- **Traditional MVVM**: ViewModels directly accessing Repository singleton
- **Activities with View Binding**: Traditional Android Activities (`Home`, `CreateMemo`, `ViewMemo`)
- **Singleton Repository Pattern**: Central `Repository` object for data access
- **Direct Database Access**: ViewModels directly calling repository methods

#### **Modern Clean Architecture (New Code)**
- **Domain Layer**: Use Cases, Repository interfaces, Domain models
- **Data Layer**: Repository implementations, Data sources, Services
- **Presentation Layer**: Compose UI, Modern ViewModels with Hilt injection
- **Dependency Injection**: Hilt for managing dependencies
- **Use Case Pattern**: Business logic encapsulated in specific use cases

## 📱 Features

### Core Functionality
- **📝 Memo Management**: Create, view and mark done location-based memos
- **📍 Location Selection**: Interactive Google Maps integration for precise location picking
- **🔔 Geofencing**: Automatic notifications when entering specified locations
- **✅ Task Completion**: Mark memos as complete with checkbox interaction
- **🔍 Filter Options**: View all memos or filter to show only open/incomplete ones

### Location Features
- **Current Location Detection**: Automatic GPS-based location retrieval
- **Google Maps Integration**: Interactive map for location selection
- **Address Resolution**: Automatic conversion of coordinates to human-readable addresses
- **Geofence Management**: Background location monitoring with customizable radius
- **Permission Handling**: Comprehensive location permission management

## 🛠️ Tech Stack

### **Core Technologies**
- **Language**: Kotlin 1.9.24
- **Build System**: Gradle with Android Build Tools 8.5.2
- **Min SDK**: 27
- **Target SDK**: 36

### **Architecture & DI**
- **Dependency Injection**: Hilt 2.48
- **Architecture Components**: Android Jetpack
- **Coroutines**: Kotlinx Coroutines 1.7.3

### **UI Technologies**
- **Legacy UI**: View Binding + RecyclerView
- **Modern UI**: Jetpack Compose
- **Material Design**: Material3 for Compose, Material Components for Views
- **Navigation**: Traditional Activity navigation + Compose Navigation

### **Data & Storage**
- **Database**: Room
- **Data Persistence**: SQLite with Room ORM
- **Migration Support**: Database schema migrations

### **Location & Maps**
- **Google Maps**: Play Services Maps
- **Location Services**: Play Services Location
- **Maps Compose**: Maps Compose for Jetpack Compose integration
- **Geofencing**: Native Android Geofencing API

### **Background Processing**
- **WorkManager**: for background tasks
- **Notifications**: Android Notification System
- **Broadcast Receivers**: For geofence events


## 🏗️ Project Structure

```
app/src/main/java/com/sap/codelab/
├── data/                           # Modern: Data Layer
│   ├── di/AppModule.kt            # Hilt dependency injection
│   ├── repository/                # Repository implementations
│   └── service/                   # Service implementations
├── domain/                        # Modern: Domain Layer
│   ├── model/                     # Domain models
│   ├── repository/                # Repository interfaces
│   ├── service/                   # Service interfaces
│   └── usecase/                   # Business logic use cases
├── presentation/                  # Modern: Presentation Layer
│   ├── ui/location/               # Compose-based location selection
│   ├── navigation/                # Navigation components
│   └── theme/                     # Compose theming
├── view/                          # Legacy: Traditional Activities
│   ├── home/                      # Home screen with RecyclerView
│   ├── create/                    # Memo creation
│   └── detail/                    # Memo detail view
├── repository/                    # Legacy: Singleton repository
├── model/                         # Legacy: Data models
└── utils/                         # Utility classes
```

## 🔄 Data Flow Examples

### Legacy Pattern (Existing Code)
```
Activity → ViewModel → Repository (singleton) → Database
```

### Modern Pattern (New Code)
```
Compose Screen → ViewModel → Use Case → Repository Interface → Repository Implementation → Service
```

## 🧪 Testing Strategy

The project implements a comprehensive testing strategy covering all architectural layers:

### **Unit Tests** (`app/src/test/`)
- **Use Case Testing**: Business logic validation
- **ViewModel Testing**: State management and UI logic
- **Repository Testing**: Data access layer validation
- **Service Integration Tests**: Location and notification services

### **Android Instrumented Tests** (`app/src/androidTest/`)
- **Compose UI Tests**: Modern Compose screen testing
- **Activity Tests**: Traditional Activity testing
- **Integration Tests**: End-to-end feature testing


## 🚀 Getting Started

### Prerequisites
1. **Android Studio**: Latest stable version
2. **Google Maps API Key**: Required for map functionality
3. **Android SDK**: Version 36 or higher

### Setup Instructions

**⚠️ Important**: The app requires a Google Maps API key to function properly.

1. **Get Google Maps API Key**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing one
   - Enable "Maps SDK for Android" API
   - Create credentials (API Key)

2. **Configure API Key**
   - Create `local.properties` file in the project root directory
   - Add your Google Maps API key:
     ```properties
     GOOGLE_MAPS_API_KEY=your_actual_api_key_here
     ```

3. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```

**Note**: Without the API key, the map functionality will not work and the app may crash when trying to access location features.

## 📐 Architecture Decisions

### Why Mixed Architecture?

This approach reflects **real-world development constraints**:

1. **Legacy Code Preservation**: Existing, stable features remain unchanged to avoid introducing bugs
2. **Gradual Migration**: New features use modern architecture patterns
3. **Team Learning**: Demonstrates both approaches for educational purposes
4. **Risk Management**: Incremental adoption reduces project risk
5. **Resource Constraints**: Complete refactoring isn't always feasible in business environments

### Key Architectural Benefits

- **Maintainability**: Clear separation of concerns in new code
- **Testability**: Modern code is easily testable with dependency injection
- **Scalability**: Use Case pattern allows for complex business logic
- **Code Reuse**: Domain layer promotes reusability across features

## 🔧 Development Guidelines

### For New Features
- Use **Clean Architecture** with Domain/Data/Presentation layers
- Implement **Hilt** dependency injection
- Create **Use Cases** for business logic
- Use **Jetpack Compose** for new UI screens
- Write comprehensive **unit tests** and **integration tests**

### For Existing Features
- Maintain existing patterns to avoid breaking changes
- Consider gradual migration during major updates
- Preserve existing test coverage


Built with ❤️ using modern Android development practices