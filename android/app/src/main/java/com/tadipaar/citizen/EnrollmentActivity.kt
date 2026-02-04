package com.tadipaar.citizen

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class EnrollmentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Programmatic UI for brevity in stub
        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.padding = 50

        val nameInput = EditText(this)
        nameInput.hint = "Full Name"
        layout.addView(nameInput)

        val phoneInput = EditText(this)
        phoneInput.hint = "Phone Number"
        layout.addView(phoneInput)

        val btnSubmit = Button(this)
        btnSubmit.text = "Capture Photos & Enroll"
        layout.addView(btnSubmit)

        setContentView(layout)

        btnSubmit.setOnClickListener {
            Toast.makeText(this, "Enrollment API not connected in Phase 0 Stub", Toast.LENGTH_LONG).show()
        }
    }
}
