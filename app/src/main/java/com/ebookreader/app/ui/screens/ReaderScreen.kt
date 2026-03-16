package com.ebookreader.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ebookreader.app.ui.viewmodel.ReaderViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookId: String,
    navController: NavController,
    viewModel: ReaderViewModel = hiltViewModel()
) {
    val book by viewModel.book.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val currentPage by viewModel.currentPage.collectAsState()
    val totalPages by viewModel.totalPages.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val isImmersiveMode by viewModel.isImmersiveMode.collectAsState()
    
    var showControls by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main reading area with page-turn animation
        PageTurnReader(
            currentPage = currentPage,
            totalPages = totalPages,
            fontSize = fontSize,
            brightness = brightness,
            onPageChange = { newPage ->
                viewModel.setCurrentPage(newPage)
            },
            onTap = { showControls = !showControls }
        )

        // Top and bottom controls (hidden in immersive mode)
        if (showControls && !isImmersiveMode) {
            // Top bar
            TopAppBar(
                title = { Text(book?.title ?: "Reading") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Add bookmark */ }) {
                        Icon(Icons.Default.Bookmark, contentDescription = "Bookmark")
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                modifier = Modifier.alpha(0.95f)
            )

            // Bottom controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                    .padding(16.dp)
            ) {
                // Progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$currentPage",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { viewModel.setCurrentPage(it.toInt()) },
                        valueRange = 1f..totalPages.toFloat(),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    Text(
                        text = "$totalPages",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // Reading progress percentage
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "${(progress * 100).toInt()}% Complete",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Reader settings dialog
        if (showSettings) {
            ReaderSettingsDialog(
                fontSize = fontSize,
                brightness = brightness,
                onFontSizeChange = { viewModel.setFontSize(it) },
                onBrightnessChange = { viewModel.setBrightness(it) },
                onDismiss = { showSettings = false }
            )
        }
    }
}

@Composable
fun PageTurnReader(
    currentPage: Int,
    totalPages: Int,
    fontSize: Int,
    brightness: Float,
    onPageChange: (Int) -> Unit,
    onTap: () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = brightness))
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (offsetX > 100 && currentPage > 1) {
                            onPageChange(currentPage - 1)
                        } else if (offsetX < -100 && currentPage < totalPages) {
                            onPageChange(currentPage + 1)
                        }
                        offsetX = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        offsetX += dragAmount
                    }
                )
            }
    ) {
        // Current page content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
                .graphicsLayer {
                    translationX = animatedOffset
                    rotationY = animatedOffset / 20f
                }
        ) {
            Text(
                text = "Page $currentPage",
                fontSize = fontSize.sp,
                fontFamily = FontFamily.Serif,
                lineHeight = (fontSize * 1.5).sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = getSamplePageContent(currentPage),
                fontSize = fontSize.sp,
                fontFamily = FontFamily.Serif,
                lineHeight = (fontSize * 1.5).sp
            )
        }
    }
}

@Composable
fun ReaderSettingsDialog(
    fontSize: Int,
    brightness: Float,
    onFontSizeChange: (Int) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reading Settings") },
        text = {
            Column {
                Text("Font Size")
                Slider(
                    value = fontSize.toFloat(),
                    onValueChange = { onFontSizeChange(it.toInt()) },
                    valueRange = 12f..32f,
                    steps = 10
                )
                Text("$fontSize sp")

                Spacer(modifier = Modifier.height(16.dp))

                Text("Brightness")
                Slider(
                    value = brightness,
                    onValueChange = onBrightnessChange,
                    valueRange = 0.3f..1f
                )
                Text("${(brightness * 100).toInt()}%")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

// Sample content generator (replace with actual ebook parser)
fun getSamplePageContent(page: Int): String {
    return """
        This is the content of page $page.
        
        Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat.
        
        Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.
        
        Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque laudantium, totam rem aperiam, eaque ipsa quae ab illo inventore veritatis et quasi architecto beatae vitae dicta sunt explicabo.
    """.trimIndent()
}
