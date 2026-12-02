package com.barakwebsoft.shopzen.feature.support

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barakwebsoft.shopzen.core.ui.components.ShopZenScreenTopBar

/**
 * Official Support & Help screen for ShopZen.
 *
 * Provides contact support, bug reporting (with prefilled device info),
 * feature requests, interactive FAQs, website help center link, and troubleshooting tips.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val (versionName, versionCode) = remember(context) { getAppVersionInfo(context) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ShopZenScreenTopBar(
                title = "Support & Help",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Support Banner Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.SupportAgent,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "How can we help?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Got a question, bug to report, or feature suggestion? We're here to assist you.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Contact Actions Section
            Text(
                text = "Contact Support",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SupportContactRow(
                        icon = Icons.Outlined.Email,
                        title = "Email Support",
                        subtitle = "support@barakwebsoft.com",
                        caption = "Direct email response within 24-48 hours",
                        onClick = {
                            launchEmail(
                                context = context,
                                email = "support@barakwebsoft.com",
                                subject = "[ShopZen Support] General Inquiry",
                                body = "Hi ShopZen Support Team,\n\n"
                            )
                        }
                    )

                    SupportContactRow(
                        icon = Icons.Outlined.BugReport,
                        title = "Report a Bug",
                        subtitle = "Includes app & system diagnostics automatically",
                        caption = "Help us fix errors, visual glitches or crashes",
                        onClick = {
                            val bugBody = buildString {
                                append("Please describe the bug or issue:\n\n\n")
                                append("--- System Diagnostics ---\n")
                                append("App: ShopZen v$versionName (Build $versionCode)\n")
                                append("Device: ${Build.MANUFACTURER} ${Build.MODEL}\n")
                                append("Android OS: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
                            }
                            launchEmail(
                                context = context,
                                email = "support@barakwebsoft.com",
                                subject = "[ShopZen Bug Report] v$versionName (Build $versionCode)",
                                body = bugBody
                            )
                        }
                    )

                    SupportContactRow(
                        icon = Icons.Outlined.Lightbulb,
                        title = "Request a Feature",
                        subtitle = "Share your feedback & ideas",
                        caption = "Suggest improvements or new tools for ShopZen",
                        onClick = {
                            val featureBody = buildString {
                                append("Feature Request Details:\n\n\n")
                                append("--- App Info ---\n")
                                append("ShopZen v$versionName (Build $versionCode)\n")
                            }
                            launchEmail(
                                context = context,
                                email = "support@barakwebsoft.com",
                                subject = "[ShopZen Feature Request]",
                                body = featureBody
                            )
                        }
                    )

                    SupportContactRow(
                        icon = Icons.Outlined.Language,
                        title = "Website & Help Center",
                        subtitle = "https://shopzen.barakwebsoft.com",
                        caption = "Visit official documentation & user guides",
                        onClick = {
                            launchWebUrl(context, "https://shopzen.barakwebsoft.com")
                        }
                    )
                }
            }

            // Frequently Asked Questions Section
            Text(
                text = "Frequently Asked Questions",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FaqAccordionCard(
                    question = "Is ShopZen completely offline?",
                    answer = "Yes! ShopZen is 100% offline-first. Your shopping lists, categories, budget metrics, and historical logs are stored locally on your device in a private SQLite database. No mandatory account creation or cloud sync is required."
                )

                FaqAccordionCard(
                    question = "How does budget calculation accuracy work?",
                    answer = "ShopZen uses exact integer minor currency units (Long minor units) for all financial calculations. This completely eliminates floating-point precision loss and ensures that totals, item pricing, and budget warnings are 100% mathematically exact."
                )

                FaqAccordionCard(
                    question = "What is Market Mode?",
                    answer = "Market Mode is designed for easy one-handed operation while navigating grocery aisles. It features enlarged check targets, tactile haptics, quick actual price entry, and instant undo for accidental taps."
                )

                FaqAccordionCard(
                    question = "Where are ads displayed?",
                    answer = "Ads are displayed ONLY on non-protected screens (Home and History). Ads are strictly forbidden on Market Mode, Add/Edit Item, Budget screens, and Purchase flows per app policy."
                )

                FaqAccordionCard(
                    question = "How do I remove advertisements or restore purchases?",
                    answer = "Go to Settings > ShopZen Premium and subscribe to Remove Advertisements. If you reinstall ShopZen or switch devices, tap 'Restore Purchases' in Settings to verify your active Google Play subscription."
                )
            }

            // Troubleshooting & Self-Help Section
            Text(
                text = "Troubleshooting & Tips",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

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
                    TroubleshootingTipItem(
                        title = "Haptic Vibration Not Working?",
                        description = "Make sure 'Tactile Haptics' is enabled under Settings > General Preferences, and verify that Touch Vibration is enabled in your Android system settings."
                    )

                    TroubleshootingTipItem(
                        title = "Subscription Status Not Updating?",
                        description = "If your Remove Ads purchase doesn't show as Active immediately after subscribing, tap 'Restore Purchases' under Settings > ShopZen Premium to re-query Google Play."
                    )

                    TroubleshootingTipItem(
                        title = "Keeping Lists Fast & Responsive?",
                        description = "Archive completed shopping lists when finished. Archiving creates an immutable historical snapshot while keeping active list views quick and uncluttered."
                    )
                }
            }

            // Bottom Footer Branding
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "Made in India 🇮🇳",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "By Barak WebSoft • Support Desk",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun SupportContactRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    caption: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun FaqAccordionCard(
    question: String,
    answer: String
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.QuestionAnswer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse FAQ" else "Expand FAQ",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TroubleshootingTipItem(
    title: String,
    description: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "• $title",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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

private fun launchEmail(context: Context, email: String, subject: String, body: String) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$email")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            if (body.isNotEmpty()) {
                putExtra(Intent.EXTRA_TEXT, body)
            }
        }
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "No email client app found. Please write to: $email",
            Toast.LENGTH_LONG
        ).show()
    } catch (e: Exception) {
        Toast.makeText(
            context,
            "Unable to launch email app. Contact: $email",
            Toast.LENGTH_LONG
        ).show()
    }
}

private fun launchWebUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No web browser app found on device.", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Unable to open link.", Toast.LENGTH_SHORT).show()
    }
}
