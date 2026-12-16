package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.runtime.Composable
import com.example.pocketlibrary.data.local.entity.BookWithTags
import com.example.pocketlibrary.ui.screen.elements.bookCard.BookCard

@Composable
fun BookLibraryCard(
    bookWithTags : BookWithTags ,
    onClick : (BookWithTags) -> Unit = {}
) {
    val book = bookWithTags.book

    BookCard(
        coverModel = book.imageUri,
        title = book.title,
        author = book.author,
        tags = bookWithTags.tags.map { it.name },
        onClick = { onClick(bookWithTags) }
    )
}