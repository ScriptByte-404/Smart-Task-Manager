package com.example.smarttask.view

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
import com.example.smarttask.util.launchAndFinish
import com.example.smarttask.view.components.AppTextField
import com.example.smarttask.view.components.AuthLayout
import com.example.smarttask.view.components.MessageBanner
import com.example.smarttask.view.components.OrDivider
import com.example.smarttask.view.components.PrimaryButton
import com.example.smarttask.view.components.SecondaryButton
import com.example.smarttask.viewmodel.UserViewModel

class LoginActivity : ComponentActivity() {
    private val vm: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        // Already signed in? Skip the login screen.
        vm.currentUser()?.let { user ->
            route(user.verified)
            return
        }

        setContent {
            SmartTaskTheme {
                LoginScreen(
                    vm = vm,
                    onRegister = {
                        vm.clearMessages()
                        startActivity(Intent(this, RegisterActivity::class.java))
                    },
                    onForgot = {
                        vm.clearMessages()
                        startActivity(Intent(this, ForgotPasswordActivity::class.java))
                    },
                    onSuccess = { verified -> route(verified) }
                )
            }
        }
    }

    private fun route(verified: Boolean) {
        launchAndFinish(if (verified) DashboardActivity::class.java else VerifyEmailActivity::class.java)
    }
}

@Composable
private fun LoginScreen(
    vm: UserViewModel,
    onRegister: () -> Unit,
    onForgot: () -> Unit,
    onSuccess: (Boolean) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val submit = { vm.login(email, password, onSuccess) }

    AuthLayout(title = "Welcome back", subtitle = "Log in to pick up where you left off") {
        vm.error?.let { MessageBanner(it, isError = true); Spacer(Modifier.height(16.dp)) }
        vm.info?.let { MessageBanner(it, isError = false); Spacer(Modifier.height(16.dp)) }

        AppTextField(
            value = email, onValueChange = { email = it },
            label = "Email", icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = password, onValueChange = { password = it },
            label = "Password", icon = Icons.Default.Lock,
            isPassword = true, imeAction = ImeAction.Done, onDone = { submit() }
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onForgot) { Text("Forgot password?") }
        }
        Spacer(Modifier.height(4.dp))
        PrimaryButton("Log in", vm.loading) { submit() }

        Spacer(Modifier.height(24.dp))
        OrDivider("New to SmartTask?")
        Spacer(Modifier.height(16.dp))
        SecondaryButton("Create an account", onRegister)
    }
}
