# Publishing compose-country-picker to GitHub + JitPack

One-time setup to get the library on GitHub and consumable from any project via JitPack.

## 1. Initialise the repo and commit

```bash
cd ~/Desktop/Android/compose-country-picker
git init
git add .
git commit -m "Initial release: Compose country picker"
```

`local.properties` (your SDK path) is already in `.gitignore`, so it won't be committed.

## 2. Create the GitHub repo and push

Create a new repository named **`compose-country-picker`** under the **AmirZregat** account
(github.com → New repository — leave it empty: no README, no license, since the project
already has them). Then:

```bash
git remote add origin https://github.com/AmirZregat/compose-country-picker.git
git push -u origin main
```

> If your default branch is `master`, either push that name or rename first with
> `git branch -M main`.

## 3. Tag the release

JitPack builds from tags — the tag name becomes the dependency version:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## 4. Trigger the first JitPack build

1. Go to **https://jitpack.io**
2. Paste `AmirZregat/compose-country-picker` and click **Look up**
3. Click **Get it** next to the `v1.0.0` tag

The first build takes a few minutes (`jitpack.yml` pins it to JDK 17). A green "Get it" badge
means it's ready.

## 5. Use it in any project

Add JitPack to the consuming project's `settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

Add the dependency in the app module's `build.gradle`:

```groovy
implementation 'com.github.AmirZregat:compose-country-picker:v1.0.0'
```

## Testing locally without GitHub

The library is already published to your local Maven repository
(`~/.m2/repository/com/github/AmirZregat/compose-country-picker/1.0.0/`). To try it from
another project right now, add `mavenLocal()` to that project's repositories:

```groovy
dependencyResolutionManagement {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
}
```

and use the same dependency line as above (version `1.0.0`, no `v` prefix needed for the
local copy — use exactly `com.github.AmirZregat:compose-country-picker:1.0.0`).

To re-publish locally after a change:

```bash
cd ~/Desktop/Android/compose-country-picker
./gradlew :countrypicker:publishToMavenLocal
```

## Releasing a new version

1. Make the change, bump `version` in `countrypicker/build.gradle` (e.g. `1.1.0`)
2. Commit and push
3. Tag and push the tag:

```bash
git tag v1.1.0
git push origin v1.1.0
```

Consumers switch by changing the version in their dependency line. JitPack builds the new
tag automatically on first request.
