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
    val hasAuthor = author.isNotBlank()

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
        val authorGap = if (hasAuthor) Dimens.SpaceXXSmall.roundToPx() else 0
        val authorTagsGap = Dimens.SpaceSmall.roundToPx()

        // Один слот subcompose нельзя использовать дважды за проход, поэтому кэш
        val cache = mutableMapOf<String , Placeable>()
        fun measureText(slot : String , lines : Int , content : @Composable (Int) -> Unit) : Placeable =
            cache.getOrPut(slot) {
                subcompose(slot) { content(lines) }.first().measure(textConstraints)
            }

        /** Наибольшее число строк (от 1 до fullLines), при котором измеренный текст влезает в budget. */
        fun fitLines(fullLines : Int , budget : Int , measure : (Int) -> Placeable) : Placeable {
            var best = measure(1)                      // одна строка видна всегда
            if (best.height > budget) return best
            var low = 1
            var high = fullLines
            while (low < high) {
                val mid = (low + high + 1) / 2
                val candidate = measure(mid)
                if (candidate.height <= budget) {
                    best = candidate
                    low = mid
                } else {
                    high = mid - 1
                }
            }
            return best
        }

        // 1. Измеряем название и автора: в одну строку и целиком
        val title1 = measureText("title1" , 1 , titleText)
        val titleFull = measureText("titleFull" , Int.MAX_VALUE , titleText)
        val titleLineH = title1.height.coerceAtLeast(1)
        val titleFullLines = ((titleFull.height + titleLineH / 2) / titleLineH).coerceAtLeast(1)
        fun titleWith(n : Int) : Placeable = when {
            n <= 1 -> title1
            n >= titleFullLines -> titleFull
            else -> measureText("title$n" , n , titleText)
        }

        // 2. Автор (если он есть)
        val author1 = if (hasAuthor) measureText("author1" , 1 , authorText) else null
        val authorFull = if (hasAuthor) measureText("authorFull" , Int.MAX_VALUE , authorText) else null
        val authorLineH = (author1?.height ?: 1).coerceAtLeast(1)
        val authorFullLines = (((authorFull?.height ?: 0) + authorLineH / 2) / authorLineH).coerceAtLeast(1)
        fun authorWith(n : Int) : Placeable = when {
            n <= 1 -> author1 !!
            n >= authorFullLines -> authorFull !!
            else -> measureText("author$n" , n , authorText)
        }

        // 3. Теги и оценочная ширина чипа «+N»
        val tagPlaceable = if (tags.isEmpty()) emptyList()
        else subcompose("tags") { tags.forEach { OutlinedTag(it) } }.map { it.measure(free) }
        val moreEstimate = if (tags.isEmpty()) null
        else subcompose("moreEstimate") { MoreTagsChip(tags.size) }.first().measure(free)
        val tagRowH = maxOf(tagPlaceable.maxOfOrNull { it.height } ?: 0 , moreEstimate?.height ?: 0)
        val tagsReserve = if (tags.isEmpty()) 0 else authorTagsGap + tagRowH

        // 4. Распределяем высоту по приоритету
        val titleBudget = maxHeight - authorGap - (author1?.height ?: 0) - tagsReserve
        val titleFinal = fitLines(titleFullLines , titleBudget , ::titleWith)

        val authorFinal = if (hasAuthor) {
            val authorBudget = maxHeight - titleFinal.height - authorGap - tagsReserve
            fitLines(authorFullLines , authorBudget , ::authorWith)
        } else null

        val usedTop = titleFinal.height + authorGap + (authorFinal?.height ?: 0)
        val leftoverForTags = maxHeight - usedTop - authorTagsGap
        val tagRows = if (tags.isEmpty()) 0
        else maxOf(1 , (leftoverForTags + vSpace) / (tagRowH + vSpace).coerceAtLeast(1))

        val fit = if (tags.isEmpty()) TagsFit(emptyList() , 0)
        else fitTags(
            widths = tagPlaceable.map { it.width } ,
            maxWidth = width ,
            hSpace = hSpace ,
            maxRows = tagRows ,
            moreWidth = moreEstimate?.width ?: 0
        )

        val more = if (fit.hidden > 0)
            subcompose("more") { MoreTagsChip(fit.hidden) }.first().measure(free)
        else null

        // Строка с одним только «+N» тоже считается строкой
        val shownRows = fit.rows.filterIndexed { index , row ->
            row.isNotEmpty() || (more != null && index == fit.rows.lastIndex)
        }
        val rowH = maxOf(tagRowH , more?.height ?: 0)

        var contentHeight = usedTop
        if (shownRows.isNotEmpty()) {
            contentHeight += authorTagsGap + shownRows.size * rowH + (shownRows.size - 1) * vSpace
        }

        layout(width , constraints.constrainHeight(contentHeight)) {
            var y = 0
            titleFinal.placeRelative(0 , y)
            y += titleFinal.height + authorGap
            if (authorFinal != null) {
                authorFinal.placeRelative(0 , y)
                y += authorFinal.height
            }

            if (shownRows.isNotEmpty()) {
                y += authorTagsGap
                shownRows.forEachIndexed { index , row ->
                    var x = 0
                    row.forEach { tagIndex ->
                        val p = tagPlaceable[tagIndex]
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