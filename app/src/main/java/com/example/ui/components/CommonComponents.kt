package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AnyRotateThemeExtras

/**
 * Framed AnyRotate brand mark with a subtle border and padding so the logo reads crisply
 * against both deep dark charcoal and light surfaces.
 */
@Composable
fun AnyRotateLogo(
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val semantic = AnyRotateThemeExtras.colors
    Surface(
        color = Color.Black,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, semantic.divider),
        modifier = modifier.size(size),
    ) {
        Image(
            painter = painterResource(id = R.drawable.anyrotate_logo_clean),
            contentDescription = stringResource(R.string.cd_app_icon),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(3.dp)
                .clip(RoundedCornerShape(9.dp)),
        )
    }
}

@Composable
fun StatusDot(
    color: Color,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * Consistent 32dp rounded icon badge used across Status and Settings rows so every label
 * shares one razor-straight left alignment spine (16dp padding + 32dp badge + 12dp gap = 60dp).
 */
@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color,
    backgroundColor: Color = tint.copy(alpha = 0.14f),
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(9.dp))
            .background(backgroundColor),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.9.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
    )
}

/**
 * Horizontal divider aligned precisely with StatusRow text after IconBadge (16 + 32 + 12 = 60dp).
 */
@Composable
fun AlignedDivider(modifier: Modifier = Modifier) {
    val semantic = AnyRotateThemeExtras.colors
    HorizontalDividerInset(color = semantic.divider, modifier = modifier)
}

@Composable
private fun HorizontalDividerInset(
    color: Color,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.HorizontalDivider(
        color = color,
        thickness = 1.dp,
        modifier = modifier.padding(start = 60.dp, end = 16.dp),
    )
}

@Composable
fun StatusRow(
    title: String,
    value: String,
    icon: ImageVector? = null,
    subtitle: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconBackground: Color? = null,
    valueColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    valueWeight: FontWeight = FontWeight.Medium,
    showChevron: Boolean = false,
    allowMultiLineSubtitle: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val semantic = AnyRotateThemeExtras.colors
    val rowModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    } else {
        modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    }

    Row(
        verticalAlignment = if (allowMultiLineSubtitle) Alignment.Top else Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = rowModifier,
    ) {
        if (icon != null) {
            val resolvedBg = iconBackground ?: if (iconTint == MaterialTheme.colorScheme.onSurfaceVariant || iconTint == semantic.inactiveGrey) {
                semantic.surfaceElevated
            } else {
                iconTint.copy(alpha = 0.14f)
            }
            IconBadge(
                icon = icon,
                tint = iconTint,
                backgroundColor = resolvedBg,
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (allowMultiLineSubtitle) Int.MAX_VALUE else 2,
                    overflow = if (allowMultiLineSubtitle) TextOverflow.Clip else TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        } else if (value.isNotEmpty() || showChevron) {
            Spacer(modifier = Modifier.width(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value.isNotEmpty()) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodySmall,
                        color = valueColor,
                        fontWeight = valueWeight,
                        maxLines = 1,
                    )
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
