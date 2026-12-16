package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.pocketlibrary.ui.viewmodel.BookFilters
import com.example.pocketlibrary.ui.viewmodel.BookSort
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.example.pocketlibrary.R
import com.example.pocketlibrary.ui.theme.Dimens
import com.example.pocketlibrary.ui.viewmodel.TagCount
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider
import com.example.pocketlibrary.ui.screen.elements.verticalScrollIndicator

private data class MenuPlacement(
    val maxHeightPx : Int,
    val wightPx : Int,
    val leftPx : Int,
    val bottomPx : Int
)

val KEYBOARD_HIDE_TIMEOUT = 1000.milliseconds
private val TAG_LIST_MAX_HEIGHT = 200.dp
private val MENU_MAX_WIDTH = 560.dp
private val WIDE_MENU_MIN_WIDTH = 480.dp

@Composable
fun BookFilterMenu(
    filters : BookFilters,
    availableTags : List<TagCount>,
    onToggleTag : (String) -> Unit,
    onOnlyWithFileChange : (Boolean) -> Unit,
    onSortChange : (BookSort) -> Unit,
    onClear : () -> Unit,
    modifier : Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var placement by remember { mutableStateOf<MenuPlacement?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val imeInsets = WindowInsets.ime
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val navBarInsets = WindowInsets.navigationBars
    val windowSize = LocalWindowInfo.current.containerSize
    val screenMarginPx = with(density) { Dimens.SpaceMedium.roundToPx() }

    val anchorHolder = remember { arrayOfNulls<LayoutCoordinates>(1) }

    Box(
        modifier = modifier.onGloballyPositioned { anchorHolder[0] = it }
    ) {
        IconButton(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                scope.launch {
                    withTimeoutOrNull(KEYBOARD_HIDE_TIMEOUT) {
                        snapshotFlow { imeInsets.getBottom(density) }.first { it == 0 }
                    }
                }
                val bounds = anchorHolder[0]
                    ?.takeIf { it.isAttached }
                    ?.boundsInWindow()

                if (bounds != null) {
                    val bottomLimit =
                        windowSize.height - navBarInsets.getBottom(density) - screenMarginPx

                    placement = MenuPlacement(
                        maxHeightPx = (bottomLimit - bounds.bottom).toInt().coerceAtLeast(0),
                        wightPx = minOf(
                            windowSize.width * 0.85f ,
                            with(density) { MENU_MAX_WIDTH.toPx() }
                        ).toInt() ,
                        leftPx = bounds.left.toInt(),
                        bottomPx = bounds.bottom.toInt()
                    )
                }

                expanded = true
            }
        ) {
            BadgedBox(
                badge = {
                    if (filters.activeCount > 0) {
                        Badge { Text(filters.activeCount.toString()) }
                    }
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_filter),
                    contentDescription = stringResource(R.string.filters),
                    tint = Color.Unspecified
                )
            }
        }
    }

    val current = placement
    if (expanded && current != null) {
        Popup(
            popupPositionProvider = remember(current , screenMarginPx) {
                FilterMenuPositionProvider(screenMarginPx , current.leftPx , current.bottomPx)
            },
            onDismissRequest = { expanded = false },
        ) {
            BackHandler { expanded = false }

            val menuWidth = with(density) { current.wightPx.toDp() }
            val menuMaxHeight = with(density) { current.maxHeightPx.toDp() }

            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { visible = true }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + scaleIn(
                    transformOrigin = TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0f),
                    initialScale = 0.85f,
                )
            ) {
                ElevatedCard(
                    modifier = Modifier
                        .width(menuWidth)
                        .heightIn(max = menuMaxHeight)
                ) {
                    val wide = menuWidth >= WIDE_MENU_MIN_WIDTH

                    Column(modifier = Modifier.padding(horizontal = Dimens.SpaceLarge)) {
                        if (wide) {
                            // Широкое меню: слева настройки, справа список тегов
                            Row(
                                modifier = Modifier.weight(1f , fill = false) ,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    SortSection(filters , onSortChange)
                                    ReadingSection(filters , onOnlyWithFileChange)
                                }
                                if (availableTags.isNotEmpty()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        TagsSection(
                                            tags = availableTags ,
                                            selectedTags = filters.selectedTags ,
                                            onToggleTag = onToggleTag ,
                                            listModifier = Modifier.weight(1f , fill = false)
                                        )
                                    }
                                }
                            }
                        } else {
                            // Узкое меню: всё одной колонкой
                            Column(
                                modifier = Modifier
                                    .weight(1f , fill = false)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                SortSection(filters , onSortChange)
                                ReadingSection(filters , onOnlyWithFileChange)
                                if (availableTags.isNotEmpty()) {
                                    TagsSection(
                                        tags = availableTags ,
                                        selectedTags = filters.selectedTags ,
                                        onToggleTag = onToggleTag ,
                                        listModifier = Modifier.heightIn(max = TAG_LIST_MAX_HEIGHT)
                                    )
                                }
                            }
                        }

                        FilterButtons(
                            activeCount = filters.activeCount ,
                            onClear = onClear ,
                            onClose = { expanded = false }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun FilterSection(
    title : String,
    content : @Composable () -> Unit
) {
    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXSmall),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        content()
    }
}

@Composable
private fun SortSection(
    filters : BookFilters ,
    onSortChange : (BookSort) -> Unit
){
        FilterSection(title = stringResource(R.string.sort_by)) {
            BookSort.entries.forEach { sort ->
                FilterChip(
                    selected = filters.sort == sort ,
                    onClick = { onSortChange(sort) } ,
                    label = { Text(stringResource(sort.labelRes())) }
                )
            }
        }
}

@Composable
private fun ReadingSection(
    filters : BookFilters ,
    onOnlyWithFileChange : (Boolean) -> Unit
) {
    FilterSection(title = stringResource(R.string.reading)) {
        FilterChip(
            selected = filters.onlyWithFile ,
            onClick = { onOnlyWithFileChange(! filters.onlyWithFile) } ,
            label = { Text(stringResource(R.string.with_attached_file)) }
        )
    }
}

@Composable
private fun TagsSection(
    tags : List<TagCount> ,
    selectedTags : Set<String> ,
    onToggleTag : (String) -> Unit ,
    listModifier : Modifier = Modifier
) {
    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
    Text(
        text = stringResource(R.string.tags) ,
        style = MaterialTheme.typography.labelLarge ,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    TagFilterList(
        tags = tags ,
        selectedTags = selectedTags ,
        onToggleTag = onToggleTag ,
        modifier = listModifier
    )
}

@Composable
private fun FilterButtons(
    activeCount : Int ,
    onClear : () -> Unit ,
    onClose : () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.SpaceXSmall) ,
        horizontalArrangement = Arrangement.End ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (activeCount > 0) {
            Button(
                modifier = Modifier.padding(Dimens.SpaceXSmall) ,
                onClick = onClear
            ) {
                Text(stringResource(R.string.clear_filters))
            }
        }
        Button(onClick = onClose) {
            Text(stringResource(R.string.search))
        }
    }
}

@Composable
private fun TagFilterList(
    tags : List<TagCount> ,
    selectedTags : Set<String> ,
    onToggleTag : (String) -> Unit ,
    modifier : Modifier = Modifier
) {
    val selectedLower = remember(selectedTags) { selectedTags.map { it.lowercase() } }
    val scrollState = rememberScrollState()
    val indicatorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScrollIndicator(scrollState , indicatorColor)
            .verticalScroll(scrollState)
            .padding(end = Dimens.SpaceSmall)
    ) {
        tags.forEach { tag ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleTag(tag.name) } ,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = tag.name.lowercase() in selectedLower ,
                    onCheckedChange = null ,
                    modifier = Modifier.padding(Dimens.SpaceXSmall)
                )
                Text(
                    text = "#${tag.name}" ,
                    modifier = Modifier.weight(1f) ,
                    maxLines = 1 ,
                    overflow = TextOverflow.Ellipsis ,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = tag.count.toString() ,
                    modifier = Modifier.padding(horizontal = Dimens.SpaceXSmall) ,
                    style = MaterialTheme.typography.bodySmall ,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun BookSort.labelRes() : Int = when (this) {
    BookSort.RECENT -> R.string.sort_recent
    BookSort.TITLE -> R.string.sort_title
    BookSort.AUTHOR -> R.string.sort_author
}

/** Ставит меню под кнопкой и не даёт ему выйти за края окна. */
private class FilterMenuPositionProvider(
    private val marginPx : Int ,
    private val anchorLeftPx : Int ,
    private val anchorBottomPx : Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds : IntRect ,
        windowSize : IntSize ,
        layoutDirection : LayoutDirection ,
        popupContentSize : IntSize
    ) : IntOffset {
        val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        return IntOffset(
            x = anchorLeftPx.coerceIn(marginPx , maxX) ,
            y = anchorBottomPx.coerceIn(marginPx , maxY)
        )
    }
}