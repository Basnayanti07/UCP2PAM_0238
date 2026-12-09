package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.DetailHewan
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.UIStateHewan
import com.example.ternakku.viewmodel.Validasi
import kotlinx.coroutines.launch

@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanHewan()) {
                        Toast.makeText(context, "Hewan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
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

/** Form + tombol Simpan. Dipakai di halaman Tambah dan Edit. */
@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    sedangProses: Boolean,
    pesanError: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FormHewan(
            detailHewan = uiStateHewan.detailHewan,
            onValueChange = onHewanValueChange,
            modifier = Modifier.fillMaxWidth()
        )

        if (pesanError != null) {
            Text(text = pesanError, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid && !sedangProses,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (sedangProses) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.simpan))
            }
        }
    }
}

@Composable
fun FormHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    val errorTanggal = Validasi.tanggalError(detailHewan.tanggalLahir)
    val errorHarga = Validasi.hargaError(detailHewan.harga)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text("Nama hewan*") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text("Jenis*") },
            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            label = { Text("Tanggal lahir") },
            isError = errorTanggal != null,
            supportingText = { Text(errorTanggal ?: "Format YYYY-MM-DD, boleh dikosongkan") },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { onValueChange(detailHewan.copy(harga = it)) },
            label = { Text("Harga (Rp)*") },
            isError = errorHarga != null,
            supportingText = { if (errorHarga != null) Text(errorHarga) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = "Status", style = MaterialTheme.typography.titleSmall)
        Row(modifier = Modifier.fillMaxWidth()) {
            Validasi.daftarStatus.forEach { status ->
                Row(
                    modifier = Modifier
                        .selectable(
                            selected = detailHewan.status == status,
                            enabled = enabled,
                            onClick = { onValueChange(detailHewan.copy(status = status)) }
                        )
                        .padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = detailHewan.status == status,
                        onClick = { onValueChange(detailHewan.copy(status = status)) },
                        enabled = enabled
                    )
                    Text(if (status == "tersedia") "Tersedia" else "Terjual")
                }
            }
        }

        Text(text = "* wajib diisi", style = MaterialTheme.typography.labelSmall)
    }
}