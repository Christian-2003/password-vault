package de.christian2003.feature.diagnostics.presentation.models.dto

import java.io.File
import java.time.LocalDate


/**
 * UI DTO contains information about a single log.
 *
 * @param file  File storing the log.
 * @param name  Name of the log file (e.g. "app_2026-12-06.log").
 * @param size  Size of the file in bytes.
 * @param date  Date at which the log was created.
 */
internal data class LogUiDto(
    val file: File,
    val name: String,
    val size: Long,
    val date: LocalDate
)
