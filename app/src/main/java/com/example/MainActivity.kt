package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.Screen
import com.example.viewmodel.ThreadCraftViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: ThreadCraftViewModel = viewModel()
        val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
        val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()

        // Count total quantity of items in the cart to show as a badge on the Bottom Bar!
        val cartBadgeCount = cartItems.sumOf { it.quantity }

        // Decide if bottom navigation bar should be visible
        val showBottomBar = currentScreen !is Screen.Splash &&
                currentScreen !is Screen.Login &&
                currentScreen !is Screen.Checkout &&
                currentScreen !is Screen.OrderTracking

        Scaffold(
          bottomBar = {
            if (showBottomBar) {
              BottomNavigationBar(
                currentScreen = currentScreen,
                cartBadgeCount = cartBadgeCount,
                onTabClick = { tab ->
                  viewModel.navigateTo(tab)
                }
              )
            }
          },
          modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(
                bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp,
                top = innerPadding.calculateTopPadding()
              )
          ) {
            // Animate transitions between screens for premium mobile-first responsiveness
            AnimatedContent(
              targetState = currentScreen,
              transitionSpec = {
                fadeIn() togetherWith fadeOut()
              },
              label = "ScreenTransition"
            ) { screen ->
              when (screen) {
                is Screen.Splash -> SplashScreen(viewModel = viewModel)
                is Screen.Login -> LoginScreen(viewModel = viewModel)
                is Screen.Home -> HomeScreen(viewModel = viewModel)
                is Screen.ProductDetail -> ProductDetailScreen(
                  product = screen.product,
                  viewModel = viewModel
                )
                is Screen.CustomDesign -> CustomDesignScreen(viewModel = viewModel)
                is Screen.Wishlist -> WishlistScreen(viewModel = viewModel)
                is Screen.Cart -> CartScreen(viewModel = viewModel)
                is Screen.Checkout -> CheckoutScreen(viewModel = viewModel)
                is Screen.OrderTracking -> OrderTrackingScreen(
                  orderId = screen.orderId,
                  viewModel = viewModel
                )
                is Screen.Profile -> ProfileScreen(viewModel = viewModel)
                is Screen.About -> AboutScreen(viewModel = viewModel)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun BottomNavigationBar(
  currentScreen: Screen,
  cartBadgeCount: Int,
  onTabClick: (Screen) -> Unit
) {
  // Navigation bar adhering to Material 3 bottom navigation styling
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.background,
    tonalElevation = 8.dp,
    modifier = Modifier
      .navigationBarsPadding() // Safely respect device navigation gestures
      .testTag("app_bottom_bar")
  ) {
    val items = listOf(
      NavigationTabItem(
        screen = Screen.Home,
        icon = Icons.Default.Home,
        label = "Home"
      ),
      NavigationTabItem(
        screen = Screen.CustomDesign(null),
        icon = Icons.Default.AutoAwesome,
        label = "Studio"
      ),
      NavigationTabItem(
        screen = Screen.Wishlist,
        icon = Icons.Default.Favorite,
        label = "Saved"
      ),
      NavigationTabItem(
        screen = Screen.Cart,
        icon = Icons.Default.ShoppingCart,
        label = "Cart",
        badgeCount = cartBadgeCount
      ),
      NavigationTabItem(
        screen = Screen.Profile,
        icon = Icons.Default.Person,
        label = "Profile"
      )
    )

    items.forEach { tab ->
      // Check if this tab matches the current active screen class type
      val isSelected = when (tab.screen) {
        is Screen.Home -> currentScreen is Screen.Home || currentScreen is Screen.ProductDetail
        is Screen.CustomDesign -> currentScreen is Screen.CustomDesign
        is Screen.Wishlist -> currentScreen is Screen.Wishlist
        is Screen.Cart -> currentScreen is Screen.Cart
        is Screen.Profile -> currentScreen is Screen.Profile
        else -> false
      }

      NavigationBarItem(
        selected = isSelected,
        onClick = { onTabClick(tab.screen) },
        icon = {
          Box {
            Icon(
              imageVector = tab.icon,
              contentDescription = tab.label
            )
            // Draw a badge over the shopping cart tab if there are items!
            if (tab.badgeCount > 0) {
              Box(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .offset(x = 6.dp, y = (-6).dp)
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(Color.Red),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "${tab.badgeCount}",
                  color = Color.White,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        },
        label = {
          Text(
            tab.label.uppercase(),
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.onPrimary,
          indicatorColor = MaterialTheme.colorScheme.primary,
          unselectedIconColor = Color.Gray,
          unselectedTextColor = Color.Gray,
          selectedTextColor = MaterialTheme.colorScheme.primary
        )
      )
    }
  }
}

data class NavigationTabItem(
  val screen: Screen,
  val icon: ImageVector,
  val label: String,
  val badgeCount: Int = 0
)

