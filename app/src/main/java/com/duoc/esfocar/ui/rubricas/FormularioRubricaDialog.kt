package com.duoc.esfocar.ui.rubricas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.viewmodel.FormularioRubrica
import com.duoc.esfocar.viewmodel.ValidadorRubrica

@Composable
fun FormularioRubricaDialog(
    formulario: FormularioRubrica,
    guardando: Boolean,
    onTituloChange: (String) -> Unit,
    onCategoriaChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onCriterioNombreChange: (Int, String) -> Unit,
    onCriterioPonderacionChange: (Int, String) -> Unit,
    onAgregarCriterio: () -> Unit,
    onQuitarCriterio: (Int) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    val errorTitulo = if (formulario.titulo.isEmpty()) null else ValidadorRubrica.validarTitulo(formulario.titulo)
    val errorCategoria = if (formulario.categoria.isEmpty()) null else ValidadorRubrica.validarCategoria(formulario.categoria)
    val sumaCorrecta = formulario.sumaPonderaciones == ValidadorRubrica.SUMA_PONDERACIONES

    AlertDialog(
        onDismissRequest = onCancelar,
        modifier = Modifier.imePadding(),
        title = {
            Text(
                text = if (formulario.esNueva) "Nueva rúbrica" else "Editar rúbrica",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            // El error queda fuera del scroll para que siempre se vea, aunque el teclado esté abierto
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formulario.titulo,
                        onValueChange = onTituloChange,
                        label = { Text("Nombre de la rúbrica") },
                        isError = errorTitulo != null,
                        supportingText = errorTitulo?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formulario.categoria,
                        onValueChange = onCategoriaChange,
                        label = { Text("Materia") },
                        isError = errorCategoria != null,
                        supportingText = errorCategoria?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formulario.descripcion,
                        onValueChange = onDescripcionChange,
                        label = { Text("Descripción") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Criterios (suma ${formulario.sumaPonderaciones}% de 100%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (sumaCorrecta) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )

                    formulario.criterios.forEachIndexed { indice, criterio ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = criterio.nombre,
                                onValueChange = { onCriterioNombreChange(indice, it) },
                                label = { Text("Criterio ${indice + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = criterio.ponderacion,
                                onValueChange = { onCriterioPonderacionChange(indice, it) },
                                label = { Text("%") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(72.dp)
                            )
                            IconButton(
                                onClick = { onQuitarCriterio(indice) },
                                enabled = formulario.criterios.size > 1
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Quitar criterio ${indice + 1}")
                            }
                        }
                    }

                    TextButton(onClick = onAgregarCriterio) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Text("Agregar criterio")
                    }
                }

                AnimatedVisibility(visible = formulario.error != null) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = formulario.error.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onGuardar, enabled = !guardando) {
                Text(if (guardando) "Guardando..." else "Guardar en servidor")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar")
            }
        }
    )
}
