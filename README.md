# FitSphere – Smart Gym & Fitness Management Application

<p align="center">
  <strong>Your Fitness Journey Starts Here!</strong>
</p>

##  Project Overview

FitSphere is an Android-based Smart Gym and Fitness Management Application developed using Java and XML.

The application helps users manage their fitness activities, explore personalized workout plans, track daily physical activity, monitor fitness progress, and receive AI-based workout recommendations.

FitSphere combines Android development, Firebase services, sensor-based activity tracking, and Machine Learning to provide an integrated fitness management experience.

##  Project Objectives

- Develop a smart and user-friendly fitness application.
- Provide secure user registration and login.
- Help users explore different workout plans.
- Monitor daily physical activity through step tracking.
- Calculate estimated calories burned.
- Provide personalized AI-based workout recommendations.
- Analyze user information such as age, weight, height, fitness goal, and fitness level.
- Integrate a trained Machine Learning model into an Android application.

##  Main Features

### 1. User Authentication
- User Sign Up and Login.
- Firebase Authentication integration.
- User account management.
- Input validation and error handling.

### 2. User Profile Management
- Collect user information.
- Store user profile data in Firebase Firestore.
- Manage fitness-related information.

### 3. Dashboard
- Central application dashboard.
- Easy navigation between application modules.
- Access to workout, progress, and AI recommendation features.

### 4. Workout Plans
FitSphere provides different workout categories:

- Basic Fitness
- Weight Loss
- Muscle Building

Users can explore workout exercises according to their fitness goals and levels.

### 5. Daily Step Tracking
- Track daily steps using Android device sensors.
- Display daily step count.
- Calculate estimated calories burned.
- Monitor the daily fitness goal.
- Store daily progress using SharedPreferences.

### 6. AI-Based Fitness Recommendations

FitSphere includes a Machine Learning-based workout recommendation system.

Users provide fitness information, including:

- Age
- Weight
- Height
- Daily Steps
- Fitness Goal
- Fitness Level
- Workout Duration

The trained AI model processes the input and predicts a suitable workout plan.

### 7. Age-Based Recommendations

The AI recommendation system considers different age groups:

- 13–19 years
- 20–29 years
- 30–39 years
- 40–49 years
- 50+ years

This helps the application select workout recommendations based on the user's age group and fitness information.

### 8. Input Validation
- Validate user inputs.
- Prevent invalid or incomplete information.
- Display appropriate error messages.

##  AI Model Information

FitSphere uses a Neural Network-based Machine Learning model for workout recommendations.

| Model Detail | Description |
|---|---|
| Algorithm | Artificial Neural Network |
| Training Dataset | 1,080 synthetic records |
| Input Features | 14 |
| Workout Classes | 54 |
| Hidden Layers | 128, 64, 32 neurons |
| Hidden Activation | ReLU |
| Output Activation | Softmax |
| Training Epochs | 40 |
| Model Format | TensorFlow Lite (TFLite) |

### AI Model Workflow

1. Collect fitness-related information from the user.
2. Preprocess and normalize the input features.
3. Pass the processed information to the trained neural network.
4. Predict the most suitable workout class.
5. Display the recommended workout plan in the Android application.

### Model Training

The Machine Learning model was developed and trained using:

- Python
- Google Colab
- TensorFlow / Keras
- Pandas
- NumPy
- Scikit-learn

The dataset was divided into:

- Training Records: 864
- Testing Records: 216

The trained model was converted into TensorFlow Lite format for integration into the Android application.

**Note:** The model is an academic prototype trained on synthetic data. Its predictions are not medically validated and should not be considered professional medical or fitness advice.

##  Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| Firebase Authentication | User authentication |
| Firebase Firestore | Cloud database |
| SharedPreferences | Local progress storage |
| Android Sensors | Daily step tracking |
| Python | Machine Learning development |
| Google Colab | AI model training |
| TensorFlow / Keras | Neural Network training |
| TensorFlow Lite | Android AI model integration |

##  Application Architecture

The application consists of the following major components:

1. **Presentation Layer:** Android activities and XML layouts.
2. **Authentication Layer:** Firebase Authentication.
3. **Database Layer:** Firebase Cloud Firestore.
4. **Local Storage Layer:** SharedPreferences.
5. **Activity Tracking Layer:** Android sensor integration.
6. **AI Layer:** TensorFlow Lite-based workout recommendation model.

##  Project Structure

```text
FitSphere/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/example/fitsphere/
│   │       │       ├── MainActivity.java
│   │       │       ├── LoginActivity.java
│   │       │       ├── SignupActivity.java
│   │       │       ├── DashboardActivity.java
│   │       │       ├── WorkoutActivity.java
│   │       │       ├── ProgressActivity.java
│   │       │       └── AIRecommendationActivity.java
│   │       │
│   │       ├── res/
│   │       │   └── layout/
│   │       │
│   │       ├── assets/
│   │       │   ├── fitsphere_model.tflite
│   │       │   └── fitsphere_metadata.json
│   │       │
│   │       ├── AndroidManifest.xml
│   │       └── google-services.json
│   │
│   └── build.gradle.kts
│
├── README.md
└── .gitignore
```

*Note: The structure above represents the main project files. Your actual project may contain additional activities, layouts, and resources.*

##  Installation and Setup

### Prerequisites

- Android Studio
- Java Development Environment
- Android device or emulator
- Firebase account
- Internet connection

### Step 1: Clone Repository

```bash
git clone https://github.com/Maryam12355/FitSphere.git
```

### Step 2: Open Project

1. Open Android Studio.
2. Select Open Project.
3. Choose the cloned FitSphere folder.
4. Wait for Gradle synchronization.

