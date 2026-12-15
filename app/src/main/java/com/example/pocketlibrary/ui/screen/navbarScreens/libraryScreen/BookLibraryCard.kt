package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.pocketlibrary.data.local.entity.BookWithTags
import com.example.pocketlibrary.ui.theme.Dimens

@Composable
fun BookLibraryCard(
    bookWithTags : BookWithTags ,
    onClick : (BookWithTags) -> Unit = {}
) {
    val book = bookWithTags.book

    BookCard(
        coverModel = book.imageUri ,
        title = book.title ,
        author = book.author ,
        tags = bookWithTags.tags.map { it.name } ,
        onClick = { onClick(bookWithTags) }
    )
}