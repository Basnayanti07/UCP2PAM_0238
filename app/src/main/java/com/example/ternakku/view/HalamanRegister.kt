package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel
import com.example.ternakku.viewmodel.Validasi
import kotlinx.coroutines.launch

@Composable
fun HalamanRegister(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val errorUsername = Validasi.usernameError(uiState.username)
    val errorEmail = Validasi.emailError(uiState.email)
    val errorPassword = Validasi.passwordError(uiState.password)

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Buat akun baru untuk mulai mengelola data ternak",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = uiState.username,
                onValueChange = viewModel::updateUsername,
                label = { Text("Username") },
                singleLine = true,
                isError = errorUsername != null,
                supportingText = { Text(errorUsername ?: "Minimal 3 karakter, tanpa spasi") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::updateEmail,
                label = { Text("Email") },
                singleLine = true,
                isError = errorEmail != null,
                supportingText = { if (errorEmail != null) Text(errorEmail) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::updatePassword,
                label = { Text("Password") },
                singleLine = true,
                isError = errorPassword != null,
                supportingText = { Text(errorPassword ?: "Minimal 8 karakter") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan dari server, misal "Username sudah digunakan"
            if (uiState.pesanError != null) {
                Text(
                    text = uiState.pesanError,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.register()) {
                            Toast.makeText(
                                context,
                                "Akun berhasil dibuat, silakan login",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateBack()
                        }
                    }
                },
                enabled = uiState.isValid && !uiState.sedangProses,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.sedangProses) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.register))
                }
            }
        }
    }
}