package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.entity.BookWithTags
import com.example.pocketlibrary.ui.theme.Dimens

@Composable
fun BookTagCard(
    bookWithTags : BookWithTags ,
    onClick : (BookWithTags) -> Unit = {}
) {

    val book = bookWithTags.book
    val tags = bookWithTags.tags

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerXLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.SpaceMedium)
    ) {
        BoxWithConstraints (
            modifier = Modifier
                .clickable { onClick(bookWithTags) }
                .padding(Dimens.SpaceSmall)
        ) {
            val rowHeight = maxWidth / 2

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
            )
            {

                AsyncImage(
                    model = book.imageUri ?: R.drawable.book_caver_example,
                    contentDescription = null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(Dimens.CornerSmall)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(Dimens.SpaceSmall))

                BookCardText(
                    title = book.title ,
                    author = book.author ,
                    tags = tags.map { it.name } ,
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight()
                        .clipToBounds()
                )
            }
        }
    }
}