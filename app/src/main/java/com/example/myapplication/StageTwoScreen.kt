package com.example.myapplication

import android.annotation.SuppressLint
import android.content.res.Configuration
import kotlinx.coroutines.delay
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.data.CharacterData
import com.example.myapplication.data.searchByCharacter
import com.example.myapplication.util.UserPreferences

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun StageTwoPractice(
    charIndex: Int,
    secondaryColor: Color,
    onBackClick: () -> Unit,
    onNextChar: () -> Unit,
    onSpeak: (String) -> Unit,
    onSpeakStroke: (Int) -> Unit,
    userPreferences: UserPreferences
) {
    val userChars = userPreferences.getCharacterList()
    val characters = userChars.map { char ->
        val dbChar = searchByCharacter(userPreferences.context, char)
        val customPinyin = userPreferences.getCustomPinyin(char)
        CharacterData(
            character = char,
            pinyin = customPinyin ?: dbChar?.pinyin ?: "",
            meaning = dbChar?.meaning ?: char.toString()
        )
    }
    val character = if (characters.isNotEmpty() && charIndex < characters.size) characters[charIndex] else characters.firstOrNull() ?: CharacterData("", "", "")
    var isPracticeMode by remember { mutableStateOf(false) }
    var drawnPaths by remember { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var currentPath by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var completedStrokes by remember { mutableStateOf(0) }
    var webView by remember { mutableStateOf<WebView?>(null) }
    var miniWebView by remember { mutableStateOf<WebView?>(null) }
    var showPinyinDialog by remember { mutableStateOf(false) }
    var pinyinInput by remember { mutableStateOf("") }
    
    LaunchedEffect(charIndex) {
        val pinyinText = if (character.pinyin.isNotEmpty()) "拼音${character.pinyin}" else "请设置拼音"
        onSpeak("现在学习${character.character}字，$pinyinText")
    }
    
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("← 返回", fontSize = 16.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "练习: ${character.character}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                Spacer(modifier = Modifier.width(4.dp))
                if (character.pinyin.isNotEmpty()) {
                    Text(
                        text = character.pinyin,
                        fontSize = 16.sp,
                        color = Color(0xFF757575)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                FloatingActionButton(
                    onClick = { 
                        pinyinInput = character.pinyin
                        showPinyinDialog = true 
                    },
                    containerColor = Color(0xFF9E9E9E),
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("✏️", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(4.dp))
                FloatingActionButton(
                    onClick = { onSpeak("${character.character}字") },
                    containerColor = Color(0xFFFF9800),
                    modifier = Modifier.size(36.dp)
                ) {
                    Text("🔊", fontSize = 14.sp)
                }
            }
            Text(
                text = "${charIndex + 1} / 3",
                fontSize = 18.sp,
                color = Color.Gray
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (!isPracticeMode) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "观看笔顺动画",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    modifier = Modifier
                        .size(340.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(4.dp, Color(0xFF5D4037), RoundedCornerShape(20.dp))
                ) {
                    HanziWriterView(
                        character = character.character,
                        onReady = { wv -> webView = wv }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = {
                        onSpeak("现在开始笔顺动画演示")
                        webView?.postDelayed({
                            webView?.evaluateJavascript("animate()", null)
                        }, 1500)
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("播放动画", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            webView?.evaluateJavascript("animate()", null)
                            onSpeak("播放笔顺动画")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("重播", fontSize = 18.sp)
                    }
                    Button(
                        onClick = {
                            isPracticeMode = true
                            drawnPaths = emptyList()
                            completedStrokes = 0
                            onSpeak("现在来田字格描红练习吧")
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("描红练习", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val configuration = LocalConfiguration.current
            val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(3.dp, Color(0xFF5D4037), RoundedCornerShape(16.dp))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                HanziWriterView(
                                    character = character.character,
                                    showOutline = false,
                                    showCharacter = true,
                                    strokeColor = "#808080",
                                    outlineColor = "#DDD",
                                    onReady = {}
                                )
                                TracingWithText(
                                    character = character.character,
                                    drawnPaths = drawnPaths,
                                    currentPath = currentPath,
                                    onDrawStart = { currentPath = listOf(it) },
                                    onDraw = { currentPath = currentPath + it },
                                    onDrawEnd = {
                                        if (currentPath.isNotEmpty()) {
                                            drawnPaths = drawnPaths + listOf(currentPath)
                                            currentPath = emptyList()
                                        }
                                    }
                                )
                            }
                        }
                    }
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(3.dp, Color(0xFF4CAF50), RoundedCornerShape(16.dp))
                        ) {
                            HanziWriterView(
                                character = character.character,
                                showOutline = true,
                                autoAnimate = true,
                                onReady = { wv -> miniWebView = wv }
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "描红练习",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D4037)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, Color(0xFF5D4037), RoundedCornerShape(12.dp))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                HanziWriterView(
                                    character = character.character,
                                    showOutline = false,
                                    showCharacter = true,
                                    strokeColor = "#808080",
                                    outlineColor = "#DDD",
                                    onReady = {}
                                )
                                TracingWithText(
                                    character = character.character,
                                    drawnPaths = drawnPaths,
                                    currentPath = currentPath,
                                    onDrawStart = { currentPath = listOf(it) },
                                    onDraw = { currentPath = currentPath + it },
                                    onDrawEnd = {
                                        if (currentPath.isNotEmpty()) {
                                            drawnPaths = drawnPaths + listOf(currentPath)
                                            currentPath = emptyList()
                                        }
                                    }
                                )
                            }
                        }
                    }
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "参考动画",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5D4037)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(12.dp))
                        ) {
                            HanziWriterView(
                                character = character.character,
                                showOutline = true,
                                autoAnimate = true,
                                onReady = { wv -> miniWebView = wv }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        drawnPaths = emptyList()
                        currentPath = emptyList()
                        completedStrokes = 0
                        onSpeak("已清除，重新练习")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("清除重写", fontSize = 18.sp)
                }
                
                Button(
                    onClick = {
                        isPracticeMode = false
                        onNextChar()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (charIndex < 2) secondaryColor else Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (charIndex < 2) "下一个字" else "完成!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    
    if (showPinyinDialog) {
        AlertDialog(
            onDismissRequest = { showPinyinDialog = false },
            title = { Text("设置拼音 - ${character.character}") },
            text = {
                Column {
                    Text("请输入正确的拼音:", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinyinInput,
                        onValueChange = { pinyinInput = it },
                        label = { Text("拼音") },
                        singleLine = true
                    )
                    Text("例如: 张(zhāng), 曾(cēng), 单(dān)", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (pinyinInput.isNotBlank()) {
                        userPreferences.setCustomPinyin(character.character, pinyinInput)
                    }
                    showPinyinDialog = false
                }) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinyinDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HanziWriterView(
    character: String,
    modifier: Modifier = Modifier,
    showOutline: Boolean = true,
    showCharacter: Boolean = true,
    showAnimation: Boolean = false,
    strokeColor: String = "#4CAF50",
    outlineColor: String = "#CCC",
    autoAnimate: Boolean = false,
    onReady: (WebView) -> Unit = {}
) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.builtInZoomControls = false
                
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.postDelayed({
                            val animateInt = if (autoAnimate) 1 else 0
                            val js = "initCharacter('$character', $showOutline, $showCharacter, '$strokeColor', '$outlineColor', $animateInt)"
                            view.evaluateJavascript(js, null)
                            onReady(view)
                        }, 500)
                    }
                }
                
                webChromeClient = WebChromeClient()
                
                addJavascriptInterface(object : Any() {
                    @JavascriptInterface
                    fun onCharacterLoaded() {}
                    @JavascriptInterface
                    fun onCharacterError() {}
                    @JavascriptInterface
                    fun onReady() {}
                }, "Android")
                
                loadUrl("file:///android_asset/hanzi_writer.html")
            }
        }
    )
}

@Composable
fun TracingWithText(
    character: String,
    drawnPaths: List<List<Offset>>,
    currentPath: List<Offset>,
    onDrawStart: (Offset) -> Unit,
    onDraw: (Offset) -> Unit,
    onDrawEnd: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { onDrawStart(it) },
                        onDrag = { change, _ -> onDraw(change.position) },
                        onDragEnd = { onDrawEnd() }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2
                val centerY = size.height / 2
                
                drawLine(
                    color = Color(0xFFE0E0E0),
                    start = Offset(centerX, 0f),
                    end = Offset(centerX, size.height),
                    strokeWidth = 3f
                )
                drawLine(
                    color = Color(0xFFE0E0E0),
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = 3f
                )
                
                drawnPaths.forEach { path ->
                    if (path.size >= 2) {
                        val drawPath = Path().apply {
                            moveTo(path.first().x, path.first().y)
                            for (i in 1 until path.size) {
                                lineTo(path[i].x, path[i].y)
                            }
                        }
                        drawPath(
                            path = drawPath,
                            color = Color(0xFF4CAF50),
                            style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                
                if (currentPath.size >= 2) {
                    val curPath = Path().apply {
                        moveTo(currentPath.first().x, currentPath.first().y)
                        for (i in 1 until currentPath.size) {
                            lineTo(currentPath[i].x, currentPath[i].y)
                        }
                    }
                    drawPath(
                        path = curPath,
                        color = Color(0xFF4CAF50),
                        style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

@Composable
fun StageTwoIntro(
    secondaryColor: Color,
    onBackClick: () -> Unit,
    onStartPractice: () -> Unit,
    onSpeak: (String) -> Unit,
    userPreferences: UserPreferences
) {
    val userChars = userPreferences.getCharacterList()
    val characters = userChars.map { char ->
        val dbChar = searchByCharacter(userPreferences.context, char)
        val customPinyin = userPreferences.getCustomPinyin(char)
        CharacterData(
            character = char,
            pinyin = customPinyin ?: dbChar?.pinyin ?: "",
            meaning = dbChar?.meaning ?: char.toString()
        )
    }

    LaunchedEffect(Unit) {
        onSpeak("欢迎来到书写练习，这里有${characters.size}个字需要学习")
    }
    
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("← 返回", fontSize = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "书写练习",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                Spacer(modifier = Modifier.width(12.dp))
                FloatingActionButton(
                    onClick = { onSpeak("欢迎来到书写练习，跟老师学写汉字") },
                    containerColor = Color(0xFFFF9800),
                    modifier = Modifier.size(44.dp)
                ) {
                    Text("🔊", fontSize = 18.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "跟老师学写汉字",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF5D4037),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            characters.forEach { char ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(2.dp, Color(0xFF5D4037), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char.character,
                            fontSize = 48.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF3E2723)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = char.pinyin,
                        fontSize = 16.sp,
                        color = secondaryColor
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "练习步骤:",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("1. 观看笔顺动画演示", fontSize = 16.sp, color = Color(0xFF1976D2))
                Text("2. 了解正确的书写顺序", fontSize = 16.sp, color = Color(0xFF1976D2))
                Text("3. 在田字格里描红练习", fontSize = 16.sp, color = Color(0xFF1976D2))
                Text("4. 旁边有动画参考哦", fontSize = 16.sp, color = Color(0xFF1976D2))
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onStartPractice,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("开始练习", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}