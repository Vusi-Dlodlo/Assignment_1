# Android API Management System

A comprehensive Android application for managing APIs, users, and consumers with a modern Material Design UI.

## Features

### 1. Dashboard
- System overview with real-time statistics
- Total APIs, Active APIs count
- Total Users and Consumers count
- Recent activity feed
- Quick action buttons for common tasks
- Navigation drawer for easy access to all features

### 2. Manage APIs
- View all registered APIs
- Add new API endpoints
- Search and filter APIs
- View API details (endpoint, method, version, status)
- Delete APIs
- Track API statistics (calls, success rate, response time)

### 3. Manage Users
- View all system users
- Filter by status (Active, Inactive, Pending)
- Filter by role (Admin, Developer, Viewer)
- Search users by name, email, or username
- View detailed user information
- Delete users

### 4. Onboard Users
- Add new users to the system
- Set user roles (Admin, Developer, Viewer)
- Assign departments
- Collect contact information
- Email validation
- Automatic status assignment

### 5. Add Consumers
- Register new API consumers
- Generate unique API keys
- Set subscription tiers (Free, Basic, Premium, Enterprise)
- Configure rate limits based on tier
- Collect company information
- Track consumer requests and usage

## Technical Stack

### Architecture
- **Pattern**: MVVM (Model-View-ViewModel)
- **Language**: Kotlin
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### Libraries & Dependencies
- **AndroidX Core**: Core KTX 1.12.0
- **AppCompat**: 1.6.1
- **Material Design**: 1.11.0
- **ConstraintLayout**: 2.1.4
- **Navigation Component**: 2.7.6
- **Lifecycle Components**: 2.7.0
- **Room Database**: 2.6.1
- **Coroutines**: 1.7.3
- **Retrofit**: 2.9.0 (for API calls)
- **MPAndroidChart**: 3.1.0 (for charts)
- **Gson**: 2.10.1 (for JSON parsing)

## Project Structure

```
android-api-management/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/apimanagement/
│           │   ├── activities/
│           │   │   ├── DashboardActivity.kt
│           │   │   ├── ManageApiActivity.kt
│           │   │   ├── ManageUsersActivity.kt
│           │   │   ├── OnboardUserActivity.kt
│           │   │   ├── AddConsumerActivity.kt
│           │   │   └── ApiDetailsActivity.kt
│           │   ├── adapters/
│           │   │   ├── ApiAdapter.kt
│           │   │   ├── UserAdapter.kt
│           │   │   ├── ConsumerAdapter.kt
│           │   │   └── ActivityAdapter.kt
│           │   ├── database/
│           │   │   ├── AppDatabase.kt
│           │   │   ├── ApiDao.kt
│           │   │   ├── UserDao.kt
│           │   │   └── ConsumerDao.kt
│           │   ├── models/
│           │   │   ├── ApiModel.kt
│           │   │   ├── UserModel.kt
│           │   │   ├── ConsumerModel.kt
│           │   │   └── DashboardData.kt
│           │   ├── repositories/
│           │   │   ├── ApiRepository.kt
│           │   │   ├── UserRepository.kt
│           │   │   └── ConsumerRepository.kt
│           │   ├── viewmodels/
│           │   │   ├── ApiViewModel.kt
│           │   │   ├── UserViewModel.kt
│           │   │   ├── ConsumerViewModel.kt
│           │   │   └── DashboardViewModel.kt
│           │   └── utils/
│           │       └── ApiKeyGenerator.kt
│           └── res/
│               ├── layout/
│               │   ├── activity_dashboard.xml
│               │   ├── activity_manage_api.xml
│               │   ├── activity_manage_users.xml
│               │   ├── activity_onboard_user.xml
│               │   ├── activity_add_consumer.xml
│               │   ├── activity_api_details.xml
│               │   ├── nav_header.xml
│               │   ├── dialog_add_api.xml
│               │   ├── item_api.xml
│               │   ├── item_user.xml
│               │   ├── item_consumer.xml
│               │   └── item_activity.xml
│               ├── menu/
│               │   └── navigation_menu.xml
│               ├── values/
│               │   ├── colors.xml
│               │   ├── strings.xml
│               │   ├── themes.xml
│               │   └── dimens.xml
│               └── xml/
│                   ├── backup_rules.xml
│                   └── data_extraction_rules.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Database Schema

### APIs Table
- id (Primary Key)
- name, endpoint, method, description
- version, status, category, baseUrl
- createdAt, updatedAt
- totalCalls, successRate, avgResponseTime

### Users Table
- id (Primary Key)
- username, email, fullName
- role, department, status
- phoneNumber, profileImageUrl
- createdAt, lastLoginAt, apiAccessCount

### Consumers Table
- id (Primary Key)
- name, companyName, email
- apiKey, status, subscriptionTier
- rateLimit, totalRequests
- createdAt, expiryDate
- contactPerson, phoneNumber, address

## Building the Project

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 17
- Android SDK 34
- Gradle 8.1.0+

### Build Steps
1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to the `android-api-management` folder
4. Wait for Gradle sync to complete
5. Click "Run" or press Shift+F10

### Build from Command Line
```bash
cd android-api-management
./gradlew assembleDebug
```

## Features in Detail

### Dashboard
- Real-time statistics cards
- Quick navigation buttons
- Recent activity feed with timestamps
- Material Design cards with elevation
- Swipe-to-refresh support

### API Management
- RecyclerView with card-based items
- Search functionality
- Add API dialog with validation
- Status indicators (Active/Inactive/Deprecated)
- Color-coded method tags

### User Management
- Filter by status and role
- Search across multiple fields
- User details dialog
- Delete confirmation

### Consumer Management
- Automatic API key generation
- Tier-based rate limiting
- Subscription management
- Request tracking

## Color Scheme

- **Primary**: #1976D2 (Blue)
- **Primary Dark**: #1565C0
- **Accent**: #FF5722 (Deep Orange)
- **Active Status**: #4CAF50 (Green)
- **Pending Status**: #FFC107 (Amber)
- **Inactive Status**: #9E9E9E (Grey)

## Future Enhancements

1. API Analytics Dashboard with charts
2. Real-time API monitoring
3. Push notifications for system events
4. Export data to CSV/PDF
5. Advanced filtering and sorting
6. Dark theme support
7. Multi-language support
8. Biometric authentication
9. API request testing interface
10. Rate limiting visualization

## License

This project is created for educational purposes.

## Contributors

Generated with Claude Code - AI Assistant for Android Development
