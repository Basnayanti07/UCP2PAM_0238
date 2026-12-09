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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

        // Jenis dipilih dari dropdown (file KolomJenis.kt), tidak bisa diketik bebas
        KolomJenis(
            nilai = detailHewan.jenis,
            onNilaiChange = { onValueChange(detailHewan.copy(jenis = it)) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        KolomTanggalLahir(
            nilai = detailHewan.tanggalLahir,
            onNilaiChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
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

/**
 * Kolom tanggal lahir: bisa diketik (YYYY-MM-DD) atau dipilih dari kalender.
 * Tanggal setelah hari ini tidak bisa dipilih.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolomTanggalLahir(
    nilai: String,
    onNilaiChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var tampilkanKalender by remember { mutableStateOf(false) }
    val pesanError = Validasi.tanggalError(nilai)

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiChange,
        label = { Text("Tanggal lahir") },
        placeholder = { Text("YYYY-MM-DD") },
        isError = pesanError != null,
        supportingText = { Text(pesanError ?: "Boleh dikosongkan, tidak boleh setelah hari ini") },
        trailingIcon = {
            Row {
                if (nilai.isNotEmpty() && enabled) {
                    IconButton(onClick = { onNilaiChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Kosongkan tanggal")
                    }
                }
                IconButton(onClick = { tampilkanKalender = true }, enabled = enabled) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pilih dari kalender")
                }
            }
        },
        singleLine = true,
        enabled = enabled,
        modifier = modifier
    )

    if (tampilkanKalender) {
        val stateKalender = rememberDatePickerState(
            initialSelectedDateMillis = keMilidetik(nilai),
            selectableDates = object : SelectableDates {
                // Hanya tanggal sampai hari ini yang bisa dipilih
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    stateKalender.selectedDateMillis?.let { onNilaiChange(keTeksTanggal(it)) }
                    tampilkanKalender = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }
}

/** DatePicker memakai waktu UTC, jadi format juga di UTC supaya tanggal tidak bergeser 1 hari. */
private fun formatTanggalUtc(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun keTeksTanggal(milidetik: Long): String = formatTanggalUtc().format(Date(milidetik))

private fun keMilidetik(teks: String): Long? {
    if (teks.isBlank() || Validasi.tanggalError(teks) != null) return null
    return try {
        formatTanggalUtc().parse(teks.trim())?.time
    } catch (e: ParseException) {
        null
    }
}