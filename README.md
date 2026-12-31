# Olauncher (fork)

ALL CREDITS GOES TO [TANUJNOTES](https://github.com/tanujnotes), THE DEVELOPER OF THE ORIGINAL AND VALUABLE OLAUNCHER.

## Differences from upstream Olauncher

- **Folder support (app drawer):** create, rename, delete, and open folders, including nested folders (no artificial depth limit). Apps, pinned shortcuts, and folders can be added from a full-screen folder picker that shows full folder paths, prevents cycles, reuses an existing folder when creating one with the same name at the same level, rejects moves that would duplicate a name, and can move a nested folder back to root.
- **Apps in several folders:** an app or pinned shortcut can be in any number of folders; a folder has a single location. When adding an item from inside a folder, choose whether to keep it there too or move it. Items in app drawer folders are not repeated in the main list, and return to it when removed from their last one.
- **Folders on Home and swipe gestures:** folders can be assigned to Home screen slots and swipe-left/right actions. They are kept if you reduce the number of Home slots or turn a gesture off. Renaming a Home slot that holds a folder renames the folder everywhere.
- **Improved drawer search:** search is available inside folders and works recursively across subfolders (including folder names), with folder contents sorted alphabetically among the other results.
- **Manual settings backup/restore:** export and restore launcher settings as a local JSON file (including folder structure/references, hidden apps, renames, Home/swipe assignments, and appearance/wallpaper settings).
- **Subtle haptic feedback:** light vibration when opening the app drawer, when tapping drawer/home/folder-picker items, and when enabled swipe actions or double-tap-to-lock are triggered.

## Notes

- New folder/backup strings are translated to English and Spanish; other locales fall back to English.
- Pinned shortcuts created by another launcher cannot be imported automatically by Android; they must be pinned again with Olauncher set as the default launcher.
- For pinned shortcuts, **Remove** (inside a folder) only takes the shortcut out of that folder, while **Delete** (in the main list) unpins it completely.

## Open the app drawer without swiping

Press the Menu key on the home screen. In a key mapper or automation app, start an activity with action `app.olauncher.action.OPEN_APP_DRAWER` and package `app.olauncher`. For debug builds, use `app.olauncher.debug` as the package and action prefix.

![Olauncher](https://repository-images.githubusercontent.com/278638069/db0acb80-661b-11eb-803e-926cae5dccb4)

