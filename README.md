<div align="center">
  <h1>🐱 Cat-A-Home</h1>
  <p><strong>CAT304: Stray Cat Adoption App</strong> </p>
  <p>
    A dedicated mobile application designed to streamline and simplify stray cat adoption,
    enable community reporting, and connect cat lovers and shelters to reduce stray cat populations.
  </p>
</div>

---

## 📌 Problem Statement

Despite ongoing rescue efforts (for example, 1,167 strays rescued by SPCA Penang in 2023), stray cats remain widespread across urban and rural areas. Cat-A-Home addresses four key challenges:

1. **High Stray Cat Population**
2. **Lack of Community Engagement**
3. **Inadequate Reporting Systems**
4. **Dispersed Information**

---

## 🎯 Objectives

- Enable cat-caring individuals to report and share stray cat details with potential adopters and nearby NGOs.
- Provide a community platform for cat lovers to share adoption stories, experiences, and pet care tips.
- Streamline the stray cat adoption process by centralizing detailed cat profiles and location information in one app.

---

## 👥 User Roles

- **User** (Individual Adopters / Reporters / Shelters): Create profiles, report strays, browse and bookmark adoption listings, chat with posters, and participate in forums.
- **Admin**: Oversee adoption activities, monitor app usage, manage users, and moderate flagged content.

---

## 🛠️ System Modules

1. **User Profile Module**
   - Authentication flows: Landing screen, Sign In, Sign Up, Forget Password, and Reset Password.
   - Profile management: Edit profile, view personal forum posts, adoption listings, and bookmarks, plus shelter/verified profiles and settings (Account Settings, Help/FAQ, Contact Us & Feedback, Get a Badge).
   - Notifications for forum replies and adoption interactions.

2. **Adoption Module**
   - Browse and search available stray cats with photos, gender, type, breed, age, location found, temperament, injury/illness status, and remarks.
   - View pinned locations via integrated map view and initiate adoption requests.
   - In-app chat log to coordinate meetups and track pending adoptions.

3. **Reporting Module**
   - Upload and scan clear photos of stray cats.
   - Choose handling option: put the cat up for adoption (create a post) or contact a nearby badged NGO/shelter.
   - Submit structured health, temperament, and location details before posting.

4. **Interactive Forum Module**
   - Browse categorized discussions (e.g., General, Cat Health & Nutrition, Cat Training & Behavior, Cat Rescue & Adoption).
   - Create new posts with optional images, search/filter topics, and reply to community threads.

5. **Admin Management Module**
   - View analytics dashboard (registered users, total cats registered, total cats rescued).
   - Manage user accounts and roles (Admin, User, Banned).
   - Review and moderate flagged/reported content with statuses (`Pending`, `In Progress`, `Taken Down`, `Rejected`).

---

## 🏗️ System Architecture & Technology Used

The app follows a three-layer architecture (**Presentation**, **Business**, and **Data** layers):

- **Frontend / Presentation Layer:** Expo (React Native) UI screens for all five modules.
- **Backend / Business Layer:** Node.js, Java, and Python services handling module logic, image scanning, and workflows.
- **Database / Data Layer:** Firebase repositories and models for user profiles, reports, forum posts, adoption records, and admin moderation.
- **Maps & Location:** Google Maps API for geolocation services and stray location pinning.
- **Cross-Cutting Concerns:** Security, configuration, and communication services.

---
