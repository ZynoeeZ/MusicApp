package com.example.music

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.Fragment
import com.example.music.ui.theme.*

class LibraryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme {
                    ProfileScreen()
                }
            }
        }
    }

    @Composable
    fun ProfileScreen() {
        Scaffold(
            containerColor = BackgroundBlack
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF003333), BackgroundBlack),
                            startY = 0f,
                            endY = 500f
                        )
                    )
            ) {
                item { TopActionIcons() }
                item { UserProfileHeader() }
                item { MainActionGrid() }
                item { FavoriteCard() }
                item { PlaylistTabs() }
                item { CreatedPlaylistSection() }
                item { LikedPlaylistSection() }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }

    @Composable
    fun TopActionIcons() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(20.dp))
            Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(20.dp))
            Icon(Icons.Outlined.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }

    @Composable
    fun UserProfileHeader() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color.Gray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = "Bạn chưa đăng nhập", color = Color.White, fontSize = 16.sp)
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 20.dp)
            ) {
                Text(text = "Đăng nhập", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }

    @Composable
    fun MainActionGrid() {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Star,
                    iconColor = GoldVIP,
                    title = "Tài khoản VIP",
                    subtitle = "Gói miễn phí"
                )
                Spacer(modifier = Modifier.width(12.dp))
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.DateRange,
                    iconColor = EventRed,
                    title = "Trung tâm sự kiện",
                    subtitle = ""
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.KeyboardArrowDown,
                    iconColor = DownloadBlue,
                    title = "Nhạc Đã Tải",
                    subtitle = "40 track"
                )
                Spacer(modifier = Modifier.width(12.dp))
                ActionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Refresh,
                    iconColor = HistoryBlue,
                    title = "Gần đây",
                    subtitle = "100 track"
                )
            }
        }
    }

    @Composable
    fun ActionCard(modifier: Modifier, icon: ImageVector, iconColor: Color, title: String, subtitle: String) {
        Surface(
            modifier = modifier.height(70.dp),
            color = CardGray,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    if (subtitle.isNotEmpty()) {
                        Text(text = subtitle, color = GrayText, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    @Composable
    fun FavoriteCard() {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(80.dp),
            color = CardGray,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(FavoritePink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = "Yêu Thích", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "0 bài hát", color = GrayText, fontSize = 12.sp)
                }
            }
        }
    }

    @Composable
    fun PlaylistTabs() {
        var selectedIndex by remember { mutableIntStateOf(0) }
        val tabs = listOf("Playlist đã tạo", "Playlist yêu thích", "Album yêu thích")
        
        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            containerColor = Color.Transparent,
            edgePadding = 16.dp,
            divider = {},
            indicator = { tabPositions ->
                if (selectedIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                        color = CyanAccent,
                        height = 2.dp
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedIndex == index) Color.White else GrayText,
                            fontSize = 15.sp,
                            fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }
    }

    @Composable
    fun CreatedPlaylistSection() {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = CardGray,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Playlist đã tạo (0)", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Add, contentDescription = null, tint = GrayText)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Default.List, contentDescription = null, tint = GrayText)
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                PlaylistRowItem(Icons.Default.ArrowForward, CopyBlue, "Sao chép playlist", "Sao chép playlist từ nền tảng khác chỉ với 1 bước")
                Spacer(modifier = Modifier.height(16.dp))
                PlaylistRowItem(Icons.Default.Add, GrayText, "Tạo playlist", "Tạo playlist của riêng bạn")
            }
        }
    }

    @Composable
    fun PlaylistRowItem(icon: ImageVector, iconBg: Color, title: String, subtitle: String) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2A2A2A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconBg)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, color = Color.White, fontSize = 14.sp)
                Text(text = subtitle, color = GrayText, fontSize = 11.sp)
            }
        }
    }

    @Composable
    fun LikedPlaylistSection() {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            color = CardGray,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Playlist yêu thích (0)", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.List, contentDescription = null, tint = GrayText)
                }
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}