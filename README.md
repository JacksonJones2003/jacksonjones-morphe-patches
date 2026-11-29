# 🧩 JacksonJones Patches

Patches by JacksonJones2003 for use with Morphe.

## ❓ About

Patches for YouTube, such as removing the black bar reserved for the camera cutout at the side of the screen in landscape.

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=JacksonJones2003/jacksonjones-morphe-patches

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.1-dev.4](https://github.com/JacksonJones2003/jacksonjones-morphe-patches/releases/tag/v1.1.1-dev.4)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;3 patches total
<details open>
<summary>📦 YouTube&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 21.38.123 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide status bar in tabletop mode](#hide-status-bar-in-tabletop-mode) | Hides the status bar when a foldable device is half opened into tabletop mode, and shows it again when the device leaves tabletop mode. |  |
| [Remove side cutout bar](#remove-side-cutout-bar) | Removes the black bar reserved for the camera cutout at the side of the screen in landscape. The space reserved for a cutout at the top in portrait is not changed. |  |
| [Single column layout button](#single-column-layout-button) | Adds a button to the top of the player on large screens in landscape, which switches the watch page between the side by side layout and the single column layout. |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

JacksonJones Patches are licensed under the [GNU General Public License v3.0](LICENSE)
