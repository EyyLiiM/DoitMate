
package com.example.doitmate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AboutActivity : AppCompatActivity() {

    private val githubUrl =
        "https://github.com/EyyLiiM/DoitMate"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_about)

        // Adjust screen padding
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.aboutMain)
        ) { view, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        // Connect XML components
        val txtDeveloperInfo =
            findViewById<TextView>(R.id.txtDeveloperInfo)

        val txtGithubLink =
            findViewById<TextView>(R.id.txtGithubLink)

        val btnGithub =
            findViewById<Button>(R.id.btnGithub)

        val btnBackAbout =
            findViewById<Button>(R.id.btnBackAbout)

        // Developer information
        txtDeveloperInfo.text = """
            Student Name: MUHAMMAD ALIM ILMAN BIN KAMRUZAMAN

            Student ID: 2025223794

            Group: CS2703B1

            Programme Code: CS270

        """.trimIndent()

        // Open GitHub using button
        btnGithub.setOnClickListener {
            openGithub()
        }

        txtGithubLink.setOnClickListener {
            openGithub()
        }

        btnBackAbout.setOnClickListener {
            finish()
        }
    }

    private fun openGithub() {

        try {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(githubUrl)
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Unable to open GitHub.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
