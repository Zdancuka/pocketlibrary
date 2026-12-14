package com.example.pocketlibrary.ui.screen.bookDetailsScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.entity.BookEntity
import com.example.pocketlibrary.data.local.entity.TagEntity
import com.example.pocketlibrary.ui.screen.elements.OutlinedTag
import com.example.pocketlibrary.ui.theme.Dimens


@Composable
fun BookDetailsContent(
    tags: List<TagEntity>,
    book: BookEntity,
    onReadClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Dimens.SpaceMedium)
    ) {

        if (tags.isNotEmpty()) {
        Text(
            stringResource(R.string.tags),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
        ) {
            tags.forEach { tag ->
                OutlinedTag(tag.name)
            }
//            Text(
//                text = stringResource(R.string.show_more),
//                modifier = Modifier.padding(top = Dimens.SpaceXSmall),
//                style = MaterialTheme.typography.bodyMedium,
//                color = MaterialTheme.colorScheme.onSurface,
//                textDecoration = TextDecoration.Underline
//            )
        }

        Spacer(modifier = Modifier.height(Dimens.SpaceMedium))
            }

        if (!book.bookDescription.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.description),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))

            Text(
                text = book.bookDescription ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceMedium))
        }

        if (!book.bookNotes.isNullOrBlank()) {
            Text(
                text = stringResource(R.string.notes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))

            Text(
                text = book.bookNotes ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(Dimens.SpaceMedium))
        }

        if( book.contentFileName != null){
            Button(
                onClick = onReadClick,
                modifier = Modifier
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(Dimens.CornerXSmall)
            ) {
                Text(stringResource(R.string.read))

                Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
                Text(
                    text = stringResource(R.string.files_local_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.SpaceLarge))
    }
}
