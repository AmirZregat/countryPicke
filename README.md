# Compose Country Picker

A searchable dialling-country picker for Jetpack Compose: search box, flag + name list with
single selection, and a confirm button. Ships **193 countries** with bundled flag drawables and
English + Arabic display names.

- Layout-agnostic — drop it in a `ModalBottomSheet`, a dialog, or a plain screen
- Themes itself from the host's `MaterialTheme` by default; every colour overridable
- Search matches the English name, the Arabic name, and the dial code
- All resources prefixed `ccp_` so nothing collides with your app
- Pure, unit-tested catalogue — pass your own `List<Country>` to restrict or reorder it

<p align="center">
  <img src="https://raw.githubusercontent.com/AmirZregat/countryPicker/main/docs/screenshot-browse.png" width="42%" alt="Browsing the full country list with Algeria selected" />
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/AmirZregat/countryPicker/main/docs/screenshot-search.png" width="42%" alt="Searching for &quot;jor&quot; and selecting Jordan" />
</p>

<p align="center"><em>Shown inside a bottom-sheet-style <code>Surface</code>; the picker itself is just a composable.</em></p>

## Installation

Add JitPack to `settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

Add the dependency:

```groovy
implementation 'com.github.AmirZregat:countryPicker:v1.0.0'
```

## Usage

```kotlin
var showPicker by remember { mutableStateOf(false) }

if (showPicker) {
    ModalBottomSheet(onDismissRequest = { showPicker = false }) {
        CountryPicker(
            onDone = { country ->
                showPicker = false
                // country.phoneCode -> "+962", country.isoCode -> "JO",
                // country.flagResId -> the bundled flag drawable
            },
        )
    }
}
```

### Customising

```kotlin
CountryPicker(
    onDone = { /* ... */ },
    title = "Pick your country",
    searchPlaceholder = "Type to search",
    doneLabel = "Confirm",
    countries = CountryCatalogue.all.filter { it.phoneCode.startsWith("+9") },
    showArabicNames = false,                 // defaults to following the device locale
    showGrabHandle = false,                  // hide when your sheet draws its own handle
    listMaxHeight = 500.dp,
    colors = CountryPickerDefaults.colors(
        action = Color(0xFF33A0FF),          // confirm button
        cursor = Color(0xFF33A0FF),
    ),
)
```

### The catalogue on its own

`CountryCatalogue` is plain data — usable without the UI:

```kotlin
val jordan = CountryCatalogue.all.first { it.isoCode == "JO" }
val matches = CountryCatalogue.search("+962")
```

## Requirements

- minSdk 24
- Jetpack Compose (BOM 2024.06.00, Material 3)
- Kotlin 1.9+

## License

[MIT](LICENSE) © 2026 Amir Zregat
