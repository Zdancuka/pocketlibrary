package com.example.pocketlibrary.ui.screen.elements

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.core.net.toUri
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketlibrary.R
import com.example.pocketlibrary.data.local.BookCoverStorage
import com.example.pocketlibrary.data.local.entity.BookEntity
import com.example.pocketlibrary.data.local.entity.BookWithTags
import com.example.pocketlibrary.data.remote.openlibrary.OpenLibraryDoc
import com.example.pocketlibrary.data.remote.openlibrary.authorDisplay
import com.example.pocketlibrary.data.remote.openlibrary.coverUrl
import com.example.pocketlibrary.ui.screen.navbarScreens.addBookScreen.OpenLibraryResultRow
import com.example.pocketlibrary.ui.theme.Dimens
import com.example.pocketlibrary.ui.viewmodel.BookViewModel
import com.example.pocketlibrary.ui.viewmodel.OpenLibrarySearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

private const val WIDE_SCREEN_DP = 600

@Composable
fun BookFormScreen(
    bookWithTags: BookWithTags?,
    screenTitle: String,
    saveButtonText: String,
    bookViewModel: BookViewModel,
    onSave: (BookEntity, List<String>) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val existingBook = bookWithTags?.book
    val isAddMode = bookWithTags == null

    val workingBookId by rememberSaveable {
        mutableStateOf(
            existingBook?.bookId ?: UUID.randomUUID().toString()
        )
    }

    var title by rememberSaveable  { mutableStateOf(existingBook?.title ?: "") }
    var author by rememberSaveable  { mutableStateOf(existingBook?.author ?: "") }
    var language by rememberSaveable  { mutableStateOf(existingBook?.language ?: "") }
    var pageCountText by rememberSaveable  { mutableStateOf(existingBook?.pageNumber?.toString() ?: "") }
    var description by rememberSaveable  { mutableStateOf(existingBook?.bookDescription ?: "") }
    var notes by rememberSaveable  { mutableStateOf(existingBook?.bookNotes ?: "") }
    var tagInput by rememberSaveable  { mutableStateOf("") }
    var tags by rememberSaveable  { mutableStateOf(bookWithTags?.tags?.map { it.name } ?: emptyList()) }
    var selectedImageUri by rememberSaveable  { mutableStateOf(existingBook?.imageUri?.toUri()) }
    var attachedFileName by rememberSaveable  { mutableStateOf(existingBook?.contentFileName) }

    val openLibraryViewMode: OpenLibrarySearchViewModel = viewModel()
    val searchQuery by openLibraryViewMode.query.collectAsState()
    val searchResults by openLibraryViewMode.results.collectAsState()
    val isSearching by openLibraryViewMode.isSearching.collectAsState()

    var isAttachingText by remember { mutableStateOf(false) }
    var textAttachFailed by remember { mutableStateOf(false) }

    var saved by remember { mutableStateOf(false) }

    var pendingImport by remember {
        mutableStateOf<Pair<OpenLibraryDoc , List<ImportConflict>>?>(null)
    }

    DisposableEffect(Unit) {
        onDispose {
            if (isAddMode && !saved && attachedFileName != null) {
                bookViewModel.discardDraftBook(workingBookId)
            }
        }
    }

    // Поля, у которых своё непустое значение отличается от значения из Open Library
    fun importConflicts(doc : OpenLibraryDoc) : List<ImportConflict> = buildList {
        if (title.isNotBlank() && !title.equals(doc.title , ignoreCase = true)) {
            add(ImportConflict(ImportField.TITLE , title , doc.title))
        }
        val newAuthor = doc.authorDisplay()
        if (author.isNotBlank() && newAuthor.isNotBlank() && !author.equals(newAuthor , ignoreCase = true)) {
            add(ImportConflict(ImportField.AUTHOR , author , newAuthor))
        }
        val newCover = doc.coverUrl()
        val currentCover = selectedImageUri?.toString()
        if (currentCover != null && newCover != null && currentCover != newCover) {
            add(ImportConflict(ImportField.COVER , currentCover , newCover))
        }
    }

    // Пустые поля заполняются всегда, а спорные только если выбраны в диалоге
    fun applyOpenLibraryDoc(doc : OpenLibraryDoc , takeIncoming : Set<ImportField>) {
        if (title.isBlank() || ImportField.TITLE in takeIncoming) title = doc.title
        val newAuthor = doc.authorDisplay()
        if (newAuthor.isNotBlank() && (author.isBlank() || ImportField.AUTHOR in takeIncoming)) {
            author = newAuthor
        }
        doc.coverUrl()?.let {
            if (selectedImageUri == null || ImportField.COVER in takeIncoming) selectedImageUri = it.toUri()
        }
        openLibraryViewMode.clearResult()
    }

    fun applyOpenLibraryPick(doc : OpenLibraryDoc) {
        val conflicts = importConflicts(doc)
        if (conflicts.isEmpty()) applyOpenLibraryDoc(doc , emptySet())
        else pendingImport = doc to conflicts
    }

    val imagePickerLaunch = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val local = withContext(Dispatchers.IO) {
                    BookCoverStorage.importFromUri(context , uri.toString() , workingBookId)
                }
                selectedImageUri = local?.toUri() ?: uri.also {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            it , Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                }
            }
        }
    }

    fun currentBookForText(): BookEntity =
        existingBook?.copy(bookId = workingBookId, contentFileName = attachedFileName)
            ?: BookEntity(
                bookId = workingBookId,
                title = title,
                author = author,
                contentFileName = attachedFileName
            )

    val textPickerLaunch = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isAttachingText = true
            textAttachFailed = false

            bookViewModel.attachBookText(currentBookForText(), uri) { update ->
                isAttachingText = false
                if (update != null) {
                    attachedFileName = update.contentFileName
                } else {
                    textAttachFailed = true
                }
            }
        }
    }

    fun addCurrentTag() {
        val trimmed = tagInput.trim()
        if (trimmed.isNotEmpty() && !tags.contains(trimmed)) {
            tags += trimmed
        }
        tagInput = ""
    }

    val canSave = title.isNotBlank() && author.isNotBlank()

    val wide = LocalConfiguration.current.screenWidthDp >= WIDE_SCREEN_DP

    val saveButton: @Composable () -> Unit = {
        Button(
            onClick = {
                saved = true
                BookCoverStorage.pruneForBook(context , workingBookId , selectedImageUri?.toString())
                val pageCount = pageCountText.toIntOrNull()
                val bookToSave = existingBook?.copy(
                    title = title,
                    author = author,
                    language = language,
                    pageNumber = pageCount,
                    bookDescription = description,
                    bookNotes = notes,
                    imageUri = selectedImageUri?.toString(),
                    contentFileName = attachedFileName
                ) ?: BookEntity(
                    bookId = workingBookId,
                    title = title,
                    author = author,
                    language = language,
                    pageNumber = pageCount,
                    bookDescription = description,
                    bookNotes = notes,
                    imageUri = selectedImageUri?.toString(),
                    contentFileName = attachedFileName
                )
                onSave(bookToSave, tags)
            },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(Dimens.CornerXSmall)
        ) {
            Text(
                text = saveButtonText,
                fontWeight = FontWeight.Bold
            )
        }

        if (! canSave) {
            Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
            Text(
                text = stringResource(R.string.fill_required_fields) ,
                modifier = Modifier.fillMaxWidth() ,
                textAlign = TextAlign.Center ,
                style = MaterialTheme.typography.bodySmall ,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    val leftColumnItems: LazyListScope.() -> Unit = {
        item {
            BookFormHeader(
                screenTitle = screenTitle,
                selectedImageUri = selectedImageUri,
                onImageClick = {
                    imagePickerLaunch.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly
                        )
                    )
                }
            )
        }


        if (isAddMode) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.CornerSmall))
                        .border(
                            Dimens.BorderThin,
                            MaterialTheme.colorScheme.secondary,
                            RoundedCornerShape(Dimens.CornerSmall)
                        )
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(Dimens.SpaceSmall)
                ) {
                    Text(
                        text = stringResource(R.string.search_online),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(Dimens.SpaceXXSmall))

                    TextField(
                        value = searchQuery,
                        onValueChange = { openLibraryViewMode.onQueryChange(it) },
                        placeholder = { Text(stringResource(R.string.search_by_title_or_author)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimens.CornerXSmall)),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))

                    if (isSearching) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }

            items(searchResults) { doc ->
                OpenLibraryResultRow(doc = doc, onClick = { applyOpenLibraryPick(doc) })
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.CornerSmall))
                    .border(
                        Dimens.BorderThin,
                        MaterialTheme.colorScheme.secondary,
                        RoundedCornerShape(Dimens.CornerSmall)
                    )
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(Dimens.SpaceSmall)
            ) {
                Text(
                    text = stringResource(R.string.book_text),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(Dimens.SpaceXXSmall))

                if (attachedFileName != null) {
                    Text(
                        text = stringResource(R.string.text_attached),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
                }

                Text(
                    text = stringResource(R.string.files_local_notice),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))

                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)) {
                    Button(
                        onClick = {
                            textPickerLaunch.launch(
                                arrayOf(
                                    "text/plain",
                                    "application/pdf"
                                )
                            )
                        },
                        enabled = !isAttachingText
                    ) {
                        Text(
                            text = if (attachedFileName != null)
                                stringResource(R.string.replace_text_file)
                            else
                                stringResource(R.string.attach_text_file)
                        )
                    }

                    if (attachedFileName != null) {
                        Button(
                            onClick = {
                                bookViewModel.removeBookText(currentBookForText()) {
                                    attachedFileName = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text(stringResource(R.string.remove))
                        }
                    }
                }

                if (isAttachingText) {
                    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
                    CircularProgressIndicator()
                }

                if (textAttachFailed) {
                    Spacer(modifier = Modifier.height(Dimens.SpaceXSmall))
                    Text(
                        text = stringResource(R.string.text_file_too_large),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }


    val rightColumnItems: LazyListScope.() -> Unit = {
        item {
            Text(
                text = stringResource(R.string.required_fields_legend),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            LabeledField(
                label = stringResource(R.string.title),
                value = title,
                onValueChange = { title = it },
                placeholder = stringResource(R.string.enter_title),
                required = true
            )
        }

        item {
            LabeledField(
                label = stringResource(R.string.author),
                value = author,
                onValueChange = { author = it },
                placeholder = stringResource(R.string.enter_author),
                required = true
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMedium)) {
                Box(modifier = Modifier.weight(1f)) {
                    LabeledField(
                        label = stringResource(R.string.total_pages),
                        value = pageCountText,
                        onValueChange = { new ->
                            if (new.all { it.isDigit() }) pageCountText = new
                        },
                        placeholder = stringResource(R.string.enter_page_number),
                        keyboardType = KeyboardType.Number
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    LabeledField(
                        label = stringResource(R.string.language),
                        value = language,
                        onValueChange = { language = it },
                        placeholder = stringResource(R.string.enter_language)
                    )
                }
            }
        }

        item {
            LabeledMultilineField(
                label = stringResource(R.string.description),
                value = description,
                onValueChange = { description = it },
                placeholder = stringResource(R.string.enter_description)
            )
        }


        item {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(R.drawable.ic_tag),
                    contentDescription = null,
                )

                Spacer(modifier = Modifier.width(Dimens.SpaceSmall))

                Text(
                    text = stringResource(R.string.add_tags),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            TextField(
                value = tagInput,
                onValueChange = { tagInput = it },
                placeholder = { Text(stringResource(R.string.add_tags)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Dimens.CornerXSmall)),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addCurrentTag() }),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent
                )
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSmall)
            ) {
                tags.forEach { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(Dimens.CornerPill)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = Dimens.SpaceSmall,
                                vertical = Dimens.SpaceXXSmall
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#$tag",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(Dimens.SpaceXXSmall))
                            Text(
                                text = "×",
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.clickable { tags = tags - tag }
                            )
                        }
                    }
                }
            }
        }

        item {
            LabeledMultilineField(
                label = stringResource(R.string.notes),
                value = notes,
                onValueChange = { notes = it },
                placeholder = stringResource(R.string.enter_notes)
            )
        }

    }

    if (wide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(
                    start = Dimens.SpaceXLarge,
                    end = Dimens.SpaceMedium,
                    top = Dimens.SpaceLarge,
                    bottom = Dimens.SpaceLarge
                ),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge),
                content = leftColumnItems
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = Dimens.SpaceMedium, end = Dimens.SpaceXLarge)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = Dimens.SpaceLarge),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge),
                    content = rightColumnItems
                )
                saveButton()
                Spacer(modifier = Modifier.height(Dimens.SpaceLarge))
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentPadding = PaddingValues(
                horizontal = Dimens.SpaceXLarge,
                vertical = Dimens.SpaceLarge
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceLarge)
        ) {
            leftColumnItems()
            rightColumnItems()
            item { saveButton() }
            item { Spacer(modifier = Modifier.height(Dimens.SpaceMedium)) }
        }
        pendingImport?.let { (doc , conflicts) ->
            OpenLibraryImportDialog(
                conflicts = conflicts ,
                onConfirm = { takeIncoming ->
                    applyOpenLibraryDoc(doc , takeIncoming)
                    pendingImport = null
                } ,
                onDismiss = { pendingImport = null }
            )
        }
    }
}