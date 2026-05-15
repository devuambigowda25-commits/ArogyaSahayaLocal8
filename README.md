Arogya-Sahaya Local (Healthcare)

Arogya-Sahaya Local is an Android healthcare assistance application developed using GenAI concepts to support elderly people and rural communities in managing medications, health checkups, and emergency assistance.

The application works as a digital health companion by simplifying medicine schedules, tracking vital health information, and helping users stay connected with local healthcare services and ASHA workers.


---

📱 Project Overview

In many rural areas, elderly patients often miss healthcare follow-ups because they struggle to manage multiple medicines and remember health camp schedules.

Arogya-Sahaya Local solves this problem by providing:

Smart medicine reminders

Health camp scheduling

Vital health tracking

Emergency SOS support

Simple and accessible user interface


The app is specially designed for non-tech-savvy users with large fonts, clear buttons, and high-contrast UI.


---

🚀 Features

👤 Medical Profile

Store user basic details

Age and chronic condition management

Personal health information


💊 Pill Reminder

Add medicine names and dosage

Schedule reminders for:

Morning

Afternoon

Night


Notifications work even when app is closed


📅 ASHA Connect

View local health camp schedules

Reminder support for health checkups

Simulated healthcare worker visit tracking


❤️ Vital Log

Daily BP and heart rate entry

Health monitoring dashboard

7-day health trend visualization


🚨 Emergency Mode

One-tap SOS button

Simulated emergency call/message support



---

🛠️ Technologies Used

Android Studio

Java / Kotlin

Firebase

Room Database

WorkManager / AlarmManager

MPAndroidChart

Material UI Components



---

🏗️ System Architecture

1. User Interface Layer


2. ViewModel Layer


3. Repository Layer


4. Local Database (Room DB)


5. Notification & Alarm Services



The application follows the MVVM Architecture and Repository Pattern for clean and scalable development.


---

📊 Database Modules

Medicine Table

Medicine Name

Dosage

Reminder Time

Frequency


Vital Log Table

BP Level

Heart Rate

Date & Time


User Profile Table

Name

Age

Medical Conditions



---

🔔 Notification System

The app uses:

WorkManager

AlarmManager


to ensure medicine reminders trigger properly even during:

Background mode

App closed state

Doze mode



---

📈 Health Tracking

The application generates:

7-day BP trends

Heart rate analysis

Daily monitoring logs


using MPAndroidChart.


---

🎯 Project Objectives

Improve medicine adherence

Reduce missed healthcare follow-ups

Support elderly users in rural areas

Promote preventive healthcare

Assist ASHA workers with organized patient history



---

✅ Success Criteria

Accurate reminder notifications

Working emergency mode

Functional vital trend graph

Elder-friendly UI design

Proper repository pattern implementation



---

📸 Screenshots

Add application screenshots here:

Home Screen

Pill Reminder Screen

Vital Tracker Screen

Emergency SOS Screen



---

🔮 Future Enhancements

Real-time doctor consultation

Voice assistant support

Multi-language support

Cloud synchronization

AI-based health suggestions

Wearable device integration



---

📚 Learning Outcomes

Android application development

Firebase integration

Notification handling

Local database management

UI/UX design for accessibility

Healthcare-focused mobile solutions



---

👨‍💻 Developed By
Ambika B D

Android App Development using GenAI Internship Project


---

📄 License

This project is developed for educational and academic purposes.
