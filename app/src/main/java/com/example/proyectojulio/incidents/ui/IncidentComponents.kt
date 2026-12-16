package com.example.proyectojulio.incidents.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectojulio.R
import com.example.proyectojulio.core.theme.SeverityCriticalColor
import com.example.proyectojulio.core.theme.SeverityHighColor
import com.example.proyectojulio.core.theme.SeverityLowColor
import com.example.proyectojulio.core.theme.SeverityMediumColor
import com.example.proyectojulio.core.theme.StatusInProgressColor
import com.example.proyectojulio.core.theme.StatusReportedColor
import com.example.proyectojulio.core.theme.StatusResolvedColor
import com.example.proyectojulio.incidents.entities.Incident
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.entities.IncidentStatus

@StringRes
fun IncidentCategory.labelRes(): Int = when (this) {
    IncidentCategory.POTHOLE -> R.string.cat_pothole
    IncidentCategory.WATER_LEAK -> R.string.cat_water_leak
    IncidentCategory.STREET_LIGHT -> R.string.cat_street_light
    IncidentCategory.WASTE -> R.string.cat_waste
    IncidentCategory.FALLEN_TREE -> R.string.cat_fallen_tree
    IncidentCategory.TRAFFIC_SIGNAL -> R.string.cat_traffic_signal
}

fun IncidentCategory.icon(): ImageVector = when (this) {
    IncidentCategory.POTHOLE -> Icons.Rounded.Construction
    IncidentCategory.WATER_LEAK -> Icons.Rounded.WaterDrop
    IncidentCategory.STREET_LIGHT -> Icons.Rounded.Lightbulb
    IncidentCategory.WASTE -> Icons.Rounded.DeleteOutline
    IncidentCategory.FALLEN_TREE -> Icons.Rounded.Park
    IncidentCategory.TRAFFIC_SIGNAL -> Icons.Rounded.Traffic
}

@StringRes
fun IncidentStatus.labelRes(): Int = when (this) {
    IncidentStatus.REPORTED -> R.string.status_reported
    IncidentStatus.IN_PROGRESS -> R.string.status_in_progress
    IncidentStatus.RESOLVED -> R.string.status_resolved
}

fun IncidentStatus.badgeColor(): Color = when (this) {
    IncidentStatus.REPORTED -> StatusReportedColor
    IncidentStatus.IN_PROGRESS -> StatusInProgressColor
    IncidentStatus.RESOLVED -> StatusResolvedColor
}

@StringRes
fun IncidentSeverity.labelRes(): Int = when (this) {
    IncidentSeverity.LOW -> R.string.sev_low
    IncidentSeverity.MEDIUM -> R.string.sev_medium
    IncidentSeverity.HIGH -> R.string.sev_high
    IncidentSeverity.CRITICAL -> R.string.sev_critical
}

fun IncidentSeverity.badgeColor(): Color = when (this) {
    IncidentSeverity.LOW -> SeverityLowColor
    IncidentSeverity.MEDIUM -> SeverityMediumColor
    IncidentSeverity.HIGH -> SeverityHighColor
    IncidentSeverity.CRITICAL -> SeverityCriticalColor
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun IncidentCard(
    incident: Incident,
    onClick: () -> Unit,
    onUpvote: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = incident.category.icon(),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(incident.category.labelRes()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (incident.pendingSync) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = stringResource(R.string.pending_sync_item),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    StatusPill(
                        text = stringResource(incident.status.labelRes()),
                        color = incident.status.badgeColor()
                    )
                }
            }

            Text(
                text = incident.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = incident.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = incident.address,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = stringResource(incident.severity.labelRes()),
                        color = incident.severity.badgeColor()
                    )
                    FilledTonalButton(
                        onClick = onUpvote,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = " ${stringResource(R.string.upvotes_label, incident.upvotes)}",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
