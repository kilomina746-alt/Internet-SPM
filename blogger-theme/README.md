# Blogger theme files

This folder contains styling overrides for the supplied Blogger theme.

## Design
- Homepage: pink gradient header and large rounded pink post-title buttons, similar to the provided link-directory screenshot.
- Article pages: clean, white, Threads-inspired reading layout with author/date metadata, readable post text, rounded media, and the Blogger share/comment areas.

## Apply
1. In Blogger, open **Theme → Backup/Restore** and download a backup of the current theme first.
2. Open **Theme → Edit HTML**.
3. Open `theme-overrides.css` from this folder and copy all of its contents.
4. Find the existing `<b:skin><![CDATA[` section in the Blogger theme. Paste the CSS at the very end of that section, immediately before `]]></b:skin>`.
5. Save and check both the homepage and an individual post on mobile and desktop.

The override preserves Blogger's native post URLs, editor, labels, comments, and share controls. It changes presentation only. The uploaded XML source is not replaced by this CSS file; this is a separate, non-Android web-theme asset.
