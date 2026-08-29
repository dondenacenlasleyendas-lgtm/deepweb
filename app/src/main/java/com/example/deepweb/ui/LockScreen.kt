package com.example.deepweb.ui

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.deepweb.model.SecurityManager
import java.util.concurrent.Executors

@Composable
fun LockScreen(
    securityManager: SecurityManager,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val isSetup = !securityManager.isPinSet()

    // Intentar biometría automáticamente si está configurado
    LaunchedEffect(Unit) {
        if (!isSetup) {
            val executor = Executors.newSingleThreadExecutor()
            val activity = context as? FragmentActivity
            if (activity != null) {
                val biometricPrompt = BiometricPrompt(activity, executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            super.onAuthenticationSucceeded(result)
                            activity.runOnUiThread { onUnlocked() }
                        }
                    })

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Acceso Biométrico")
                    .setSubtitle("Usa tu huella para entrar en DeepWeb Navigator")
                    .setNegativeButtonText("Usar PIN")
                    .build()

                biometricPrompt.authenticate(promptInfo)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isSetup) "Configurar PIN de Acceso" else "App Bloqueada",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = if (isSetup) "Elige un PIN para proteger tus marcadores y navegación" else "Introduce tu PIN cifrado para continuar",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = pinInput,
            onValueChange = { 
                if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                    pinInput = it 
                    isError = false
                }
            },
            label = { Text("PIN (4 dígitos)") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = isError,
            modifier = Modifier.width(150.dp)
        )

        if (isError) {
            Text(
                text = "PIN Incorrecto",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!isSetup) {
                IconButton(
                    onClick = {
                        val activity = context as? FragmentActivity
                        if (activity != null) {
                            val executor = Executors.newSingleThreadExecutor()
                            val biometricPrompt = BiometricPrompt(activity, executor,
                                object : BiometricPrompt.AuthenticationCallback() {
                                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                        super.onAuthenticationSucceeded(result)
                                        activity.runOnUiThread { onUnlocked() }
                                    }
                                })
                            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                                .setTitle("Acceso Biométrico")
                                .setNegativeButtonText("Cancelar")
                                .build()
                            biometricPrompt.authenticate(promptInfo)
                        }
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = "Biometría", tint = MaterialTheme.colorScheme.primary)
                }
            }
            
            Button(
                onClick = {
                    if (isSetup) {
                        if (pinInput.length == 4) {
                            securityManager.setPin(pinInput)
                            onUnlocked()
                        }
                    } else {
                        if (securityManager.verifyPin(pinInput)) {
                            onUnlocked()
                        } else {
                            isError = true
                            pinInput = ""
                        }
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                enabled = pinInput.length == 4
            ) {
                Text(if (isSetup) "Guardar y Entrar" else "Desbloquear")
            }
        }
    }
}
