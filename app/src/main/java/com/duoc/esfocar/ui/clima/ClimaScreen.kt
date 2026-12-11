package com.duoc.esfocar.ui.clima

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.model.Clima
import com.duoc.esfocar.model.DiaPronostico
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.ui.theme.Dorado
import com.duoc.esfocar.ui.theme.DoradoContenedor
import com.duoc.esfocar.ui.theme.Reprobado
import com.duoc.esfocar.ui.theme.VerdeContenedor
import com.duoc.esfocar.ui.theme.VerdeInstitucional
import com.duoc.esfocar.viewmodel.ClimaViewModel
import com.duoc.esfocar.viewmodel.EstadoClima

@Composable
fun ClimaScreen(viewModel: ClimaViewModel, sede: String) {
    val estado by viewModel.estado.collectAsState()

    LaunchedEffect(sede) {
        viewModel.recargar(sede)
    }

    ClimaContenido(estado = estado, sede = sede, onRecargar = { viewModel.recargar(sede) })
}

@Composable
fun ClimaContenido(estado: EstadoClima, sede: String, onRecargar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Clima en terreno",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = VerdeInstitucional
                )
                Text(
                    text = "Sede $sede · fuente: Open-Meteo (API pública)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onRecargar, enabled = estado !is EstadoClima.Cargando) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar clima", tint = VerdeInstitucional)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = estado,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "EstadoClima"
        ) { actual ->
            when (actual) {
                is EstadoClima.Cargando -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VerdeInstitucional)
                }
                is EstadoClima.Error -> TarjetaError(mensaje = actual.mensaje, onReintentar = onRecargar)
                is EstadoClima.Exito -> DetalleClima(clima = actual.clima)
            }
        }
    }
}

@Composable
private fun TarjetaError(mensaje: String, onReintentar: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Reprobado)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onReintentar,
                colors = ButtonDefaults.buttonColors(containerColor = VerdeInstitucional)
            ) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
private fun DetalleClima(clima: Clima) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = VerdeContenedor)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "${clima.temperatura.toInt()}°C",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = VerdeInstitucional
                )
                Text(
                    text = clima.descripcion,
                    style = MaterialTheme.typography.titleMedium,
                    color = VerdeInstitucional
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Dato(Icons.Filled.WaterDrop, "Humedad ${clima.humedad}%")
                    Dato(Icons.Filled.Air, "Viento ${clima.viento.toInt()} km/h")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DoradoContenedor)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Thermostat, contentDescription = null, tint = Dorado)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = clima.recomendacion,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Próximos días",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        clima.dias.forEach { dia -> TarjetaDia(dia) }
    }
}

@Composable
private fun Dato(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = VerdeInstitucional)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = texto, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TarjetaDia(dia: DiaPronostico) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = dia.fecha, fontWeight = FontWeight.SemiBold)
                Text(
                    text = dia.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "${dia.minima.toInt()}° / ${dia.maxima.toInt()}°")
                Text(
                    text = "Lluvia ${dia.probabilidadLluvia}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ClimaPreview() {
    AppEsfocar_Grupo15Theme(darkTheme = false) {
        ClimaContenido(
            estado = EstadoClima.Exito(
                Clima(
                    sede = "Santiago",
                    temperatura = 24.0,
                    humedad = 40,
                    viento = 12.0,
                    descripcion = "Despejado",
                    dias = listOf(DiaPronostico("2026-12-11", "Despejado", 28.0, 14.0, 5))
                )
            ),
            sede = "Santiago",
            onRecargar = {}
        )
    }
}
