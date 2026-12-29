package com.ifochka.m14n.ui.chart.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ifochka.m14n.ui.theme.LocalDesignColors

@Composable
fun RankChangeIndicator(
    badge: PositionBadge,
    modifier: Modifier = Modifier,
) {
    when (badge) {
        is PositionBadge.New -> {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.small,
                modifier = modifier,
            ) {
                Text(
                    text = "NEW",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
        }
        is PositionBadge.Up -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Up",
                    tint = LocalDesignColors.current.rankUp,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = badge.change.toString(),
                    fontSize = 12.sp,
                    color = LocalDesignColors.current.rankUp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        is PositionBadge.Down -> {
            Row(
                modifier = modifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDownward,
                    contentDescription = "Down",
                    tint = LocalDesignColors.current.rankDown,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = badge.change.toString(),
                    fontSize = 12.sp,
                    color = LocalDesignColors.current.rankDown,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        is PositionBadge.Same -> {
            Text(
                text = "—",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = modifier,
            )
        }
        is PositionBadge.None -> Unit
    }
}
