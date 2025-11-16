package com.byd.auroramap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.auroramap.data.model.Pin
import com.byd.auroramap.data.model.PinLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinDetailsSheet(
    pin: Pin,
    onDismiss: () -> Unit,
    onDirections: () -> Unit,
    onStartNavigation: () -> Unit,
    onSave: () -> Unit,
    onAddLabel: (PinLabel) -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLabelDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = Color(0xFF1E1E1E),
        contentColor = Color.White,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            // 标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "放置图钉",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 收藏按钮
                    IconButton(
                        onClick = { /* TODO: 收藏功能 */ },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C2C2C))
                    ) {
                        Icon(
                            imageVector = if (pin.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "收藏",
                            tint = if (pin.isSaved) Color(0xFF4285F4) else Color.White
                        )
                    }
                    
                    // 分享按钮
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C2C2C))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "分享",
                            tint = Color.White
                        )
                    }
                    
                    // 关闭按钮
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2C2C2C))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "关闭",
                            tint = Color.White
                        )
                    }
                }
            }
            
            Divider(color = Color(0xFF3C3C3C), thickness = 1.dp)
            
            // 地址信息
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // 地址
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pin.address.ifEmpty { "正在获取地址..." },
                            fontSize = 16.sp,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${String.format("%.6f", pin.location.latitude)}, ${String.format("%.6f", pin.location.longitude)}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(
                        onClick = { /* TODO: 展开地址详情 */ },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "展开",
                            tint = Color.Gray
                        )
                    }
                }
                
                // 标签（如果有）
                if (pin.label.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF2C2C2C)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pin.label,
                                fontSize = 14.sp,
                                color = Color(0xFF4285F4)
                            )
                        }
                    }
                }
            }
            
            Divider(color = Color(0xFF3C3C3C), thickness = 1.dp)
            
            // 主要操作按钮
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 路线按钮
                PinActionButton(
                    icon = Icons.Default.Directions,
                    label = "路线",
                    onClick = onDirections,
                    modifier = Modifier.weight(1f),
                    backgroundColor = Color(0xFF4285F4)
                )
                
                // 出发按钮
                PinActionButton(
                    icon = Icons.Default.Navigation,
                    label = "出发",
                    onClick = onStartNavigation,
                    modifier = Modifier.weight(1f),
                    backgroundColor = Color(0xFF34A853)
                )
                
                // 保存按钮
                PinActionButton(
                    icon = Icons.Default.Bookmark,
                    label = "保存",
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    backgroundColor = Color(0xFF2C2C2C)
                )
                
                // 添加标签按钮
                PinActionButton(
                    icon = Icons.Default.Label,
                    label = "添加标签",
                    onClick = { showLabelDialog = true },
                    modifier = Modifier.weight(1f),
                    backgroundColor = Color(0xFF2C2C2C)
                )
            }
            
            Divider(color = Color(0xFF3C3C3C), thickness = 1.dp)
            
            // 其他功能
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                // 测量距离
                PinMenuItem(
                    icon = Icons.Default.Straighten,
                    title = "测量距离",
                    onClick = { /* TODO */ }
                )
                
                // 添加备注
                PinMenuItem(
                    icon = Icons.Default.Edit,
                    title = "添加备注",
                    onClick = { showNoteDialog = true }
                )
                
                // 您的到访记录和 Google 地图活动记录
                PinMenuItem(
                    icon = Icons.Default.History,
                    title = "您的到访记录和 Google 地图活动记录",
                    onClick = { /* TODO */ },
                    showArrow = true
                )
            }
        }
    }
    
    // 标签选择对话框
    if (showLabelDialog) {
        LabelSelectionDialog(
            onDismiss = { showLabelDialog = false },
            onLabelSelected = { label ->
                onAddLabel(label)
                showLabelDialog = false
            }
        )
    }
    
    // 备注对话框
    if (showNoteDialog) {
        NoteDialog(
            initialNote = pin.note,
            onDismiss = { showNoteDialog = false },
            onSave = { note ->
                // TODO: 保存备注
                showNoteDialog = false
            }
        )
    }
}

@Composable
fun PinActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFF2C2C2C)
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PinMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    showArrow: Boolean = false
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (showArrow) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun LabelSelectionDialog(
    onDismiss: () -> Unit,
    onLabelSelected: (PinLabel) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2C2C2C),
        title = {
            Text(
                text = "选择标签",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(PinLabel.DEFAULT_LABELS) { label ->
                    LabelChip(
                        label = label,
                        onClick = { onLabelSelected(label) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color(0xFF4285F4))
            }
        }
    )
}

@Composable
fun LabelChip(
    label: PinLabel,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF3C3C3C)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label.icon,
                fontSize = 20.sp
            )
            Text(
                text = label.name,
                fontSize = 14.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun NoteDialog(
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var note by remember { mutableStateOf(initialNote) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2C2C2C),
        title = {
            Text(
                text = "添加备注",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            TextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("输入备注...", color = Color.Gray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF3C3C3C),
                    unfocusedContainerColor = Color(0xFF3C3C3C),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF4285F4),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(note) }) {
                Text("保存", color = Color(0xFF4285F4))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color.Gray)
            }
        }
    )
}
