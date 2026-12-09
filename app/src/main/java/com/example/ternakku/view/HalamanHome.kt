package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan

@Composable
fun HalamanHome(
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onLogout: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilkanDialogLogout by remember { mutableStateOf(false) }

    // Muat ulang data setiap kali halaman Home tampil (termasuk setelah tambah/edit/hapus)
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    // Token habis -> kembali ke Login
    LaunchedEffect(viewModel.sesiHabis) {
        if (viewModel.sesiHabis) onSesiHabis()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { tampilkanDialogLogout = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Text(
                text = "Halo, ${viewModel.username}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Kolom pencarian
            OutlinedTextField(
                value = viewModel.kataKunci,
                onValueChange = viewModel::updateKataKunci,
                placeholder = { Text("Cari nama atau jenis hewan") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.kataKunci.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateKataKunci("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            when (val status = viewModel.statusUi) {
                is StatusUiHewan.Loading -> LoadingScreen()
                is StatusUiHewan.Error -> ErrorScreen(
                    pesan = status.pesan,
                    retryAction = viewModel::loadHewan
                )
                is StatusUiHewan.Success -> DaftarHewan(
                    daftarHewan = viewModel.saring(status.hewan),
                    dataKosong = status.hewan.isEmpty(),
                    onDetailClick = onDetailClick
                )
            }
        }
    }

    // Dialog konfirmasi logout
    if (tampilkanDialogLogout) {
        DialogKonfirmasi(
            judul = "Keluar?",
            pesan = "Kamu harus login lagi untuk mengelola data ternak.",
            onYa = {
                tampilkanDialogLogout = false
                viewModel.logout()
                onLogout()
            },
            onTidak = { tampilkanDialogLogout = false }
        )
    }
}

@Composable
fun DaftarHewan(
    daftarHewan: List<DataHewan>,
    dataKosong: Boolean,
    onDetailClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (daftarHewan.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                // Bedakan: memang belum ada data, atau pencarian tidak cocok
                text = if (dataKosong) "Belum ada data hewan.\nTap + untuk menambah."
                else "Hewan tidak ditemukan",
                textAlign = TextAlign.Center
            )
        }
    } else {
        // Kelompokkan: yang tersedia di atas, yang terjual di bawah
        val tersedia = daftarHewan.filter { it.status == "tersedia" }
        val terjual = daftarHewan.filter { it.status != "tersedia" }

        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (tersedia.isNotEmpty()) {
                item(key = "judul_tersedia") {
                    JudulBagian(judul = "Tersedia", jumlah = tersedia.size)
                }
                items(items = tersedia, key = { it.id }) { hewan ->
                    ItemHewan(
                        hewan = hewan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDetailClick(hewan.id) }
                    )
                }
            }

            if (terjual.isNotEmpty()) {
                item(key = "judul_terjual") {
                    JudulBagian(
                        judul = "Terjual",
                        jumlah = terjual.size,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(items = terjual, key = { it.id }) { hewan ->
                    ItemHewan(
                        hewan = hewan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDetailClick(hewan.id) }
                    )
                }
            }
        }
    }
}

/** Judul tiap bagian, misal "Tersedia (3)". */
@Composable
fun JudulBagian(judul: String, jumlah: Int, modifier: Modifier = Modifier) {
    Text(
        text = "$judul ($jumlah)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

@Composable
fun ItemHewan(hewan: DataHewan, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                LabelStatus(status = hewan.status)
            }
            Text(text = hewan.jenis, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = formatRupiah(hewan.harga),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}