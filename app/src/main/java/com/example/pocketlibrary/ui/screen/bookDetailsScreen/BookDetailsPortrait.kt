package com.example.pocketlibrary.ui.screen.bookDetailsScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.navigation.NavHostController
import coil3.compose.AsyncImage
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.entity.BookEntity
import com.example.pocketlibrary.data.local.entity.TagEntity
import com.example.pocketlibrary.navigation.Screen
import com.example.pocketlibrary.ui.theme.Dimens


@Composable
fun BookDetailsPortrait(
    book: BookEntity,
    tags: List<TagEntity>,
    navController: NavHostController,
    onDeleteClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncImage(
                    model = book.imageUri ?: R.drawable.book_caver_example,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.DetailsHeaderImageHeight)
                        .blur(
                            radiusX = Dimens.BlurRadius,
                            radiusY = Dimens.BlurRadius,
                            edgeTreatment = BlurredEdgeTreatment(
                                RoundedCornerShape(0)
                            )
                        ),
                    contentScale = ContentScale.Crop,
                    alpha = 0.25f
                )

                BookDetailsTop(
                    book = book,
                    onBack = { navController.popBackStack() },
                    onEditClick = { navController.navigate(Screen.Edit.createRoute(book.bookId)) },
                    onDeleteClick = onDeleteClick
                )
            }
        }

        item {
            BookDetailsContent(
                tags = tags,
                book = book,
                onReadClick = {navController.navigate(Screen.Reader.createRoute(book.bookId))},
                modifier = Modifier.padding(horizontal = Dimens.SpaceLarge)
            )
        }

    }
}

