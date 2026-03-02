package com.example.parentingsupport.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.parentingsupport.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParentHomeScreen(navController: NavController) {

    val selected = remember { mutableIntStateOf(1) } // home selected

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        bottomBar = {
            BottomBar(
                selectedIndex = selected.intValue,
                onSelect = { selected.intValue = it }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .padding(top = 14.dp)
        ) {

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Copiii mei",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Color(0xFF263248)
            )

            Spacer(Modifier.height(14.dp))

            // Card: copii + add copil
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(Modifier.padding(14.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChildChip(name = "Maria", age = "6 ani")
                        ChildChip(name = "Andrei", age = "4 ani")
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { navController.navigate(Routes.CHILD_CREATE) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.align(Alignment.End),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Adaugă copil")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Buton mare "Ajută-mă acum!"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clickable { navController.navigate(Routes.CRISIS) },
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE74C3C)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Ajută-mă acum!",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Grid 2x2: Povești / Activități / Rutine / Raport
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FeatureCard(
                    title = "Povești",
                    subtitle = "Povești liniști-\nitoare",
                    bg = Color(0xFF2E86DE),
                    icon = Icons.Default.MenuBook,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.STORIES) }
                )
                FeatureCard(
                    title = "Activități",
                    subtitle = "Idei de joacă",
                    bg = Color(0xFF6AB04C),
                    icon = Icons.Default.Palette,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.ACTIVITIES) }
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FeatureCard(
                    title = "Rutine",
                    subtitle = "Program zilnic",
                    bg = Color(0xFFF2994A),
                    icon = Icons.Default.Checklist,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.ROUTINES) }
                )
                FeatureCard(
                    title = "Raport\n de la bonă",
                    subtitle = "Noutăți de la bonă",
                    bg = Color(0xFF8E44AD),
                    icon = Icons.Default.Badge,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Routes.REPORTS) }
                )
            }

            Spacer(Modifier.height(14.dp))

            // Ultimele recomandări AI
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEAF2FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = Color(0xFF2E86DE)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text("Ultimele recomandări AI", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Sugestii pentru tine",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7280)
                        )
                    }

                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF9CA3AF))
                }
            }

            Spacer(Modifier.weight(1f))
        }
    }
}

/* ---------------- UI Parts ---------------- */

@Composable
private fun ChildChip(name: String, age: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F4F8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.height(54.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar (placeholder)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE5E7EB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF64748B))
            }

            Spacer(Modifier.width(10.dp))

            Column {
                Text(name + ",", fontWeight = FontWeight.SemiBold, color = Color(0xFF263248))
                Text(age, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
            }
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    bg: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Color.White.copy(alpha = 0.95f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun BottomBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    Surface(color = Color.White, tonalElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .padding(horizontal = 30.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            IconButton(onClick = { onSelect(0) }) {
                Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Color(0xFF94A3B8))
            }

            // Home selected (cerc albastru)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2E86DE)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = Color.White)
            }

            IconButton(onClick = { onSelect(2) }) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }
    }
}