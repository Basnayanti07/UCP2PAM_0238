package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiDetail

@Composable
fun HalamanDetail(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Muat ulang setiap kali halaman tampil (misal setelah kembali dari Edit)
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    // Token habis -> kembali ke Login
    LaunchedEffect(viewModel.sesiHabis) {
        if (viewModel.sesiHabis) onSesiHabis()
    }

    val status = viewModel.statusUi

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            // Tombol Edit hanya muncul kalau data berhasil dimuat
            if (status is StatusUiDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(status.hewan.id) },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.edit_hewan)
                    )
                }
            }
        }
    ) { innerPadding ->
        when (status) {
            is StatusUiDetail.Loading -> LoadingScreen(Modifier.padding(innerPadding))
            is StatusUiDetail.Error -> ErrorScreen(
                pesan = status.pesan,
                retryAction = viewModel::loadHewan,
                modifier = Modifier.padding(innerPadding)
            )
            is StatusUiDetail.Success -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                KartuDetailHewan(hewan = status.hewan)
            }
        }
    }
}

@Composable
fun KartuDetailHewan(hewan: DataHewan, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BarisDetail(label = "Nama", isi = hewan.nama)
            BarisDetail(label = "Jenis", isi = hewan.jenis)
            BarisDetail(
                label = "Tanggal lahir",
                isi = hewan.tanggalLahir?.take(10)?.ifBlank { null } ?: "-"
            )
            BarisDetail(label = "Harga", isi = formatRupiah(hewan.harga))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                LabelStatus(status = hewan.status)
            }
        }
    }
}

/** Satu baris "Label ........ Isi". */
@Composable
fun BarisDetail(label: String, isi: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = isi,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.5f)
        )
    }
}