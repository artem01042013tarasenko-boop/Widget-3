package com.artem.liquidschedule.ocr

import android.content.Context
import android.net.Uri
import com.artem.liquidschedule.model.LessonItem
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object ScheduleOcrParser {
    suspend fun recognizeFromUri(
        context: Context,
        uri: Uri
    ): Map<Int, List<LessonItem>> {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val visionText = suspendCancellableCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result)
                }
                .addOnFailureListener { err ->
                    if (cont.isActive) cont.cancel(err)
                }
        }
        val parsed = visionText.text
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapIndexedNotNull { idx, raw ->
                val cleaned = raw.replace(Regex("^\\d+[.)\\-:\\s]+"), "").trim()
                if (cleaned.length < 2) {
                    null
                } else {
                    val slot = Regex("^(\\d{1,2})[.)\\-:\\s]")
                        .find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: (idx + 1)
                    LessonItem(number = slot, subject = cleaned)
                }
            }
        return if (parsed.isEmpty()) emptyMap() else (1..5).associateWith { parsed }
    }
}
