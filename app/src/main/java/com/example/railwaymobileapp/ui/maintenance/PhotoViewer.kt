package com.example.railwaymobileapp.ui.maintenance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.railwaymobileapp.data.model.maintenance.AttachmentDto

/**
 * Полоса миниатюр. Загружает вложения через переданный suspend-загрузчик,
 * кэш — на стороне ViewModel, повторных запросов при рекомпозиции не будет.
 */
@Composable
fun AttachmentThumbnails(
    entityType: String,
    entityId: Int,
    photoCount: Int,
    loadAttachments: suspend (String, Int) -> List<AttachmentDto>,
    modifier: Modifier = Modifier
) {
    if (photoCount <= 0) return

    val attachments by produceState(
        initialValue = emptyList<AttachmentDto>(),
        entityType, entityId
    ) {
        value = loadAttachments(entityType, entityId)
    }

    var viewerIndex by remember { mutableStateOf<Int?>(null) }

    if (attachments.isEmpty()) {
        // Пока грузится — показываем скелетон-плейсхолдеры
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(minOf(photoCount, 3)) {
                Box(
                    Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
        return
    }

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(attachments, key = { it.id }) { att ->
            AsyncImage(
                model = att.fullUrl,
                contentDescription = att.originalName,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        viewerIndex = attachments.indexOf(att)
                    },
                contentScale = ContentScale.Crop
            )
        }
    }

    viewerIndex?.let { idx ->
        PhotoViewerDialog(
            attachments = attachments,
            initialIndex = idx,
            onDismiss = { viewerIndex = null }
        )
    }
}

@Composable
fun PhotoViewerDialog(
    attachments: List<AttachmentDto>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val pagerState = rememberPagerState(initialPage = initialIndex) {
            attachments.size
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = attachments[page].fullUrl,
                    contentDescription = attachments[page].originalName,
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Счётчик "1 / N"
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${attachments.size}",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            // Кнопка закрытия
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
            }
        }
    }
}