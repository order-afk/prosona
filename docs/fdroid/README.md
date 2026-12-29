# F-Droid

`app.prosona.yml` is the recipe for [fdroiddata](https://gitlab.com/fdroid/fdroiddata). F-Droid builds the light APK, without
voices, from source: `scripts/fdroid-fetch-sources.sh` fetches the pinned sources and removes what the build does not use,
`scripts/fdroid-build-libs.sh` builds the native libraries.

## When

Since 13 December 2026 the merge request template repeats a rule of the
[inclusion policy](https://f-droid.org/docs/Inclusion_Policy): an app must have been developed in public for at least six
months. This repository is public since 7 December 2026, so the rule is met from **8 June 2027**. The policy makes an
exception for apps that are proven to have users; whoever applies earlier has to say so in the request and show it.

The first request, [!62122](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/62122) (v1.6.1), passed F-Droid's pipeline.
It was closed by the author before a review.

## How

1. Release the version and run the workflow **F-Droid source build** on its tag. It must be green.
2. Bring `versionName`, `versionCode`, `CurrentVersion` and `CurrentVersionCode` in the recipe to that release.
3. In the fdroiddata copy, replace the tag in `commit:` with the full hash: `git rev-list -n1 v1.9.1`. F-Droid accepts no tags
   there. Keep one version only.
4. Update the fork, commit the recipe as `metadata/app.prosona.yml` and open a merge request named `New app: Prosona`. Take
   the current template, and the text below for its first two questions.

## Text for the request

**What it does.** Prosona reads EPUB and text-based PDF books and can read them aloud on the phone itself, highlighting the
sentence being spoken. It has a library with shelves, bookmarks and quotes, a reading journal, local backups and an Easy view
with very large buttons for people who read little or see poorly. The interface comes in 26 languages, Arabic and Urdu
included; voices read books in 22.

**Why it exists.** Most readers with natural voices send the text to a server. Prosona has no `INTERNET` permission at all:
import, speech and statistics stay on the phone.

**Notes for the reviewer.**

- `libonnxruntime.so`, `libsherpa-onnx-jni.so` and `libpiper-phonemize-jni.so` are built from pinned sources during `build`.
  The AARs in `app/libs` are deleted in `prebuild`.
- The three `scanignore` entries are unpacked source trees of re2, FlatBuffers and Protobuf, named after the archives that
  onnxruntime's build looks for. They hold unused `Cargo.toml`, `package.json` and `pubspec.yaml` files.
- The app ships without voices. It opens the browser on a page of voice packages and imports the file the reader picks; it
  downloads nothing itself. The Supertonic 3 voice is under BigScience Open RAIL-M, which restricts some uses, so an
  anti-feature may apply; the app reads books without it.
- No reproducible build: `libonnxruntime.so` contains absolute build paths. F-Droid's own key signs.
- Parts of the code, the translations and the documents were written with AI tools (Claude, Gemini) and checked by the author
  and the test suite.
