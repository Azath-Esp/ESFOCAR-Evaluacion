package com.duoc.esfocar.ui.recuperar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.data.UsuarioDaoEnMemoria
import com.duoc.esfocar.repository.UsuarioRepository
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.viewmodel.PasoRecuperacion
import com.duoc.esfocar.viewmodel.RecuperarContrasenaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarContrasenaScreen(
    viewModel: RecuperarContrasenaViewModel,
    onEnviarCodigoClick: () -> Unit = {},
    onRestablecerClick: () -> Unit = {},
    onVolverClick: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Recuperar contraseña", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolverClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LockReset,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.height(56.dp)
            )
            AnimatedContent(
                targetState = viewModel.paso,
                transitionSpec = {
                    val haciaAdelante = targetState == PasoRecuperacion.CODIGO
                    (slideInHorizontally { ancho -> if (haciaAdelante) ancho else -ancho } + fadeIn()) togetherWith
                        (slideOutHorizontally { ancho -> if (haciaAdelante) -ancho else ancho } + fadeOut())
                },
                label = "PasoRecuperacion"
            ) { paso ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (paso) {
                        PasoRecuperacion.CORREO -> PasoCorreo(viewModel, onEnviarCodigoClick)
                        PasoRecuperacion.CODIGO -> PasoCodigo(viewModel, onEnviarCodigoClick, onRestablecerClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun PasoCorreo(viewModel: RecuperarContrasenaViewModel, onEnviarCodigoClick: () -> Unit) {
    val foco = LocalFocusManager.current

    Text(
        text = "Ingresa el correo de tu cuenta. Te enviaremos un código de verificación en una notificación del teléfono.",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    OutlinedTextField(
        value = viewModel.correo,
        onValueChange = { viewModel.onCorreoChange(it) },
        label = { Text("Correo institucional") },
        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
        isError = viewModel.errorCorreo != null || viewModel.errorCuenta != null,
        supportingText = (viewModel.errorCorreo ?: viewModel.errorCuenta)?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = {
            foco.clearFocus()
            if (viewModel.botonEnviarHabilitado) onEnviarCodigoClick()
        }),
        modifier = Modifier.fillMaxWidth()
    )

    BotonPrincipal(
        texto = "Enviar código",
        habilitado = viewModel.botonEnviarHabilitado,
        procesando = viewModel.procesando,
        onClick = onEnviarCodigoClick
    )
}

@Composable
private fun PasoCodigo(
    viewModel: RecuperarContrasenaViewModel,
    onReenviarClick: () -> Unit,
    onRestablecerClick: () -> Unit
) {
    val foco = LocalFocusManager.current

    Text(
        text = "Revisa las notificaciones del teléfono. Escribe el código enviado para ${viewModel.correo.trim()} y define tu nueva contraseña.",
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    OutlinedTextField(
        value = viewModel.codigo,
        onValueChange = { viewModel.onCodigoChange(it) },
        label = { Text("Código de 6 dígitos") },
        leadingIcon = { Icon(Icons.Filled.Pin, contentDescription = null) },
        isError = viewModel.errorCodigo != null,
        supportingText = viewModel.errorCodigo?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = viewModel.nuevaContrasena,
        onValueChange = { viewModel.onNuevaContrasenaChange(it) },
        label = { Text("Nueva contraseña") },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        isError = viewModel.errorContrasena != null,
        supportingText = viewModel.errorContrasena?.let { { Text(it) } },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = viewModel.confirmacion,
        onValueChange = { viewModel.onConfirmacionChange(it) },
        label = { Text("Confirmar nueva contraseña") },
        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
        isError = viewModel.errorConfirmacion != null,
        supportingText = viewModel.errorConfirmacion?.let { { Text(it) } },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            foco.clearFocus()
            if (viewModel.botonHabilitado) onRestablecerClick()
        }),
        modifier = Modifier.fillMaxWidth()
    )

    BotonPrincipal(
        texto = "Cambiar contraseña",
        habilitado = viewModel.botonHabilitado,
        procesando = viewModel.procesando,
        onClick = onRestablecerClick
    )

    TextButton(onClick = onReenviarClick, enabled = !viewModel.procesando) {
        Text("Reenviar código")
    }
    TextButton(onClick = { viewModel.usarOtroCorreo() }, enabled = !viewModel.procesando) {
        Text("Usar otro correo")
    }
}

@Composable
private fun BotonPrincipal(texto: String, habilitado: Boolean, procesando: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        if (procesando) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.height(20.dp)
            )
        } else {
            Text(texto, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecuperarContrasenaPreview() {
    AppEsfocar_Grupo15Theme(darkTheme = false) {
        RecuperarContrasenaScreen(
            viewModel = RecuperarContrasenaViewModel(UsuarioRepository(UsuarioDaoEnMemoria()))
        )
    }
}
