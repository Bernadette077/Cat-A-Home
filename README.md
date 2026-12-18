<div align="center">
  <h1>🐱 Cat-A-Home</h1>
  <h3>Stray Cat Adoption App (CAT304 Project)</h3>
  <p><em>Mobile Application for streamlining stray cat adoption, community reporting, and AI-assisted cat verification.</em></p>
  <p>
    <img src="https://img.shields.io/badge/Frontend-Android%20Studio%20%7C%20XML-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Frontend" />
    <img src="https://img.shields.io/badge/Logic-Java%20%7C%20Python%20(Jupyter)-007396?style=flat-square&logo=java&logoColor=white" alt="Logic" />
    <img src="https://img.shields.io/badge/Database-Firebase-FFCA28?style=flat-square&logo=firebase&logoColor=black" alt="Database" />
    <img src="https://img.shields.io/badge/AI%20Detection-TensorFlow%20Lite%20(MobileNetV2)-FF6F00?style=flat-square&logo=tensorflow&logoColor=white" alt="AI Detection" />
  </p>
</div>

---

## 📖 Project Overview

**Cat-A-Home** is a native Android application developed for **CAT304** to address the rising stray cat population in Penang in alignment with **UN SDG 15: Life on Land**. It connects cat lovers, potential adopters, and verified shelters on one platform where users can report stray sightings, browse and filter adoption listings, chat in-app, and join or bookmark community forum threads. Uploaded photos are verified on-device using **TensorFlow Lite (MobileNetV2)** to confirm a cat is present, while **Firebase** powers authentication, data, storage, and moderation.

---

## 👥 Group Members

| No. | Name |
| :-: | :--- |
| 1 | Raziqin Husna Binti Abdul Wahid |
| 2 | Bernadette Lee Pei Chen |
| 3 | Khoo Iu Wan |
| 4 | Najihah Hanani Binti Ahmad Farid |

---

## 🛠️ System Modules

1. **User Profile Module**
   - Authentication flows: Landing screen, Sign In, Sign Up, Forgot Password, and Reset Password.
   - Profile management: Edit profile (photo, username, bio, password), view personal forum posts and reports, access bookmarked forum threads, and manage settings (sign out, delete account, apply for a shelter verification badge, Help/FAQ, and feedback).
   - Notifications for forum replies and adoption interactions.

2. **Adoption Module**
   - Browse, search, and filter available stray cats by criteria such as age, gender, breed, and location, complete with photos, temperament, injury/illness status, and remarks.
   - Initiate adoption requests and use the in-app chat log to coordinate meetups and track pending adoptions.

3. **Reporting Module**
   - Upload and scan clear photos of stray cats.
   - Automatically verify uploaded photos with AI cat detection to confirm a cat is present before allowing a post or report.
   - Choose how to handle the cat, either by putting it up for adoption or contacting a nearby badged NGO or shelter.
   - Submit structured health, temperament, and location details before posting.

4. **Interactive Forum Module**
   - Browse categorized discussions (e.g., Cat Health and Welfare, Cat Training and Behavior Tips, Cat Rescue and Adoption).
   - Create new posts, filter/search threads (by topic, date, or bookmarked status), comment, bookmark useful threads, and report inappropriate posts.

5. **Admin Management Module**
   - View analytics dashboard (registered users, total reported cats, total successfully adopted cats).
   - Manage user accounts and roles (Admin, Badge, User) and remove harassing users.
   - Review and moderate flagged/reported forum content with statuses (`Pending`, `In Progress`, `Taken Down`, `Rejected`).

---

## 🏗️ System Architecture & Technologies Used

The app follows a three-layer architecture (**Presentation**, **Business**, and **Data** layers):

| Layer / Component | Technologies | Purpose |
| :--- | :--- | :--- |
| **Frontend / Presentation Layer** | Android Studio, XML | UI layouts for all five modules |
| **Backend / Business Layer** | Java, Python (Jupyter Notebook) | App and module logic, plus AI model development |
| **Database / Data Layer** | Firebase (Authentication, Firestore, Realtime Database, Storage) | User profiles, reports, forum posts, adoption records, and admin moderation |
| **AI Detection** | TensorFlow Lite (MobileNetV2) | On-device cat image verification |
