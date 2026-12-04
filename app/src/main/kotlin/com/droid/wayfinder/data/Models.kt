// Copyright 2026 The Wayfinder Authors
// SPDX-License-Identifier: Apache-2.0

package com.droid.wayfinder.data

import androidx.annotation.StringRes
import com.droid.wayfinder.R
import java.util.Locale

enum class ViewMode { Details, List, Grid, Columns }

enum class SortKey { Name, Modified, Type, Size, Tags, Permissions }

const val MIN_NAME_COLUMN_WIDTH_DP = 140f
const val MIN_COLUMN_WIDTH_DP = 64f
const val MAX_COLUMN_WIDTH_DP = 360f

val DEFAULT_METADATA_COLUMNS: List<SortKey> = listOf(
    SortKey.Modified,
    SortKey.Type,
    SortKey.Size,
    SortKey.Tags,
    SortKey.Permissions,
)

val DEFAULT_COLUMN_WIDTHS: Map<SortKey, Float> = mapOf(
    SortKey.Modified to 168f,
    SortKey.Type to 132f,
    SortKey.Size to 88f,
    SortKey.Tags to 84f,
    SortKey.Permissions to 100f,
)

fun defaultColumnWidth(key: SortKey): Float = DEFAULT_COLUMN_WIDTHS[key] ?: 100f

fun defaultColumnVisible(key: SortKey): Boolean = when (key) {
    SortKey.Name, SortKey.Modified, SortKey.Type, SortKey.Size -> true
    SortKey.Tags, SortKey.Permissions -> false
}

val SortKey.headerLabel: String
    get() = when (this) {
        SortKey.Name -> "Name"
        SortKey.Modified -> "Date modified"
        SortKey.Type -> "Type"
        SortKey.Size -> "Size"
        SortKey.Tags -> "Tags"
        SortKey.Permissions -> "Permissions"
    }

val SortKey.headerRes: Int
    @StringRes get() = when (this) {
        SortKey.Name -> R.string.col_name
        SortKey.Modified -> R.string.col_date_modified
        SortKey.Type -> R.string.col_type
        SortKey.Size -> R.string.col_size
        SortKey.Tags -> R.string.col_tags
        SortKey.Permissions -> R.string.col_permissions
    }

enum class ThemeMode(val label: String, @StringRes val labelRes: Int) {
    System("System", R.string.theme_system),
    Light("Light", R.string.theme_light),
    Dark("Dark", R.string.theme_dark),
}

enum class SidebarModule {
    GoogleDrive,
    OneDrive,
    Dropbox,
    NetworkAndCloud,
    Phone,
    LinuxFiles,
    ColorTags,
}

data class SidebarVisibility(
    val hidden: Set<SidebarModule> = emptySet(),
) {
    fun isVisible(module: SidebarModule): Boolean = module !in hidden

    val googleDrive: Boolean get() = isVisible(SidebarModule.GoogleDrive)
    val oneDrive: Boolean get() = isVisible(SidebarModule.OneDrive)
    val dropbox: Boolean get() = isVisible(SidebarModule.Dropbox)
    val networkAndCloud: Boolean get() = isVisible(SidebarModule.NetworkAndCloud)
    val phone: Boolean get() = isVisible(SidebarModule.Phone)
    val linuxFiles: Boolean get() = isVisible(SidebarModule.LinuxFiles)
    val colorTags: Boolean get() = isVisible(SidebarModule.ColorTags)

    fun withVisible(module: SidebarModule, visible: Boolean): SidebarVisibility =
        copy(hidden = if (visible) hidden - module else hidden + module)

    fun serialize(): String = hidden.joinToString(",") { it.name }

    companion object {
        fun parse(raw: String?): SidebarVisibility {
            if (raw.isNullOrBlank()) return SidebarVisibility()
            val parsed = raw.split(',', '\n').mapNotNull { token ->
                val t = token.trim()
                SidebarModule.entries.firstOrNull { it.name.equals(t, ignoreCase = true) }
            }.toSet()
            return SidebarVisibility(parsed)
        }
    }
}

enum class SettingsSection {
    Integrations,
    Appearance,
    FilesAndView,
    SystemAndAbout,
}

/** Google Drive account discovered on the device. */
data class DriveAccount(
    val email: String,
    val title: String = "Drive",
    val mountPath: String? = null,
    val isMounted: Boolean = mountPath != null,
)

enum class PhoneTransport {
    QUICK_ACCESS,
    USB_MTP,
    STORAGE_VOLUME,
    BLUETOOTH_UNMOUNTED,
}

/** Paired smartphone (e.g. Pixel 9) discovered on the device. */
data class PairedPhone(
    val name: String = "Pixel 9",
    val subtitle: String = "Internal Storage",
    val path: String = FsPath.PHONE_ROOT,
    val isConnected: Boolean = true,
    val authority: String? = null,
    val isMounted: Boolean = path != FsPath.PHONE_ROOT,
    val transport: PhoneTransport = PhoneTransport.QUICK_ACCESS,
)

/** Finder-style color labels; [argb] is the dot color. */
enum class ColorTag(val label: String, val argb: Long, @StringRes val labelRes: Int) {
    Urgent("Urgent", 0xFFD93025, R.string.tag_urgent),
    Review("Review", 0xFFE8710A, R.string.tag_review),
    WIP("WIP", 0xFFF9AB00, R.string.tag_wip),
    Approved("Approved", 0xFF1E8E3E, R.string.tag_approved),
    Spec("Spec", 0xFF1A73E8, R.string.tag_spec),
    Build("Build", 0xFF9334E6, R.string.tag_build),
    Archive("Archive", 0xFF80868B, R.string.tag_archive);

    companion object {
        fun fromName(n: String): ColorTag? = entries.firstOrNull { it.name.equals(n, ignoreCase = true) }
    }
}

enum class FileKind(val label: String, @StringRes val labelRes: Int) {
    Folder("Folder", R.string.kind_folder),
    Image("Image", R.string.kind_image),
    Video("Video", R.string.kind_video),
    Audio("Audio", R.string.kind_audio),
    Pdf("PDF document", R.string.kind_pdf),
    Document("Document", R.string.kind_document),
    Sheet("Spreadsheet", R.string.kind_sheet),
    Slides("Presentation", R.string.kind_slides),
    Archive("Archive", R.string.kind_archive),
    Code("Source code", R.string.kind_code),
    Apk("Android app", R.string.kind_apk),
    Text("Text file", R.string.kind_text),
    Other("File", R.string.kind_other);

    companion object {
        private val map: Map<String, FileKind> = buildMap {
            fun add(kind: FileKind, vararg exts: String) = exts.forEach { put(it, kind) }
            add(Image, "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif", "svg")
            add(Video, "mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v", "ts")
            add(Audio, "mp3", "wav", "flac", "ogg", "m4a", "aac", "opus", "amr")
            add(Pdf, "pdf")
            add(Document, "doc", "docx", "odt", "rtf", "pages")
            add(Sheet, "xls", "xlsx", "ods", "csv", "numbers")
            add(Slides, "ppt", "pptx", "odp", "key")
            add(Archive, "zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz")
            add(
                Code,
                "kt", "java", "py", "js", "jsx", "tsx", "mjs", "cjs", "mts", "cts",
                "html", "css", "scss", "sass", "less", "json", "xml", "c", "cpp", "cc", "cxx", "h", "hpp",
                "rs", "go", "dart", "swift", "rb", "php", "cs", "sql", "sh", "bat", "ps1",
                "gradle", "kts", "toml", "properties", "pro", "cmake", "mk", "lock",
                "proto", "graphql", "vue", "svelte", "yml", "yaml", "md",
            )
            add(Apk, "apk", "aab", "xapk")
            add(Text, "txt", "log", "ini", "conf")
        }

        fun fromName(name: String): FileKind {
            val dot = name.lastIndexOf('.')
            if (dot <= 0 || dot >= name.lastIndex) return Other
            val ext = name.substring(dot + 1).lowercase(Locale.ROOT)
            return map[ext] ?: Other
        }
    }
}

/** True when [name] has a non-empty file extension after a non-leading dot (e.g. `a.txt`, `.hidden.png`). */
fun hasFileExtension(name: String): Boolean {
    val dot = name.lastIndexOf('.')
    return dot > 0 && dot < name.lastIndex
}

/** A single item in a folder listing (local file, SMB entry, SMB share/server, ...). */
data class FileEntry(
    val path: String,
    val name: String,
    val isDir: Boolean,
    val size: Long = 0L,
    val modified: Long = 0L,
    val isHidden: Boolean = name.startsWith("."),
    val isServer: Boolean = false,
    val isShare: Boolean = false,
    val subtitle: String? = null,
    /** POSIX st_mode for local files (0 = unknown). */
    val mode: Int = 0,
    /** True for symbolic links (local files): recursive operations never descend into linked folders. */
    val isLink: Boolean = false,
    /** True for password-protected entries inside an archive. */
    val isEncrypted: Boolean = false,
) {
    val kind: FileKind get() = if (isDir) FileKind.Folder else FileKind.fromName(name)
    val extension: String
        get() {
            if (isDir) return ""
            val dot = name.lastIndexOf('.')
            return if (dot > 0 && dot < name.lastIndex) name.substring(dot + 1) else ""
        }
    val typeLabel: String
        get() = when {
            isServer -> "Server"
            isShare -> "Network share"
            isDir -> "Folder"
            extension.isNotEmpty() && kind == FileKind.Other -> "${extension.uppercase()} file"
            else -> kind.label
        }
}
