package tn.rnu.isetr.sahtitn_mobile.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

// Prépare une photo de plat avant l'envoi à l'IA : réduction de taille, bonne orientation, JPEG.
object ImageUtils {

    private const val COTE_MAX = 1280
    private const val QUALITE_JPEG = 85

    fun preparerPourAnalyse(context: Context, uri: Uri): File {
        val resolver = context.contentResolver

        // 1. Dimensions de l'image (sans la charger)
        val bornes = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bornes) }
        if (bornes.outWidth <= 0 || bornes.outHeight <= 0) {
            throw IllegalArgumentException("Image illisible")
        }

        // 2. Chargement réduit
        var echantillon = 1
        while (maxOf(bornes.outWidth, bornes.outHeight) / echantillon > COTE_MAX * 2) {
            echantillon *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = echantillon }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalArgumentException("Image illisible")

        // 3. Orientation EXIF (photos prises en portrait)
        val rotation = resolver.openInputStream(uri)?.use { flux ->
            when (ExifInterface(flux).getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        // 4. Rotation + mise à l'échelle finale
        val plusGrandCote = maxOf(bitmap.width, bitmap.height).toFloat()
        val echelle = if (plusGrandCote > COTE_MAX) COTE_MAX / plusGrandCote else 1f
        if (rotation != 0f || echelle < 1f) {
            val matrice = Matrix().apply {
                postRotate(rotation)
                postScale(echelle, echelle)
            }
            val transforme = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrice, true)
            if (transforme !== bitmap) bitmap.recycle()
            bitmap = transforme
        }

        // 5. Écriture en JPEG dans le cache (supprimé par le système)
        val fichier = File(context.cacheDir, "analyse_plat.jpg")
        FileOutputStream(fichier).use { bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITE_JPEG, it) }
        bitmap.recycle()
        return fichier
    }
}
