# Creative Learn (E-Learning App)

Creative Learn is a comprehensive Android E-Learning application designed to provide users with a seamless and interactive educational experience. Built with Java and Android Studio, this application offers a centralized platform to explore, save, and manage various programming and technology courses.

## Features

*   **User Authentication:** Secure sign-up and login functionality with SQLite-backed user management.
*   **Explore Courses:** Browse a categorized list of courses including C, C++, Java, Python, Web Development, DSA, Artificial Intelligence, and Machine Learning.
*   **Course Details:** Dive into specific course sections and curriculum tailored for beginners and advanced learners alike.
*   **Search Functionality:** Easily find specific courses using the built-in search bar.
*   **Bookmark System:** Save and organize favorite courses for quick access later.
*   **Profile Management:** Customize user profiles, including displaying and updating profile pictures and user names.
*   **Modern UI:** A clean, intuitive interface featuring Bottom Navigation and a Navigation Drawer for effortless app traversal.

## Technology Stack

*   **Language:** Java
*   **Platform:** Android (Android Studio)
*   **Database:** SQLite (Local storage for users, courses, bookmarks, and curriculum)
*   **Image Loading:** Glide (Optimized image caching and loading for list items)
*   **Architecture:** UI mapped out with modern Android architecture components like NavController for fragment-based navigation.

## Setup and Installation

1.  **Clone the repository:**
    ```bash
    git clone <repository_url>
    ```
2.  **Open the project:**
    *   Open Android Studio.
    *   Select "Open an existing Android Studio project".
    *   Navigate to the cloned `E_learning` directory and open it.
3.  **Sync Gradle:**
    *   Allow Android Studio to sync and download the necessary Gradle dependencies.
4.  **Run the app:**
    *   Connect an Android device or start an emulator.
    *   Click the "Run" button (green play icon) in Android Studio.

## Database Structure

The local SQLite database (`Elearning.db`) utilizes several tables to manage app state:
*   `users`: Stores authentication details and profile metadata.
*   `courses`: Holds course titles, descriptions, image references, and URL links.
*   `course_sections`: Defines the modular curriculum sections for each individual course.
*   `bookmarks`: Tracks the relationship between users and their saved courses.

## Contributing

Contributions are welcome! If you'd like to improve the app, please feel free to submit a pull request or open an issue discussing the changes you'd like to make.
