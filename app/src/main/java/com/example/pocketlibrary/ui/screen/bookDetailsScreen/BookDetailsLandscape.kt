package com.example.pocketlibrary.ui.screen.bookDetailsScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.entity.BookEntity
import com.example.pocketlibrary.data.local.entity.TagEntity
import com.example.pocketlibrary.navigation.Screen
import com.example.pocketlibrary.ui.theme.Dimens

@Composable
fun BookDetailsLandscape(
    book: BookEntity,
    tags: List<TagEntity>,
    navController: NavHostController,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(Dimens.BookCoverWidthMedium)
                .padding(Dimens.SpaceMedium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DetailsActionButtons(
                onBack = { navController.popBackStack() },
                onEditClick = { navController.navigate(Screen.Edit.createRoute(book.bookId)) },
                onDeleteClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth()
            )


            Spacer(modifier = Modifier.height(Dimens.SpaceMedium))

            AsyncImage(
                model = book.imageUri ?: R.drawable.book_caver_example,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(Dimens.CornerSmall)),
                contentScale = ContentScale.Crop
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.SpaceLarge , vertical = Dimens.SpaceMedium) ,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = book.title ,
                        style = MaterialTheme.typography.headlineSmall ,
                        color = MaterialTheme.colorScheme.onSurface ,
                        modifier = Modifier.fillMaxWidth() ,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = book.author ,
                        style = MaterialTheme.typography.bodyMedium ,
                        color = MaterialTheme.colorScheme.onSurfaceVariant ,
                        modifier = Modifier.fillMaxWidth() ,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                BookDetailsContent(
                    tags = tags,
                    book = book,
                    onReadClick = { navController.navigate(Screen.Reader.createRoute(book.bookId)) },
                    modifier = Modifier
                        .padding(
                            horizontal = Dimens.SpaceLarge,
                            vertical = Dimens.SpaceMedium
                        )
                )
            }
        }
    }
}