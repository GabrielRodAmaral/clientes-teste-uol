package com.amaral.gabriel.testeuol.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.amaral.gabriel.testeuol.R
import com.amaral.gabriel.testeuol.core.config.USER_SERVICE_URL
import java.net.URI

@Composable
fun ResilientAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val candidates = remember(imageUrl) { buildImageUrlCandidates(imageUrl) }
    var candidateIndex by remember(imageUrl) { mutableIntStateOf(0) }

    AsyncImage(
        model = candidates.getOrNull(candidateIndex),
        contentDescription = contentDescription,
        placeholder = painterResource(R.drawable.ic_ghost),
        error = painterResource(R.drawable.ic_ghost),
        fallback = painterResource(R.drawable.ic_ghost),
        contentScale = contentScale,
        modifier = modifier,
        onError = {
            if (candidateIndex < candidates.lastIndex) {
                candidateIndex++
            }
        }
    )
}

internal fun buildImageUrlCandidates(
    imageUrl: String?,
    serviceUrl: String = USER_SERVICE_URL
): List<String> {
    if (imageUrl.isNullOrBlank()) return emptyList()

    val relocatedUrl = relocateImageNextToService(imageUrl, serviceUrl)
        ?: return listOf(imageUrl)
    val candidates = linkedSetOf(relocatedUrl)

    alternativeJpegExtension(relocatedUrl)?.let(candidates::add)

    return candidates.toList()
}

private fun relocateImageNextToService(imageUrl: String, serviceUrl: String): String? =
    runCatching {
        val imageUri = URI(imageUrl)
        val serviceUri = URI(serviceUrl)
        val relativeAssetPath = imageUri.relativeAssetPath() ?: return null

        serviceUri.resolve(".").resolve(relativeAssetPath).toString()
    }.getOrNull()

private fun URI.relativeAssetPath(): String? {
    val segments = path.orEmpty().split('/').filter(String::isNotBlank)

    return when (host?.lowercase()) {
        "github.com" -> {
            val blobIndex = segments.indexOf("blob")
            if (blobIndex < 0 || blobIndex + 2 >= segments.size) null
            else segments.drop(blobIndex + 2).joinToString("/")
        }

        "raw.githubusercontent.com" -> {
            if (segments.size <= 3) null else segments.drop(3).joinToString("/")
        }

        else -> null
    }
}

private fun alternativeJpegExtension(url: String): String? {
    val suffixIndex = url.indexOfAny(charArrayOf('?', '#')).let {
        if (it < 0) url.length else it
    }
    val path = url.substring(0, suffixIndex)
    val suffix = url.substring(suffixIndex)

    return when {
        path.endsWith(".jpg", ignoreCase = true) ->
            path.dropLast(4) + ".jpeg" + suffix

        path.endsWith(".jpeg", ignoreCase = true) ->
            path.dropLast(5) + ".jpg" + suffix

        else -> null
    }
}
