package com.mahant.videocall.utils

import android.app.Activity
import android.content.Context
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

fun Context.toast(msg: String) =
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun View.visible()  { visibility = View.VISIBLE  }
fun View.gone()     { visibility = View.GONE     }
fun View.invisible(){ visibility = View.INVISIBLE }

fun Long.toCallDuration(): String {
    val seconds = (this / 1000) % 60
    val minutes = (this / 1000) / 60
    return String.format("%02d:%02d", minutes, seconds)
}
