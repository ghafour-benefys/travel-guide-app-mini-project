# Marrakech Guide - Travel Guide App

A comprehensive travel guide app for Marrakech that allows users to discover places, create itineraries, save favorites, and leave reviews.

## Features

### ✅ Core Features Implemented

1. **Authentication**
   - Sign up / Login with email + password
   - Forgot password flow
   - Profile screen with user preferences
   - Secure session management

2. **Home / Discover**
   - Trending places section
   - Categories (Attractions, Food, Souks, Museums, Riads, Experiences)
   - Recommended places based on user interests
   - Search functionality

3. **Place Details**
   - Photo gallery
   - Detailed descriptions
   - Opening hours and entry fees
   - Address with map integration
   - Ratings and reviews
   - Add to favorites
   - Share functionality

4. **Map View**
   - Interactive map with place markers
   - Tap markers to view place details
   - Google Maps integration

5. **Favorites**
   - Save/unsave places
   - Favorites list with sorting

6. **Itineraries**
   - Create and manage itineraries
   - Add places to itineraries
   - Reorder places (drag & drop support ready)

7. **Reviews**
   - Rate places (1-5 stars)
   - Write and edit reviews
   - View all reviews for a place

8. **Practical Tips**
   - Safety guidelines
   - Transport information
   - Cultural tips
   - Scams to avoid
   - Useful phrases (EN/FR)

## Architecture

The app follows **Clean Architecture** principles:

- **Data Layer**: Room database, repositories, DAOs
- **Domain Layer**: ViewModels, business logic
- **UI Layer**: Jetpack Compose screens and components

### Data Models

- `User`: User accounts with preferences
- `Category`: Place categories
- `Place`: Tourist attractions, restaurants, etc.
- `Review`: User reviews and ratings
- `Favorite`: User saved places
- `Itinerary`: User travel plans
- `ItineraryItem`: Places in an itinerary

## Setup Instructions

### 1. Google Maps API Key

1. Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
2. Enable the following APIs:
   - Maps SDK for Android
   - Places API (optional, for enhanced features)
3. Add your API key to `app/build.gradle.kts`:
   ```kotlin
   manifestPlaceholders["MAPS_API_KEY"] = "YOUR_ACTUAL_API_KEY"
   ```

### 2. Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on an emulator or device (API 24+)

### 3. Sample Data

The app automatically seeds sample data on first launch:
- Categories (Attractions, Food, Souks, etc.)
- Popular places in Marrakech (Jemaa el-Fnaa, Bahia Palace, etc.)

## Project Structure

```
app/src/main/java/com/ghafour/marrakechguide/
├── data/
│   ├── local/          # Room database, DAOs, converters
│   ├── model/          # Data models/entities
│   └── repository/     # Repository implementations
├── ui/
│   ├── components/     # Reusable UI components
│   ├── navigation/     # Navigation setup
│   ├── screen/         # Screen composables
│   │   ├── auth/       # Login, SignUp, ForgotPassword
│   │   ├── home/       # Home/Discover screen
│   │   ├── place/      # Place detail screen
│   │   ├── map/        # Map screen
│   │   ├── favorites/  # Favorites screen
│   │   ├── itineraries/# Itineraries screen
│   │   ├── profile/    # Profile screen
│   │   └── tips/       # Practical tips screen
│   ├── theme/          # Material theme
│   └── viewmodel/      # ViewModels
└── MainActivity.kt     # App entry point
```

## Dependencies

- **Jetpack Compose**: Modern UI toolkit
- **Room**: Local database
- **Navigation Compose**: Navigation between screens
- **Coil**: Image loading
- **Google Maps Compose**: Map integration
- **DataStore**: Preferences storage
- **Coroutines**: Asynchronous operations

## Security Notes

- Passwords are hashed using SHA-256 (consider upgrading to bcrypt for production)
- User data is stored locally in Room database
- Session management via DataStore
- Admin role support for managing places and categories

## Future Enhancements

- [ ] Email verification
- [ ] Social login (Google, Facebook)
- [ ] Offline mode with sync
- [ ] Push notifications
- [ ] Itinerary sharing
- [ ] PDF export for itineraries
- [ ] Advanced search filters
- [ ] Distance-based recommendations
- [ ] Multi-language support (full FR/EN)
- [ ] Image upload for reviews
- [ ] Report review functionality

## License

This project is created for educational purposes.

## Notes

- The app uses a local database (Room) for data storage
- For production, consider integrating with a backend API
- Google Maps requires an API key to function
- Sample images use placeholder URLs - replace with actual image URLs or local resources

