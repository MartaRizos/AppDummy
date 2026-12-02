package es.martaortiz.appdummy.screens.busqueda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.martaortiz.appdummy.screens.listado.BusquedaRemotaUiState
import es.martaortiz.appdummy.screens.listado.LibrosViewModel
import es.martaortiz.appdummy.screens.listado.librosViewModelFactory
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import es.martaortiz.appdummy.data.model.Libro
import es.martaortiz.appdummy.screens.busqueda.ItemResultadoBusqueda


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBusquedaLibros(
    onVolver: () -> Unit,
    viewModel: LibrosViewModel = viewModel(
        factory = librosViewModelFactory
    )
) {
    val busquedaRemota by viewModel.busquedaRemota
        .collectAsStateWithLifecycle()

    val librosGuardados by viewModel.librosGuardados
        .collectAsStateWithLifecycle()

    var tipoBusqueda by rememberSaveable {
        mutableStateOf("Título")
    }

    var textoBusqueda by rememberSaveable {
        mutableStateOf("")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Buscar libros")
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Busca libros en Open Library",
                style = MaterialTheme.typography.titleMedium
            )
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                val opciones = listOf("Título", "ISBN")

                opciones.forEachIndexed { index, opcion ->
                    SegmentedButton(
                        selected = tipoBusqueda == opcion,
                        onClick = {
                            tipoBusqueda = opcion
                            textoBusqueda = ""
                            viewModel.limpiarBusquedaRemota()
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = opciones.size
                        )
                    ) {
                        Text(opcion)
                    }
                }
            }

            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(
                        if (tipoBusqueda == "Título") {
                            "Título del libro"
                        } else {
                            "ISBN"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (tipoBusqueda == "Título") {
                            "Introduce el título del libro"
                        } else {
                            "Introduce el ISBN"
                        }
                    )
                },
                singleLine = true
            )

            Button(
                onClick = {
                    val consulta = textoBusqueda.trim()

                    if (consulta.isNotEmpty()) {
                        if (tipoBusqueda == "Título") {
                            viewModel.buscarRemotoPorTitulo(consulta)
                        } else {
                            viewModel.buscarRemotoPorIsbn(consulta)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = textoBusqueda.isNotBlank()
            ) {
                Text("Buscar")
            }

            when (val estado = busquedaRemota) {

                BusquedaRemotaUiState.Inicial -> {
                    Text("Introduce un título o ISBN para buscar libros.")
                }

                BusquedaRemotaUiState.Cargando -> {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is BusquedaRemotaUiState.SinResultados -> {
                    Text(estado.mensaje)
                }

                is BusquedaRemotaUiState.Error -> {
                    Text(
                        text = estado.mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is BusquedaRemotaUiState.Exito -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = estado.libros,
                            key = { libro -> libro.openLibraryKey ?: libro.isbn }
                        ) { libro ->

                            val yaAñadido = librosGuardados.any { guardado ->
                                (libro.openLibraryKey != null &&
                                        libro.openLibraryKey == guardado.openLibraryKey) ||
                                        (libro.isbn.isNotBlank() &&
                                                libro.isbn == guardado.isbn)
                            }

                            ItemResultadoBusqueda(
                                libro = libro,
                                yaAñadido = yaAñadido,
                                onAñadir = { onResultado ->
                                    viewModel.añadirLibro(
                                        libro = libro,
                                        onResultado = onResultado
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}