package com.example.myapplication

import android.app.Activity
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.util.TextToSpeechHelper
import com.example.myapplication.util.UserPreferences
import kotlinx.coroutines.delay

enum class LearningStage {
    NAME_SETUP,
    MAIN_MENU,
    STAGE_ONE_INTRO,
    STAGE_ONE_GAME,
    STAGE_TWO_INTRO,
    STAGE_TWO_PRACTICE,
    CUSTOM_CHAR_MANAGE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val activity = context as? Activity
    
    var currentStage by remember { mutableStateOf(LearningStage.NAME_SETUP) }
    var selectedCharIndex by remember { mutableStateOf(0) }
    var gameScore by remember { mutableStateOf(0) }
    var gameTotal by remember { mutableStateOf(0) }
    
    val userPreferences = remember { UserPreferences(context) }
    val ttsHelper = remember {
        TextToSpeechHelper(context)
    }
    
    val isFirstLaunch = remember { userPreferences.isFirstLaunch }
    
    LaunchedEffect(isFirstLaunch) {
        if (!isFirstLaunch) {
            currentStage = LearningStage.MAIN_MENU
            kotlinx.coroutines.delay(500)
            ttsHelper.speakWithHappyTone("你好呀！欢迎来学习写${userPreferences.userName}")
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            ttsHelper.shutdown()
        }
    }
    
    when (currentStage) {
        LearningStage.NAME_SETUP -> {
            NameSetupScreen(
                userPreferences = userPreferences,
                onComplete = {
                    currentStage = LearningStage.MAIN_MENU
                },
                onSpeak = { text -> ttsHelper.speak(text) }
            )
            return
        }
        else -> {}
    }
    
    BackHandler(enabled = true) {
        when (currentStage) {
            LearningStage.NAME_SETUP -> {
                activity?.finish()
            }
            LearningStage.MAIN_MENU -> {
                activity?.finish()
            }
            LearningStage.STAGE_ONE_INTRO -> {
                currentStage = LearningStage.MAIN_MENU
            }
            LearningStage.STAGE_ONE_GAME -> {
                currentStage = LearningStage.STAGE_ONE_INTRO
            }
            LearningStage.STAGE_TWO_INTRO -> {
                currentStage = LearningStage.MAIN_MENU
            }
            LearningStage.STAGE_TWO_PRACTICE -> {
                currentStage = LearningStage.STAGE_TWO_INTRO
            }
            LearningStage.CUSTOM_CHAR_MANAGE -> {
                currentStage = LearningStage.MAIN_MENU
            }
        }
    }

    val primaryColor = Color(0xFF4CAF50)
    val secondaryColor = Color(0xFF2196F3)
    val backgroundColor = Color(0xFFFFF8E1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        when (currentStage) {
            LearningStage.NAME_SETUP -> NameSetupScreen(
                onComplete = { 
                    currentStage = LearningStage.MAIN_MENU 
                },
                userPreferences = userPreferences,
                onSpeak = { text -> ttsHelper.speak(text) }
            )
            LearningStage.MAIN_MENU -> MainMenu(
                userName = userPreferences.userName,
                userPreferences = userPreferences,
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                onStageOneClick = { currentStage = LearningStage.STAGE_ONE_INTRO },
                onStageTwoClick = { currentStage = LearningStage.STAGE_TWO_INTRO },
                onEditName = { currentStage = LearningStage.NAME_SETUP },
                onSpeak = { text -> ttsHelper.speak(text) },
                onCustomCharsClick = { currentStage = LearningStage.CUSTOM_CHAR_MANAGE }
            )
            LearningStage.STAGE_ONE_INTRO -> StageOneIntro(
                primaryColor = primaryColor,
                onBackClick = { currentStage = LearningStage.MAIN_MENU },
                onStartGame = { 
                    selectedCharIndex = 0
                    gameScore = 0
                    gameTotal = 0
                    currentStage = LearningStage.STAGE_ONE_GAME 
                },
                onSpeak = { text -> ttsHelper.speak(text) },
                userPreferences = userPreferences
            )
            LearningStage.STAGE_ONE_GAME -> StageOneGame(
                primaryColor = primaryColor,
                onBackClick = { currentStage = LearningStage.STAGE_ONE_INTRO },
                onGameComplete = { score, total ->
                    gameScore = score
                    gameTotal = total
                    currentStage = LearningStage.STAGE_ONE_INTRO
                },
                onSpeakQuestion = { char -> ttsHelper.speak("请找出 ${char} 字") },
                onSpeakCorrect = { ttsHelper.speak("正确！你真棒") },
                onSpeakWrong = { correct -> ttsHelper.speak("正确答案是 ${correct} 字") },
                userPreferences = userPreferences
            )
            LearningStage.STAGE_TWO_INTRO -> StageTwoIntro(
                secondaryColor = secondaryColor,
                onBackClick = { currentStage = LearningStage.MAIN_MENU },
                onStartPractice = { 
                    selectedCharIndex = 0
                    currentStage = LearningStage.STAGE_TWO_PRACTICE 
                },
                onSpeak = { text -> ttsHelper.speak(text) },
                userPreferences = userPreferences
            )
            LearningStage.STAGE_TWO_PRACTICE -> StageTwoPractice(
                charIndex = selectedCharIndex,
                secondaryColor = secondaryColor,
                onBackClick = { currentStage = LearningStage.STAGE_TWO_INTRO },
                onNextChar = { 
                    if (selectedCharIndex < userPreferences.getCharacterList().size - 1) {
                        selectedCharIndex++
                    } else {
                        currentStage = LearningStage.STAGE_TWO_INTRO
                    }
                },
                onSpeak = { text -> ttsHelper.speak(text) },
                onSpeakStroke = { num -> ttsHelper.speak("第${num}笔") },
                userPreferences = userPreferences
            )
            LearningStage.CUSTOM_CHAR_MANAGE -> CustomCharManageScreen(
                onBackClick = { currentStage = LearningStage.MAIN_MENU },
                userPreferences = userPreferences
            )
        }
    }
}

@Composable
fun MainMenu(
    userName: String,
    userPreferences: UserPreferences,
    primaryColor: Color,
    secondaryColor: Color,
    onStageOneClick: () -> Unit,
    onStageTwoClick: () -> Unit,
    onEditName: () -> Unit,
    onSpeak: (String) -> Unit,
    onCustomCharsClick: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val titleFontSize = if (screenWidth < 360) 36.sp else if (screenWidth < 400) 42.sp else 48.sp
    val nameFontSize = if (screenWidth < 360) 48.sp else if (screenWidth < 400) 60.sp else 72.sp
    
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "欢迎学习写名字",
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color(0xFF5D4037),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(12.dp))
            FloatingActionButton(
                onClick = { onSpeak("欢迎学习写名字，你的名字是$userName") },
                containerColor = Color(0xFFFF9800),
                modifier = Modifier.size(40.dp)
            ) {
                Text("🔊", fontSize = 20.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (userName.isNotEmpty()) {
                Text(
                    text = userName,
                    fontSize = nameFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF3E2723)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onEditName) {
                Text("✏️", fontSize = 20.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        val userChars = userPreferences.getCharacterList()
        
        if (userChars.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = userChars.joinToString("  "),
                    fontSize = nameFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.width(12.dp))
                FloatingActionButton(
                    onClick = { onSpeak(userChars.joinToString("，")) },
                    containerColor = Color(0xFFFF9800),
                    modifier = Modifier.size(40.dp)
                ) {
                    Text("🔊", fontSize = 20.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        StageCard(
            title = "第一阶段",
            description = "认识汉字 - 看看这些字长什么样子",
            color = primaryColor,
            onClick = onStageOneClick
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        StageCard(
            title = "第二阶段",
            description = "书写练习 - 跟着笔画像画画",
            color = secondaryColor,
            onClick = onStageTwoClick
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onCustomCharsClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF795548))
        ) {
            Text("📝 自定义字符管理", fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StageCard(
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Text(
                text = "→",
                fontSize = 36.sp,
                color = Color.White
            )
        }
    }
}