package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

/** Какие теги (по индексам) лежат в каких строках и сколько тегов скрыто. */
data class TagsFit(
    val rows : List<List<Int>> ,
    val hidden : Int
)

/**
 * Раскладывает теги по строкам.
 * Тег шире строки считается скрытым. Если что-то скрыто, в конце последней
 * строки оставляется место под чип «+N» шириной moreWidth.
 */
fun fitTags(
    widths : List<Int> ,
    maxWidth : Int ,
    hSpace : Int ,
    maxRows : Int ,
    moreWidth : Int
) : TagsFit {
    if (widths.isEmpty() || maxRows < 1) return TagsFit(emptyList() , widths.size)

    fun rowWidth(row : List<Int>) : Int =
        row.sumOf { widths[it] } + hSpace * (row.size - 1).coerceAtLeast(0)

    val rows = mutableListOf(mutableListOf<Int>())
    var stopped = false

    for (i in widths.indices) {
        val w = widths[i]
        if (stopped || w > maxWidth) continue          // слишком длинный тег или строк больше нет
        val current = rows.last()
        val needed = if (current.isEmpty()) w else rowWidth(current) + hSpace + w
        when {
            needed <= maxWidth -> current.add(i)
            rows.size < maxRows -> rows.add(mutableListOf(i))
            else -> stopped = true                      // дальше теги не помещаются
        }
    }

    var hidden = widths.size - rows.sumOf { it.size }

    // Освобождаем место под «+N» в конце последней строки
    if (hidden > 0) {
        val last = rows.last()
        while (last.isNotEmpty() && rowWidth(last) + hSpace + moreWidth > maxWidth) {
            last.removeAt(last.lastIndex)
            hidden++
        }
    }
    return TagsFit(rows , hidden)
}

/** Сколько строк отдать названию, автору и тегам. */
data class CardTextPlan(
    val titleLines : Int ,
    val authorLines : Int ,
    val tagRows : Int
)

/**
 * Минимум: 1 строка названия, 1 строка автора и (если есть теги) 1 строка тегов.
 * Остаток по приоритету: название целиком, затем автор целиком, затем строки тегов.
 */
fun planCardText(
    availableHeight : Int ,
    titleLineHeight : Int ,
    titleFullLines : Int ,
    authorLineHeight : Int ,
    authorFullLines : Int ,
    tagRowHeight : Int ,
    hasTags : Boolean ,
    titleAuthorGap : Int ,
    authorTagsGap : Int ,
    tagRowGap : Int
) : CardTextPlan {
    val titleH = titleLineHeight.coerceAtLeast(1)
    val authorH = authorLineHeight.coerceAtLeast(1)

    val reserved = titleH + titleAuthorGap + authorH +
            (if (hasTags) authorTagsGap + tagRowHeight else 0)
    var extra = (availableHeight - reserved).coerceAtLeast(0)

    val extraTitle = minOf(titleFullLines - 1 , extra / titleH).coerceAtLeast(0)
    extra -= extraTitle * titleH

    val extraAuthor = minOf(authorFullLines - 1 , extra / authorH).coerceAtLeast(0)
    extra -= extraAuthor * authorH

    val tagRows = if (hasTags) 1 + extra / (tagRowHeight + tagRowGap).coerceAtLeast(1) else 0

    return CardTextPlan(1 + extraTitle , 1 + extraAuthor , tagRows)
}