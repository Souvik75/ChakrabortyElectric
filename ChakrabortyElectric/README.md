# ChakrabortyElectric

Android app (Java, no third-party libraries) to track customer bills, dated payments and dues.
Works on Android 7.0 and newer.

## Get the APK without a powerful computer (GitHub)

1. Create a free account on github.com and a new **private** repository.
2. Unzip this project on a computer and upload everything *inside* the `ChakrabortyElectric`
   folder. Check that `.github/workflows/build.yml` went up: folders starting with a dot are
   often hidden. If it is missing, use "Add file > Create new file", type that path as the
   name, and paste the file's contents.
3. Open the **Actions** tab, then **Build APK**. Wait for the green tick.
4. Download **ChakrabortyElectric-apk** from the bottom of that run, unzip it, send
   `app-debug.apk` to your phone, open it and allow "install unknown apps".

## Or use Android Studio

Open the `ChakrabortyElectric` folder, let it sync, connect your phone and press Run.

## Using the app

- **+ New bill**: customer, WhatsApp number, bill name, total amount, your amount, date.
- Remaining due = **Your amount** minus all payments.
- Open a bill to add payments. Tap a payment to correct it (save 0 to remove it).
- **Send due on WhatsApp** makes a PDF of all that customer's unpaid bills and opens WhatsApp.
  Check the chat, then press Send. Bills are grouped by customer name and phone number.
- **Menu > Backup and export**: save or restore a backup, or export a sheet for Excel.

## Test on your phone before relying on it

Make a test bill with your own second number. Check: add and edit a payment, send the PDF
on WhatsApp, save a backup and restore it.

## Adding a page later

1. Create a class that implements `Page` (see `ComingSoonPage.java`).
2. Put it in `menu()` in `MainActivity.java`.
3. If it stores data, add its table in `Db.onCreate` and `Db.onUpgrade`, and raise the version
   number in the `Db` constructor. Backup covers only bills and payments, so extend it too.

For each new release, raise `versionCode` in `app/build.gradle`.
Keep `app/app.keystore` safe: an update must be signed with the same key.
