package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.myapplication.data.CharacterData
import com.example.myapplication.data.addCustomChar
import com.example.myapplication.data.deleteCustomChar
import com.example.myapplication.data.getAllCustomChars
import com.example.myapplication.util.UserPreferences

@Composable
fun CustomCharManageScreen(
    onBackClick: () -> Unit,
    userPreferences: UserPreferences
) {
    var currentTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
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
            Text(
                text = "自定义字符",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5D4037)
            )
            Spacer(modifier = Modifier.width(80.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = currentTab,
            containerColor = Color(0xFFE8F5E9)
        ) {
            Tab(
                selected = currentTab == 0,
                onClick = { currentTab = 0 },
                text = { Text("浏览", fontSize = 16.sp) }
            )
            Tab(
                selected = currentTab == 1,
                onClick = { currentTab = 1 },
                text = { Text("添加", fontSize = 16.sp) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (currentTab) {
            0 -> BrowseTab(userPreferences)
            1 -> AddTab(userPreferences)
        }
    }
}

@Composable
private fun BrowseTab(userPreferences: UserPreferences) {
    var chars by rememberSaveable { mutableStateOf(emptyList<CharacterData>()) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf<String?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                chars = getAllCustomChars(userPreferences.context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (chars.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📖", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("还没有添加自定义字符", fontSize = 18.sp, color = Color.Gray)
                Text("去「添加」页面添加吧", fontSize = 14.sp, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chars, key = { it.character }) { charData ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF8E1))
                                .border(1.dp, Color(0xFFFFB300), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = charData.character,
                                fontSize = 36.sp,
                                fontFamily = FontFamily.Serif,
                                color = Color(0xFF3E2723)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = charData.pinyin,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                            if (charData.meaning.isNotEmpty()) {
                                Text(
                                    text = charData.meaning,
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { showDeleteConfirm = charData.character },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336)),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("删除", fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("确认删除") },
            text = { Text("确定要删除字符「${showDeleteConfirm}」吗？删除后需要重新添加。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteCustomChar(userPreferences.context, showDeleteConfirm!!)
                        chars = getAllCustomChars(userPreferences.context)
                        showDeleteConfirm = null
                    }
                ) {
                    Text("删除", color = Color(0xFFF44336))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun AddTab(userPreferences: UserPreferences) {
    var charInput by remember { mutableStateOf("") }
    var pinyinInput by remember { mutableStateOf("") }
    var meaningInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var successMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "添加自定义字符",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D4037)
                )
                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = charInput,
                    onValueChange = {
                        if (it.length <= 1) {
                            charInput = it
                            errorMsg = ""
                        }
                    },
                    label = { Text("字符（只能输入1个汉字）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 24.sp, textAlign = TextAlign.Center),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pinyinInput,
                    onValueChange = { pinyinInput = it },
                    label = { Text("拼音（可选，如：zhāng）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 18.sp),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = meaningInput,
                    onValueChange = { meaningInput = it },
                    label = { Text("释义（可选）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMsg.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMsg,
                        color = Color(0xFFF44336),
                        fontSize = 14.sp
                    )
                }

                if (successMsg.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = successMsg,
                        color = Color(0xFF4CAF50),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        when {
                            charInput.isEmpty() -> errorMsg = "请输入一个汉字"
                            charInput.length > 1 -> errorMsg = "只能输入一个汉字"
                            else -> {
                                val ok = addCustomChar(
                                    userPreferences.context,
                                    charInput,
                                    pinyinInput.trim(),
                                    meaningInput.trim()
                                )
                                if (ok) {
                                    successMsg = "「${charInput}」添加成功！"
                                    charInput = ""
                                    pinyinInput = ""
                                    meaningInput = ""
                                    errorMsg = ""
                                } else {
                                    errorMsg = "添加失败，请重试"
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("确认添加", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "提示：自定义字符会优先于数据库中的记录显示。",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Text(
            text = "可以覆盖数据库中错误的拼音和释义。",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
