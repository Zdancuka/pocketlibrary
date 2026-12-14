package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import com.example.pocketlibrary.R
import com.example.pocketlibrary.ui.screen.elements.OutlinedTag
import com.example.pocketlibrary.ui.theme.Dimens

@Composable
fun BookCardText(
    title : String ,
    author : String ,
    tags : List<String> ,
    modifier : Modifier = Modifier
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val authorStyle = MaterialTheme.typography.bodyMedium
    val titleColor = MaterialTheme.colorScheme.onSurface
    val authorColor = MaterialTheme.colorScheme.onSurfaceVariant

    val titleText : @Composable (Int) -> Unit = { lines ->
        Text(
            text = title ,
            style = titleStyle ,
            color = titleColor ,
            maxLines = lines ,
            overflow = TextOverflow.Ellipsis
        )
    }
    val authorText : @Composable (Int) -> Unit = { lines ->
        Text(
            text = author ,
            style = authorStyle ,
            color = authorColor ,
            maxLines = lines ,
            overflow = TextOverflow.Ellipsis
        )
    }

    SubcomposeLayout (modifier = modifier) { constraints ->
        val width = constraints.maxWidth
        val maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else Int.MAX_VALUE / 2
        val textConstraints = Constraints(maxWidth = width)
        val free = Constraints()

        val hSpace = Dimens.SpaceSmall.roundToPx()
        val vSpace = Dimens.SpaceXSmall.roundToPx()
        val titleAuthorGap = Dimens.SpaceXXSmall.roundToPx()
        val authorTagsGap = Dimens.SpaceSmall.roundToPx()

        fun measureText(
            slot : String ,
            lines : Int ,
            content : @Composable (Int) -> Unit
        ) : Placeable = subcompose(slot) { content(lines) }.first().measure(textConstraints)

        // 1. Измеряем название и автора: в одну строку и целиком
        val title1 = measureText("title1" , 1 , titleText)
        val titleFull = measureText("titleFull" , Int.MAX_VALUE , titleText)
        val author1 = measureText("author1" , 1 , authorText)
        val authorFull = measureText("authorFull" , Int.MAX_VALUE , authorText)

        val titleLineH = title1.height.coerceAtLeast(1)
        val authorLineH = author1.height.coerceAtLeast(1)
        val titleFullLines = ((titleFull.height + titleLineH / 2) / titleLineH).coerceAtLeast(1)
        val authorFullLines = ((authorFull.height + authorLineH / 2) / authorLineH).coerceAtLeast(1)

        // 2. Измеряем теги и оценочную ширину чипа «+N» (по максимальному счётчику)
        val tagPlaceables = if (tags.isEmpty()) emptyList()
        else subcompose("tags") { tags.forEach { OutlinedTag(it) } }.map { it.measure(free) }
        val moreEstimate = if (tags.isEmpty()) null
        else subcompose("moreEstimate") { MoreTagsChip(tags.size) }.first().measure(free)
        val tagRowH = maxOf(tagPlaceables.maxOfOrNull { it.height } ?: 0 , moreEstimate?.height ?: 0)

        // 3. Сколько строк чему отдать
        val plan = planCardText(
            availableHeight = maxHeight ,
            titleLineHeight = titleLineH ,
            titleFullLines = titleFullLines ,
            authorLineHeight = authorLineH ,
            authorFullLines = authorFullLines ,
            tagRowHeight = tagRowH ,
            hasTags = tags.isNotEmpty() ,
            titleAuthorGap = titleAuthorGap ,
            authorTagsGap = authorTagsGap ,
            tagRowGap = vSpace
        )

        val fit = if (tags.isEmpty()) TagsFit(emptyList() , 0)
        else fitTags(
            widths = tagPlaceables.map { it.width } ,
            maxWidth = width ,
            hSpace = hSpace ,
            maxRows = plan.tagRows ,
            moreWidth = moreEstimate?.width ?: 0
        )

        // 4. Финальные тексты (повторно используем уже измеренные варианты)
        val titleFinal = when {
            plan.titleLines <= 1 -> title1
            plan.titleLines >= titleFullLines -> titleFull
            else -> measureText("titleFinal" , plan.titleLines , titleText)
        }
        val authorFinal = when {
            plan.authorLines <= 1 -> author1
            plan.authorLines >= authorFullLines -> authorFull
            else -> measureText("authorFinal" , plan.authorLines , authorText)
        }
        val more = if (fit.hidden > 0)
            subcompose("more") { MoreTagsChip(fit.hidden) }.first().measure(free)
        else null

        // Строка с одним только «+N» тоже считается строкой
        val shownRows = fit.rows.filterIndexed { index , row ->
            row.isNotEmpty() || (more != null && index == fit.rows.lastIndex)
        }
        val rowH = maxOf(tagRowH , more?.height ?: 0)

        var contentHeight = titleFinal.height + titleAuthorGap + authorFinal.height
        if (shownRows.isNotEmpty()) {
            contentHeight += authorTagsGap + shownRows.size * rowH + (shownRows.size - 1) * vSpace
        }

        layout(width , constraints.constrainHeight(contentHeight)) {
            var y = 0
            titleFinal.placeRelative(0 , y)
            y += titleFinal.height + titleAuthorGap
            authorFinal.placeRelative(0 , y)
            y += authorFinal.height

            if (shownRows.isNotEmpty()) {
                y += authorTagsGap
                shownRows.forEachIndexed { index , row ->
                    var x = 0
                    row.forEach { tagIndex ->
                        val p = tagPlaceables[tagIndex]
                        p.placeRelative(x , y + (rowH - p.height) / 2)
                        x += p.width + hSpace
                    }
                    if (more != null && index == shownRows.lastIndex) {
                        more.placeRelative(x , y + (rowH - more.height) / 2)
                    }
                    y += rowH + vSpace
                }
            }
        }
    }
}

/** Чип «+N»: сколько тегов не поместилось. Цвет отличается от обычных тегов. */
@Composable
private fun MoreTagsChip(count : Int) {
    val description = stringResource(R.string.more_tags_description , count)
    Surface(
        modifier = Modifier.semantics() { contentDescription = description } ,
        shape = RoundedCornerShape(Dimens.CornerPill),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = "+$count" ,
            modifier = Modifier.padding(horizontal = Dimens.SpaceSmall , vertical = Dimens.SpaceXSmall) ,
            style = MaterialTheme.typography.bodySmall ,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}