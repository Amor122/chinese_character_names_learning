package com.example.myapplication

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.CharacterData
import com.example.myapplication.data.getDistractors
import com.example.myapplication.data.searchByCharacter
import com.example.myapplication.util.UserPreferences
import kotlinx.coroutines.withContext
import kotlin.random.Random

@Composable
fun StageOneIntro(
    primaryColor: Color,
    onBackClick: () -> Unit,
    onStartGame: () -> Unit,
    onSpeak: (String) -> Unit,
    userPreferences: UserPreferences
) {
    var currentIndex by remember { mutableStateOf(0) }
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

    LaunchedEffect(currentIndex) {
        val char = characters.getOrNull(currentIndex) ?: return@LaunchedEffect
        val meaningText = if (char.meaning.isNotEmpty() && char.meaning != char.character) ", 意思是${char.meaning}" else ""
        val pinyinText = if (char.pinyin.isNotEmpty()) "拼音${char.pinyin}" else "请设置拼音"
        onSpeak("${char.character}字，$pinyinText$meaningText")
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
            Text(
                text = "认识汉字",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5D4037)
            )
            FloatingActionButton(
                onClick = { 
                    val char = characters.getOrNull(currentIndex) ?: return@FloatingActionButton
                    val meaningText = if (char.meaning.isNotEmpty()) ", 意思是${char.meaning}" else ""
                    val pinyinText = if (char.pinyin.isNotEmpty()) "拼音${char.pinyin}" else "请设置拼音"
                    onSpeak("${char.character}字，$pinyinText$meaningText")
                },
                containerColor = Color(0xFFFF9800),
                modifier = Modifier.size(48.dp)
            ) {
                Text("🔊", fontSize = 20.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (currentIndex > 0) {
                Button(
                    onClick = { currentIndex-- },
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("◀", fontSize = 24.sp)
                }
            } else {
                Spacer(modifier = Modifier.size(60.dp))
            }
            
            CharacterDisplay(
                character = characters[currentIndex],
                modifier = Modifier.weight(1f),
                onSpeak = onSpeak
            )
            
            if (currentIndex < characters.size - 1) {
                Button(
                    onClick = { currentIndex++ },
                    modifier = Modifier.size(60.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                ) {
                    Text("▶", fontSize = 24.sp)
                }
            } else {
                Spacer(modifier = Modifier.size(60.dp))
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            characters.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .size(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (index == currentIndex) primaryColor 
                            else Color.Gray.copy(alpha = 0.3f)
                        )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onStartGame,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("开始游戏", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CharacterDisplay(
    character: com.example.myapplication.data.CharacterData,
    modifier: Modifier = Modifier,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(3.dp, Color(0xFF5D4037), RoundedCornerShape(16.dp))
                .clickable { onSpeak("${character.character}字，拼音${character.pinyin}") },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = character.character,
                fontSize = 120.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF3E2723)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = character.pinyin,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.width(12.dp))
            FloatingActionButton(
                onClick = { onSpeak("拼音${character.pinyin}") },
                containerColor = Color(0xFFFF9800),
                modifier = Modifier.size(40.dp)
            ) {
                Text("🔊", fontSize = 18.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = character.meaning,
                fontSize = 20.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = { onSpeak(character.meaning) },
                containerColor = Color(0xFFFF9800),
                modifier = Modifier.size(36.dp)
            ) {
                Text("🔊", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun StageOneGame(
    primaryColor: Color,
    onBackClick: () -> Unit,
    onGameComplete: (score: Int, total: Int) -> Unit,
    onSpeakQuestion: (String) -> Unit,
    onSpeakCorrect: () -> Unit,
    onSpeakWrong: (String) -> Unit,
    userPreferences: UserPreferences
) {
    var currentRound by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var roundTotal by remember { mutableStateOf(0) }
    var gameOptions by remember { mutableStateOf<List<String>>(emptyList()) }
    var targetChar by remember { mutableStateOf("") }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var showResult by remember { mutableStateOf(false) }
    var resultCorrect by remember { mutableStateOf(false) }
    var hasSpoken by remember { mutableStateOf(false) }
    
    val userChars = userPreferences.getCharacterList()
    val targetCharacters = userChars.map { char ->
        val dbChar = searchByCharacter(userPreferences.context, char)
        val customPinyin = userPreferences.getCustomPinyin(char)
        CharacterData(
            character = char,
            pinyin = customPinyin ?: dbChar?.pinyin ?: "",
            meaning = dbChar?.meaning ?: char.toString()
        )
    }
    
    val totalRounds = 12
    
LaunchedEffect(currentRound) {
        if (currentRound < totalRounds && targetCharacters.isNotEmpty()) {
            val targetIndex = currentRound % targetCharacters.size
            val target = targetCharacters[targetIndex]
            targetChar = target.character

            val excludeChars = userChars.toSet()
            val distractorsList = withContext(kotlinx.coroutines.Dispatchers.IO) {
                getDistractors(userPreferences.context, excludeChars, 6)
            }.filter { it != targetChar }.shuffled().take(5)

            gameOptions = (listOf(targetChar) + distractorsList).shuffled()
            selectedOption = null
            showResult = false
            hasSpoken = false
        }
    }
    
    LaunchedEffect(currentRound, hasSpoken) {
        if (currentRound < totalRounds && !hasSpoken) {
            kotlinx.coroutines.delay(500)
            onSpeakQuestion(targetChar)
            hasSpoken = true
        }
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
                onClick = { onGameComplete(score, totalRounds) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("← 退出", fontSize = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                FloatingActionButton(
                    onClick = { onSpeakQuestion(targetChar) },
                    containerColor = Color(0xFFFF9800),
                    modifier = Modifier.size(44.dp)
                ) {
                    Text("🔊", fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "第 ${currentRound + 1} / $totalRounds 题",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
            }
            Text(
                text = "得分: $score",
                fontSize = 20.sp,
                color = Color(0xFF4CAF50)
            )
        }
        
        if (currentRound >= totalRounds) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "太棒了！完成啦！",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "你答对了 $score 题，共 $totalRounds 题",
                        fontSize = 28.sp,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { 
                            currentRound = 0
                            score = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Text("再玩一次", fontSize = 20.sp)
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "听语音，找汉字",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(gameOptions) { option ->
                    GameOptionButton(
                        character = option,
                        isSelected = selectedOption == option,
                        isCorrect = if (showResult) option == targetChar else null,
                        onClick = {
                            if (!showResult) {
                                selectedOption = option
                                showResult = true
                                resultCorrect = option == targetChar
                                if (resultCorrect) {
                                    score++
                                    onSpeakCorrect()
                                } else {
                                    onSpeakWrong(targetChar)
                                }
                                roundTotal++
                            }
                        }
                    )
                }
            }
            
            if (showResult) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = if (resultCorrect) "✓ 正确! 你真棒!" else "✗ 正确答案是: $targetChar",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (resultCorrect) Color(0xFF4CAF50) else Color(0xFFF44336),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { currentRound++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("下一题", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameOptionButton(
    character: String,
    isSelected: Boolean,
    isCorrect: Boolean?,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isCorrect == true -> Color(0xFF4CAF50)
            isCorrect == false && isSelected -> Color(0xFFF44336)
            isSelected -> Color(0xFFFFC107)
            else -> Color.White
        },
        animationSpec = tween(300),
        label = "background"
    )
    
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scale"
    )
    
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(3.dp, Color(0xFF5D4037), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = character,
            fontSize = 48.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF3E2723)
        )
    }
}