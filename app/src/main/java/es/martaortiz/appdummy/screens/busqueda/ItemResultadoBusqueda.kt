package es.martaortiz.appdummy.screens.busqueda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.martaortiz.appdummy.data.model.Libro
import es.martaortiz.appdummy.screens.componentes.CaratulaLibro

@Composable
fun ItemResultadoBusqueda(
    libro: Libro,
    yaAñadido: Boolean,
    onAñadir: (onResultado: (Boolean) -> Unit) -> Unit
) {
    var añadiendo by remember(libro.openLibraryKey, libro.isbn) {
        mutableStateOf(false)
    }

    var añadido by rememberSaveable(libro.openLibraryKey, libro.isbn) {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp)
        ) {
            CaratulaLibro(
                url = libro.cover,
                ancho = 90.dp,
                alto = 130.dp,
                descripcion = "Portada de ${libro.titulo}"
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    libro.titulo,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "Autor: ${libro.autor}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    "Año: ${libro.year ?: "Desconocido"}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "ISBN: ${libro.isbn.ifBlank { "No disponible" }}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        añadiendo = true

                        onAñadir { exito ->
                            añadiendo = false
                            añadido = exito
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !añadiendo && !añadido && !yaAñadido
                ) {
                    Text(
                        when {
                            añadiendo -> "Añadiendo..."
                            añadido || yaAñadido -> "Añadido ✓"
                            else -> "Añadir"
                        }
                    )
                }
            }
        }
    }
}