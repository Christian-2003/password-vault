package de.christian2003.core.common.infrastructure.web.ico

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import de.christian2003.core.common.infrastructure.web.ico.dto.DibInfoDto
import de.christian2003.core.common.infrastructure.web.ico.dto.IcoEntryDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import kotlin.math.abs


/**
 * Converter to convert ICO data to PNG data.
 *
 * Supports:
 *  - PNG-compressed ICO entries
 *  - Uncompressed 8-bit indexed DIB
 *  - Uncompressed 24-bit RGB DIB
 *  - Uncompressed 32-bit RGB DIB
 */
internal class IcoConverter @Inject constructor() {

    companion object {

        /**
         * Header size of the ICO data.
         */
        private const val ICO_HEADER_SIZE = 6

        /**
         * Size of each ICO entry.
         */
        private const val ICO_ENTRY_SIZE = 16

        /**
         * Header size of a DIB / BMP image.
         */
        private const val DIB_HEADER_SIZE = 40

        /**
         * BI_RGB pixel format.
         */
        private const val BI_RGB = 0

        /**
         * Number of bits in each byte.
         */
        private const val BITS_PER_BYTE = 8

    }


    /**
     * Converts the specified ICO bytes to PNG bytes. May return null if the conversion fails.

     *
     * @param icoBytes  Bytes of the ICO to convert.
     * @return          Bytes of the converted PNG or null.
     */
    suspend fun toPng(icoBytes: ByteArray): ByteArray? = withContext(Dispatchers.IO) {
        val entry: IcoEntryDto? = findLargestIcoEntry(icoBytes)
        if (entry == null) {
            return@withContext null
        }

        val imageBytes = icoBytes.copyOfRange(
            entry.offset,
            entry.offset + entry.size
        )

        val bitmap: Bitmap? = decodeIcoImage(imageBytes)
        if (bitmap == null) {
            return@withContext null
        }

        return@withContext bitmapToPng(bitmap)
    }


    /**
     * Finds the largest entry in the ICO file. May return null if no entry can be identified.
     * An ICO file may include multiple images for different resolutions (1x1 to 256x256).
     *
     * @param data  ICO data in which to find the largest entry / image.
     * @return      Entry of the largest image or null.
     */
    private fun findLargestIcoEntry(data: ByteArray): IcoEntryDto? {
        if (data.size < ICO_HEADER_SIZE) {
            return null
        }

        val buffer: ByteBuffer = littleEndianBuffer(data)

        // Validate ICO header
        if (buffer.getShort(0).toInt() != 0) {
            return null
        }
        if (buffer.getShort(2).toInt() != 1) {
            return null
        }

        val entryCount: Int = buffer.getShort(4).toInt() and 0xFFFF

        if (entryCount == 0) {
            return null
        }

        var largestEntry: IcoEntryDto? = null
        var largestArea = -1

        for (index: Int in 0 until entryCount) {
            val position = ICO_HEADER_SIZE + index * ICO_ENTRY_SIZE

            if (position + ICO_ENTRY_SIZE > data.size) {
                return null
            }

            val widthByte: Int = data[position].toInt() and 0xFF
            val heightByte: Int = data[position + 1].toInt() and 0xFF

            val width = if (widthByte == 0) { 256 } else { widthByte }
            val height = if (heightByte == 0) { 256 } else { heightByte }

            val size: Int = buffer.getInt(position + 8)
            val offset: Int = buffer.getInt(position + 12)

            if (size <= 0 || offset < 0 || (offset.toLong() + size > data.size)) {
                continue
            }

            val area: Int = width * height

            if (area > largestArea) {
                largestArea = area
                largestEntry = IcoEntryDto(
                    width = width,
                    height = height,
                    offset = offset,
                    size = size
                )
            }
        }

        return largestEntry
    }


    /**
     * Decodes the provided ICO data to a bitmap. Returns null if data cannot be decoded.
     *
     * @param data  ICO data to decode.
     * @return      Decoded bitmap or null.
     */
    private fun decodeIcoImage(data: ByteArray): Bitmap? {
        val bimap: Bitmap? = if (isPng(data)) {
            //Decode PNG:
            BitmapFactory.decodeByteArray(data, 0, data.size)
        } else {
            //Decode DIB / BMP:
            decodeIcoDib(data)
        }
        return bimap
    }


    /**
     * Checks whether the provided ICO data is a PNG.
     *
     * @param data  ICO data to check.
     * @return      Whether the provided ICO data is a PNG.
     */
    private fun isPng(data: ByteArray): Boolean {
        val signature: ByteArray = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        return (data.size >= signature.size) && (signature.indices.all { data[it] == signature[it] })
    }


    /**
     * Decodes the provided DIB / BMP data from an ICO file to a bitmap. Returns null if the data
     * cannot be decoded.
     *
     * @param data  DIB / BMP data from an ICO file.
     * @return      Converted bitmap or null.
     */
    private fun decodeIcoDib(data: ByteArray): Bitmap? {
        val info: DibInfoDto? = parseDibInfo(data)
        if (info == null) {
            return null
        }

        val palette: IntArray? = readColorPalette(data, info)
        if (palette == null) {
            return null
        }

        val pixels: IntArray? = decodeXorBitmap(data, info, palette)
        if (pixels == null) {
            return null
        }

        applyTransparencyMask(data, info, pixels)

        val bitmap = Bitmap.createBitmap(
            pixels,
            info.width,
            info.height,
            Bitmap.Config.ARGB_8888
        )
        return bitmap
    }


    /**
     * Parses the provided bitmap data and generates DIB / BMP information. Returns null if the
     * data cannot be parsed.
     *
     * @param data  Bitmap data to parse.
     * @return      Parsed DIB / BMP information or null.
     */
    private fun parseDibInfo(data: ByteArray): DibInfoDto? {
        if (data.size < DIB_HEADER_SIZE) {
            return null
        }

        val buffer: ByteBuffer = littleEndianBuffer(data)

        val headerSize: Int = buffer.getInt(0)
        if (headerSize != DIB_HEADER_SIZE) {
            return null
        }

        //Get specs of DIB / BMP:
        val width: Int = buffer.getInt(4)
        val combinedHeight: Int = buffer.getInt(8)

        val planes: Int = buffer.getShort(12).toInt() and 0xFFFF
        val bitCount: Int = buffer.getShort(14).toInt() and 0xFFFF
        val compression: Int = buffer.getInt(16)
        val colorsUsed: Int = buffer.getInt(32)

        if (width <= 0 || combinedHeight == 0) {
            return null
        }
        if (planes != 1 || compression != BI_RGB) {
            return null
        }

        if (bitCount !in listOf(4, 8, 24, 32)) {
            return null
        }

        val height: Int = abs(combinedHeight) / 2

        if (height <= 0) {
            return null
        }

        val topDown: Boolean = combinedHeight < 0

        val paletteSize = when (bitCount) {
            4 -> {
                if (colorsUsed == 0) { 16 } else { colorsUsed }
            }
            8 -> {
                if (colorsUsed == 0) { 256 } else { colorsUsed }
            }
            else -> 0
        }

        if (paletteSize < 0 || paletteSize > 256) {
            return null
        }

        //XOR bitmap (Rows are aligned to 32-bit boundaries):
        val xorStride: Int = calculateStride(width * bitCount)
        val xorSize: Long = xorStride.toLong() * height

        val paletteBytes: Int = paletteSize * 4
        val xorOffset: Int = headerSize + paletteBytes

        val andStride: Int = calculateStride(width, 32)
        val andOffset: Long = xorOffset.toLong() + xorSize

        if (andOffset > data.size || (andOffset + andStride.toLong() * height) > data.size) {
            return null
        }

        //Generate result:
        val dibInfo = DibInfoDto(
            width = width,
            height = height,
            bitCount = bitCount,
            topDown = topDown,
            paletteSize = paletteSize,
            xorOffset = xorOffset,
            xorStride = xorStride,
            andOffset = andOffset.toInt(),
            andStride = andStride
        )
        return dibInfo
    }


    /**
     * Calculates the stride for the specified bits.
     *
     * @param bits      Bits.
     * @param alignment Alignment.
     * @return          Stride.
     */
    private fun calculateStride(bits: Int, alignment: Int = 32): Int {
        return ((bits + alignment - 1) / alignment) * (alignment / BITS_PER_BYTE)
    }


    /**
     * Reads the color palette from the specified bitmap.
     *
     * @param data  Bitmap from which to read the color palette.
     * @param info  Info about the bitmap.
     * @return      Color palette read from the bitmap data.
     */
    private fun readColorPalette(data: ByteArray, info: DibInfoDto): IntArray? {
        if (info.paletteSize == 0) {
            return IntArray(0)
        }

        val palette = IntArray(info.paletteSize)

        for (index: Int in palette.indices) {
            val position = DIB_HEADER_SIZE + index * 4

            if (position + 4 > data.size) {
                return null
            }

            val blue: Int = data[position].toInt() and 0xFF
            val green: Int = data[position + 1].toInt() and 0xFF
            val red: Int = data[position + 2].toInt() and 0xFF

            palette[index] = Color.rgb(red, green, blue)
        }

        return palette
    }


    /**
     * Decodes the specified bitmap. Returns null if the bitmap cannot be decoded.
     *
     * @param data      Bitmap data to decode.
     * @param info      Info about the bitmap.
     * @param palette   Palette.
     * @return          Decoded bitmap or null.
     */
    private fun decodeXorBitmap(data: ByteArray, info: DibInfoDto, palette: IntArray): IntArray? {
        val pixels = IntArray(info.width * info.height)

        val bytesPerPixel: Int = info.bitCount / BITS_PER_BYTE

        for (y: Int in 0 until info.height) {
            val sourceY = if (info.topDown) {
                y
            } else {
                info.height - 1 - y
            }

            for (x: Int in 0 until info.width) {
                val position = info.xorOffset + (sourceY * info.xorStride) + (x * bytesPerPixel)

                val color = when (info.bitCount) {
                    4 -> {
                        val packedIndex: Int = data[position + x / 2].toInt() and 0xFF
                        val paletteIndex: Int = if (x % 2 == 0) {
                            packedIndex shr 4
                        } else {
                            packedIndex and 0x0F
                        }
                        palette.getOrNull(paletteIndex) ?: return null
                    }

                    8 -> {
                        val paletteIndex = data[position].toInt() and 0xFF
                        palette.getOrNull(paletteIndex) ?: return null
                    }

                    24, 32 -> {
                        val blue = data[position].toInt() and 0xFF
                        val green = data[position + 1].toInt() and 0xFF
                        val red = data[position + 2].toInt() and 0xFF

                        val alpha = if (info.bitCount == 32) {
                            data[position + 3].toInt() and 0xFF
                        } else {
                            255
                        }

                        Color.argb(alpha, red, green, blue)
                    }

                    else -> return null
                }

                pixels[y * info.width + x] = color
            }
        }

        return pixels
    }


    /**
     * Applies the transparency mask to the specified DIB / BMP image.
     *
     * @param data      Mask to apply.
     * @param info      Info about the image.
     * @param pixels    Pixels to which to apply the mask.
     */
    private fun applyTransparencyMask(data: ByteArray, info: DibInfoDto, pixels: IntArray) {
        //Determine whether the XOR bitmap already contains alpha:
        val hasAlpha: Boolean = (info.bitCount == 32) && pixels.any { Color.alpha(it) != 0 }

        for (y: Int in 0 until info.height) {
            val sourceY: Int = info.height - 1 - y

            for (x: Int in 0 until info.width) {
                val maskPosition: Int = info.andOffset + (sourceY * info.andStride) + (x / 8)

                val maskByte: Int = data[maskPosition].toInt() and 0xFF
                val isTransparent: Boolean = (maskByte and (0x80 shr (x % 8))) != 0

                val index: Int = (y * info.width) + x

                if (isTransparent) {
                    pixels[index] = Color.TRANSPARENT
                }
                else if (info.bitCount == 32 && !hasAlpha) {
                    pixels[index] = pixels[index] or -0x1000000
                }
            }
        }
    }


    /**
     * Encodes the specified bitmap as PNG.
     *
     * @param bitmap    Bitmap to encode as PNG.
     * @return          Bytes of the encoded PNG.
     */
    private fun bitmapToPng(bitmap: Bitmap): ByteArray {
        val format = Bitmap.CompressFormat.PNG
        val quality = 100

        val pngBytes: ByteArray = try {
            ByteArrayOutputStream().use { outputStream ->
                bitmap.compress(format, quality, outputStream)
                outputStream.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }

        return pngBytes
    }


    /**
     * Buffers the specified byte array in a buffer with Little Endian order.
     *
     * @param data  Byte array to buffer with LE.
     * @return      Buffer for the provided bytes.
     */
    private fun littleEndianBuffer(data: ByteArray): ByteBuffer {
        return ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    }

}
