# Tata Lino
### A Quiz and Flashcard Mobile Application
**"Tumandang Matalino"**

---

Tata Lino is an **offline-first Android app** for creating flashcards and quizzing yourself on them. It has no internet, no login, and no gamified features, so nothing distracts you while you study.

**Download the APK:** [Tata Lino APK – Google Drive](https://drive.google.com/drive/folders/1XCfehmAAr4XMhvkzMvNEh38D74SkZ6Gi?usp=sharing)

**GitHub Repository:** [JIVINCAKE/TataLino_App](https://github.com/JIVINCAKE/TataLino_App)

---

## Features

- **Decks:** Create decks for any category (Math, Science, Computer Science, anything). Edit, delete, and search them.
- **Flashcards:** Add your own question-and-answer cards to each deck.
- **Study Mode:** Flip cards, move between them, and shuffle the order.
- **Quizzes from Your Own Cards:** Multiple-choice and true-or-false questions are generated from the flashcards in a deck. Choose **5, 10, 15, 20, or ALL** questions.
- **Quiz Results:** See your score, time taken, and a review of your answers.
- **Study Timer:** Presets of **15, 25, 30, and 45 minutes**, or a custom duration, with Start, Pause, and Reset.
- **Study Reminders:** An optional daily notification at the time you choose.
- **Statistics:** Total quizzes, average score, flashcards reviewed, total study time, and a weekly activity chart.
- **Recently Studied Decks:** Quickly reopen the decks you used lately.
- **Themes:** Light, Dark, or System default.

---

## Requirements

- Android smartphone or emulator running **Android 7.0 (API 24) or above**.
- About **20 MB** of free storage.
- **No internet connection is required.**

---

## Installation

### Option A: Install APK on a Phone

1. Copy `TataLino-v1.0.apk` to the phone, or download it from the link on the cover page.
2. Open the file.
3. Grant a file manager or browser the permission to install unknown apps, if requested.
4. Tap **Install**, then **Open**.

### Option B: Run from Source Using Android Studio

1. Clone or download the GitHub repository and open the `TataLino` folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Press **Run** and select a device (emulator with API 24 or higher or a phone with USB debugging).

---

## Build the APK

1. In Android Studio, choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
2. Once it's completed, click **Locate**.
3. The generated file is located at:

   `app/build/output/apk/debug/app-debug.apk`

4. Change its name to `TataLino-v1.0.apk` and upload it with the submission.

---

## How to Use

### 1. First Launch

Please enter your **name** (required field) and **age** (optional field), then hit **Let's Get Started**.

This screen will NOT appear again, if you will not delete the app.

### 2. Create a Deck

Open **My Decks**, tap **+**, choose a new deck, then enter a name and save.

### 3. Add Flashcards

1. On a deck, tap the **three-dot menu**.
2. Choose **Add Flashcard**.
3. Type the question and answer, then save it.
4. Cards can be continuously added.

### 4. Study Deck

- Tap a deck.
- Tap the card to turn it over.
- Tap the arrow to flip over the cards.
- Use **Shuffle** to mix the cards.
- The three-dot menu allows editing or deletion of the current card.

### 5. Edit or Delete a Deck

Use the deck's **three-dot menu**. Cards are deleted when a deck is deleted.

### 6. Taking a Quiz

1. Tap **Quiz** on Home (or **Take a Quiz** in a deck menu).
2. Select the deck.
3. Set the number of questions to **5, 10, 15, 20, or ALL**.
4. Tap **Start Quiz**.
5. Select an answer and tap **Next**.

The quiz timer runs for the whole quiz.

### 7. See Results

When you finish the test, you will be able to view your results and a summary of all your answers.

Choose **Retake Quiz** or **Back to Home**.

### 8. Study Timer

- Tap **Study** in the bottom bar.
- Select a time or **Custom**, then tap **Start**.
- **Pause** and **Reset** are available.
- Leaving the screen pauses the timer.

### 9. Statistics

View the totals and weekly chart in **Statistics**.

- **Quizzes tab:** Displays the list of past quizzes.
- **Study Time tab:** Displays the days.

### 10. Recently Studied

On Home, tap **Recently Studied Decks** to reopen a deck you have recently used or the deck you used lately.

### 11. Theme

Tap **Profile** and you can choose **Light, Dark, or System**.

### 12. Edit Profile

Change your name or age by tapping **Edit Profile** in the profile, then tap **Account**.

### 13. Study Reminder

1. Open **Profile**.
2. Tap **Study Reminders**.
3. Choose a time and allow notifications when asked.

---

## Troubleshooting

| Problem | Solution |
|---|---|
| Cannot install the APK | Allow **Install unknown apps** for the application you opened the file in. |
| A deck cannot be studied or quizzed | Put at least **1 card** first. |
| Quiz has only True/False questions | **Multiple Choice:** Must have at least 3 cards with different answers in the deck. |
| No reminder notification | Set up **TATA LINO notify** (System settings). There may be a few minutes delay in delivery. |
| Gradle sync fails | Check your internet connection. You can use **File > Sync Project with Gradle Files** to download the required dependencies. |

---

## Built With

| Category | Technologies |
|---|---|
| **Development** | Android Studio, Java, XML |
| **Storage** | Room Database (SQLite), SharedPreferences |
| **UI** | RecyclerView, Material Design Components, AppCompat DayNight |
| **Functionality** | CountDownTimer, WorkManager, Android Notifications |
| **Version Control** | Git, GitHub |

---

## Authors and Roles

| Name | Role |
|---|---|
| **Danganan, Jade Harvey** | UI / UX Designer |
| **Estacion, Patrick** | UI/UX Designer / QA & Documentation |
| **Palomo, Jeremy** | Project Manager / QA & Documentation |
| **Santiago, Reiven** | Lead Developer / UI & UX Designer |
| **Sanvictores, Jon Irvin** | Lead Developer |
