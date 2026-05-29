package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MediaInfo
import com.example.data.model.QualityOption
import com.example.ui.theme.*
import com.example.ui.viewmodel.AnalyzeState
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val analyzeState by viewModel.analyzeState.collectAsState()
    var urlInput by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    
    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                HeaderSection()
            }
            item {
                InputSection(
                    urlInput = urlInput,
                    onUrlChange = { urlInput = it },
                    onPaste = { /* Mock paste functionality, would use ClipboardManager */ },
                    onAnalyze = { viewModel.analyzeUrl(urlInput) },
                    isLoading = analyzeState is AnalyzeState.Loading
                )
            }
            item {
                PlatformsSection()
            }
        }
        
        // Handling Analyze State
        if (analyzeState is AnalyzeState.Success) {
            val mediaInfo = (analyzeState as AnalyzeState.Success).mediaInfo
            ModalBottomSheet(
                onDismissRequest = { viewModel.resetAnalyzeState() },
                sheetState = sheetState,
                containerColor = DarkGray,
                contentColor = White,
                dragHandle = { BottomSheetDefaults.DragHandle(color = TextGray) }
            ) {
                MediaOptionsBottomSheet(
                    mediaInfo = mediaInfo,
                    onDownloadClick = { quality ->
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                viewModel.startDownload(mediaInfo, quality)
                            }
                        }
                    }
                )
            }
        } else if (analyzeState is AnalyzeState.Error) {
            // Show simple snackbar or text in a real app, mock it for now
            val errorMsg = (analyzeState as AnalyzeState.Error).message
            LaunchedEffect(errorMsg) {
                // mock show toast
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp)) {
        Text(
            text = "VidNova",
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            color = White,
            style = MaterialTheme.typography.displayMedium
        )
        Text(
            text = "Next-Gen Downloader",
            fontSize = 18.sp,
            color = Cyan,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun InputSection(
    urlInput: String,
    onUrlChange: (String) -> Unit,
    onPaste: () -> Unit,
    onAnalyze: () -> Unit,
    isLoading: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        OutlinedTextField(
            value = urlInput,
            onValueChange = onUrlChange,
            placeholder = { Text("Paste video link here...", color = TextGray) },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkGray,
                unfocusedContainerColor = DarkGray,
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = SurfaceGray,
                focusedTextColor = White,
                unfocusedTextColor = White
            ),
            trailingIcon = {
                IconButton(onClick = { /* paste */ onPaste() }) {
                    Icon(Icons.Default.ContentPaste, contentDescription = "Paste", tint = ElectricBlue)
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = onAnalyze,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    brush = Brush.horizontalGradient(listOf(PurpleNeon, ElectricBlue)),
                    shape = RoundedCornerShape(16.dp)
                ),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
            } else {
                Text("Analyze & Download", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PlatformsSection() {
    val platforms = listOf("YouTube", "Instagram", "TikTok", "Facebook", "Twitter/X", "Vimeo")
    
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)) {
        Text(
            text = "Supported Platforms",
            color = White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(platforms) { platform ->
                Box(
                    modifier = Modifier
                        .background(DarkGray, RoundedCornerShape(12.dp))
                        .border(1.dp, SurfaceGray, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(text = platform, color = TextGray, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun MediaOptionsBottomSheet(
    mediaInfo: MediaInfo,
    onDownloadClick: (QualityOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = mediaInfo.thumbnailUrl,
                contentDescription = null,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(mediaInfo.title, color = White, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(mediaInfo.uploader, color = TextGray, fontSize = 14.sp)
                Text(mediaInfo.duration, color = Cyan, fontSize = 12.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Video Qualities", color = White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(mediaInfo.videoOptions) { option ->
                QualityCard(option = option, onClick = { onDownloadClick(option) })
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text("Audio Only", color = White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(mediaInfo.audioOptions) { option ->
                QualityCard(option = option, onClick = { onDownloadClick(option) })
            }
        }
    }
}

@Composable
fun QualityCard(option: QualityOption, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(110.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceGray),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(option.quality, color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(option.format, color = TextGray, fontSize = 12.sp)
                Text(option.size, color = TextGray, fontSize = 12.sp)
            }
            Icon(Icons.Default.Download, contentDescription = "Download", tint = White, modifier = Modifier.align(Alignment.End).size(20.dp))
        }
    }
}
