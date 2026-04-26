# Secure Health Management Platform

## Overview
A privacy-first desktop application engineered to manage sensitive medical diagnostics and educational resources. Built with a robust Java/JavaFX frontend and a real-time Supabase (PostgreSQL) backend, this project prioritizes maintainability and user accessibility.

## System Architecture
* **Design Pattern:** Implemented strict Model-View-Controller (MVC) architecture to ensure high cohesion and decouple UI logic from underlying data layers.
* **State Management:** Utilized the Singleton pattern for efficient, globally accessible service class management without tight dependencies.
* **UI Separation of Concerns:** Executed a complete refactor from hardcoded JavaFX to CSS `styleClasses`, allowing for scalable UI updates and dynamic accessibility modes.

## Core Features
* **Dynamic Tracking Hub:** Automatically generates and populates order tracking UI components via real-time database retrieval.
* **Role-Based Workflows:** Distinct session handling for guests, registered users, and a specialized article creator for medical professionals.
* **Data Integrity:** Enforced regex validation for address checking to prevent database corruption.
* **Privacy-Centric UI:** Developed an obfuscation feature on user test results to protect sensitive medical information in shared environments.

## Tech Stack
* **Frontend:** Java, JavaFX, CSS
* **Backend:** Supabase, PostgreSQL
* **Methodologies:** Agile (Scrum), Scenario Testing, MoSCoW Prioritization

## Visuals
<img width="229" height="454" alt="image" src="https://github.com/user-attachments/assets/61ae3818-d235-4f18-ae00-10510d077238" />

<img width="332" height="751" alt="image" src="https://github.com/user-attachments/assets/0298778b-6cb7-4c83-b828-e49e1fe00114" />

<img width="331" height="716" alt="image" src="https://github.com/user-attachments/assets/59269c95-a787-464b-bf57-35066c7a9192" />

## Installation & Setup
1. Clone the repository: `git clone https://github.com/Earl826/Clover.git`
2. Open the project in IntelliJ IDEA (or your preferred Java IDE).
3. Ensure you have the JavaFX SDK configured in your project structure.
