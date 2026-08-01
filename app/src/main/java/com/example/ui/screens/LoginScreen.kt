package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.StoreEntity
import com.example.ui.components.HeaderBanner
import com.example.ui.theme.Navy900
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    activeStores: List<StoreEntity>
) {
    val authState by authViewModel.authState.collectAsState()

    var isAdminTab by remember { mutableStateOf(false) }
    var selectedStoreId by remember { mutableStateOf("") }
    var storeDropdownExpanded by remember { mutableStateOf(false) }

    var userIdInput by remember { mutableStateOf("Fynd08") }
    var passwordInput by remember { mutableStateOf("54321") }
    var passwordVisible by remember { mutableStateOf(false) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val isStoreError = attemptedSubmit && !isAdminTab && selectedStoreId.isBlank()
    val isUserIdError = attemptedSubmit && userIdInput.trim().isEmpty()
    val isPasswordError = attemptedSubmit && passwordInput.trim().isEmpty()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            HeaderBanner(
                title = "STYLE BAAZAR",
                subtitle = "FYND ORDER PERFORMANCE TRACKER",
                clusterTag = "Sandy Sir Cluster | Online Order Target vs Achievement"
            )

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Portal Access",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Tab selector for Store User vs Admin
                        TabRow(
                            selectedTabIndex = if (isAdminTab) 1 else 0,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = RoyalBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .testTag("login_tab_row")
                        ) {
                            Tab(
                                selected = !isAdminTab,
                                onClick = {
                                    isAdminTab = false
                                    userIdInput = "Fynd08"
                                    passwordInput = "54321"
                                    attemptedSubmit = false
                                    authViewModel.clearError()
                                },
                                text = { Text("STORE USER", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            )
                            Tab(
                                selected = isAdminTab,
                                onClick = {
                                    isAdminTab = true
                                    userIdInput = "Admin"
                                    passwordInput = "admin123"
                                    attemptedSubmit = false
                                    authViewModel.clearError()
                                },
                                text = { Text("ADMIN ACCESS", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (!isAdminTab) {
                            // Store Selector Dropdown
                            Text(
                                text = "Select Store *",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isStoreError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = activeStores.find { it.storeId == selectedStoreId }?.let { "${it.storeName} (${it.storeId})" } ?: "Select Store Name",
                                    onValueChange = {},
                                    readOnly = true,
                                    isError = isStoreError,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("store_dropdown_trigger"),
                                    leadingIcon = { Icon(Icons.Default.Store, contentDescription = "Store") },
                                    trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown") },
                                    enabled = false,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = if (selectedStoreId.isEmpty()) Color.Gray else Navy900,
                                        disabledBorderColor = if (isStoreError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                                        disabledLeadingIconColor = if (isStoreError) MaterialTheme.colorScheme.error else RoyalBlue,
                                        disabledTrailingIconColor = if (isStoreError) MaterialTheme.colorScheme.error else Navy900
                                    )
                                )

                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { storeDropdownExpanded = true }
                                )

                                DropdownMenu(
                                    expanded = storeDropdownExpanded,
                                    onDismissRequest = { storeDropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                ) {
                                    activeStores.forEach { store ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(store.storeName, fontWeight = FontWeight.Bold)
                                                    Text("Store ID: ${store.storeId} | Type: ${store.storeType}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            },
                                            onClick = {
                                                selectedStoreId = store.storeId
                                                storeDropdownExpanded = false
                                                authViewModel.clearError()
                                            }
                                        )
                                    }
                                }
                            }
                            if (isStoreError) {
                                Text(
                                    text = "Please select a store to proceed",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // User ID
                        Text(
                            text = "User ID *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUserIdError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = userIdInput,
                            onValueChange = {
                                userIdInput = it
                                authViewModel.clearError()
                            },
                            isError = isUserIdError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("username_input"),
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                            placeholder = { Text("Enter User ID") },
                            singleLine = true
                        )
                        if (isUserIdError) {
                            Text(
                                text = "User ID is required",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Password
                        Text(
                            text = "Password *",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPasswordError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it
                                authViewModel.clearError()
                            },
                            isError = isPasswordError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("password_input"),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Password"
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true
                        )
                        if (isPasswordError) {
                            Text(
                                text = "Password is required",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }

                        if (authState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = authState.errorMessage ?: "",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                attemptedSubmit = true
                                authViewModel.login(
                                    userIdInput = userIdInput,
                                    passwordInput = passwordInput,
                                    selectedStoreId = if (isAdminTab) null else selectedStoreId,
                                    isAdminMode = isAdminTab
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            enabled = !authState.isLoading
                        ) {
                            if (authState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (isAdminTab) "LOGIN AS ADMIN" else "LOGIN TO STORE",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Credentials Cheat-Sheet Card for User Convenience
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "💡 Quick Access Credentials:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Store User: Select Store, User ID: Fynd08, Password: 54321\n• Admin: Admin Access tab, User ID: Admin, Password: admin123",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
