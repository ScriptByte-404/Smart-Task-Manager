package com.example.smarttask.view

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.smarttask.ui.theme.SmartTaskTheme
import com.example.smarttask.view.components.AppTextField
import com.example.smarttask.view.components.AuthLayout
import com.example.smarttask.view.components.MessageBanner
import com.example.smarttask.view.components.PrimaryButton
import com.example.smarttask.viewmodel.UserViewModel

class ForgotPasswordActivity : ComponentActivity() {
    private val vm: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            SmartTaskTheme {
                ForgotScreen(vm = vm, onBack = { finish() })
            }
        }
    }
}

@Composable
private fun ForgotScreen(vm: UserViewModel, onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    val submit = { vm.resetPassword(email) }

    AuthLayout(title = "Reset password", subtitle = "Enter your email and we'll send a reset link") {
        vm.error?.let { MessageBanner(it, isError = true); Spacer(Modifier.height(16.dp)) }
        vm.info?.let { MessageBanner(it, isError = false); Spacer(Modifier.height(16.dp)) }

        AppTextField(
            value = email, onValueChange = { email = it },
            label = "Email", icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done, onDone = { submit() }
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Send reset link", vm.loading) { submit() }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to login")
        }
    }
}
