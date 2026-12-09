package com.example.ternakku.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ternakku.viewmodel.Validasi

/**
 * Dropdown jenis hewan: pengguna hanya bisa memilih dari Validasi.daftarJenis,
 * tidak bisa mengetik sendiri (mencegah salah ketik seperti "dombs").
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolomJenis(
    nilai: String,
    onNilaiChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }
    // Data lama yang jenisnya tidak ada di daftar -> minta pilih ulang
    val tidakAdaDiDaftar = nilai.isNotEmpty() && nilai !in Validasi.daftarJenis

    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { if (enabled) terbuka = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = nilai,
            onValueChange = {},
            readOnly = true,
            label = { Text("Jenis*") },
            placeholder = { Text("Pilih jenis hewan") },
            isError = tidakAdaDiDaftar,
            supportingText = { if (tidakAdaDiDaftar) Text("Pilih jenis dari daftar") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            singleLine = true,
            enabled = enabled,
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            Validasi.daftarJenis.forEach { jenis ->
                DropdownMenuItem(
                    text = { Text(jenis) },
                    onClick = {
                        onNilaiChange(jenis)
                        terbuka = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}