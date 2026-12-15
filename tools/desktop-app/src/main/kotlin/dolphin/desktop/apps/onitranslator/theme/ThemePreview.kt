package dolphin.desktop.apps.onitranslator.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ThemePreview(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Material 3 Color Palette",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Buttons showing Primary, Secondary, and Tertiary
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { }) {
                    Text("Primary")
                }
                FilledTonalButton(onClick = { }) {
                    Text("Secondary")
                }
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                ) {
                    Text("Tertiary")
                }
            }

            Spacer(Modifier.height(4.dp))

            // Color Chips for better visualization
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ColorRow(
                    "Primary",
                    MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary,
                    MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer
                )
                ColorRow(
                    "Secondary",
                    MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary,
                    MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer
                )
                ColorRow(
                    "Tertiary",
                    MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary,
                    MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer
                )
                ColorRow(
                    "Error",
                    MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError,
                    MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Surface Tonal Elevation Hierarchy
            Text(
                text = "Surface Tonal Hierarchy",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SurfaceChip("Lowest", MaterialTheme.colorScheme.surfaceContainerLowest)
                SurfaceChip("Low", MaterialTheme.colorScheme.surfaceContainerLow)
                SurfaceChip("Base", MaterialTheme.colorScheme.surfaceContainer)
                SurfaceChip("High", MaterialTheme.colorScheme.surfaceContainerHigh)
                SurfaceChip("Highest", MaterialTheme.colorScheme.surfaceContainerHighest)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Typography & Mono Samples
            Text(
                text = "Typography & Mono Samples",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "titleMedium: STRINGS.BUILDINGS.PREFABS.DOOR.NAME",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "bodyLarge: 氣動門 (Pneumatic Door) 可讓複製人通行並維持氣體流通。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "bodyMedium: 參考譯文與說明文字，確保中英文混排與行高閱讀舒適度。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "labelMedium",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "<link=\"BUILDING_DOOR\">",
                        style = OniMonoTypography.tagChip,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "Ctrl+Shift+S",
                            style = OniMonoTypography.shortcutBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorRow(
    label: String,
    baseColor: Color,
    onBaseColor: Color,
    containerColor: Color,
    onContainerColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, modifier = Modifier.width(80.dp), style = MaterialTheme.typography.bodySmall)
        ColorChip("Base", baseColor, onBaseColor)
        ColorChip("Container", containerColor, onContainerColor)
    }
}

@Composable
private fun ColorChip(label: String, color: Color, onColor: Color) {
    Box(
        modifier = Modifier
            .size(width = 100.dp, height = 40.dp)
            .background(color, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = onColor, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SurfaceChip(label: String, color: Color) {
    Surface(
        modifier = Modifier.size(width = 72.dp, height = 40.dp),
        color = color,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Preview
@Composable
fun PreviewThemesLight() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Light Theme Preview
        OniTranslatorTheme(darkTheme = false) {
            ThemePreview()
        }
    }
}

@Preview
@Composable
fun PreviewThemesDark() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Dark Theme Preview
        OniTranslatorTheme(darkTheme = true) {
            ThemePreview()
        }
    }
}
