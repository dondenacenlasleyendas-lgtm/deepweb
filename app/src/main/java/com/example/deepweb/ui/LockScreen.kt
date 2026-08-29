package com.example.deepweb.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.deepweb.model.SecurityManager

@Composable
fun LockScreen(
    securityManager: SecurityManager,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val isSetup = !securityManager.isPinSet()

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
            modifier = Modifier.fillMaxWidth(),
            enabled = pinInput.length == 4
        ) {
            Text(if (isSetup) "Guardar y Entrar" else "Desbloquear")
        }
    }
}
