# NOOR AL-HIDAYAH Website (`website/`)

This folder is completely separate from the Android app (`app/`) and does not affect Gradle or APK builds.

## Before Deploying to Netlify
1. **APK Download URL:** Check `APK_DOWNLOAD_URL` at the bottom of `index.html`. Because your previous website files were not inside this Android workspace, it currently defaults to your GitHub Releases page (`https://github.com/mdjanealam420/NOOR-Islamic-App/releases/latest`). Replace it with your exact previous direct APK link if different.
2. **Google Search Console Verification File:** Keep your existing `googleXXXXXXXX.html` verification file inside this same `website/` folder before deploying (the `<meta name="google-site-verification" ...>` tag is already included in `index.html`).
3. **Netlify GitHub Settings:** In Netlify → **Site configuration → Build & deploy → Build settings**, set **Publish directory** to `website` (leave **Build command** blank).
