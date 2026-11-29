PendriveSync v0.8
- No options inside the app. The screen is your LOGO centred on your COLOUR - the same picture Android shows
  while the app starts - and it stays that way. The app works in the background.
- Chosen at BUILD time:
    app/src/main/assets/config.json
        saveLocation: "app" (private app storage, default) or "device" (/StudyMaterials)
        masterIds:    pendrive IDs that get the full export; empty = first pendrive inserted becomes master
        logoSize:     "normal" (like Android's start-up screen) | "large" | "xlarge"
        deletePdfs:   "off" | "afterExport" | "once" | "daily"  - deletes every PDF in the device's INTERNAL storage
                      (never pendrives / SD cards, never the "Android" folder)
        ("once" = a single clean-up the first time the app starts after it is installed / updated)
        deleteHour:   for "daily": runs once a day after this hour (0-23)
        deleteCollectedToo: true = also delete the app's own collected PDFs (default false)
    app/src/main/res/values/colors.xml          screen colour (screen_bg)
    app/src/main/res/drawable-nodpi/splash_logo.png   the logo shown on the screen
    app/src/main/res/values/strings.xml         app name
- Do NOT delete or replace app/debug.keystore: it lets new APKs install over the old app.
- Log: log.txt inside the save location.
