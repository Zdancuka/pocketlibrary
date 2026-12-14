package com.example.pocketlibrary.ui.screen.bookDetailsScreen

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavHostController
import com.example.pocketlibrary.data.local.entity.BookWithTags
import com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen.DeleteBookDialog
import com.example.pocketlibrary.ui.viewmodel.BookViewModel

@Composable
fun BookDetailsScreen(
    bookViewModel: BookViewModel,
    bookWithTags: BookWithTags,
    navController: NavHostController,
) {
    val book = bookWithTags.book
    val tags = bookWithTags.tags

    var showDeleteDialog by remember { mutableStateOf(false) }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (showDeleteDialog) {
        DeleteBookDialog(
            bookTitle = book.title,
            onConfirm = {
                showDeleteDialog = false
                bookViewModel.deleteBook(book.bookId)
                navController.popBackStack()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (isLandscape) {
        BookDetailsLandscape(
            book = book,
            tags = tags,
            navController = navController,
            onDeleteClick = { showDeleteDialog = true }
        )
    }
    else {
        BookDetailsPortrait(
            book = book,
            tags = tags,
            navController = navController,
            onDeleteClick = { showDeleteDialog = true }
        )
    }
}
