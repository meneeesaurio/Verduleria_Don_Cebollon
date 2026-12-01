package org.utl.verduleria_don_cebollon.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import org.utl.verduleria_don_cebollon.ui.theme.DonCrema
import org.utl.verduleria_don_cebollon.ui.theme.DonLima
import org.utl.verduleria_don_cebollon.ui.theme.DonVerdeBosque
import org.utl.verduleria_don_cebollon.ui.theme.DonVerdeCinta
import org.utl.verduleria_don_cebollon.ui.theme.DonVerdeProfundo
import org.utl.verduleria_don_cebollon.ui.theme.Typography

private val LightDonCebollinColors = lightColorScheme(
    primary = Color(0xFF036C2A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8F29A),
    onPrimaryContainer = Color(0xFF0E2E10),
    inversePrimary = Color(0xFF8CC154),
    secondary = Color(0xFF4D6B3A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCEBC0),
    onSecondaryContainer = Color(0xFF1C2E10),
    tertiary = Color(0xFFB84F00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDBF),
    onTertiaryContainer = Color(0xFF3B1800),
    error = Color(0xFFBF2E15),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD3),
    onErrorContainer = Color(0xFF410A02),
    background = Color(0xFFFBF9EC),
    onBackground = Color(0xFF1D1C12),
    surface = Color(0xFFFBF9EC),
    onSurface = Color(0xFF1D1C12),
    surfaceVariant = Color(0xFFE6E5C9),
    onSurfaceVariant = Color(0xFF48473A),
    outline = Color(0xFF7A7964),
    outlineVariant = Color(0xFFCAC8AC),
    inverseSurface = Color(0xFF31301F),
    inverseOnSurface = Color(0xFFF4F2E1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF4F2DF),
    surfaceContainer = Color(0xFFEEECD7),
    surfaceContainerHigh = Color(0xFFE9E7D0),
    surfaceContainerHighest = Color(0xFFE3E1CA),
)

private val DarkDonCebollinColors = darkColorScheme(
    primary = Color(0xFF8CC154),
    onPrimary = Color(0xFF0E2E10),
    primaryContainer = Color(0xFF1C4B22),
    onPrimaryContainer = Color(0xFFC8F29A),
    inversePrimary = Color(0xFF036C2A),
    secondary = Color(0xFFB9CCA0),
    onSecondary = Color(0xFF1E2D12),
    secondaryContainer = Color(0xFF2F4226),
    onSecondaryContainer = Color(0xFFDCEBC0),
    tertiary = Color(0xFFFFB77A),
    onTertiary = Color(0xFF4A2000),
    tertiaryContainer = Color(0xFF7A3600),
    onTertiaryContainer = Color(0xFFFFDDBF),
    error = Color(0xFFFFB4A5),
    onError = Color(0xFF5F1000),
    errorContainer = Color(0xFF8C1D0B),
    onErrorContainer = Color(0xFFFFDAD3),
    background = Color(0xFF0E1A0F),
    onBackground = Color(0xFFE5E3D2),
    surface = Color(0xFF0E1A0F),
    onSurface = Color(0xFFE5E3D2),
    surfaceVariant = Color(0xFF3C4A38),
    onSurfaceVariant = Color(0xFFC5CBB6),
    outline = Color(0xFF8F9684),
    outlineVariant = Color(0xFF444F40),
    inverseSurface = Color(0xFFE5E3D2),
    inverseOnSurface = Color(0xFF2E2F22),
    surfaceContainerLowest = Color(0xFF09130A),
    surfaceContainerLow = Color(0xFF142115),
    surfaceContainer = Color(0xFF192819),
    surfaceContainerHigh = Color(0xFF1F2F20),
    surfaceContainerHighest = Color(0xFF29392A),
)

@Composable
fun DonCebollinTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkDonCebollinColors else LightDonCebollinColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteItem(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            val backgroundColor by animateColorAsState(
                targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    Color.Transparent
                },
                label = "swipe_bg_color",
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(backgroundColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        },
        content = { content() },
    )
}

@Composable
fun IconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Surface(
        shape = CircleShape,
        color = container,
        contentColor = content,
        modifier = modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}



val DonGradiente: Brush
    get() = Brush.linearGradient(listOf(DonVerdeProfundo, DonVerdeCinta, DonVerdeBosque))


@Composable
fun donCardBorder(): BorderStroke =
    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))


@Composable
fun SummaryCard(
    label: String,
    value: String,
    caption: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(DonGradiente)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = DonLima,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = DonCrema,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = DonCrema.copy(alpha = 0.85f),
                )
            }
            Surface(
                shape = CircleShape,
                color = DonCrema.copy(alpha = 0.18f),
                contentColor = DonCrema,
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(42.dp))
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
