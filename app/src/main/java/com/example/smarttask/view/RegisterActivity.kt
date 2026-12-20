package com.example.smarttask.view

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.smarttask.view.components.PasswordStrength
import com.example.smarttask.view.components.PrimaryButton
import com.example.smarttask.view.components.SecondaryButton
import com.example.smarttask.viewmodel.UserViewModel

class RegisterActivity : ComponentActivity() {
    private val vm: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContent {
            SmartTaskTheme {
                RegisterScreen(
                    vm = vm,
                    onLogin = { finish() },
                    onRegistered = { launchAndFinish(VerifyEmailActivity::class.java) }
                )
            }
        }
    }
}

@Composable
private fun RegisterScreen(
    vm: UserViewModel,
    onLogin: () -> Unit,
    onRegistered: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    val submit = { vm.register(name, email, password, confirm, onRegistered) }
    val mismatch = confirm.isNotEmpty() && confirm != password

    AuthLayout(title = "Create account", subtitle = "Start organizing your tasks in minutes") {
        vm.error?.let { MessageBanner(it, isError = true); Spacer(Modifier.height(16.dp)) }

        AppTextField(
            value = name, onValueChange = { name = it },
            label = "Full name", icon = Icons.Default.Person
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = email, onValueChange = { email = it },
            label = "Email", icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = password, onValueChange = { password = it },
            label = "Password", icon = Icons.Default.Lock, isPassword = true
        )
        if (password.isEmpty()) {
            Text(
                "At least 6 characters",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp)
            )
        } else {
            PasswordStrength(password)
        }
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = confirm, onValueChange = { confirm = it },
            label = "Confirm password", icon = Icons.Default.Lock, isPassword = true,
            imeAction = ImeAction.Done, onDone = { submit() },
            errorText = if (mismatch) "Passwords do not match" else null
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Create account", vm.loading) { submit() }

        Spacer(Modifier.height(24.dp))
        OrDivider("Already a member?")
        Spacer(Modifier.height(16.dp))
        SecondaryButton("Log in", onLogin)
    }
}
