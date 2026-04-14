package com.example.blinkitclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage

// --- 1. BLUEPRINTS ---
// UPGRADED: Added a 'category' string so the app knows where to sort it!
data class Product(val name: String, val category: String, val imageUrl: String, val price: Int)
data class Category(val name: String, val imageUrl: String)

// --- 2. GLOBAL DATABASE ---
val allProducts = listOf(
    Product("Amul Milk", "Dairy", "https://imgs.search.brave.com/HK4q8inl9tUkQiBkRik4Ll4iRYP3WRVYNYBPhmHJRzE/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9jZG4u/emVwdG9ub3cuY29t/L3Byb2R1Y3Rpb24v/aWstc2VvL3RyOnct/NDcwLGFyLTEyMDAt/MTIwMCxwci10cnVl/LGYtYXV0byxxLTQw/LGRwci0yL2Ntcy9w/cm9kdWN0X3Zhcmlh/bnQvMmU4YTBmODgt/MTAzOC00ZmQzLTgw/OTMtNzA4NWE0OWI0/NzNjL0FtdWwtVGFh/emEtVG9uZWQtRnJl/c2gtTWlsay1Qb3Vj/aC5qcGVn", 65),
    Product("Brown Bread", "Bakery", "https://images.unsplash.com/photo-1598373182133-52452f7691ef?w=400", 50),
    Product("Eggs (6 pcs)", "Dairy", "https://images.unsplash.com/photo-1587486913049-53fc88980cfc?w=400", 40),
    Product("Fresh Apples (1 kg)", "Fruits", "https://imgs.search.brave.com/bERtDIPGOzAdiZtJ9TAcOTWWLC7eK0IV8VMkkIS9OMA/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9oaXBz/LmhlYXJzdGFwcHMu/Y29tL2htZy1wcm9k/L2ltYWdlcy9yZWQt/cmlwZS1hcHBsZXMt/b24tYS13aGl0ZS13/b29kZW4tYmFja2dy/b3VuZC1yb3lhbHR5/LWZyZWUtaW1hZ2Ut/MTYyNzMxNTI5Ny5q/cGc_Y3JvcD0wLjY2/OHh3OjEuMDB4aDsw/LjMxOHh3LDA", 120),
    Product("Bananas (1 Dozen)", "Fruits", "https://imgs.search.brave.com/jBZtW5T5DSZ3Cw7AtriD8lDjdjJ26ZOo5L8c_r2it7s/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9tZWRp/YS5nZXR0eWltYWdl/cy5jb20vaWQvMTkx/ODM5NjMzMS9waG90/by9idW5jaC1vZi1i/YW5hbmEuanBnP3M9/NjEyeDYxMiZ3PTAm/az0yMCZjPWNnbS1G/b01INU5LSFc5bURE/OXVEU3d6M2RyNzdB/X3dVek8zWkk2WWV4/SHM9", 60),
    Product("Potato (1 kg)", "Vegetables", "https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=400", 35),
    Product("Onion (1 kg)", "Vegetables", "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?w=400", 45),
    Product("Lays Classic", "Snacks", "https://imgs.search.brave.com/j0nVWUcNHIHKH4HRKyAnoW63KFSiLWC1I7STzM95kM8/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9jZG4u/c2hvcGFjY2luby5j/b20vc3V2aWRoYS1z/dXBlcm1hcnQvcHJv/ZHVjdHMvbGF5cy1j/bGFzc2ljLXNhbHRl/ZC0xMTc2ODY3MDA4/NjE0NjlfbS5qcGc_/dj01Nzk", 20),
    Product("Coca Cola", "Drinks", "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=400", 40),
    Product("Chicken Breast", "Meat", "https://imgs.search.brave.com/he1uOEKtJiKh9NBogwYSYDuHbAEGgO6nPYVzjaOjpbw/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9tZWRp/YS5pc3RvY2twaG90/by5jb20vaWQvMTM5/NzA1NjM1NC9waG90/by9yYXctY2hpY2tl/bi1icmVhc3Qtb3It/ZmlsbGV0LXdpdGgt/c2FsdC1wZXBwZXIt/YW5kLWZyZXNoLWhl/cmJzLW9uLWEtd2hp/dGUtcGxhdGUtb24t/YS1ncmF5LmpwZz9z/PTYxMng2MTImdz0w/Jms9MjAmYz13elBD/RGlDV2c4Tk5OazBv/UlJqeGtoVHBvVWQy/bWEzaFZuZ1hHcm1S/V3B3PQ", 250),
    Product("Dettol Soap", "Cleaning", "https://imgs.search.brave.com/ZYDW8ZtQqYiXu9gzRIxsfSPIqpibSypguwG5_0K32i4/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly9ydWtt/aW5pbTIuZmxpeGNh/cnQuY29tL2ltYWdl/LzYxMi82MTIveGlm/MHEvc29hcC94LzQv/cS8tb3JpZ2luYWwt/aW1haGRoamZudnJm/NjcyYi5qcGVnP3E9/NzA", 45)
)

val allCategories = listOf(
    Category("Vegetables", "https://images.unsplash.com/photo-1566385101042-1a0aa0c1268c?w=400"),
    Category("Fruits", "https://images.unsplash.com/photo-1610832958506-aa56368176cf?w=400"),
    Category("Dairy", "https://images.unsplash.com/photo-1628088062854-d1870b4553da?w=400"),
    Category("Snacks", "https://images.unsplash.com/photo-1621939514649-280e2ee25f60?w=400"),
    Category("Drinks", "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=400"),
    Category("Meat", "https://images.unsplash.com/photo-1607623814075-e51df1bdc82f?w=400"),
    Category("Bakery", "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400"),
    Category("Cleaning", "https://imgs.search.brave.com/l2IrMrOnWrjXgcvO_ohCjBS_RYl7mEyk5q2Qu5MebYA/rs:fit:500:0:1:0/g:ce/aHR0cHM6Ly8xMDAw/bG9nb3MubmV0L3dw/LWNvbnRlbnQvdXBs/b2Fkcy8yMDIwLzA0/L0RldHRvbC1Mb2dv/LTIwMTAtNTAweDI4/MS5qcGc")

)

// --- 3. MAIN ACTIVITY ---
class MainActivity : ComponentActivity() {
    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BlinkitApp()
                }
            }
        }
    }
}

// --- 4. THE NAVIGATOR ---
@Composable
fun BlinkitApp() {
    val navController = rememberNavController()
    var loggedInUser by remember { mutableStateOf("") }
    val cart = remember { mutableStateMapOf<Product, Int>() }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { userIdentifier ->
                    loggedInUser = userIdentifier
                    navController.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            )
        }
        composable("home") {
            BlinkitHomeScreen(
                cart = cart,
                onCartClick = { navController.navigate("checkout") },
                onProfileClick = { navController.navigate("profile") },
                onSearchClick = { navController.navigate("search") },
                // NEW: Pass the category name to the navigator!
                onCategoryClick = { categoryName -> navController.navigate("category/$categoryName") }
            )
        }

        // --- NEW: DYNAMIC CATEGORY ROUTE ---
        // This catches the category name from the URL (e.g. "category/Fruits")
        composable("category/{categoryName}") { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            CategoryScreen(
                categoryName = categoryName,
                cart = cart,
                onBackClick = { navController.popBackStack() },
                onCartClick = { navController.navigate("checkout") }
            )
        }

        composable("search") {
            SearchScreen(cart = cart, onBackClick = { navController.popBackStack() }, onCartClick = { navController.navigate("checkout") })
        }
        composable("checkout") {
            CheckoutScreen(cart = cart, onBackClick = { navController.popBackStack() }, onPlaceOrder = { cart.clear(); navController.navigate("success") { popUpTo("home") } })
        }
        composable("success") {
            OrderSuccessScreen(onBackToHome = { navController.navigate("home") { popUpTo(0) } })
        }
        composable("profile") {
            ProfileScreen(user = loggedInUser, onBackClick = { navController.popBackStack() }, onLogoutClick = { loggedInUser = ""; cart.clear(); navController.navigate("login") { popUpTo(0) } })
        }
    }
}

// --- 5. NEW: CATEGORY AISLE SCREEN ---
@Composable
fun CategoryScreen(categoryName: String, cart: MutableMap<Product, Int>, onBackClick: () -> Unit, onCartClick: () -> Unit) {
    val totalItemsInCart = cart.values.sum()

    // LIVE FILTERING: Grab only products that match this specific category!
    val categoryProducts = allProducts.filter { it.category == categoryName }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        // App Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.background(Color.White).fillMaxWidth().padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBackClick) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back") }
                Text(text = categoryName, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
            BadgeBox(count = totalItemsInCart, onClick = onCartClick)
        }

        if (categoryProducts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("More items coming to $categoryName soon!", color = Color.Gray)
            }
        } else {
            // Display the items in a shopping grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), // 2 items per row
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categoryProducts) { product ->
                    ProductCard(
                        product = product,
                        quantity = cart[product] ?: 0,
                        onAddClick = { cart[product] = (cart[product] ?: 0) + 1 },
                        onRemoveClick = {
                            val currentQty = cart[product] ?: 0
                            if (currentQty <= 1) cart.remove(product) else cart[product] = currentQty - 1
                        },
                        isExpanded = true // A tiny flag we added to make cards look better in a grid
                    )
                }
            }
        }

        // Sticky Cart Button at bottom
        if (totalItemsInCart > 0) {
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Button(
                    onClick = onCartClick,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F))
                ) {
                    Text("View Cart ($totalItemsInCart items)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- 6. UPDATED HOME SCREEN ---
@Composable
fun BlinkitHomeScreen(cart: MutableMap<Product, Int>, onCartClick: () -> Unit, onProfileClick: () -> Unit, onSearchClick: () -> Unit, onCategoryClick: (String) -> Unit) {
    val totalItemsInCart = cart.values.sum()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onProfileClick() }) {
                Box(modifier = Modifier.size(40.dp).background(Color.LightGray, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, "Profile", tint = Color.White) }
                Spacer(modifier = Modifier.width(8.dp))
                Column { Text("Delivery in 10 minutes", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("Home - Mumbai, Maharashtra", color = Color.Gray, fontSize = 12.sp) }
            }
            BadgeBox(count = totalItemsInCart, onClick = onCartClick)
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = "", onValueChange = {}, placeholder = { Text("Search 'Milk'") }, leadingIcon = { Icon(Icons.Default.Search, "Search") },
            enabled = false, modifier = Modifier.fillMaxWidth().clickable { onSearchClick() }, shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(disabledBorderColor = Color.LightGray, disabledPlaceholderColor = Color.Gray, disabledLeadingIconColor = Color.Gray)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text("Bestsellers", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(allProducts.take(3)) { product ->
                ProductCard(
                    product = product, quantity = cart[product] ?: 0,
                    onAddClick = { cart[product] = (cart[product] ?: 0) + 1 },
                    onRemoveClick = { val currentQty = cart[product] ?: 0; if (currentQty <= 1) cart.remove(product) else cart[product] = currentQty - 1 }
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Shop by Category", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(allCategories) { category ->
                CategoryCard(
                    category = category,
                    onClick = { onCategoryClick(category.name) } // WIRE UP THE CLICK!
                )
            }
        }
    }
}

// --- CHECKOUT, SEARCH, LOGIN, PROFILE SCREENS (UNCHANGED) ---
@Composable
fun SearchScreen(cart: MutableMap<Product, Int>, onBackClick: () -> Unit, onCartClick: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    val totalItemsInCart = cart.values.sum()
    val filteredProducts = allProducts.filter { product -> product.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBackClick) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back") }
            OutlinedTextField(
                value = searchQuery, onValueChange = { searchQuery = it }, placeholder = { Text("Search for groceries...") },
                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, "Clear") } }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (filteredProducts.isEmpty() && searchQuery.isNotEmpty()) {
                item { Text("No products found for '$searchQuery'", color = Color.Gray) }
            } else {
                items(filteredProducts) { product ->
                    SearchItemRow(
                        product = product, quantity = cart[product] ?: 0,
                        onAddClick = { cart[product] = (cart[product] ?: 0) + 1 },
                        onRemoveClick = { val currentQty = cart[product] ?: 0; if (currentQty <= 1) cart.remove(product) else cart[product] = currentQty - 1 }
                    )
                }
            }
        }
        if (totalItemsInCart > 0) {
            Button(onClick = onCartClick, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F))) {
                Text("View Cart ($totalItemsInCart items)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CheckoutScreen(cart: MutableMap<Product, Int>, onBackClick: () -> Unit, onPlaceOrder: () -> Unit) {
    val itemTotal = cart.entries.sumOf { it.key.price * it.value }
    val totalItems = cart.values.sum()
    val deliveryFee = if (cart.isEmpty()) 0 else 15
    val grandTotal = itemTotal + deliveryFee
    var selectedPayment by remember { mutableStateOf("UPI") }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(Color.White).fillMaxWidth().padding(16.dp)) {
            IconButton(onClick = onBackClick) { Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(text = "Checkout", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }

        if (cart.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Your cart is empty!", fontSize = 18.sp, color = Color.Gray) }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location", tint = Color(0xFF0C831F))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column { Text("Delivering to Home", fontWeight = FontWeight.Bold, fontSize = 16.sp); Text("A-102, Sunshine Apartments, Mumbai, 400001", fontSize = 14.sp, color = Color.Gray) }
                        }
                    }
                }
                items(cart.entries.toList()) { entry -> CartItemRow(product = entry.key, quantity = entry.value) }
                item {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "Bill Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Item Total ($totalItems items):"); Text("₹$itemTotal") }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Delivery Fee:"); Text("₹$deliveryFee", color = Color.Gray) }
                            Divider(modifier = Modifier.padding(vertical = 12.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Grand Total:", fontWeight = FontWeight.Bold); Text("₹$grandTotal", fontWeight = FontWeight.Bold, color = Color(0xFF0C831F)) }
                        }
                    }
                }
                item {
                    Text(text = "Payment Method", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column {
                            PaymentRow("UPI (GPay, PhonePe)", selectedPayment) { selectedPayment = "UPI" }
                            Divider()
                            PaymentRow("Credit / Debit Card", selectedPayment) { selectedPayment = "Card" }
                            Divider()
                            PaymentRow("Cash on Delivery", selectedPayment) { selectedPayment = "COD" }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            Surface(shadowElevation = 8.dp, color = Color.White) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("Pay Using $selectedPayment", fontSize = 12.sp, color = Color.Gray); Text("₹$grandTotal", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                    Button(onClick = onPlaceOrder, modifier = Modifier.height(50.dp).width(160.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F)), shape = RoundedCornerShape(12.dp)) { Text("Place Order", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(onBackToHome: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0C831F)).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color.White, modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Order Placed!", fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Your groceries will arrive in 10 minutes.", fontSize = 16.sp, color = Color.White, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = onBackToHome, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
            Text("Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0C831F))
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var inputText by remember { mutableStateOf("") }
    var isEmailMode by remember { mutableStateOf(false) }
    val isInputValid = if (isEmailMode) inputText.contains("@") && inputText.contains(".") && inputText.length > 5 else inputText.length == 10

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("blinkit", fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, color = Color(0xFFF8CB46))
        Text("India's last minute app", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(48.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Log in or Sign up", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = inputText, onValueChange = { if (isEmailMode) inputText = it else if (it.all { c -> c.isDigit() } && it.length <= 10) inputText = it },
                    label = { Text(if (isEmailMode) "Email Address" else "Phone Number") }, prefix = if (!isEmailMode) { { Text("+91 ") } } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = if (isEmailMode) KeyboardType.Email else KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), isError = inputText.isNotEmpty() && !isInputValid
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onLoginSuccess(if (isEmailMode) inputText else "+91 $inputText") }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F)), enabled = isInputValid) { Text(if (isEmailMode) "Continue with Email" else "Continue with Phone", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                TextButton(onClick = { isEmailMode = !isEmailMode; inputText = "" }) { Text(if (isEmailMode) "Use Phone Number instead" else "Use Email ID instead", color = Color(0xFF0C831F), fontWeight = FontWeight.Medium) }
            }
        }
    }
}

@Composable
fun ProfileScreen(user: String, onBackClick: () -> Unit, onLogoutClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(Color.White).fillMaxWidth().padding(16.dp)) {
            IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("My Profile", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(60.dp).background(Color(0xFFFFF4E6), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, "Profile", tint = Color(0xFFE59C15), modifier = Modifier.size(32.dp)) }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column { Text("My Account", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(user, color = Color.Gray, fontSize = 14.sp) }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onLogoutClick, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEAEA))) { Text("Log Out", color = Color.Red, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

// --- DESIGN COMPONENTS ---
@Composable
fun PaymentRow(method: String, selectedMethod: String, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(method, fontSize = 16.sp, fontWeight = if (method == selectedMethod) FontWeight.Bold else FontWeight.Normal)
        RadioButton(selected = (method == selectedMethod), onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0C831F)))
    }
}

@Composable
fun SearchItemRow(product: Product, quantity: Int, onAddClick: () -> Unit, onRemoveClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(model = product.imageUrl, contentDescription = product.name, modifier = Modifier.size(50.dp).background(Color.LightGray, RoundedCornerShape(8.dp)))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) { Text(product.name, fontWeight = FontWeight.Medium, fontSize = 16.sp); Text("₹${product.price}", color = Color.Gray, fontSize = 14.sp) }
        if (quantity == 0) {
            Button(onClick = onAddClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F)), contentPadding = PaddingValues(0.dp), modifier = Modifier.height(32.dp).width(60.dp)) { Text("ADD", fontSize = 12.sp) }
        } else {
            Row(modifier = Modifier.height(32.dp).width(80.dp).background(Color(0xFF0C831F), RoundedCornerShape(16.dp)), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Text("-", color = Color.White, modifier = Modifier.clickable { onRemoveClick() }.padding(8.dp)); Text("$quantity", color = Color.White); Text("+", color = Color.White, modifier = Modifier.clickable { onAddClick() }.padding(8.dp))
            }
        }
    }
}

// UPGRADED: Added a flag to make it responsive inside Grid vs Row
@Composable
fun ProductCard(product: Product, quantity: Int, onAddClick: () -> Unit, onRemoveClick: () -> Unit, isExpanded: Boolean = false) {
    val cardModifier = if (isExpanded) Modifier.fillMaxWidth().height(180.dp) else Modifier.width(130.dp).height(160.dp)
    Card(modifier = cardModifier, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.padding(8.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            AsyncImage(model = product.imageUrl, contentDescription = product.name, modifier = Modifier.fillMaxWidth().height(if (isExpanded) 80.dp else 60.dp))
            Text(product.name, fontWeight = FontWeight.Medium, fontSize = 14.sp, maxLines = 1)
            Text("₹${product.price}", fontSize = 12.sp, color = Color.Gray)
            if (quantity == 0) {
                Button(onClick = onAddClick, modifier = Modifier.fillMaxWidth().height(36.dp), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0C831F))) { Text("ADD", fontSize = 12.sp) }
            } else {
                Row(modifier = Modifier.fillMaxWidth().height(36.dp).background(Color(0xFF0C831F), RoundedCornerShape(20.dp)), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Text("-", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onRemoveClick() }.padding(horizontal = 12.dp))
                    Text("$quantity", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("+", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onAddClick() }.padding(horizontal = 12.dp))
                }
            }
        }
    }
}

@Composable
fun CartItemRow(product: Product, quantity: Int) {
    Row(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        AsyncImage(model = product.imageUrl, contentDescription = product.name, modifier = Modifier.size(50.dp).background(Color.LightGray, RoundedCornerShape(8.dp)))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) { Text(product.name, fontWeight = FontWeight.Medium, fontSize = 16.sp); Text("₹${product.price} x $quantity", color = Color.Gray, fontSize = 14.sp) }
    }
}

@Composable
fun BadgeBox(count: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.background(Color(0xFF0C831F), RoundedCornerShape(8.dp)).clickable { onClick() }.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text("Cart: $count", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

// UPGRADED CATEGORY CARD: NOW CLICKABLE
@Composable
fun CategoryCard(category: Category, onClick: () -> Unit) {
    Card(
        modifier = Modifier.height(110.dp).clickable { onClick() }, // Click triggers the aisle load!
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F8F8)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
            AsyncImage(model = category.imageUrl, contentDescription = category.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFFEAEAEE)))
            Text(text = category.name, fontWeight = FontWeight.Medium, fontSize = 12.sp, textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp))
        }
    }
}