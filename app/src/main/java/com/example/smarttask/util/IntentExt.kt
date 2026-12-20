package com.example.smarttask.util

import android.app.Activity
import android.content.Intent

fun Activity.launchAndFinish(target: Class<*>) {
    startActivity(Intent(this, target))
    finish()
}

/** Opens [target] and clears the whole back stack (used after logout). */
fun Activity.launchClearTask(target: Class<*>) {
    startActivity(
        Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    )
}
