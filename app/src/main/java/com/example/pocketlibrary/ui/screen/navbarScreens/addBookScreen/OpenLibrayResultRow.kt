package com.example.pocketlibrary.ui.screen.navbarScreens.addBookScreen

import androidx.compose.runtime.Composable
import com.example.pocketlibrary.data.remote.openlibrary.OpenLibraryDoc
import com.example.pocketlibrary.data.remote.openlibrary.authorDisplay
import com.example.pocketlibrary.data.remote.openlibrary.coverUrl
import com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen.BookCard

@Composable
fun OpenLibraryResultRow(
    doc: OpenLibraryDoc,
    onClick: () -> Unit
){
    BookCard(
        coverModel = doc.coverUrl() ,
        title = doc.title ,
        author = doc.authorDisplay() ,
        tags = emptyList() ,
        onClick = onClick
    )
}