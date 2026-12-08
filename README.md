# Calendar Toolkit (Prepfix)

A phone app with 30 days of ready-made Facebook and WhatsApp posts for the Money Toolkit,
10 posts a day (6:00 AM to 8:30 PM), with a reminder at each posting time.

## Get the APK
1. Upload this folder to a GitHub repository.
2. Open the **Actions** tab. The "Build APK" job runs by itself after every upload
   (or press **Run workflow**).
3. When it turns green, open the run and download **Money-Posts-APK**. Unzip it and install
   `Money-Posts.apk` on the phone.

Direct download of the newest APK:
https://github.com/prepfix/Calendar-Toolkit/releases/latest/download/Money-Posts.apk

## Where to edit
- Posts and layout: `app/src/main/assets/posts.html`
- Reminder times and sound: `app/src/main/java/ke/prepfix/posts/Alarm.java`

Preview: open `posts.html` in a computer browser. Copy and Share work there too.
Reminders only work in the phone app.
