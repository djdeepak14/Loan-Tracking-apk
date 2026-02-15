# Loan Tracker App

A simple, modern, and intuitive Android application built with Jetpack Compose to help you keep track of loans given and taken. The app is designed with a clean, minimal UI and follows Material 3 design principles.

## ✨ Features

- **Customer Management**: Easily add, edit, and delete customers.
- **Loan Tracking**: Record loans as either "Given" or "Taken" with details like amount, date, and remarks.
- **Dashboard**: Get a quick overview of your total balance—what you need to receive and what you need to pay.
- **Transaction History**: View a detailed, per-customer history of all transactions.
- **Modern UI & UX**:
    - Expandable and collapsible lists for a clutter-free interface.
    - Long-press gestures for quick editing.
    - Smooth animations for a delightful user experience.
- **Personalization**:
    - A personalized welcome screen.
    - Support for both Light and Dark themes.
- **Local Data Storage**: All data is securely stored locally on your device using the Room database.

## 📸 Screenshots

*(It's highly recommended to add screenshots of your app here to showcase the UI. You can add images like this:)*

| Light Mode | Dark Mode |
| :---: | :---: |
| *Screenshot_1.png* | *Screenshot_2.png* |
| *Screenshot_3.png* | *Screenshot_4.png* |


## 🛠️ Tech Stack

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) for building the entire UI with a declarative approach.
- **Architecture**: MVVM (Model-View-ViewModel).
- **Database**: [Room](https://developer.android.com/training/data-storage/room) for robust, local data persistence.
- **Asynchronous Programming**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) and [Flow](https://developer.android.com/kotlin/flow) for managing background tasks and reactive data streams.
- **Dependency Injection**: Manual injection using a ViewModelFactory.
- **Language**: [Kotlin](https://kotlinlang.org/)

## 🚀 How to Build

To build and run this project, you'll need:

1.  **Android Studio** (latest stable version recommended).
2.  Clone the repository:
    ```sh
    git clone https://github.com/djdeepak14/Loan-Tracking-apk.git
    ```
3.  Open the project in Android Studio.
4.  Let Gradle sync the dependencies.
5.  Run the app on an Android emulator or a physical device.
