package com.example.smarttask.view

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.smarttask.ui.theme.SmartTaskTheme
import com.example.smarttask.util.launchAndFinish
import com.example.smarttask.util.launchClearTask
import com.example.smarttask.view.components.AuthLayout
import com.example.smarttask.view.components.MessageBanner
import com.example.smarttask.view.components.PrimaryButton
import com.example.smarttask.viewmodel.UserViewModel
import kotlinx.coroutines.delay

class VerifyEmailActivity : ComponentActivity() {
    private val vm: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        val user = vm.currentUser()
        if (user == null) {
            launchAndFinish(LoginActivity::class.java)
            return
        }
        if (user.verified) {
            launchAndFinish(DashboardActivity::class.java)
            return
        }

        setContent {
            SmartTaskTheme {
                VerifyScreen(
                    vm = vm,
                    email = user.email,
                    onVerified = { launchAndFinish(DashboardActivity::class.java) },
                    onSwitchAccount = {
                        vm.logout()
                        launchClearTask(LoginActivity::class.java)
                    }
                )
            }
        }
    }
}

@Composable
private fun VerifyScreen(
    vm: UserViewModel,
    email: String,
    onVerified: () -> Unit,
    onSwitchAccount: () -> Unit
) {
    var cooldown by remember { mutableIntStateOf(0) }
    LaunchedEffect(cooldown) {
        if (cooldown > 0) {
            delay(1000)
            cooldown -= 1
        }
    }

    AuthLayout(title = "Verify your email", subtitle = "We sent a link to $email") {
        vm.error?.let { MessageBanner(it, isError = true); Spacer(Modifier.height(16.dp)) }
        vm.info?.let { MessageBanner(it, isError = false); Spacer(Modifier.height(16.dp)) }

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Email, null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Step("1", "Open the email from Firebase (check spam too)")
            Step("2", "Tap the verification link")
            Step("3", "Come back here and tap the button below")
        }
        Spacer(Modifier.height(24.dp))
        PrimaryButton("I've verified my email", vm.loading) { vm.checkVerified(onVerified) }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = { vm.resendVerification { cooldown = 30 } },
            enabled = !vm.loading && cooldown == 0,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(if (cooldown > 0) "Resend in ${cooldown}s" else "Resend email")
        }
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onSwitchAccount, modifier = Modifier.fillMaxWidth()) {
            Text("Use a different account")
        }
    }
}

@Composable
private fun Step(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
