package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.domain.BatchTelemetry
import com.example.domain.PdfTemplateType
import com.example.pdf.A4VectorPdfEngine
import com.example.ui.theme.BraunTokens
import com.example.viewmodel.PdfExportUiState

@Composable
fun PdfExportDialog(
    examName: String,
    telemetry: BatchTelemetry,
    exportState: PdfExportUiState,
    onSelectTemplate: (PdfTemplateType) -> Unit,
    onReviewPending: () -> Unit,
    onDismiss: () -> Unit,
    onResetExport: () -> Unit
) {
    val context = LocalContext.current
    var overrideIncompleteWarning by remember(telemetry.pendingPresentCount) {
        mutableStateOf(!telemetry.hasPendingPresentStudents)
    }
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .clip(BraunTokens.Shape)
                .background(BraunTokens.Canvas)
                .border(1.5.dp, BraunTokens.Ink, BraunTokens.Shape)
        ) {
            // Dialog Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BraunTokens.Surface)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BasicText(
                        text = "SINGLE-PAGE A4 VECTOR PDF",
                        style = BraunTokens.MonoLabel.copy(color = BraunTokens.Vermilion)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    BasicText(
                        text = examName,
                        style = BraunTokens.SansTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                BraunIconButton(
                    onClick = onDismiss,
                    contentDescription = stringResource(R.string.cd_close_modal),
                    modifier = Modifier.testTag("close_export_dialog")
                ) {
                    BraunCloseIcon()
                }
            }
            BraunHairlineDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Completeness Warning Banner
                if (telemetry.hasPendingPresentStudents && exportState !is PdfExportUiState.Success) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(BraunTokens.Shape)
                            .background(BraunTokens.AmberFill)
                            .border(BraunTokens.HairlineWidth, BraunTokens.Amber, BraunTokens.Shape)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BraunAlertIcon(tint = BraunTokens.Amber)
                            BasicText(
                                text = "INCOMPLETE GRADING DETECTED",
                                style = BraunTokens.MonoLabel.copy(color = BraunTokens.Amber)
                            )
                        }
                        BasicText(
                            text = "${telemetry.pendingPresentCount} present student(s) still have ungraded rubric slots (${telemetry.inProgressCount} in progress, ${telemetry.notStartedCount} not started).",
                            style = BraunTokens.SansCaption.copy(color = BraunTokens.Ink)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BraunButton(
                                label = "REVIEW PENDING",
                                onClick = onReviewPending,
                                style = BraunButtonStyle.SECONDARY,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_review_pending_button")
                            )
                            if (!overrideIncompleteWarning) {
                                BraunButton(
                                    label = "EXPORT ANYWAY",
                                    onClick = { overrideIncompleteWarning = true },
                                    style = BraunButtonStyle.VERMILION,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_anyway_button")
                                )
                            }
                        }
                    }
                }

                androidx.compose.animation.AnimatedContent(
                    targetState = exportState,
                    transitionSpec = {
                        androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) togetherWith
                            androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
                    },
                    contentKey = { it::class },
                    label = "pdfExportStateAnim"
                ) { state ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        when (state) {
                            is PdfExportUiState.Generating -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(BraunTokens.Shape)
                                        .background(BraunTokens.Surface)
                                        .border(BraunTokens.HairlineWidth, BraunTokens.Vermilion, BraunTokens.Shape)
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BasicText(
                                        text = "RENDERING A4 VECTOR DOCUMENT…",
                                        style = BraunTokens.MonoValue.copy(color = BraunTokens.Vermilion)
                                    )
                                }
                            }

                            is PdfExportUiState.Error -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(BraunTokens.Shape)
                                        .background(BraunTokens.AbsentFill)
                                        .border(BraunTokens.HairlineWidth, BraunTokens.Absent, BraunTokens.Shape)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BasicText(
                                        text = "EXPORT ERROR",
                                        style = BraunTokens.MonoLabel.copy(color = BraunTokens.Absent)
                                    )
                                    BasicText(
                                        text = state.message,
                                        style = BraunTokens.SansCaption.copy(color = BraunTokens.Ink)
                                    )
                                    BraunButton(
                                        label = "TRY AGAIN",
                                        onClick = onResetExport,
                                        style = BraunButtonStyle.SECONDARY
                                    )
                                }
                            }

                            is PdfExportUiState.Success -> {
                                val result = state.result
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(BraunTokens.Shape)
                                        .background(BraunTokens.PhosphorFill)
                                        .border(BraunTokens.HairlineWidth, BraunTokens.Phosphor, BraunTokens.Shape)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BasicText(
                                        text = "PDF READY · 1 PAGE (${result.template.orientationTag})",
                                        style = BraunTokens.MonoLabel.copy(color = BraunTokens.Phosphor)
                                    )
                                    BasicText(
                                        text = result.template.title,
                                        style = BraunTokens.SansTitle
                                    )
                                    BasicText(
                                        text = "${result.file.name} (${result.studentCount} students)",
                                        style = BraunTokens.MonoMicro.copy(color = BraunTokens.InkMuted),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    launchFeedback?.let { feedback ->
                                        BasicText(
                                            text = feedback,
                                            style = BraunTokens.SansCaption.copy(color = BraunTokens.Absent)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BraunButton(
                                            label = "OPEN PDF",
                                            onClick = {
                                                launchFeedback = openPdf(context, result.uri)
                                            },
                                            style = BraunButtonStyle.PRIMARY,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("open_pdf_button")
                                        )
                                        BraunButton(
                                            label = "SHARE / PRINT",
                                            onClick = {
                                                launchFeedback = sharePdf(context, result.uri, examName, result.template.title)
                                            },
                                            style = BraunButtonStyle.VERMILION,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("share_pdf_button")
                                        )
                                    }

                                    BraunButton(
                                        label = "EXPORT ANOTHER TEMPLATE",
                                        onClick = {
                                            launchFeedback = null
                                            onResetExport()
                                        },
                                        style = BraunButtonStyle.SECONDARY,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            PdfExportUiState.Idle -> {
                                val canExport = overrideIncompleteWarning || !telemetry.hasPendingPresentStudents
                                BasicText(
                                    text = if (canExport) "SELECT A4 VECTOR TEMPLATE (5 FORMATS)" else "CHOOSE REVIEW PENDING OR EXPORT ANYWAY ABOVE",
                                    style = BraunTokens.MonoLabel
                                )
                                PdfTemplateType.entries.forEach { template ->
                                    val templateEnabled = canExport || template == PdfTemplateType.PENDING_AUDIT_CHECKLIST
                                    TemplateOptionRow(
                                        template = template,
                                        enabled = templateEnabled,
                                        onClick = { onSelectTemplate(template) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateOptionRow(
    template: PdfTemplateType,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val (accent, accentFill) = when (template) {
        PdfTemplateType.FULL_RUBRIC -> BraunTokens.Vermilion to BraunTokens.VermilionFill
        PdfTemplateType.SUMMARY_SUBTOTALS -> BraunTokens.Phosphor to BraunTokens.PhosphorFill
        PdfTemplateType.STUDENTS_AND_MARKS_ONLY -> BraunTokens.Cobalt to BraunTokens.CobaltFill
        PdfTemplateType.RANKED_MERIT_LIST -> BraunTokens.Violet to BraunTokens.VioletFill
        PdfTemplateType.PENDING_AUDIT_CHECKLIST -> BraunTokens.Amber to BraunTokens.AmberFill
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(BraunTokens.Shape)
            .background(if (enabled) BraunTokens.Surface else BraunTokens.WellEmpty.copy(alpha = 0.65f))
            .border(
                width = BraunTokens.HairlineWidth,
                color = if (enabled) accent.copy(alpha = 0.55f) else BraunTokens.Border.copy(alpha = 0.5f),
                shape = BraunTokens.Shape
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(12.dp)
            .testTag("pdf_template_${template.code.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = template.title,
                style = BraunTokens.SansTitle.copy(
                    color = if (enabled) BraunTokens.Ink else BraunTokens.InkMuted
                ),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            BraunStatusPill(
                text = template.orientationTag,
                textColor = if (enabled) accent else BraunTokens.InkMuted,
                backgroundColor = if (enabled) accentFill else BraunTokens.WellEmpty,
                borderColor = if (enabled) accent.copy(alpha = 0.45f) else BraunTokens.Border
            )
        }
        BasicText(
            text = template.description,
            style = BraunTokens.SansCaption.copy(
                color = if (enabled) BraunTokens.InkMuted else BraunTokens.InkMuted.copy(alpha = 0.7f)
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun openPdf(context: Context, uri: android.net.Uri): String? {
    return try {
        val intent = A4VectorPdfEngine.createViewPdfIntent(uri)
        context.startActivity(intent)
        null
    } catch (_: ActivityNotFoundException) {
        "No PDF viewer installed on this device. Use SHARE / PRINT instead."
    } catch (e: Exception) {
        e.message ?: "Unable to open PDF."
    }
}

private fun sharePdf(context: Context, uri: android.net.Uri, examName: String, title: String): String? {
    return try {
        val intent = A4VectorPdfEngine.createSharePdfIntent(uri, examName, title)
        context.startActivity(intent)
        null
    } catch (e: Exception) {
        e.message ?: "Unable to share PDF."
    }
}
