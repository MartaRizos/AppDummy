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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.martaortiz.appdummy.data.model.Libro
import es.martaortiz.appdummy.screens.componentes.CaratulaLibro

@Composable
fun ItemResultadoBusqueda(
    libro: Libro,
    onAñadir: () -> Unit
) {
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
                    text = libro.titulo,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Autor: ${libro.autor}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Año: ${libro.year ?: "Desconocido"}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "ISBN: ${libro.isbn.ifBlank { "No disponible" }}",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onAñadir,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Añadir")
                }
            }
        }
    }
}