package com.example.pocketlibrary.ui.screen.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pocketlibrary.R
import com.example.pocketlibrary.ui.theme.Dimens

enum class ImportField { TITLE , AUTHOR , COVER }

/** Поле, у которого своё значение отличается от значения из Open Library. */
data class ImportConflict(
    val field : ImportField ,
    val current : String ,
    val incoming : String
)

@Composable
fun OpenLibraryImportDialog(
    conflicts : List<ImportConflict> ,
    onConfirm : (takeIncoming : Set<ImportField>) -> Unit ,
    onDismiss : () -> Unit
) {
    // true = взять значение из Open Library, false = оставить своё
    val takeIncoming = remember {
        mutableStateMapOf<ImportField , Boolean>().apply {
            conflicts.forEach { put(it.field , true) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss ,
        title = { Text(stringResource(R.string.import_dialog_title)) } ,
        text = {
            Column (
                modifier = Modifier.verticalScroll(rememberScrollState()) ,
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)
            ) {
                Text(
                    text = stringResource(R.string.import_dialog_hint) ,
                    style = MaterialTheme.typography.bodySmall ,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                conflicts.forEach { conflict ->
                    val incomingSelected = takeIncoming[conflict.field] ?: true
                    Column {
                        Text(
                            text = stringResource(conflict.field.labelRes()) ,
                            fontWeight = FontWeight.SemiBold
                        )
                        ChoiceRow(
                            selected = ! incomingSelected ,
                            caption = stringResource(R.string.import_keep_mine) ,
                            value = conflict.current ,
                            isImage = conflict.field == ImportField.COVER ,
                            onSelect = { takeIncoming[conflict.field] = false }
                        )
                        ChoiceRow(
                            selected = incomingSelected ,
                            caption = stringResource(R.string.import_use_open_library) ,
                            value = conflict.incoming ,
                            isImage = conflict.field == ImportField.COVER ,
                            onSelect = { takeIncoming[conflict.field] = true }
                        )
                    }
                }
            }
        } ,
        confirmButton = {
            TextButton (onClick = { onConfirm(takeIncoming.filterValues { it }.keys.toSet()) }) {
                Text(stringResource(R.string.import_apply))
            }
        } ,
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.import_cancel))
            }
        }
    )
}

@Composable
private fun ChoiceRow(
    selected : Boolean ,
    caption : String ,
    value : String ,
    isImage : Boolean ,
    onSelect : () -> Unit
) {
    Row (
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected , onClick = onSelect , role = Role.RadioButton)
            .padding(vertical = Dimens.SpaceXXSmall) ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected , onClick = null)
        Spacer(modifier = Modifier.width(Dimens.SpaceSmall))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = caption ,
                style = MaterialTheme.typography.labelSmall ,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isImage) {
                Spacer(modifier = Modifier.height(Dimens.SpaceXXSmall))
                AsyncImage(
                    model = value ,
                    contentDescription = null ,
                    modifier = Modifier
                        .size(width = 56.dp , height = 84.dp)
                        .clip(RoundedCornerShape(Dimens.CornerXSmall)) ,
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(text = value , style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun ImportField.labelRes() : Int = when (this) {
    ImportField.TITLE -> R.string.title
    ImportField.AUTHOR -> R.string.author
    ImportField.COVER -> R.string.import_cover
}