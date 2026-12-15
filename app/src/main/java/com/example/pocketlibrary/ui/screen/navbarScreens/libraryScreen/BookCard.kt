package com.example.pocketlibrary.ui.screen.navbarScreens.libraryScreen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.pocketlibrary.ui.theme.Dimens

@Composable
fun BookCard(
    coverModel : Any?,
    title : String,
    author : String,
    tags : List<String>,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
    coverOverlay : @Composable BoxScope.() -> Unit = {}
) {
    Card (
        modifier = modifier.fillMaxWidth() ,
        shape = RoundedCornerShape(Dimens.CornerXLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface) ,
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.SpaceMedium)
    ) {
        BookCardBody(
            coverModel = coverModel ,
            title = title ,
            author = author ,
            tags = tags ,
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(Dimens.SpaceSmall) ,
            coverOverlay = coverOverlay
        )
    }
}