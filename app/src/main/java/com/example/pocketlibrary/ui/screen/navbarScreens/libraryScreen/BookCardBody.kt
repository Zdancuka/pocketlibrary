package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.pocketlibrary.R
import com.example.pocketlibrary.ui.theme.Dimens

/**
 * Общая «обложка слева + название, автор и теги справа».
 * Если coverWidth не задан, обложка занимает треть ширины (пропорции обложки 2:3).
 * Высота строки равна высоте обложки; текст раскладывается внутри неё (BookCardText).
 * coverOverlay: что нарисовать поверх обложки (например, значок статуса).
 */
@Composable
fun BookCardBody(
    coverModel : Any? ,
    title : String ,
    author : String ,
    tags : List<String> ,
    modifier : Modifier = Modifier ,
    coverOverlay : @Composable BoxScope.() -> Unit = {}
) {
    BoxWithConstraints (modifier = modifier) {
        val coverW = (maxWidth - Dimens.SpaceSmall) / 3
        val rowHeight = coverW * 1.5f

        Row (
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight)
        ) {
            Box(
                modifier = Modifier
                    .width(coverW)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(Dimens.CornerSmall))
            ) {
                AsyncImage(
                    model = coverModel ?: R.drawable.book_caver_example ,
                    contentDescription = null ,
                    modifier = Modifier.fillMaxSize() ,
                    contentScale = ContentScale.Crop
                )
                coverOverlay()
            }

            Spacer(modifier = Modifier.width(Dimens.SpaceSmall))

            BookCardText(
                title = title ,
                author = author ,
                tags = tags ,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clipToBounds()
            )
        }
    }
}