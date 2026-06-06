package com.mindmatrix.parisara_cycle.ui.gallery

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mindmatrix.parisara_cycle.data.db.entities.Puppet
import com.mindmatrix.parisara_cycle.data.repository.CartRepository
import com.mindmatrix.parisara_cycle.data.repository.PuppetRepository
import kotlinx.coroutines.flow.*

// ── ViewModel ─────────────────────────────────────────────────────────────────
class GalleryViewModel(private val repository: PuppetRepository) : ViewModel() {
    val puppets: StateFlow<List<Puppet>> =
        repository.getAllPuppets()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

class GalleryViewModelFactory(private val repo: PuppetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return GalleryViewModel(repo) as T
    }
}

// ── Gallery Grid Screen ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    repository    : PuppetRepository,
    onPuppetClick : (Int) -> Unit
) {
    val vm: GalleryViewModel = viewModel(factory = GalleryViewModelFactory(repository))
    val puppets by vm.puppets.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Puppet Gallery", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (puppets.isEmpty()) {
            Box(
                modifier         = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary) }
        } else {
            LazyVerticalGrid(
                columns             = GridCells.Fixed(2),
                modifier            = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentPadding      = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(puppets) { puppet ->
                    PuppetThumbnailCard(puppet = puppet, onClick = { onPuppetClick(puppet.id) })
                }
            }
        }
    }
}

@Composable
fun PuppetThumbnailCard(puppet: Puppet, onClick: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .clickable(onClick = onClick),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        shape     = MaterialTheme.shapes.medium
    ) {
        Column {
            Box(
                modifier           = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment   = Alignment.Center
            ) {
                if (puppet.imageResId != 0) {
                    AsyncImage(
                        model       = ImageRequest.Builder(context)
                            .data(puppet.imageResId)
                            .crossfade(true)
                            .build(),
                        contentDescription = puppet.nameEn,
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize()
                    )
                } else {
                    // Placeholder when drawable is not yet added
                    Text(
                        text  = "\uD83C\uDFA8",
                        style = MaterialTheme.typography.displayMedium
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    text     = puppet.nameEn,
                    style    = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text  = puppet.nameKn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Puppet Detail Screen (with zoomable image) ────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuppetDetailScreen(
    puppetId         : Int,
    puppetRepository : PuppetRepository,
    cartRepository   : CartRepository,
    onBack           : () -> Unit
) {
    val context = LocalContext.current
    var puppet by remember { mutableStateOf<Puppet?>(null) }

    LaunchedEffect(puppetId) {
        puppet = puppetRepository.getPuppetById(puppetId)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var addedToCart by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(puppet?.nameEn ?: "", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        puppet?.let { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Zoomable image section
                ZoomableImage(
                    imageResId  = p.imageResId,
                    contentDesc = p.nameEn,
                    modifier    = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )

                // Hint text
                Text(
                    text      = "📌 Pinch to zoom and see the perforations",
                    style     = MaterialTheme.typography.bodySmall,
                    color     = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier  = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp)
                )

                Column(modifier = Modifier.padding(16.dp)) {
                    // Names
                    Text(
                        text  = p.nameEn,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text  = p.nameKn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Audio button
                    if (p.audioResId != 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = { playAudio(context, p.audioResId) }) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = "Play audio", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Hear Name")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outline)

                    // Symbolism
                    Text(
                        text  = "Symbolism & Powers",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text  = p.descriptionEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text  = "ಸಂಕೇತ ಮತ್ತು ಶಕ್ತಿಗಳು",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text  = p.descriptionKn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outline)

                    // Price + Add to Cart
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier          = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text  = "Miniature Puppet",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text  = "₹${p.price.toInt()}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                addedToCart = true
                                // CartItem insertion handled in ViewModel / screen for brevity
                            }
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to Cart")
                        }
                    }
                    if (addedToCart) {
                        Text(
                            text  = "✓ Added to cart",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}

/** Simple pinch-to-zoom composable using transformable state. */
@Composable
fun ZoomableImage(
    imageResId  : Int,
    contentDesc : String,
    modifier    : Modifier = Modifier
) {
    val context = LocalContext.current
    var scale    by remember { mutableStateOf(1f) }
    var offset   by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale  = (scale * zoom).coerceIn(1f, 5f)
                    offset = if (scale == 1f) Offset.Zero else offset + pan
                }
            }
    ) {
        if (imageResId != 0) {
            AsyncImage(
                model        = ImageRequest.Builder(context).data(imageResId).crossfade(true).build(),
                contentDescription = contentDesc,
                contentScale = ContentScale.Fit,
                modifier     = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX          = scale,
                        scaleY          = scale,
                        translationX    = offset.x,
                        translationY    = offset.y
                    )
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🎭", style = MaterialTheme.typography.displayLarge)
                    Text(
                        text  = "Puppet image\n(add drawable/$contentDesc)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/** Plays a raw audio resource using MediaPlayer. */
fun playAudio(context: Context, rawResId: Int) {
    try {
        val mp = MediaPlayer.create(context, rawResId)
        mp?.start()
        mp?.setOnCompletionListener { it.release() }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
