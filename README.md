# Multi-lingual Voice Assistant with Biometric Authentication

[![Java Version](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![Build Tool](https://img.shields.io/badge/Build-Maven-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

A sophisticated, secure, and intelligent desktop assistant built in Java. This project combines cutting-edge **Computer Vision**, **Natural Language Processing**, and **System Monitoring** to provide a seamless, multi-lingual, and secure user experience.

---

## 🌟 Key Features

### 🔐 Biometric Face Authentication
*   **Security First**: Replaces traditional passwords with high-precision facial recognition.
*   **JavaCV & OpenCV Integration**: Uses native webcam access and Haarcascade models to verify identity before granting system access.
*   **Seamless Login**: Automated frame capture logic with environmental lighting adjustment.

### 🎙️ Multi-lingual Offline Engine
*   **Privacy-Centric**: All speech processing happens locally on your machine using the **Vosk** engine—no data is sent to the cloud.
*   **Diverse Language Support**: Fully optimized for **English, Hindi, and Telugu**.
*   **Precision Audio Gating**: Implements a custom **RMS-based Noise Gate** that filters background noise, ensuring commands are only processed when the speaker is clear.

### 🖥️ System Intelligence & Monitoring
*   **Performance Tracking**: Integrated with **OSHI** to provide real-time metrics on CPU utilization, RAM usage, and system health.
*   **Modular Command Parser**: A flexible command processing engine that maps voice intent to system actions across different languages.

### 🎨 Modern Desktop Interface
*   **Clean Swing GUI**: A responsive desktop application with a focus on simplicity and professional aesthetics.
*   **Real-time Feedback**: Visual status indicators for "Listening," "Thinking," and "Authenticated" states.

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 17+ |
| **Build System** | Apache Maven |
| **Speech Recognition** | Vosk API (Offline) |
| **Computer Vision** | OpenCV via JavaCV |
| **System Info** | OSHI Core |
| **GUI Framework** | Java Swing / AWT |

---

## 🚀 Getting Started

### Prerequisites
1.  **Java JDK 17** or higher.
2.  **Maven** installed and configured in your PATH.
3.  **Vosk Models**: Download the required models (e.g., `vosk-model-en-us-0.22`) and place them in the `models/` directory.

### Installation
1.  Clone the repository:
    ```bash
    git clone https://github.com/your-username/voice-assistant.git
    cd voice-assistant
    ```
2.  Install dependencies:
    ```bash
    mvn clean install
    ```

### Running the Application
To launch the assistant, execute:
```bash
mvn compile exec:java
```

---

## 📁 Project Structure

```text
├── src/main/java/com/assistant/
│   ├── core/      # Command parsing and action execution
│   ├── vision/    # Camera service and face recognition logic
│   ├── voice/     # Vosk speech engine and audio processing
│   ├── gui/       # Swing frames and interactive components
│   ├── sys/       # System monitoring and startup management
│   └── Main.java  # Application entry point
├── models/        # Storage for Vosk language models
└── pom.xml       # Maven dependencies and build configuration
```

---

## 🤝 Contributing
Contributions are welcome! Please feel free to submit a Pull Request or open an Issue for feature requests and bug reports.

## 📄 License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
