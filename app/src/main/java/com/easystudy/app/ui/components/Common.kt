package com.easystudy.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.easystudy.app.domain.Subject
import com.easystudy.app.domain.WrongQuestion
import com.easystudy.app.domain.masteryLabel
import com.easystudy.app.ui.theme.Chinese
import com.easystudy.app.ui.theme.English
import com.easystudy.app.ui.theme.InkMuted
import com.easystudy.app.ui.theme.MathColor
import com.easystudy.app.ui.theme.PrimarySoft

@Composable
fun SubjectChip(subject: Subject) {
    val color = when (subject) {
        Subject.CHINESE -> Chinese
        Subject.MATH -> MathColor
        Subject.ENGLISH -> English
    }
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(subject.label) },
        colors = AssistChipDefaults.assistChipColors(
            disabledContainerColor = color.copy(alpha = 0.15f),
            disabledLabelColor = color,
        ),
    )
}

@Composable
fun QuestionListItem(
    question: WrongQuestion,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SubjectChip(question.subject)
                Box(
                    modifier = Modifier
                        .background(PrimarySoft, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(masteryLabel(question.mastery), color = MathColor, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = question.stem,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium,
            )
            if (question.knowledgeTags.isNotEmpty()) {
                Text(
                    text = question.knowledgeTags.joinToString(" · "),
                    color = InkMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}
