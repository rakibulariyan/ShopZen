package com.barakwebsoft.shopzen.feature.debug

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.barakwebsoft.shopzen.BuildConfig
import com.barakwebsoft.shopzen.core.ui.components.ShopZenScreenTopBar

/**
 * Developer / Debug Tools screen for ShopZen.
 *
 * Displays package information, build variant environment, SDK versions,
 * device diagnostics, database metadata, and JVM heap memory status.
 * Strictly restricted to Debug builds (`BuildConfig.DEBUG`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugToolsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDebugBuild = BuildConfig.DEBUG

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShopZenScreenTopBar(
                title = "Developer Tools",
                subtitle = if (isDebugBuild) "Debug Diagnostic Center" else "Access Restricted",
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.semantics {
                            contentDescription = "Navigate back"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isDebugBuild) {
            // Restricted view in release builds
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Access Restricted",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Developer Tools are available exclusively in debug builds for developer diagnostics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        } else {
            val (versionName, versionCode) = remember(context) { getAppVersionInfo(context) }
            val runtime = remember { Runtime.getRuntime() }
            val maxMemoryMb = remember(runtime) { runtime.maxMemory() / (1024 * 1024) }
            val totalMemoryMb = remember(runtime) { runtime.totalMemory() / (1024 * 1024) }
            val freeMemoryMb = remember(runtime) { runtime.freeMemory() / (1024 * 1024) }
            val allocatedMemoryMb = remember(runtime) { totalMemoryMb - freeMemoryMb }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Application & Build Metadata Card
                DebugSectionCard(
                    icon = Icons.Outlined.BugReport,
                    title = "Application & Build Environment"
                ) {
                    DebugInfoRow("Package Name", context.packageName)
                    DebugInfoRow("Version Name", versionName)
                    DebugInfoRow("Version Code", "$versionCode")
                    DebugInfoRow("Build Type", if (BuildConfig.DEBUG) "DEBUG" else "RELEASE")
                    DebugInfoRow("Target SDK", "37 (Android 15)")
                    DebugInfoRow("Min SDK", "29 (Android 10)")
                }

                // Device & System Diagnostics Card
                DebugSectionCard(
                    icon = Icons.Outlined.Android,
                    title = "Device & Operating System"
                ) {
                    DebugInfoRow("Manufacturer", Build.MANUFACTURER)
                    DebugInfoRow("Model", Build.MODEL)
                    DebugInfoRow("Android Version", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                    DebugInfoRow("Hardware Brand", Build.BRAND)
                    DebugInfoRow("Device Product", Build.PRODUCT)
                }

                // Database & Architecture Card
                DebugSectionCard(
                    icon = Icons.Outlined.Storage,
                    title = "Database & Architecture"
                ) {
                    DebugInfoRow("Database Provider", "SQLite / Room 2.6.1")
                    DebugInfoRow("Database Name", "shopzen.db")
                    DebugInfoRow("Schema Version", "1")
                    DebugInfoRow("Architecture Pattern", "MVVM + Repository Boundaries")
                    DebugInfoRow("UI Framework", "Jetpack Compose + Material 3")
                }

                // JVM Memory Diagnostics Card
                DebugSectionCard(
                    icon = Icons.Outlined.Memory,
                    title = "JVM Heap Memory Status"
                ) {
                    DebugInfoRow("Max Memory Heap", "$maxMemoryMb MB")
                    DebugInfoRow("Allocated Heap", "$allocatedMemoryMb MB")
                    DebugInfoRow("Free JVM Memory", "$freeMemoryMb MB")
                    DebugInfoRow("Total JVM Heap", "$totalMemoryMb MB")
                }

                // Copy Diagnostic Summary Button
                Button(
                    onClick = {
                        val diagnosticSummary = buildString {
                            append("=== ShopZen Debug Diagnostics ===\n")
                            append("Package: ${context.packageName}\n")
                            append("Version: $versionName (Build $versionCode)\n")
                            append("Build Variant: ${if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"}\n")
                            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
                            append("Android OS: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
                            append("JVM Memory: Allocated $allocatedMemoryMb MB / Max $maxMemoryMb MB\n")
                            append("Database: shopzen.db (Room v1)\n")
                        }
                        copyToClipboard(context, "ShopZen Debug Diagnostics", diagnosticSummary)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Copy Diagnostics to Clipboard",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DebugSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            content()
        }
    }
}

@Composable
private fun DebugInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun getAppVersionInfo(context: Context): Pair<String, Long> {
    return try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val versionName = packageInfo.versionName ?: "1.0"
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        Pair(versionName, versionCode)
    } catch (e: Exception) {
        Pair("1.0", 1L)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Diagnostics copied to clipboard", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to copy clipboard data", Toast.LENGTH_SHORT).show()
    }
}
