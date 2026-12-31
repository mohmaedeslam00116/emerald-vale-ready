package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.game.QuestEntry
import com.example.ui.theme.CeruleanGem
import com.example.ui.theme.DeepPine
import com.example.ui.theme.EmeraldCrest
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.MossBorder
import com.example.ui.theme.MossSlate
import com.example.ui.theme.MutedSage
import com.example.ui.theme.PixelInk
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WoodBevel

@Composable
fun QuestLogOverlay(
    language: AppLanguage,
    quests: List<QuestEntry>,
    onClose: () -> Unit
) {
    val str = AppStrings.of(language)
    val mainQuests = quests.filter { !it.isSideQuest }
    val sideQuests = quests.filter { it.isSideQuest }
    val completedCount = quests.count { it.isCompleted }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC908110C))
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .ornateWoodFrame(
                    cornerRadius = 10.dp,
                    borderColor = HarvestGold,
                    innerWell = MossSlate,
                    showRivets = true
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.MenuBook,
                    contentDescription = null,
                    tint = HarvestGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = str.questLogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = HarvestGold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DeepPine)
                        .border(1.5.dp, EmeraldCrest, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$completedCount / ${quests.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldCrest
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("quest_log_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close quest log",
                        tint = SoftCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Main Quests column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = str.mainQuestsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldCrest
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mainQuests, key = { it.id }) { q ->
                            QuestCard(q, str.doneLabel, str.activeLabel)
                        }
                    }
                }

                // Side Quests column
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = CeruleanGem,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = str.sideQuestsLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = CeruleanGem
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sideQuests, key = { it.id }) { q ->
                            QuestCard(q, str.doneLabel, str.activeLabel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestCard(
    quest: QuestEntry,
    doneLabel: String,
    activeLabel: String
) {
    val accent = if (quest.isCompleted) EmeraldCrest else if (quest.isSideQuest) CeruleanGem else HarvestGold
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (quest.isCompleted) DeepPine.copy(alpha = 0.72f) else DeepPine)
            .border(1.5.dp, if (quest.isCompleted) EmeraldCrest.copy(alpha = 0.65f) else MossBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Icon(
            imageVector = if (quest.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = accent,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (quest.isCompleted) MutedSage else SoftCream,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (quest.isCompleted) doneLabel else activeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontSize = 9.sp
                    )
                }
            }
            Text(
                text = quest.description,
                style = MaterialTheme.typography.bodySmall,
                color = if (quest.isCompleted) MutedSage.copy(alpha = 0.8f) else SoftCream.copy(alpha = 0.85f),
                lineHeight = 15.sp
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = quest.locationLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSage,
                    fontSize = 10.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(PixelInk.copy(alpha = 0.7f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = quest.rewardLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = HarvestGold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
