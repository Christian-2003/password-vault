package de.christian2003.core.common.infrastructure.web.ico.dto


/**
 * DTO contains information about DIB / BMP data.
 *
 * @param width         Width of the image.
 * @param height        Height of the image.
 * @param bitCount      Number of bits.
 * @param topDown       Whether the image is top-down.
 * @param paletteSize   Size of the image color palette.
 * @param xorOffset     XOR offset.
 * @param xorStride     XOR stride.
 * @param andOffset     AND offset.
 * @param andStride     AND stride.
 */
internal data class DibInfoDto(
    val width: Int,
    val height: Int,
    val bitCount: Int,
    val topDown: Boolean,
    val paletteSize: Int,
    val xorOffset: Int,
    val xorStride: Int,
    val andOffset: Int,
    val andStride: Int
)
