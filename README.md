Tata Lino
A Quiz and Flashcard Mobile Application
“Tumandang Matalino”

Tata Lino is an offline-first Android app for creating flashcards and quizzing yourself on them. It has no internet, no login, and no gamified features, so nothing distracts you while you study.

Download the Apk Link: https://drive.google.com/drive/folders/1XCfehmAAr4XMhvkzMvNEh38D74SkZ6Gi?usp=sharing 

Github Repository: https://github.com/JIVINCAKE/TataLino_App

Features
Decks: Create decks for any category (Math, Science, Computer Science, anything). Edit, delete, and search them.
Flashcards: Add your own question-and-answer cards to each deck.
Study mode: Flip cards, move between them, and shuffle the order.
Quizzes from your own cards: Multiple-choice and true-or-false questions are generated from the flashcards in a deck. Choose 5, 10, 15, 20, or ALL questions.
Quiz results: See your score, time taken, and a review of your answers.
Study timer: Presets of 15, 25, 30, and 45 minutes, or a custom duration, with Start, Pause, and Reset.
Study reminders: An optional daily notification at the time you choose.
Statistics: Total quizzes, average score, flashcards reviewed, total study time, and a weekly activity chart.
Recently studied decks: Quickly reopen the decks you used lately.
Themes: Light, Dark, or System default.

Requirements
Android smartphone or emulator running Android 7.0 (API 24) or above.
About 20 MB of free storage.
No internet connection is required.

Installation
Install APK on a phone: Option A Installation of APK on a phone: Option A
Copy TataLino-v1.0.apk to the phone, or download it from the link on the cover page.
Open the file. Grant a file manager or browser the permission to install unknown apps, if requested.
Tap Install, then Open.

Android Studio: run from source (option B)
Clone or download the GitHub repository and open the TataLino folder in Android studio.
Wait for Gradle sync to finish.
Press Run and select a device (emulator with API 24 or higher or a phone with USB debugging).

Build The APK
In Android Studio choose Build > Build Bundle(s) / APK(s) > Build APK(s).
Once it's completed, click Locate. The file is app/build/output/apk/debug/app-debug.apk.
Change its name to TataLino-v1.0.apk and upload it with the submission. 

How to Use
First Launch -  Please enter your name (required field) and age (optional field) and hit Let's Get Started. This screen will NOT appear again, If you will not delete the app.
Create a Deck - Open My Decks, tap +, choose a new deck, then enter a name and save.
Add Flashcards -  On a deck tap the three dot menu and choose Add flashcard then type the question, and the answer then save it, card can be continued to be added
Study Deck - Tap a deck. Then tap the card to turn it over. Tap on the arrow to flip over the cards and shuffle to mix the cards; the 3 dot menu allows editing or deletion of the current card.
Edit or Delete a deck - Use the deck’s three dot menu. Cards are deleted when a deck is deleted. 
Taking a quiz - Tap Quiz on Home (or Take a quiz in a deck menu), select the deck, set the number of questions to 5, 10, 15, 20 or ALL, and then tap Start Quiz. Select an answer and tap Next. The quiz timer runs for the whole quiz.
See Results - When you finish the test, you will be able to view your results and a summary of all of your answers. Choose Retake Quiz or Back to Home. 
Study Timer - Tap Study in the bottom bar. Select a time or Custom then Start. Pause and Reset are available. Leaving the screen pauses the timer.
Statistics - View the totals and weekly chart in Statistics. The Quizzes tab displays the list of past quizzes, and the Study Time tab displays the days.
Recently Studied - On Home tap Recently Studied Decks to reopen a deck you have recently used or the deck you used lately.
Theme - Tap the Profile and you can choose Light, Dark or System.
Edit profile - change your name or age, tap on Edit profile in the profile, then tap Account. 
Study reminder - Open Profile, tap Study Reminders, choose a time and allow notifications when asked.

Troubleshooting
Cannot install the APK - Allow “Install unknown apps” for the application you opened the file in
A deck cannot be studied or quizzed - Put at least 1 card first.
Quiz has only true/false questions - Multiple Choice: Must have at least 3 cards with different answers in the deck. 
No reminder notification - Set up TATA LINO notify (System settings). There may be a few minutes delay in delivery. 
Gradle sync fails - check your internet connection, you can use File > Sync Project with Gradle Files to download the required dependencies. 

Built With
Development | Android Studio, Java, XML
Storage | Room Database (SQLite), SharedPreferences
UI | RecyclerView, Material Design Components, AppCompat DayNight
Functionality | CountDownTimer, WorkManager, Android Notifications
Version control | Git, GitHub

Authors and Roles
Danganan, Jade Harvey – UI / UX Designer
Estacion, Patrick – UI/UX Designer / QA & Documentation
Palomo, Jeremy – Project Manager / QA & Documentation
Santiago, Reiven – Lead Developer / UI & UX Designer
Sanvictores, Jon Irvin – Lead Developer
