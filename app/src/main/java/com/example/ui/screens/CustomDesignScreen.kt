package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.Product
import com.example.viewmodel.Screen
import com.example.viewmodel.ThreadCraftViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDesignScreen(
    viewModel: ThreadCraftViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    // Observe ViewModel customizer states
    val customText by viewModel.customTshirtText.collectAsStateWithLifecycle()
    val customTextColor by viewModel.customTshirtTextColor.collectAsStateWithLifecycle()
    val customTshirtColor by viewModel.customTshirtColor.collectAsStateWithLifecycle()
    val customFontName by viewModel.customTshirtTextFont.collectAsStateWithLifecycle()
    val customTextSize by viewModel.customTshirtTextSize.collectAsStateWithLifecycle()
    val customShirtSize by viewModel.customTshirtSize.collectAsStateWithLifecycle()

    val geminiPrompt by viewModel.geminiPrompt.collectAsStateWithLifecycle()
    val geminiLoading by viewModel.geminiLoading.collectAsStateWithLifecycle()

    // Color definitions
    val tshirtColors = listOf(
        "#000000" to "Midnight Black",
        "#FFFFFF" to "Pure White",
        "#8E8E93" to "Ash Gray",
        "#1C1C1E" to "Carbon Black",
        "#CCFF00" to "Volt Green",
        "#EF4444" to "Hyper Red"
    )

    val textColors = listOf(
        "#CCFF00" to "Volt Green",
        "#FFFFFF" to "White",
        "#000000" to "Black",
        "#EF4444" to "Red",
        "#3B82F6" to "Neon Blue",
        "#F59E0B" to "Cyber Yellow"
    )

    val fontFamilies = listOf(
        "Bebas Neue" to FontFamily.SansSerif,
        "Serif Elite" to FontFamily.Serif,
        "Cyber Mono" to FontFamily.Monospace,
        "Graffiti Tag" to FontFamily.Cursive
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "DESIGN STUDIO",
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        Toast.makeText(context, "Design Shared! Link copied to clipboard.", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share design")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.testTag("custom_design_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Interactive 3D-Like T-Shirt Canvas Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Background subtle cyber gird
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                            RoundedCornerShape(24.dp)
                        )
                )

                // Vector Custom T-Shirt Render
                Box(
                    modifier = Modifier
                        .size(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val activeFabricColor = Color(android.graphics.Color.parseColor(customTshirtColor))
                    val activeTextColor = Color(android.graphics.Color.parseColor(customTextColor))

                    // Draw the custom T-Shirt shape
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        val tshirtPath = Path().apply {
                            // Collar neck starting point
                            moveTo(w * 0.35f, h * 0.12f)
                            // Neck hollow curve
                            quadraticTo(w * 0.5f, h * 0.17f, w * 0.65f, h * 0.12f)
                            // Right shoulder
                            lineTo(w * 0.82f, h * 0.16f)
                            // Right sleeve outer
                            lineTo(w * 0.94f, h * 0.38f)
                            // Right sleeve opening
                            lineTo(w * 0.83f, h * 0.44f)
                            // Right underarm inner
                            lineTo(w * 0.76f, h * 0.36f)
                            // Right body down
                            lineTo(w * 0.76f, h * 0.88f)
                            // Bottom hem line
                            lineTo(w * 0.24f, h * 0.88f)
                            // Left body up
                            lineTo(w * 0.24f, h * 0.36f)
                            // Left underarm inner
                            lineTo(w * 0.17f, h * 0.44f)
                            // Left sleeve opening
                            lineTo(w * 0.06f, h * 0.38f)
                            // Left shoulder outer
                            lineTo(w * 0.18f, h * 0.16f)
                            close()
                        }

                        // Fill fabric color
                        drawPath(tshirtPath, color = activeFabricColor)

                        // Outline contour border for vector cartoon aesthetic
                        drawPath(
                            tshirtPath,
                            color = if (customTshirtColor == "#FFFFFF") Color.Black else Color.White.copy(alpha = 0.2f),
                            style = Stroke(width = 4f)
                        )

                        // Outer bold shadow contour
                        drawPath(
                            tshirtPath,
                            color = Color.Black.copy(alpha = 0.15f),
                            style = Stroke(width = 8f)
                        )

                        // Draw sleeve seams
                        drawLine(
                            color = Color.Black.copy(alpha = 0.15f),
                            start = androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.36f),
                            end = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.16f),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color.Black.copy(alpha = 0.15f),
                            start = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.36f),
                            end = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.16f),
                            strokeWidth = 3f
                        )
                    }

                    // T-Shirt Print chest area overlay
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .offset(y = (-5).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val activeTextFontFamily = fontFamilies.find { it.first == customFontName }?.second ?: FontFamily.SansSerif
                        val activeTextColorColor = Color(android.graphics.Color.parseColor(customTextColor))

                        Text(
                            text = customText.uppercase(),
                            color = activeTextColorColor,
                            fontFamily = activeTextFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = (customTextSize * 0.72f).sp,
                            lineHeight = (customTextSize * 0.85f).sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(2.dp)
                        )
                    }
                }

                // Info sticker indicator of custom mode
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "SIZE: $customShirtSize",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Customization Options Panel Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(24.dp)
            ) {

                // Option 1: Base T-Shirt Fabric Colors
                Text(
                    "FABRIC COLOR",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    tshirtColors.forEach { (hex, name) ->
                        val colorVal = Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colorVal)
                                .border(
                                    width = if (customTshirtColor == hex) 3.dp else 1.dp,
                                    color = if (customTshirtColor == hex) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.updateCustomColor(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (customTshirtColor == hex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Option 2: Print Text Customizer
                Text(
                    "PRINTED TEXT",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = customText,
                    onValueChange = { viewModel.updateCustomText(it) },
                    modifier = Modifier.fillMaxWidth().testTag("custom_text_input"),
                    placeholder = { Text("Type custom words...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    trailingIcon = {
                        if (customText.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateCustomText("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Option 3: Gemini AI Text Copilot
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "AI",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "GEMINI AI SLOGAN GENERATOR",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Type any vibe or concept (e.g. 'retro coder', 'urdu peace', 'tech streetwear') and let Gemini write a custom typography quote for your shirt.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = geminiPrompt,
                                onValueChange = { viewModel.updateGeminiPrompt(it) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_prompt_input"),
                                placeholder = { Text("Vibe, e.g., Street rebel") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    keyboardController?.hide()
                                    viewModel.triggerGeminiTextGeneration()
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary
                                )
                            )

                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.triggerGeminiTextGeneration()
                                },
                                modifier = Modifier.height(56.dp).testTag("ai_generate_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                if (geminiLoading) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Icon(Icons.Default.Send, contentDescription = "Generate")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Option 4: Print Color Palette
                Text(
                    "PRINT COLOR",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    textColors.forEach { (hex, name) ->
                        val colorVal = Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colorVal)
                                .border(
                                    width = if (customTextColor == hex) 3.dp else 1.dp,
                                    color = if (customTextColor == hex) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.updateCustomTextColor(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (customTextColor == hex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = if (hex == "#FFFFFF") Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Option 5: Custom Typography Fonts
                Text(
                    "CHOOSE TYPOGRAPHY FONT",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    fontFamilies.forEach { (name, family) ->
                        val isSelected = name == customFontName
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .clickable { viewModel.updateCustomTextFont(name) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Aa",
                                fontFamily = family,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Option 6: Text Size Slider
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "PRINT SIZE SCALE",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${customTextSize.toInt()} SP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = customTextSize,
                    onValueChange = { viewModel.updateCustomTextSize(it) },
                    valueRange = 14f..36f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Option 7: T-Shirt Fit/Size Chips
                Text(
                    "CHOOSE T-SHIRT FIT SIZE",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("S", "M", "L", "XL", "XXL").forEach { size ->
                        val isSelected = size == customShirtSize
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.updateCustomShirtSize(size) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = size,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Add Custom T-Shirt to Shopping Cart Button
                Button(
                    onClick = {
                        viewModel.addCustomToCart(
                            productId = "custom-pod-shirt",
                            title = "CUSTOM PRINTED T-SHIRT",
                            price = 39.99,
                            color = tshirtColors.find { it.first == customTshirtColor }?.second ?: "Custom Fabric",
                            size = customShirtSize,
                            customText = customText,
                            customTextColor = textColors.find { it.first == customTextColor }?.second ?: "Custom Text Color",
                            customTextFont = customFontName,
                            customTextSize = customTextSize
                        )
                        Toast.makeText(context, "Added custom design to shopping cart!", Toast.LENGTH_SHORT).show()
                        viewModel.navigateTo(Screen.Cart)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("add_custom_to_cart_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "ADD TO CART ($39.99)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}
