# WishList - Social Gift Coordination App

A Kotlin Multiplatform social network app that lets users create Birthday and Christmas wishlists while preserving the element of surprise.

## 🎯 Core Features

### The Innovation
- **Hidden Purchase Status**: Friends can mark items as purchased to avoid duplicates, but the wishlist owner can't see what's been bought until after their special day
- **Smart Visibility**: Purchase status is automatically revealed after the event date passes

### Social Features
- Add friends and manage friend requests
- Create Birthday and Christmas wishlists
- Browse friends' active wishlists
- Mark items as purchased (friends only)
- Priority levels and price tracking

## 🏗️ Architecture

### Kotlin Multiplatform
- **Shared Business Logic**: Core wishlist functionality, friend management, and privacy rules
- **Platform-Specific UI**: Native Android (Jetpack Compose) and iOS (SwiftUI) interfaces
- **Repository Pattern**: Clean separation between data layer and business logic

### Current Storage
- In-memory storage for development/demo
- Ready for cloud integration (Firebase, Supabase, etc.)

## 🚀 Getting Started

### Prerequisites
- JDK 11 or higher
- Android Studio (for Android development)
- Xcode (for iOS development, macOS only)

### Building the Project

#### Shared Library
```bash
./gradlew build
./gradlew test
```

#### Android App
```bash
./gradlew :androidApp:assembleDebug
# Or open in Android Studio and run
```

#### iOS App
```bash
# First build the shared framework
./gradlew embedAndSignAppleFrameworkForXcode

# Then open iosApp/iosApp.xcodeproj in Xcode
```

## 📱 Platform Features

### Android (Jetpack Compose)
- Material 3 design system
- Navigation component
- Floating action buttons
- Card-based layouts

### iOS (SwiftUI)
- Native iOS design patterns
- Tab-based navigation
- Sheet presentations
- SF Symbols integration

## 🔮 Future Enhancements

- [ ] Firebase/Supabase integration
- [ ] User authentication
- [ ] Push notifications
- [ ] Image uploads for wishlist items
- [ ] Gift purchase tracking
- [ ] Social features (comments, reactions)
- [ ] Export/share wishlists

## 🛠️ Development

### Project Structure
```
├── src/commonMain/kotlin/          # Shared business logic
│   ├── data/                       # Data models
│   ├── service/                    # Business logic services
│   ├── repository/                 # Data access layer
│   └── utils/                      # Utility functions
├── src/commonTest/kotlin/          # Shared tests
├── androidApp/                     # Android-specific code
│   └── src/main/kotlin/           # Compose UI screens
└── iosApp/                        # iOS-specific code
    └── iosApp/                    # SwiftUI views
```

### Key Classes
- `WishlistApp`: Main application coordinator
- `WishlistService`: Core wishlist logic with privacy rules
- `FriendshipService`: Friend management
- `AppRepository`: Data persistence interface

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📞 Support

For questions or support, please open an issue on GitHub.

---

Built with ❤️ using Kotlin Multiplatform