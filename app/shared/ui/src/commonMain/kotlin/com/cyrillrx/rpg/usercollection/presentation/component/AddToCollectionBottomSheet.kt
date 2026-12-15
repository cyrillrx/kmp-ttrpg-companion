package com.cyrillrx.rpg.usercollection.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cyrillrx.rpg.core.domain.Entity
import com.cyrillrx.rpg.core.presentation.component.ErrorLayout
import com.cyrillrx.rpg.core.presentation.component.Loader
import com.cyrillrx.rpg.core.presentation.component.dialog.CreateCollectionDialog
import com.cyrillrx.rpg.core.presentation.theme.AppThemePreview
import com.cyrillrx.rpg.core.presentation.theme.spacingCommon
import com.cyrillrx.rpg.core.presentation.theme.spacingMedium
import com.cyrillrx.rpg.core.presentation.theme.spacingSmall
import com.cyrillrx.rpg.spell.data.SampleSpellRepository
import com.cyrillrx.rpg.spell.presentation.component.SpellAddToCollectionProvider
import com.cyrillrx.rpg.usercollection.data.SampleUserCollectionRepository
import com.cyrillrx.rpg.usercollection.presentation.AddToCollectionState
import com.cyrillrx.rpg.usercollection.presentation.viewmodel.AddToCollectionViewModel
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import rpg_companion.app.shared.ui.generated.resources.Res
import rpg_companion.app.shared.ui.generated.resources.btn_confirm
import rpg_companion.app.shared.ui.generated.resources.btn_create_collection
import rpg_companion.app.shared.ui.generated.resources.snackbar_error_creating_collection
import rpg_companion.app.shared.ui.generated.resources.title_save_to_collection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : Entity> AddToCollectionBottomSheet(
    viewModel: AddToCollectionViewModel<T>,
    header: @Composable (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddToCollectionViewModel.Event.Dismiss -> onDismiss()
                is AddToCollectionViewModel.Event.CreationError ->
                    snackbarHostState.showSnackbar(
                        getString(Res.string.snackbar_error_creating_collection, event.name),
                    )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        AddToCollectionBottomSheetContent(
            body = state.body,
            header = header,
            onToggleSelection = viewModel::toggleSelection,
            onConfirm = viewModel::confirmSelection,
            onCreateCollectionClicked = { showCreateDialog = true },
        )
        SnackbarHost(snackbarHostState)
    }

    if (showCreateDialog) {
        CreateCollectionDialog(
            onConfirm = { name ->
                viewModel.createAndAdd(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }
}

@Composable
private fun <T : Entity> ColumnScope.AddToCollectionBottomSheetContent(
    body: AddToCollectionState.Body<T>,
    header: @Composable (T) -> Unit,
    onToggleSelection: (String) -> Unit,
    onConfirm: () -> Unit,
    onCreateCollectionClicked: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.weight(1f, fill = false),
        contentPadding = PaddingValues(
            start = spacingMedium,
            end = spacingMedium,
            top = spacingCommon,
            bottom = spacingCommon,
        ),
        verticalArrangement = Arrangement.spacedBy(spacingSmall),
    ) {
        when (body) {
            is AddToCollectionState.Body.Loading -> item { Loader() }
            is AddToCollectionState.Body.Error -> item { ErrorLayout(body.errorMessage) }
            is AddToCollectionState.Body.WithData -> {
                item { header(body.item) }
                item {
                    Text(
                        text = stringResource(Res.string.title_save_to_collection),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacingMedium),
                    )
                }

                items(body.selectableCollections, key = { it.collection.id }) { item ->
                    SelectableUserCollectionItem(
                        collection = item.collection,
                        updatedAt = item.stored.updatedAt,
                        isSelected = item.isSelected,
                        onClick = { onToggleSelection(item.collection.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item {
                    TextButton(
                        onClick = onCreateCollectionClicked,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.btn_create_collection))
                    }
                }
            }
        }
    }

    if (body is AddToCollectionState.Body.WithData) {
        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacingMedium, vertical = spacingCommon),
        ) {
            Text(stringResource(Res.string.btn_confirm))
        }
    }
}

@Preview
@Composable
private fun PreviewAddToCollectionBottomSheetLight() {
    AddToCollectionBottomSheetPreview(darkTheme = false)
}

@Preview
@Composable
private fun PreviewAddToCollectionBottomSheetDark() {
    AddToCollectionBottomSheetPreview(darkTheme = true)
}

@Composable
private fun AddToCollectionBottomSheetPreview(darkTheme: Boolean) {
    val spell = SampleSpellRepository.getFirst()
    val spellRepository = SampleSpellRepository()
    val userCollectionRepository = SampleUserCollectionRepository()
    val bottomSheetProvider = SpellAddToCollectionProvider(spellRepository, userCollectionRepository)

    val body = AddToCollectionState.Body.WithData(
        item = spell,
        selectableCollections = SampleUserCollectionRepository.getAll().map {
            AddToCollectionState.SelectableUserCollection(it, alreadyAdded = it.value.itemIds.contains(spell.id))
        },
    )
    AppThemePreview(darkTheme = darkTheme) {
        Column {
            AddToCollectionBottomSheetContent(
                body = body,
                header = bottomSheetProvider::Header,
                onToggleSelection = {},
                onConfirm = {},
                onCreateCollectionClicked = {},
            )
        }
    }
}
