package com.kienpapai.aronaos.launcher.data

import android.content.Context
import com.kienpapai.aronaos.launcher.model.AppCategory
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.SystemTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemLauncherRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val apps = mutableListOf<InstalledApp>()

        // Always expose Shittim Terminal (foot)
        if (File("/usr/bin/foot").exists()) {
            apps.add(
                InstalledApp(
                    packageName = "org.codeberg.dnkl.foot",
                    activityName = "/usr/bin/foot",
                    label = "Shittim Terminal",
                    icon = null,
                    isSystemApp = true,
                    categoryHint = AppCategory.TOOLS
                )
            )
        }

        val desktopDirs = listOf(File("/usr/share/applications"), File("/usr/local/share/applications"))
        for (dir in desktopDirs) {
            if (!dir.exists()) continue
            dir.listFiles { f -> f.extension == "desktop" }?.forEach { file ->
                parseDesktopEntry(file)?.let { apps.add(it) }
            }
        }

        apps.distinctBy { it.activityName }.sortedBy { it.label.lowercase(Locale.US) }
    }

    private fun parseDesktopEntry(file: File): InstalledApp? {
        var name = ""
        var exec = ""
        var noDisplay = false
        var inMainSection = false

        file.forEachLine { raw ->
            val line = raw.trim()
            if (line.startsWith("[")) {
                inMainSection = line == "[Desktop Entry]"
                return@forEachLine
            }
            if (!inMainSection || line.startsWith("#") || !line.contains("=")) return@forEachLine
            val (k, v) = line.split("=", limit = 2)
            when (k.trim()) {
                "Name" -> if (name.isEmpty()) name = v.trim()
                "Exec" -> exec = v.trim().replace(Regex("%[fFuUdDnNickvm]"), "").trim()
                "NoDisplay" -> noDisplay = v.trim().equals("true", ignoreCase = true)
            }
        }
        if (noDisplay || name.isBlank() || exec.isBlank()) return null
        return InstalledApp(
            packageName = file.nameWithoutExtension,
            activityName = exec,
            label = name,
            icon = null,
            isSystemApp = false,
            categoryHint = AppCategory.TOOLS
        )
    }

    fun readTelemetry(): SystemTelemetry {
        val now = Date()
        val timeText = SimpleDateFormat("HH:mm", Locale.US).format(now)
        val secondsText = SimpleDateFormat("ss", Locale.US).format(now)
        val dateText = SimpleDateFormat("EEE // MMM dd", Locale.US).format(now).uppercase(Locale.US)

        val root = File("/")
        val totalGb = (root.totalSpace / (1024f * 1024f * 1024f)).coerceAtLeast(1f)
        val usedGb = ((root.totalSpace - root.freeSpace) / (1024f * 1024f * 1024f)).coerceAtLeast(0f)

        val ramPercent = readLinuxRamUsagePercent()
        val (batteryPercent, isCharging) = readLinuxBattery()
        val netLabel = readLinuxNetworkLabel()

        return SystemTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            usedStorageGb = usedGb,
            totalStorageGb = totalGb,
            ramUsagePercent = ramPercent,
            networkLabel = netLabel,
            timeText = timeText,
            secondsText = secondsText,
            dateText = dateText,
            isDefaultLauncher = true
        )
    }

    private fun readLinuxRamUsagePercent(): Int {
        return runCatching {
            val lines = File("/proc/meminfo").readLines()
            val total = lines.firstOrNull { it.startsWith("MemTotal:") }
                ?.split(Regex("\\s+"))?.getOrNull(1)?.toLongOrNull() ?: return 35
            val avail = lines.firstOrNull { it.startsWith("MemAvailable:") }
                ?.split(Regex("\\s+"))?.getOrNull(1)?.toLongOrNull() ?: return 35
            (((total - avail) * 100L) / total).toInt().coerceIn(1, 100)
        }.getOrDefault(35)
    }

    private fun readLinuxBattery(): Pair<Int, Boolean> {
        return runCatching {
            val batDir = File("/sys/class/power_supply").listFiles()
                ?.firstOrNull { it.name.startsWith("BAT") } ?: return 100 to true
            val cap = File(batDir, "capacity").readText().trim().toIntOrNull() ?: 100
            val status = File(batDir, "status").readText().trim()
            cap.coerceIn(0, 100) to status.equals("Charging", ignoreCase = true)
        }.getOrDefault(100 to true)
    }

    private fun readLinuxNetworkLabel(): String {
        return runCatching {
            val netDir = File("/sys/class/net")
            val active = netDir.listFiles()?.firstOrNull { iface ->
                iface.name != "lo" && File(iface, "operstate").takeIf { it.exists() }?.readText()?.trim() == "up"
            } ?: return "OFFLINE"
            if (active.name.startsWith("wl")) "WIFI-6" else "ETH // ${active.name.uppercase(Locale.US)}"
        }.getOrDefault("ONLINE")
    }

    fun isCurrentDefaultLauncher(): Boolean = true

    fun launchApp(app: InstalledApp): Boolean {
        return runCatching {
            ProcessBuilder("/bin/sh", "-c", app.activityName)
                .redirectErrorStream(true)
                .start()
            true
        }.getOrDefault(false)
    }

    fun launchPackage(packageName: String): Boolean {
        return runCatching {
            ProcessBuilder("/bin/sh", "-c", packageName).start()
            true
        }.getOrDefault(false)
    }

    fun launchSystemAction(slotIndex: Int): Boolean {
        return when (slotIndex) {
            0 -> launchPackage("/usr/bin/foot")
            else -> false
        }
    }

    fun openAppInfo(packageName: String) {}
    fun openDefaultHomeSettings() {}
    fun openAndroidSettings() {
        launchPackage("/usr/bin/foot")
    }
}
