package com.ahmedramadan.visuals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The admin sign-in screen. It only draws: the caller owns the fields and the request.
@Composable
internal fun SignInCard(
    pal: ArtPalette,
    isArabic: Boolean,
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    loginError: String?,
    isLoading: Boolean,
    onSubmit: () -> Unit
) {
    fun tr(ar: String, en: String) = if (isArabic) ar else en

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(tr("دخول مركز القيادة", "Command Studio Sign-In"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = pal.text)
        Spacer(Modifier.height(6.dp))
        Text(tr("مخصص لإدارة الـ Mini-CRM والتشريح والمحتوى والمجموعات", "Authorized administrators only · Full audit trail active"), fontSize = 12.sp, color = pal.muted)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = username, onValueChange = onUsernameChange, label = { Text(tr("البريد الإلكتروني", "Email")) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = password, onValueChange = onPasswordChange, label = { Text(tr("كلمة المرور", "Password")) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        if (loginError != null) Text(loginError, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onSubmit,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text(if (isLoading) tr("جاري التحقق...", "Verifying...") else tr("تسجيل الدخول الآمن", "Secure Sign In")) }
    }
}
