package com.ethora.chat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethora.chat.ui.i18n.rememberChatTranslator
import com.ethora.chat.ui.styling.chatPalette

/** The sign-in is no longer valid and could not be renewed (RN ChatWrapper, `sessionLost`). */
@Composable
internal fun SessionExpiredCard(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val palette = chatPalette()
    val t = rememberChatTranslator()
    Box(modifier.fillMaxSize().background(palette.surfaceSecondary), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .padding(24.dp)
                .widthIn(max = 320.dp)
                .background(palette.surface, RoundedCornerShape(12.dp))
                .padding(20.dp)
        ) {
            Text(
                t("session.expiredTitle"), Modifier.padding(bottom = 8.dp),
                color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold
            )
            Text(
                t("session.expiredBody"), Modifier.padding(bottom = 16.dp),
                color = palette.textSecondary, fontSize = 13.sp
            )
            Button(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.textOnPrimary)
            ) { Text(t("action.retry"), fontWeight = FontWeight.SemiBold) }
        }
    }
}
