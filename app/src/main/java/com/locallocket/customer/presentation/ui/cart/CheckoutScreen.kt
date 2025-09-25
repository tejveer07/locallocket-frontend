package com.locallocket.customer.presentation.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import com.locallocket.customer.presentation.viewmodel.CheckoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onNavigateBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var deliveryAddress by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var specialInstructions by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("COD") }

    // Validation states
    var phoneError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadCheckoutData()
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            scope.launch {
                snackbarHostState.showSnackbar(error)
            }
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.orderCreated) {
        if (state.orderCreated) {
            onOrderPlaced()
        }
    }

    // Form validation function
    fun validateForm(): Boolean {
        var isValid = true

        // Validate phone number
        phoneError = validatePhoneNumber(customerPhone)
        if (phoneError != null) isValid = false

        // Validate address
        if (deliveryAddress.trim().length < 10) {
            addressError = "Please provide a complete delivery address (minimum 10 characters)"
            isValid = false
        } else {
            addressError = null
        }

        return isValid
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            state.cart?.let { cart ->
                // Order Summary
                item {
                    OrderSummaryCard(cart = cart)
                }

                // Delivery Address
                item {
                    DeliveryAddressCard(
                        deliveryAddress = deliveryAddress,
                        onAddressChange = {
                            deliveryAddress = it
                            if (addressError != null) addressError = null
                        },
                        addressError = addressError
                    )
                }

                // Customer Phone with Validation
                item {
                    CustomerPhoneCard(
                        customerPhone = customerPhone,
                        onPhoneChange = {
                            customerPhone = it
                            if (phoneError != null) phoneError = null
                        },
                        phoneError = phoneError
                    )
                }

                // Special Instructions
                item {
                    SpecialInstructionsCard(
                        specialInstructions = specialInstructions,
                        onInstructionsChange = { specialInstructions = it }
                    )
                }

                // Payment Method
                item {
                    PaymentMethodCard(
                        selectedPaymentMethod = selectedPaymentMethod,
                        onPaymentMethodChange = { selectedPaymentMethod = it }
                    )
                }

                // Place Order Button
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "₹${cart.totalAmount}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (validateForm()) {
                                        viewModel.createOrder(
                                            deliveryAddress = deliveryAddress,
                                            customerPhone = customerPhone,
                                            specialInstructions = specialInstructions.takeIf { it.isNotBlank() }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                enabled = !state.isCreatingOrder,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                if (state.isCreatingOrder) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Placing Order...")
                                } else {
                                    Icon(
                                        Icons.Default.ShoppingCart,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Place Order",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerPhoneCard(
    customerPhone: String,
    onPhoneChange: (String) -> Unit,
    phoneError: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Phone, contentDescription = "Phone")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Contact Number",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = customerPhone,
                onValueChange = { newValue ->
                    // Only allow digits and limit to 10 characters
                    val filtered = newValue.filter { it.isDigit() }.take(10)
                    onPhoneChange(filtered)
                },
                label = { Text("Mobile Number") },
                placeholder = { Text("Enter 10-digit mobile number") },
                prefix = { Text("+91 ") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                ),
                isError = phoneError != null,
                supportingText = phoneError?.let { error ->
                    {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null)
                },
                trailingIcon = if (customerPhone.length == 10 && phoneError == null) {
                    {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Valid",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Helper text
            if (phoneError == null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "We'll use this number for order updates and delivery coordination",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeliveryAddressCard(
    deliveryAddress: String,
    onAddressChange: (String) -> Unit,
    addressError: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = "Location")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Delivery Address",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = deliveryAddress,
                onValueChange = onAddressChange,
                label = { Text("Complete delivery address") },
                placeholder = { Text("House/Flat No., Street, Area, Landmark") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                isError = addressError != null,
                supportingText = addressError?.let { error ->
                    {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                trailingIcon = if (deliveryAddress.length >= 10 && addressError == null) {
                    {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Valid",
                            tint = Color(0xFF4CAF50)
                        )
                    }
                } else null,
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun OrderSummaryCard(cart: com.locallocket.customer.data.model.CartResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Order Summary",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("From: ${cart.vendorShopName ?: "Vendor"}")
            Text("Items: ${cart.totalItems}")
            Text("Total: ₹${cart.totalAmount}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpecialInstructionsCard(
    specialInstructions: String,
    onInstructionsChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Special Instructions (Optional)",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = specialInstructions,
                onValueChange = onInstructionsChange,
                placeholder = { Text("Any special delivery instructions...") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
        }
    }
}

@Composable
private fun PaymentMethodCard(
    selectedPaymentMethod: String,
    onPaymentMethodChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Payment, contentDescription = "Payment")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cash on Delivery (Primary)
            PaymentOptionItem(
                emoji = "💵",
                title = "Cash on Delivery",
                subtitle = "Pay when your order is delivered",
                value = "COD",
                selectedValue = selectedPaymentMethod,
                onSelect = onPaymentMethodChange,
                isRecommended = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // UPI (Coming Soon)
            PaymentOptionItem(
                emoji = "📱",
                title = "UPI Payment",
                subtitle = "PhonePe, GPay, Paytm (Coming Soon)",
                value = "UPI",
                selectedValue = selectedPaymentMethod,
                onSelect = onPaymentMethodChange,
                isEnabled = false,
                isComingSoon = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Online Payment (Coming Soon)
            PaymentOptionItem(
                emoji = "💳",
                title = "Online Payment",
                subtitle = "Card, Net Banking (Coming Soon)",
                value = "ONLINE",
                selectedValue = selectedPaymentMethod,
                onSelect = onPaymentMethodChange,
                isEnabled = false,
                isComingSoon = true
            )
        }
    }
}

@Composable
private fun PaymentOptionItem(
    emoji: String,
    title: String,
    subtitle: String,
    value: String,
    selectedValue: String,
    onSelect: (String) -> Unit,
    isEnabled: Boolean = true,
    isRecommended: Boolean = false,
    isComingSoon: Boolean = false
) {
    val isSelected = selectedValue == value

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = { if (isEnabled) onSelect(value) },
                enabled = isEnabled
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    !isEnabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.outline
                },
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                color = when {
                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    !isEnabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Emoji Icon
        Text(
            text = emoji,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.width(40.dp),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.width(16.dp))

        // Payment Details
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isEnabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                )

                // Recommended Badge
                if (isRecommended) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF4CAF50).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "Recommended",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFF4CAF50)
                        )
                    }
                }

                // Coming Soon Badge
                if (isComingSoon) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFF9800).copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "Coming Soon",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFFFF9800)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (isEnabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                }
            )
        }

        // Radio Button
        RadioButton(
            selected = isSelected,
            onClick = { if (isEnabled) onSelect(value) },
            enabled = isEnabled,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = if (isEnabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                }
            )
        )
    }
}

// Mobile Number Validation Function
private fun validatePhoneNumber(phone: String): String? {
    return when {
        phone.isBlank() -> "Mobile number is required"
        phone.length < 10 -> "Mobile number must be 10 digits"
        phone.length > 10 -> "Mobile number cannot exceed 10 digits"
        !phone.all { it.isDigit() } -> "Mobile number should contain only digits"
        !isValidIndianMobileNumber(phone) -> "Please enter a valid Indian mobile number"
        else -> null
    }
}

// Indian Mobile Number Pattern Validation
private fun isValidIndianMobileNumber(phone: String): Boolean {
    if (phone.length != 10) return false

    // Indian mobile numbers start with 6, 7, 8, or 9
    val validStartDigits = listOf('6', '7', '8', '9')
    return phone.first() in validStartDigits
}