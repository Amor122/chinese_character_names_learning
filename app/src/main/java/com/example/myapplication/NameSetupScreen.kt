package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.CharacterData
import com.example.myapplication.data.searchByCharacter
import com.example.myapplication.util.UserPreferences

@Composable
fun NameSetupScreen(
    userPreferences: UserPreferences,
    onComplete: () -> Unit,
    onSpeak: (String) -> Unit
) {
    var inputName by remember { mutableStateOf("") }
    var selectedChars by remember { mutableStateOf<List<CharacterData>>(emptyList()) }
    var step by remember { mutableStateOf(1) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (step) {
            1 -> {
                Text(
                    text = "设置名字",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                OutlinedTextField(
                    value = inputName,
                    onValueChange = { inputName = it },
                    label = { Text("请输入孩子的名字") },
                    placeholder = { Text("例如：张三") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 24.sp),
                    shape = RoundedCornerShape(16.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                    Text(
                        text = "请输入2-6个汉字的名字",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = {
                        if (inputName.isNotEmpty() && inputName.length <= 6) {
                            step = 2
                            val chars = inputName.map { char ->
                                val dbChar = searchByCharacter(userPreferences.context, char.toString())
                                val customPinyin = userPreferences.getCustomPinyin(char.toString())
                                CharacterData(
                                    character = char.toString(),
                                    pinyin = customPinyin ?: dbChar?.pinyin ?: "",
                                    meaning = dbChar?.meaning ?: char.toString()
                                )
                            }
                            selectedChars = chars
                        }
                    },
                    enabled = inputName.isNotEmpty() && inputName.length <= 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("下一步", fontSize = 20.sp)
                }
            }
            
            2 -> {
                Text(
                    text = "确认名字",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "这是你要学习的名字吗？",
                    fontSize = 18.sp,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    inputName.forEach { char ->
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, Color(0xFF4CAF50), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char.toString(),
                                fontSize = 48.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                                color = Color(0xFF3E2723)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(
                    onClick = { step = 1 }
                ) {
                    Text("修改名字", color = Color(0xFF2196F3))
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (selectedChars.isNotEmpty()) {
                    Text(
                        text = "已找到以下字的解释：",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(selectedChars) { charData ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = charData.character,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = charData.pinyin,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = charData.meaning,
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "部分字可能不在数据库中，系统会自动补充常用字",
                        fontSize = 14.sp,
                        color = Color(0xFFFF9800)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("上一步", fontSize = 16.sp)
                    }
                    
                    Button(
                        onClick = {
                            userPreferences.userName = inputName
                            userPreferences.setCharacterList(selectedChars.map { it.character })
                            userPreferences.isFirstLaunch = false
                            onSpeak("你好呀！欢迎来学习写${inputName}")
                            onComplete()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("完成", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}