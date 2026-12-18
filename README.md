<div align="center">
  <h1>🐱 Cat-A-Home</h1>
  <h3>Stray Cat Adoption App (CAT304 Project)</h3>
  <p><em>Streamlining stray cat adoption, community reporting, and AI-assisted cat verification.</em></p>
  <p>
    <img src="https://img.shields.io/badge/Frontend-Android%20Studio%20%7C%20XML-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Frontend" />
    <img src="https://img.shields.io/badge/Logic-Java%20%7C%20Python%20(Jupyter)-007396?style=flat-square&logo=java&logoColor=white" alt="Logic" />
    <img src="https://img.shields.io/badge/Database-Firebase-FFCA28?style=flat-square&logo=firebase&logoColor=black" alt="Database" />
    <img src="https://img.shields.io/badge/AI%20Detection-TensorFlow%20Lite%20(MobileNetV2)-FF6F00?style=flat-square&logo=tensorflow&logoColor=white" alt="AI Detection" />
    <img src="https://img.shields.io/badge/Maps-Google%20Maps%20API-4285F4?style=flat-square&logo=googlemaps&logoColor=white" alt="Maps" />
  </p>
</div>

---

## 👥 Group Members

| No. | Name |
| :-: | :--- |
| 1 | Raziqin Husna Binti Abdul Wahid |
| 2 | Bernadette Lee Pei Chen |
| 3 | Khoo Iu Wan |
| 4 | Najihah Hanani Binti Ahmad Farid |

---

## 📖 Project Overview

**Cat-A-Home** is a native Android mobile application developed for **CAT304** to address the rising stray cat population in Penang in alignment with **UN Sustainable Development Goal (SDG) 15: Life on Land**. It connects cat lovers, potential adopters, and verified NGOs/shelters on a single platform where users can report stray sightings with **Google Maps API** location pinning, browse and filter adoption listings, coordinate adoptions via in-app chat, and share advice or bookmark threads in the community forum. To keep listings accurate, uploaded stray cat photos are verified on-device using **TensorFlow Lite** with a fine-tuned **MobileNetV2** model to confirm a cat is present before posting, while **Firebase** (Authentication, Firestore, Realtime Database, and Storage) powers user accounts, data, and moderation.

---

## 👥 User Roles

- **User** (Individual Adopters / Reporters / Verified Shelters): Create profiles, report strays, browse and filter adoption listings, chat with posters, and participate in or bookmark forum discussions.
- **Admin**: Oversee adoption activities, monitor app usage, manage users, and moderate flagged content.

---

## 🛠️ System Modules

1. **User Profile Module**
   - Authentication flows: Landing screen, Sign In, Sign Up, Forgot Password, and Reset Password.
   - Profile management: Edit profile (photo, username, bio, password), view personal forum posts and reports, access bookmarked forum threads, and manage settings (sign out, delete account, apply for a shelter verification badge, Help/FAQ, and feedback).
   - Notifications for forum replies and adoption interactions.

2. **Adoption Module**
   - Browse, search, and filter available stray cats by criteria such as age, gender, breed, and location, complete with photos, temperament, injury/illness status, and remarks.
   - View pinned locations via integrated map view and initiate adoption requests.
   - In-app chat log to coordinate meetups and track pending adoptions.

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

- **Frontend / Presentation Layer:** Android Studio and XML UI layouts for all five modules.
- **Backend / Business Layer:** Java for app and module logic, with Python (Jupyter Notebook) used to develop the AI model.
- **Database / Data Layer:** Firebase (Authentication, Firestore, Realtime Database, and Storage) for user profiles, reports, forum posts, adoption records, and admin moderation.
- **Maps & Location:** Google Maps API and geolocation services for stray location pinning.
- **AI Detection:** TensorFlow Lite with a fine-tuned MobileNetV2 model for on-device cat image verification.
