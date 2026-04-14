package com.clashdash.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clashdash.app.data.model.ProxyGroup
import com.clashdash.app.util.delayColor
import com.clashdash.app.util.formatDelay

@Composable
fun ProxiesScreen(
    proxyGroups: List<ProxyGroup>,
    allProxies: Map<String, ProxyGroup>,
    onSelectProxy: (group: String, proxy: String) -> Unit,
    onTestDelay: (name: String) -> Unit,
    delayResults: Map<String, Int>
) {
    var expandedGroup by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(proxyGroups, key = { it.name }) { group ->
            ProxyGroupCard(
                group = group,
                allProxies = allProxies,
                isExpanded = expandedGroup == group.name,
                onToggleExpand = {
                    expandedGroup = if (expandedGroup == group.name) null else group.name
                },
                onSelectProxy = { proxy -> onSelectProxy(group.name, proxy) },
                onTestDelay = onTestDelay,
                delayResults = delayResults
            )
        }
    }
}

@Composable
private fun ProxyGroupCard(
    group: ProxyGroup,
    allProxies: Map<String, ProxyGroup>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSelectProxy: (String) -> Unit,
    onTestDelay: (String) -> Unit,
    delayResults: Map<String, Int>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column {
            // Group header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${group.type} · ${group.now ?: "N/A"} · ${group.all?.size ?: 0} 节点",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Test all delay button
                IconButton(onClick = {
                    group.all?.forEach { onTestDelay(it) }
                }) {
                    Icon(
                        Icons.Default.Speed,
                        contentDescription = "测速",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Proxy nodes
            if (isExpanded && group.all != null) {
                Divider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Grid layout: 2 columns
                    group.all.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { proxyName ->
                                val isSelected = group.now == proxyName
                                val delay = delayResults[proxyName]
                                    ?: allProxies[proxyName]?.history?.lastOrNull()?.delay
                                    ?: 0
                                val bgColor by animateColorAsState(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface,
                                    label = "bg"
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bgColor)
                                        .clickable { onSelectProxy(proxyName) }
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isSelected) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = proxyName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 12.sp
                                            )
                                            if (delay > 0) {
                                                Text(
                                                    text = formatDelay(delay),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(delayColor(delay)),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            // Fill empty space if odd number
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
