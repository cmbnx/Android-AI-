package com.example.xuexiapp.feature.subject

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xuexiapp.ui.theme.Primary
import com.example.xuexiapp.ui.theme.TextOnPrimary
import com.example.xuexiapp.ui.theme.TextPrimary
import com.example.xuexiapp.ui.theme.TextSecondary

@Composable
fun SubjectSelectionBar(
    currentSubject: Subject,
    currentGrade: Int?,
    currentVersion: TextbookVersion?,
    onSubjectSelected: (Subject) -> Unit,
    onGradeSelected: (Int) -> Unit,
    onVersionSelected: (TextbookVersion) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSubjectMenu by remember { mutableStateOf(false) }
    var showGradeMenu by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }
    val pendingGrade = remember { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SubjectChip(label = currentSubject.displayName, onClick = { showSubjectMenu = true })
        DropdownMenu(expanded = showSubjectMenu, onDismissRequest = { showSubjectMenu = false }) {
            Subject.ordered.forEach { subject ->
                DropdownMenuItem(
                    text = { Text(subject.displayName) },
                    onClick = { onSubjectSelected(subject); showSubjectMenu = false },
                    leadingIcon = { if (subject == currentSubject) Text("✓", color = Primary, fontSize = 14.sp) }
                )
            }
        }
        SubjectChip(label = currentGrade?.let { "${it}年级" } ?: "选择年级", onClick = { showGradeMenu = true })
        DropdownMenu(expanded = showGradeMenu, onDismissRequest = { showGradeMenu = false }) {
            Grade.ordered.forEach { grade ->
                DropdownMenuItem(
                    text = { Text(grade.displayName) },
                    onClick = { pendingGrade.value = grade.level; showGradeMenu = false; showVersionDialog = true },
                    leadingIcon = { if (grade.level == currentGrade) Text("✓", color = Primary, fontSize = 14.sp) }
                )
            }
        }
        if (currentVersion != null) {
            SubjectChip(label = currentVersion.displayName, onClick = { showVersionDialog = true })
        }
    }
    if (showVersionDialog) {
        VersionSelectionDialog(
            onDismiss = { showVersionDialog = false; pendingGrade.value = null },
            onVersionSelected = { version ->
                pendingGrade.value?.let { grade -> onGradeSelected(grade) }
                onVersionSelected(version)
                showVersionDialog = false
                pendingGrade.value = null
            }
        )
    }
}

@Composable
private fun SubjectChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = label, fontSize = 14.sp, color = TextPrimary) },
        trailingIcon = {
            Icon(Icons.Default.ArrowDropDown, contentDescription = "展开选择", tint = TextSecondary, modifier = Modifier.size(18.dp))
        },
        modifier = modifier.height(36.dp)
    )
}

@Composable
private fun VersionSelectionDialog(onDismiss: () -> Unit, onVersionSelected: (TextbookVersion) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "请选择教材版本", fontSize = 20.sp, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextbookVersion.ordered.forEach { version ->
                    Button(
                        onClick = { onVersionSelected(version) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text(text = version.displayName, fontSize = 18.sp, color = TextOnPrimary)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消", color = TextSecondary) } }
    )
}