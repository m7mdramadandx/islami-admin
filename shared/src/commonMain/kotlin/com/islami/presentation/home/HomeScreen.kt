package com.islami.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.islami.domain.entities.ContentKind
import com.islami.presentation.components.StarPattern
import com.islami.presentation.navigation.Navigator
import com.islami.presentation.navigation.Screen
import com.islami.common.ui.theme.IslamiTheme
import com.islami.common.ui.resources.Res
import com.islami.common.ui.resources.ic_app
import com.islami.common.ui.resources.ic_dua_hands
import com.islami.common.ui.resources.ic_half_moon
import com.islami.common.ui.resources.ic_mail
import com.islami.common.ui.resources.ic_notification_bell
import com.islami.common.ui.resources.ic_settings
import com.islami.common.ui.resources.ic_stories
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/** Keeps lines and cards a readable size on wide monitors. */
private val MaxContentWidth = 1100.dp

private data class Feature(
    val title: String,
    val description: String,
    val icon: DrawableResource,
    val screen: Screen
)

private val features = listOf(
    Feature(
        "Azkar & Duas",
        "Edit the azkar and duas the app downloads. Every publish is backed up.",
        Res.drawable.ic_dua_hands,
        Screen.Content
    ),
    Feature(
        "Ramadan Duas",
        "The dua, title and background for each day of Ramadan.",
        Res.drawable.ic_half_moon,
        Screen.Ramadan
    ),
    Feature(
        "Stories",
        "The prophets' stories: cover, title, brief and the full text.",
        Res.drawable.ic_stories,
        Screen.Stories
    ),
    Feature(
        "Notifications",
        "Send a push notification to a topic or a single device.",
        Res.drawable.ic_notification_bell,
        Screen.Notifications
    ),
    Feature(
        "Feedback",
        "Read and clean up the messages users send from the app.",
        Res.drawable.ic_mail,
        Screen.Feedback
    ),
    Feature(
        "App Releases",
        "Store and minimum versions, update prompts and release notes.",
        Res.drawable.ic_settings,
        Screen.Releases
    )
)

@Composable
fun HomeScreen(
    navigator: Navigator,
    email: String?,
    onLogout: () -> Unit,
    holder: HomeStateHolder = koinInject()
) {
    val state by holder.state.collectAsState()
    var confirmLogout by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Header(email = email, onLogout = { confirmLogout = true })

        Column(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            LiveNow(
                state,
                onRefresh = { holder.refresh() },
                onOpen = { navigator.navigateTo(Screen.Releases) })

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SectionTitle("Manage")
                BoxWithConstraints {
                    val columns = when {
                        maxWidth >= 900.dp -> 2
                        else -> 1
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        features.chunked(columns).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                row.forEach { feature ->
                                    FeatureCard(
                                        feature,
                                        Modifier.weight(1f)
                                    ) { navigator.navigateTo(feature.screen) }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Sign out?") },
            text = { Text("You'll need your email and password to sign in again.") },
            confirmButton = {
                TextButton(onClick = { confirmLogout = false; onLogout() }) { Text("Sign out") }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Header(email: String?, onLogout: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().background(IslamiTheme.colors.secondary)) {
        StarPattern(
            color = IslamiTheme.colors.accent.copy(alpha = 0.07f),
            spacing = 80.dp,
            modifier = Modifier.matchParentSize()
        )
        Column(
            modifier = Modifier
                .widthIn(max = MaxContentWidth)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = 32.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.ic_app),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Islami Admin",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = IslamiTheme.colors.whiteSolid,
                    modifier = Modifier.weight(1f)
                )
                if (email != null) {
                    Text(
                        email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IslamiTheme.colors.whiteSolid.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 240.dp)
                    )
                }
                TextButton(
                    onClick = onLogout,
                    colors = ButtonDefaults.textButtonColors(contentColor = IslamiTheme.colors.whiteSolid)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Sign out")
                }
            }
            Spacer(Modifier.height(32.dp))
            Text(
                "السلام عليكم",
                style = MaterialTheme.typography.titleLarge,
                color = IslamiTheme.colors.accent
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "What would you like to manage today?",
                style = MaterialTheme.typography.headlineSmall,
                color = IslamiTheme.colors.whiteSolid
            )
        }
    }
}

@Composable
private fun LiveNow(state: HomeState, onRefresh: () -> Unit, onOpen: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Live in the app", modifier = Modifier.weight(1f))
            if (state.loadFailed) {
                Text(
                    "Couldn't load",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onRefresh, enabled = !state.isLoading) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
            }
        }
        val live = state.live
        val placeholder = if (state.isLoading) "…" else "—"
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            maxItemsInEachRow = 4
        ) {
            val tile = Modifier.weight(1f).widthIn(min = 150.dp)
            StatTile(
                "Store version",
                live?.config?.storeVersion?.ifEmpty { null } ?: placeholder,
                tile,
                onOpen)
            StatTile(
                "Minimum version",
                live?.config?.minVersion?.ifEmpty { null } ?: placeholder,
                tile,
                onOpen)
            ContentKind.entries.forEach { kind ->
                StatTile(
                    "${kind.title} file",
                    live?.contentVersions?.get(kind)?.let { "v$it" } ?: placeholder,
                    tile,
                    onOpen
                )
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FeatureCard(feature: Feature, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = colors.surface)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    modifier = Modifier.size(28.dp),
                    painter = painterResource(feature.icon),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(IslamiTheme.colors.title)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    feature.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    feature.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
    )
}
