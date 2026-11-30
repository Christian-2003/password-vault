package de.christian2003.core.common.infrastructure.web.ico.dto


/**
 * DTO models a single entry in an ICO file.
 *
 * @param width     Width of the ICO entry (e.g. 64px).
 * @param height    Height of the ICO entry (e.g. 64px)
 * @param offset    Offset of the ICO entry inside the ICO bytes.
 * @param size      Length (in bytes) of the ICO entry.
 */
internal data class IcoEntryDto(
    val width: Int,
    val height: Int,
    val offset: Int,
    val size: Int
)
