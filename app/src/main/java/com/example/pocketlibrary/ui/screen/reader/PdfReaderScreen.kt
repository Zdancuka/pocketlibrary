package com.example.pocketlibrary.ui.screen.reader

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.BookTextStorage
import com.example.pocketlibrary.data.local.PdfPageRenderer
import com.example.pocketlibrary.data.local.entity.BookEntity
import com.example.pocketlibrary.ui.theme.Dimens
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val MAX_ZOOM_LIMIT = 4f
private const val DOUBLE_TAP_ZOOM = 2f
@Composable
fun PdfReaderScreen(
    book: BookEntity,
    onBack: ()-> Unit
){
    val context = LocalContext.current
    val fileName = book.contentFileName

    var renderer by remember (fileName){ mutableStateOf<PdfPageRenderer?>(null) }
    var failed by remember (fileName){ mutableStateOf(false) }

    LaunchedEffect (fileName) {
        if (fileName == null) {
            failed = true
            return@LaunchedEffect
        }
        val opened = withContext(Dispatchers.IO) {
            runCatching { PdfPageRenderer(BookTextStorage.getFile(context, fileName)) }.getOrNull()
        }
        when {
            opened == null -> failed = true
            !isActive -> opened.close()
            else -> renderer = opened
        }
    }

        DisposableEffect (key1 = fileName) {
            onDispose { renderer?.close() }
        }

//        val density = LocalDensity.current
//        val screenWithDp = LocalConfiguration.current.screenWidthDp
//        val widthPx = remember (screenWithDp, density){
//            with(density){ screenWithDp.dp.roundToPx()}.coerceAtMost(1600)
//        }

        val listState = rememberLazyListState()
        val current = renderer

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SpaceMedium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow. Ellipsis,
                    modifier = Modifier
                        .padding(start = Dimens.SpaceSmall)
                        .weight(1f)
                )
                if (current != null){
                    Text(
                        text = stringResource(
                            R.string.pdf_page_counter,
                            listState.firstVisibleItemIndex +1,
                            current.pageCount
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = Dimens.SpaceSmall)
                    )
                }
            }

            when{
                failed-> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ){
                    Text(
                        text = stringResource(R.string.could_not_open_pdf),
                        modifier = Modifier.padding(Dimens.SpaceLarge)
                    )
                }

                current == null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ){
                    CircularProgressIndicator()
                }

                else -> ZoomablePdf(renderer = current , listState = listState)
            }
        }
}


@Composable
private fun ZoomablePdf(
    renderer : PdfPageRenderer ,
    listState : LazyListState
) {
    val density = LocalDensity.current

    var zoom by remember { mutableFloatStateOf(1f) }         // применённый масштаб
    var pinchFactor by remember { mutableFloatStateOf(1f) }  // временный, пока идёт щипок
    var lastZoom by remember { mutableFloatStateOf(1f) }
    val hScroll = rememberScrollState()

    BoxWithConstraints (
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clipToBounds()
    ) {
        val viewportPx = constraints.maxWidth
        val maxZoom = (renderer.maxSharpWidthPx.toFloat() / viewportPx).coerceIn(1f , MAX_ZOOM_LIMIT)
        val pageWidthPx = (viewportPx * zoom).roundToInt()
        val pageWidthDp = with(density) { pageWidthPx.toDp() }

        // После смены масштаба сохраняем место, на котором был читатель.
        LaunchedEffect(zoom) {
            val ratio = zoom / lastZoom
            lastZoom = zoom
            if (ratio != 1f) {
                withFrameNanos { }   // ждём перерасчёта размеров
                hScroll.scrollTo(((hScroll.value + viewportPx / 2f) * ratio - viewportPx / 2f).roundToInt())
                listState.scrollToItem(
                    listState.firstVisibleItemIndex ,
                    (listState.firstVisibleItemScrollOffset * ratio).roundToInt()
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(maxZoom) {
                    detectTapGestures(onDoubleTap = {
                        zoom = if (zoom > 1.05f) 1f else DOUBLE_TAP_ZOOM.coerceAtMost(maxZoom)
                    })
                }
                .pinchZoom(
                    key = maxZoom ,
                    onPinch = { factor -> pinchFactor = factor.coerceIn(1f / zoom , maxZoom / zoom) } ,
                    onPinchEnd = {
                        zoom = (zoom * pinchFactor).coerceIn(1f , maxZoom)
                        pinchFactor = 1f
                    }
                )
                .graphicsLayer {
                    scaleX = pinchFactor
                    scaleY = pinchFactor
                }
                .horizontalScroll(hScroll)
        ) {
            LazyColumn(
                state = listState ,
                modifier = Modifier
                    .width(pageWidthDp)
                    .fillMaxHeight() ,
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
            ) {
                items(renderer.pageCount) { index ->
                    PdfPade(renderer = renderer , index = index , widthPx = pageWidthPx)
                }
            }
        }
    }
}

/**
 * Реагирует только на два и более пальца и «съедает» их касания,
 * поэтому прокрутка одним пальцем остаётся у LazyColumn и horizontalScroll.
 */
private fun Modifier.pinchZoom(
    key : Any? ,
    onPinch : (factor : Float) -> Unit ,
    onPinchEnd : () -> Unit
) : Modifier = pointerInput(key) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false , pass = PointerEventPass.Initial)
        var factor = 1f
        var pinching = false
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.count { it.pressed } >= 2) {
                pinching = true
                factor *= event.calculateZoom()
                onPinch(factor)
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
        if (pinching) onPinchEnd()
    }
}

@Composable
private fun PdfPade(
    renderer: PdfPageRenderer,
    index: Int,
    widthPx: Int
){
    var bitmap by remember (renderer, index){mutableStateOf<Bitmap?>(null)  }

    LaunchedEffect (renderer, index, widthPx) {
        val result = try{
            renderer.renderPage(index, widthPx)
        } catch (e: CancellationException){
            throw e
        } catch (e: Exception){
            null
        }
        if (result != null) bitmap = result
    }

    val rendered = bitmap
    if (rendered != null){
        Image(
            bitmap = rendered.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f / 1.414f)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

    }
}