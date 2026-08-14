package com.example.util

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
import com.example.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppScanner {

    // Whitelisted essential apps that should NEVER be blocked
    val WHITELISTED_PACKAGES = setOf(
        "com.google.android.dialer",
        "com.android.dialer",
        "com.samsung.android.dialer",
        "com.google.android.apps.messaging",
        "com.android.mms",
        "com.google.android.GoogleCamera",
        "com.android.camera",
        "com.android.camera2",
        "com.sec.android.app.camera",
        "com.android.settings",
        "com.google.android.settings",
        "com.editingcells.remindershi",
        "com.example"
    )

    private val SOCIAL_KEYWORDS = setOf(
        "instagram", "tiktok", "facebook", "twitter", "reddit", "snapchat", "threads",
        "linkedin", "pinterest", "tinder", "bumble", "discord", "telegram", "whatsapp",
        "messenger", "wechat", "viber", "signal", "line", "kakao", "tumblr", "mastodon",
        "bluesky", "bereal", "clubhouse", "hinge", "dating", "chat", "social"
    )

    private val GAME_KEYWORDS = setOf(
        "game", "clash", "candy", "roblox", "minecraft", "pubg", "genshin", "subway",
        "brawl", "chess", "poker", "casino", "arcade", "freefire", "asphalt", "cod",
        "fortnite", "pokemon", "fifa", "racing", "puzzle", "rpg", "league", "craft",
        "shadow", "runner", "sim", "strike", "sniper", "quest", "heroes", "idle",
        "gacha", "legends", "war", "battle", "survivor", "solitaire", "sudoku",
        "crossword", "trivia", "amongus", "angrybirds", "temple", "fruit", "ninja",
        "monopoly", "uno", "card", "board", "drive", "drift", "speed", "arena",
        "moba", "rhythm", "beat", "magic", "dragon", "monster", "dungeon", "tower",
        "defense", "zombie", "alien", "space", "star", "galaxy", "football", "soccer",
        "basketball", "tennis", "cricket", "pool", "8ball", "billiards", "golf",
        "gameloft", "supercell", "ea.gp", "riotgames", "tencent", "epicgames", "blizzard"
    )

    private val ENTERTAINMENT_KEYWORDS = setOf(
        "youtube", "netflix", "twitch", "disney", "primevideo", "hulu", "spotify",
        "music", "podcast", "crunchyroll", "hbo", "max", "tv", "stream", "hotstar",
        "paramount", "peacock", "apple.tv", "soundcloud", "deezer", "audible", "radio",
        "video", "cinema", "movie", "tubi", "plex", "pluto", "vimeo", "iqiyi"
    )

    private val SHOPPING_KEYWORDS = setOf(
        "amazon", "ebay", "aliexpress", "shein", "temu", "shopee", "walmart", "target",
        "flipkart", "shop", "zalando", "asos", "etsy", "nike", "adidas", "zara",
        "wish", "mercari", "depop", "poshmark", "taobao", "jd.com", "bestbuy", "costco",
        "instacart", "doordash", "ubereats", "grubhub", "deliveroo", "zomato", "swiggy"
    )

    private val PRODUCTIVITY_KEYWORDS = setOf(
        "office", "docs", "sheets", "slides", "notion", "evernote", "trello", "asana",
        "slack", "zoom", "teams", "keep", "calendar", "notes", "todo", "drive",
        "dropbox", "box", "gmail", "outlook", "mail", "calculator", "clock", "browser",
        "chrome", "firefox", "edge", "opera", "brave", "safari", "github", "jira"
    )

    suspend fun getInstalledApps(
        context: Context,
        blockedSet: Set<String>
    ): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val appList = mutableListOf<AppInfo>()
        val seenPackages = mutableSetOf<String>()

        // 1. Query launcher intent activities (standard apps & games)
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val launcherActivities = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        for (resolveInfo in launcherActivities) {
            val packageName = resolveInfo.activityInfo.packageName
            if (seenPackages.contains(packageName)) continue
            seenPackages.add(packageName)

            val appName = resolveInfo.loadLabel(pm).toString()
            val icon = try { resolveInfo.loadIcon(pm) } catch (e: Exception) { null }
            val isWhitelisted = isPackageWhitelisted(packageName, context.packageName)
            val category = categorizeApp(packageName, appName, resolveInfo.activityInfo.applicationInfo)

            appList.add(
                AppInfo(
                    packageName = packageName,
                    appName = appName,
                    category = category,
                    isBlocked = blockedSet.contains(packageName) && !isWhitelisted,
                    isSystemWhitelisted = isWhitelisted,
                    icon = icon
                )
            )
        }

        // 2. Query leanback / game launcher activities (TV/game consoles & specific game APKs)
        val gameIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val gameActivities = pm.queryIntentActivities(gameIntent, PackageManager.MATCH_ALL)
        for (resolveInfo in gameActivities) {
            val packageName = resolveInfo.activityInfo.packageName
            if (seenPackages.contains(packageName)) continue
            seenPackages.add(packageName)

            val appName = resolveInfo.loadLabel(pm).toString()
            val icon = try { resolveInfo.loadIcon(pm) } catch (e: Exception) { null }
            val isWhitelisted = isPackageWhitelisted(packageName, context.packageName)

            appList.add(
                AppInfo(
                    packageName = packageName,
                    appName = appName,
                    category = AppCategory.GAMES,
                    isBlocked = blockedSet.contains(packageName) && !isWhitelisted,
                    isSystemWhitelisted = isWhitelisted,
                    icon = icon
                )
            )
        }

        // 3. Query all installed packages to ensure zero missed games or custom third-party apps
        try {
            val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            for (appInfo in installedApps) {
                val packageName = appInfo.packageName
                if (seenPackages.contains(packageName)) continue

                // Check if user-installed OR has launch intent OR is a game
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val isUpdatedSystem = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                val isGame = isGameApplication(appInfo, packageName)
                val hasLaunchIntent = pm.getLaunchIntentForPackage(packageName) != null

                if (!isSystem || isUpdatedSystem || isGame || hasLaunchIntent) {
                    seenPackages.add(packageName)
                    val appName = try { appInfo.loadLabel(pm).toString() } catch (e: Exception) { packageName }
                    val icon = try { appInfo.loadIcon(pm) } catch (e: Exception) { null }
                    val isWhitelisted = isPackageWhitelisted(packageName, context.packageName)
                    val category = categorizeApp(packageName, appName, appInfo)

                    appList.add(
                        AppInfo(
                            packageName = packageName,
                            appName = appName,
                            category = category,
                            isBlocked = blockedSet.contains(packageName) && !isWhitelisted,
                            isSystemWhitelisted = isWhitelisted,
                            icon = icon
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        appList.sortedWith(
            compareBy<AppInfo> { it.isSystemWhitelisted }
                .thenBy { it.category.ordinal }
                .thenBy { it.appName.lowercase() }
        )
    }

    fun isPackageWhitelisted(packageName: String, ourPackageName: String): Boolean {
        if (packageName == ourPackageName || packageName.contains("remindershi") || packageName.contains("example")) {
            return true
        }
        if (WHITELISTED_PACKAGES.contains(packageName)) return true
        val lower = packageName.lowercase()
        if (lower.contains("dialer") || lower.contains("camera") || lower.contains("emergency") ||
            lower.contains("settings") || lower.contains("launcher") || lower.contains("systemui")
        ) {
            return true
        }
        return false
    }

    private fun isGameApplication(appInfo: ApplicationInfo, packageName: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (appInfo.category == ApplicationInfo.CATEGORY_GAME) return true
        }
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) return true
        val lower = packageName.lowercase()
        return GAME_KEYWORDS.any { lower.contains(it) }
    }

    private fun categorizeApp(packageName: String, appName: String, appInfo: ApplicationInfo): AppCategory {
        val combined = "$packageName $appName".lowercase()

        if (isPackageWhitelisted(packageName, "")) return AppCategory.SYSTEM

        if (isGameApplication(appInfo, packageName) || GAME_KEYWORDS.any { combined.contains(it) }) {
            return AppCategory.GAMES
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY, ApplicationInfo.CATEGORY_NEWS, ApplicationInfo.CATEGORY_MAPS -> return AppCategory.PRODUCTIVITY
            }
        }

        if (SOCIAL_KEYWORDS.any { combined.contains(it) }) return AppCategory.SOCIAL
        if (ENTERTAINMENT_KEYWORDS.any { combined.contains(it) }) return AppCategory.ENTERTAINMENT
        if (SHOPPING_KEYWORDS.any { combined.contains(it) }) return AppCategory.SHOPPING
        if (PRODUCTIVITY_KEYWORDS.any { combined.contains(it) }) return AppCategory.PRODUCTIVITY

        return AppCategory.OTHER
    }
}

fun Drawable.toComposeImageBitmap(): ImageBitmap? {
    return try {
        val bitmap = when (this) {
            is BitmapDrawable -> this.bitmap
            else -> {
                val width = intrinsicWidth.takeIf { it > 0 } ?: 96
                val height = intrinsicHeight.takeIf { it > 0 } ?: 96
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                setBounds(0, 0, canvas.width, canvas.height)
                draw(canvas)
                bmp
            }
        }
        bitmap.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

