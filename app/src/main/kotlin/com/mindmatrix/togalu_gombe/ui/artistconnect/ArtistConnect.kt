package com.mindmatrix.parisara_cycle.ui.artistconnect

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.mindmatrix.parisara_cycle.data.db.entities.*
import com.mindmatrix.parisara_cycle.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ── ViewModel ─────────────────────────────────────────────────────────────────
class ArtistConnectViewModel(
    private val puppetRepo  : PuppetRepository,
    private val cartRepo    : CartRepository,
    private val workshopRepo: WorkshopRepository
) : ViewModel() {

    val puppets: StateFlow<List<Puppet>> =
        puppetRepo.getAllPuppets()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> =
        cartRepo.getAllCartItems()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartTotal: StateFlow<Double?> =
        cartRepo.getCartTotal()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addToCart(puppet: Puppet) {
        viewModelScope.launch {
            val existing = cartItems.value.find { it.puppetId == puppet.id }
            if (existing != null) {
                cartRepo.addToCart(existing.copy(quantity = existing.quantity + 1))
            } else {
                cartRepo.addToCart(CartItem(puppetId = puppet.id, quantity = 1, price = puppet.price))
            }
        }
    }

    fun removeFromCart(item: CartItem) {
        viewModelScope.launch { cartRepo.removeFromCart(item) }
    }

    fun checkout() {
        viewModelScope.launch { cartRepo.clearCart() }
    }

    fun submitBooking(name: String, email: String, phone: String, date: String) {
        viewModelScope.launch {
            workshopRepo.submitBooking(WorkshopBooking(name = name, email = email, phone = phone, date = date))
        }
    }
}

class ArtistConnectViewModelFactory(
    private val puppetRepo  : PuppetRepository,
    private val cartRepo    : CartRepository,
    private val workshopRepo: WorkshopRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return ArtistConnectViewModel(puppetRepo, cartRepo, workshopRepo) as T
    }
}

// ── Hub Screen ────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistConnectScreen(
    onBookWorkshop : () -> Unit,
    onBuyPuppets   : () -> Unit,
    onViewCart     : () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Artist Connect", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text      = "Support the Craft",
                style     = MaterialTheme.typography.displayMedium,
                color     = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text      = "Book a workshop, buy handcrafted puppets,\nor reach out directly to the artists.",
                style     = MaterialTheme.typography.bodyMedium,
                color     = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier  = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            // Workshop Booking card
            ArtistActionCard(
                emoji     = "🪡",
                title     = "Book a Puppet-Making Workshop",
                subtitle  = "Learn to craft leather puppets from master artists",
                buttonText = "Book Now",
                onClick   = onBookWorkshop
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Buy Puppets card
            ArtistActionCard(
                emoji     = "\uD83D\uDEB2",
                title     = "Buy Cycling Gear",
                subtitle  = "High-quality cycling gear and accessories shipped to your door",
                buttonText = "Browse Shop",
                onClick   = onBuyPuppets
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contact Artist
            ArtistActionCard(
                emoji     = "✉️",
                title     = "Contact Us Directly",
                subtitle  = "Send an inquiry to info@parisara-cycle.com",
                buttonText = "Open Email",
                onClick   = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data    = Uri.parse("mailto:info@parisara-cycle.com")
                        putExtra(Intent.EXTRA_SUBJECT, "Inquiry – Parisara Cycle")
                    }
                    context.startActivity(Intent.createChooser(intent, "Send Email"))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // View cart shortcut
            OutlinedButton(
                onClick   = onViewCart,
                modifier  = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Cart")
            }
        }
    }
}

@Composable
fun ArtistActionCard(
    emoji     : String,
    title     : String,
    subtitle  : String,
    buttonText: String,
    onClick   : () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        shape     = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = emoji, style = MaterialTheme.typography.headlineLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
                Text(buttonText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// ── Workshop Booking Screen ───────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopBookingScreen(
    repository : WorkshopRepository,
    onBack     : () -> Unit
) {
    val context      = LocalContext.current
    val scope        = rememberCoroutineScope()
    var name   by remember { mutableStateOf("") }
    var email  by remember { mutableStateOf("") }
    var phone  by remember { mutableStateOf("") }
    var date   by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Workshop Booking", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("🪡 Reserve Your Spot", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Text(
                "Fill in your details and we will confirm your workshop booking within 24 hours.",
                style    = MaterialTheme.typography.bodyMedium,
                color    = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            BookingField(label = "Your Name",               value = name,  onChange = { name = it })
            Spacer(modifier = Modifier.height(12.dp))
            BookingField(label = "Email Address",           value = email, onChange = { email = it })
            Spacer(modifier = Modifier.height(12.dp))
            BookingField(label = "Phone Number",            value = phone, onChange = { phone = it })
            Spacer(modifier = Modifier.height(12.dp))
            BookingField(label = "Preferred Date (DD/MM/YYYY)", value = date, onChange = { date = it })
            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank() || phone.isBlank() || date.isBlank()) {
                        Toast.makeText(context, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            repository.submitBooking(
                                WorkshopBooking(name = name, email = email, phone = phone, date = date)
                            )
                        }
                        submitted = true
                        Toast.makeText(context, "Booking confirmed! We will reach out shortly.", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled  = !submitted
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (submitted) "Booking Submitted ✓" else "Confirm Booking", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value         = value,
        onValueChange = onChange,
        label         = { Text(label) },
        modifier      = Modifier.fillMaxWidth(),
        singleLine    = true,
        colors        = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor    = MaterialTheme.colorScheme.primary
        )
    )
}

// ── Puppet Shop Screen ────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuppetShopScreen(
    puppetRepository : PuppetRepository,
    cartRepository   : CartRepository,
    onViewCart       : () -> Unit,
    onBack           : () -> Unit
) {
    val vm: ArtistConnectViewModel = viewModel(
        factory = ArtistConnectViewModelFactory(puppetRepository, cartRepository, WorkshopRepository(
            // dummy – shop screen only uses puppet + cart
            androidx.room.EmptyResultSetException("").let { throw it }
        ))
    )
    // Simpler: pass puppets directly
    val scope   = rememberCoroutineScope()
    val context = LocalContext.current
    val puppets by puppetRepository.getAllPuppets().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Puppet Shop", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = onViewCart) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = "View Cart", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier            = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(puppets) { puppet ->
                PuppetShopItem(
                    puppet    = puppet,
                    onAddCart = {
                        scope.launch {
                            cartRepository.addToCart(CartItem(puppetId = puppet.id, quantity = 1, price = puppet.price))
                            Toast.makeText(context, "${puppet.nameEn} added to cart!", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PuppetShopItem(puppet: Puppet, onAddCart: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        shape     = MaterialTheme.shapes.medium
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                if (puppet.imageResId != 0) {
                    AsyncImage(
                        model        = ImageRequest.Builder(context).data(puppet.imageResId).crossfade(true).build(),
                        contentDescription = puppet.nameEn,
                        contentScale = ContentScale.Crop,
                        modifier     = Modifier.fillMaxSize()
                    )
                } else {
                    Text("🎭", style = MaterialTheme.typography.headlineMedium)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = puppet.nameEn, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = puppet.nameKn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "₹${puppet.price.toInt()}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onAddCart) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = "Add to cart", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

// ── Cart Screen ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    cartRepository : CartRepository,
    onCheckout     : () -> Unit,
    onBack         : () -> Unit
) {
    val scope     = rememberCoroutineScope()
    val cartItems by cartRepository.getAllCartItems().collectAsState(initial = emptyList())
    val cartTotal by cartRepository.getCartTotal().collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Your Cart", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            if (cartItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🛒", style = MaterialTheme.typography.displayLarge)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Your cart is empty.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier       = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemRow(item = item, onRemove = {
                            scope.launch { cartRepository.removeFromCart(item) }
                        })
                    }
                }

                // Summary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color    = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", style = MaterialTheme.typography.titleLarge)
                            Text("₹${(cartTotal ?: 0.0).toInt()}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick  = {
                                scope.launch { cartRepository.clearCart() }
                                onCheckout()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Checkout", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItem, onRemove: () -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Puppet #${item.puppetId}", style = MaterialTheme.typography.titleMedium)
                Text("Qty: ${item.quantity}  ·  ₹${(item.quantity * item.price).toInt()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ── Order Placed Screen ───────────────────────────────────────────────────────
@Composable
fun OrderPlacedScreen(onDone: () -> Unit) {
    Box(
        modifier         = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier            = Modifier.padding(32.dp)
        ) {
            Text("✅", style = MaterialTheme.typography.displayLarge)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text      = "Order Placed!",
                style     = MaterialTheme.typography.displayMedium,
                color     = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text      = "Thank you for supporting the craft. Your miniature puppets will be handcrafted and dispatched within 7–10 days.",
                style     = MaterialTheme.typography.bodyLarge,
                color     = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Artist Connect", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
