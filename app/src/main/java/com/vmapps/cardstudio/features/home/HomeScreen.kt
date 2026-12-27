package com.vmapps.cardstudio.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.common.DateFormatUtils
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.StarterTemplates
import com.vmapps.cardstudio.core.design.VmCheckboxRow
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmConfirmDialog
import com.vmapps.cardstudio.core.design.VmDialog
import com.vmapps.cardstudio.core.design.VmEmptyState
import com.vmapps.cardstudio.core.design.VmFab
import com.vmapps.cardstudio.core.design.VmIconButton
import com.vmapps.cardstudio.core.design.VmListRow
import com.vmapps.cardstudio.core.design.VmScreenScaffold
import com.vmapps.cardstudio.core.design.VmSearchField
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSectionTitle
import com.vmapps.cardstudio.core.design.VmStatusBanner
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.engine.UnitConverter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    projects: List<CardProject>,
    activeProjectId: String?,
    authorityConfirmed: Boolean,
    onConfirmAuthority: () -> Unit,
    onCreateProject: (String) -> Unit,
    onCreateFromStarter: (StarterTemplates.StarterKind) -> Unit,
    onOpenProject: (CardProject) -> Unit,
    onDuplicateProject: (CardProject) -> Unit,
    onDeleteProject: (CardProject) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewDialog by remember { mutableStateOf(false) }
    var newProjectName by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<CardProject?>(null) }
    var authorityChecked by remember { mutableStateOf(false) }

    val filtered = remember(projects, searchQuery) {
        if (searchQuery.isBlank()) {
            projects
        } else {
            val q = searchQuery.trim().lowercase()
            projects.filter {
                it.name.lowercase().contains(q) || it.setup.preset.name.lowercase().contains(q)
            }
        }
    }

    VmScreenScaffold(
        title = stringResource(R.string.home_title),
        subtitle = stringResource(R.string.app_tagline),
        floatingActionButton = {
            VmFab(
                icon = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.action_new_project),
                onClick = {
                    newProjectName = ""
                    showNewDialog = true
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = VmTokens.Space.lg,
                end = VmTokens.Space.lg,
                top = VmTokens.Space.sm,
                bottom = VmTokens.Space.xxl + VmTokens.Size.iconBadge
            ),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.cardGap)
        ) {
            item {
                StatsStrip(projectCount = projects.size)
            }

            item {
                VmSectionTitle(title = stringResource(R.string.home_starters_title))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                ) {
                    val starterLabels = listOf(
                        StarterTemplates.StarterKind.SCHOOL_ID to R.string.starter_school_id,
                        StarterTemplates.StarterKind.EMPLOYEE_ID to R.string.starter_employee_id,
                        StarterTemplates.StarterKind.CERTIFICATE to R.string.starter_certificate,
                        StarterTemplates.StarterKind.MARKSHEET to R.string.starter_marksheet,
                        StarterTemplates.StarterKind.VISITOR_PASS to R.string.starter_visitor_pass
                    )
                    starterLabels.forEach { (kind, resId) ->
                        VmChip(
                            label = stringResource(resId),
                            selected = false,
                            isUtility = true,
                            onClick = { onCreateFromStarter(kind) },
                            dense = true
                        )
                    }
                }
            }

            if (projects.isNotEmpty()) {
                item {
                    VmSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(R.string.home_search_hint)
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    VmEmptyState(
                        icon = Icons.Outlined.FolderOpen,
                        title = stringResource(R.string.home_empty_title),
                        subtitle = stringResource(R.string.home_empty_subtitle),
                        actionLabel = stringResource(R.string.action_new_project),
                        onAction = {
                            newProjectName = ""
                            showNewDialog = true
                        }
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    VmEmptyState(
                        icon = Icons.Outlined.Badge,
                        title = stringResource(R.string.home_no_match),
                        subtitle = stringResource(R.string.home_search_hint)
                    )
                }
            } else {
                item {
                    VmSectionTitle(title = stringResource(R.string.home_section_recent))
                }
                item {
                    VmSectionCard {
                        filtered.forEachIndexed { index, project ->
                            val isActive = project.id == activeProjectId
                            val sideLabel = if (project.setup.doubleSided) {
                                stringResource(R.string.home_side_double)
                            } else {
                                stringResource(R.string.home_side_single)
                            }
                            val sizeLine = stringResource(
                                R.string.home_project_summary,
                                UnitConverter.formatMm(project.setup.widthMm),
                                UnitConverter.formatMm(project.setup.heightMm),
                                sideLabel
                            )
                            val dateStr = DateFormatUtils.formatDateIndian(project.updatedAtEpochMs)
                            VmListRow(
                                icon = Icons.Outlined.Badge,
                                title = project.name,
                                subtitle = "$sizeLine · $dateStr",
                                isAccent = isActive,
                                showDividerAfter = index < filtered.lastIndex,
                                onClick = { onOpenProject(project) },
                                trailing = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        VmIconButton(
                                            icon = Icons.Outlined.ContentCopy,
                                            contentDescription = stringResource(R.string.action_duplicate),
                                            onClick = { onDuplicateProject(project) }
                                        )
                                        VmIconButton(
                                            icon = Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_delete),
                                            tint = MaterialTheme.colorScheme.error,
                                            onClick = { pendingDelete = project }
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewDialog) {
        val defaultName = stringResource(R.string.home_new_default_name)
        val candidateName = newProjectName.trim().ifEmpty { defaultName }
        val isDuplicateName = projects.any { it.name.trim().equals(candidateName, ignoreCase = true) }
        VmDialog(
            title = stringResource(R.string.home_new_dialog_title),
            onDismissRequest = { showNewDialog = false },
            dismissText = stringResource(R.string.action_cancel),
            confirmText = stringResource(R.string.action_create),
            confirmEnabled = !isDuplicateName,
            onConfirm = {
                if (!isDuplicateName) {
                    showNewDialog = false
                    onCreateProject(candidateName)
                }
            }
        ) {
            Text(
                text = stringResource(R.string.home_new_name_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VmCompactField(
                value = newProjectName,
                onValueChange = { newProjectName = it },
                placeholder = stringResource(R.string.home_new_name_hint),
                isError = isDuplicateName
            )
            if (isDuplicateName) {
                Text(
                    text = stringResource(R.string.project_name_duplicate),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    pendingDelete?.let { project ->
        VmConfirmDialog(
            title = stringResource(R.string.home_delete_title),
            message = stringResource(R.string.home_delete_message, project.name),
            confirmText = stringResource(R.string.action_delete),
            dismissText = stringResource(R.string.action_cancel),
            onConfirm = {
                pendingDelete = null
                onDeleteProject(project)
            },
            onDismiss = { pendingDelete = null },
            isDanger = true
        )
    }

    if (!authorityConfirmed) {
        VmDialog(
            title = stringResource(R.string.authority_title),
            onDismissRequest = {},
            dismissText = stringResource(R.string.action_close),
            confirmText = stringResource(R.string.authority_accept),
            confirmEnabled = authorityChecked,
            onConfirm = onConfirmAuthority
        ) {
            VmStatusBanner(
                icon = Icons.Outlined.Policy,
                message = stringResource(R.string.authority_body),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(VmTokens.Space.xs))
            VmCheckboxRow(
                checked = authorityChecked,
                onCheckedChange = { authorityChecked = it },
                label = stringResource(R.string.authority_checkbox)
            )
        }
    }
}

@Composable
private fun StatsStrip(projectCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
    ) {
        StatCard(
            value = projectCount.toString(),
            label = stringResource(R.string.home_stat_projects),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            value = UnitConverter.DEFAULT_PRINT_DPI.toString(),
            label = stringResource(R.string.home_stat_default_dpi),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            value = stringResource(R.string.home_stat_offline),
            label = stringResource(R.string.home_stat_storage),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    VmSectionCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
