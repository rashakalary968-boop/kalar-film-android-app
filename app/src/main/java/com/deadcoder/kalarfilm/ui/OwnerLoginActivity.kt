package com.deadcoder.kalarfilm.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.deadcoder.kalarfilm.R

object OwnerAccess {
    const val OWNER_KEY = "KALAR-OWNER-2026"
}

class OwnerLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner_login)

        val keyField = findViewById<EditText>(R.id.etOwnerKey)
        findViewById<Button>(R.id.btnOwnerAccess).setOnClickListener {
            if (keyField.text?.toString()?.trim() == OwnerAccess.OWNER_KEY) {
                startActivity(Intent(this, OwnerPanelActivity::class.java))
                finish()
            } else {
                keyField.error = "Invalid key"
                Toast.makeText(this, "کلیلەکە هەڵەیە", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
