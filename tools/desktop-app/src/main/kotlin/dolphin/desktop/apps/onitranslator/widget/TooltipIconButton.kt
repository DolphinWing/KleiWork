package dolphin.desktop.apps.onitranslator.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import dolphin.desktop.apps.onitranslator.theme.OniMonoTypography
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
private fun ShortcutTooltipContent(tooltip: String, shortcut: String?) {
    Surface(
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        tonalElevation = 4.dp,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tooltip,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!shortcut.isNullOrBlank()) {
                Text(
                    text = shortcut,
                    style = OniMonoTypography.shortcutBadge,
                    color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.72f),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipIconButton(
    painter: Painter,
    tooltip: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shortcut: String? = null,
    position: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    onClick: () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(position),
        tooltip = { ShortcutTooltipContent(tooltip = tooltip, shortcut = shortcut) },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
            Icon(painter = painter, contentDescription = tooltip)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipIconButton(
    resource: DrawableResource,
    tooltip: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shortcut: String? = null,
    position: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    onClick: () -> Unit,
) = TooltipIconButton(
    painter = painterResource(resource),
    tooltip = tooltip,
    modifier = modifier,
    enabled = enabled,
    shortcut = shortcut,
    position = position,
    onClick = onClick,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TooltipIconButton(
    icon: ImageVector,
    tooltip: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shortcut: String? = null,
    position: TooltipAnchorPosition = TooltipAnchorPosition.Below,
    onClick: () -> Unit,
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(position),
        tooltip = { ShortcutTooltipContent(tooltip = tooltip, shortcut = shortcut) },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
            Icon(imageVector = icon, contentDescription = tooltip)
        }
    }
}
