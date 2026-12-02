package es.martaortiz.appdummy.screens.busqueda

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import es.martaortiz.appdummy.screens.listado.LibrosViewModel
import es.martaortiz.appdummy.screens.listado.librosViewModelFactory
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.fillMaxWidth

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

    var tipoBusqueda by rememberSaveable {
        mutableStateOf("Título")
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
        }
    }
}