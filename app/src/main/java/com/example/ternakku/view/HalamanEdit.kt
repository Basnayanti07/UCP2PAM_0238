package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

@Composable
fun HalamanEdit(
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Token habis -> kembali ke Login
    LaunchedEffect(viewModel.sesiHabis) {
        if (viewModel.sesiHabis) onSesiHabis()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        when {
            viewModel.sedangMemuat -> LoadingScreen(Modifier.padding(innerPadding))

            viewModel.gagalMemuat != null -> ErrorScreen(
                pesan = viewModel.gagalMemuat.orEmpty(),
                retryAction = viewModel::muatHewan,
                modifier = Modifier.padding(innerPadding)
            )

            // Form yang sama dengan halaman Tambah, sudah terisi data lama
            else -> EntryHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = {
                    coroutineScope.launch {
                        if (viewModel.updateHewan()) {
                            Toast.makeText(context, "Perubahan berhasil disimpan", Toast.LENGTH_SHORT).show()
                            navigateBack()
                        }
                    }
                },
                sedangProses = viewModel.sedangProses,
                pesanError = viewModel.pesanError,
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }
}