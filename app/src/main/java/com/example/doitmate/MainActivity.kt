
package com.example.doitmate

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var txtBalance: TextView
    private lateinit var txtBudget: TextView
    private lateinit var txtExpenses: TextView
    private lateinit var txtStatus: TextView
    private lateinit var budgetProgress: ProgressBar

    private var budget = 0.0
    private var totalExpenses = 0.0
    private var balance = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            view.setPadding(
                bars.left, bars.top,
                bars.right, bars.bottom
            )
            insets
        }

        // Connect XML components
        txtBalance = findViewById(R.id.txtBalance)
        txtBudget = findViewById(R.id.txtBudget)
        txtExpenses = findViewById(R.id.txtExpenses)
        txtStatus = findViewById(R.id.txtStatus)
        budgetProgress = findViewById(R.id.budgetProgress)

        val btnAddExpense =
            findViewById<Button>(R.id.btnAddExpense)

        val btnSetBudget =
            findViewById<Button>(R.id.btnSetBudget)

        val btnHistory =
            findViewById<Button>(R.id.btnHistory)

        val btnShare =
            findViewById<Button>(R.id.btnShare)

        val btnAbout =
            findViewById<Button>(R.id.btnAbout)

        updateDashboard()

        btnAddExpense.setOnClickListener {
            showAddExpense()
        }

        btnSetBudget.setOnClickListener {
            showSetBudget()
        }

        btnHistory.setOnClickListener {
            showHistory()
        }

        btnShare.setOnClickListener {
            shareSummary()
        }

        btnAbout.setOnClickListener {
            showAbout()
        }
    }

    private fun money(amount: Double): String {
        return String.format(
            Locale.US, "RM %.2f", amount
        )
    }

    private fun updateDashboard() {

        budget = ExpenseStorage.getBudget(this)

        val expenses = ExpenseStorage.getExpenses(this)

        totalExpenses = expenses.sumOf { it.amount }

        balance = budget - totalExpenses

        val percentage = if (budget > 0) {
            (totalExpenses / budget) * 100
        } else {
            0.0
        }

        txtBudget.text = "Monthly Budget: ${money(budget)}"

        txtExpenses.text =
            "Total Expenses: ${money(totalExpenses)}"

        txtBalance.text = money(balance)

        budgetProgress.progress =
            percentage.toInt().coerceIn(0, 100)

        // Budget status
        val status: String
        val color: Int

        when {
            totalExpenses > budget -> {
                status = "Over Budget"
                color = Color.parseColor("#DC2626")
            }

            percentage >= 80 -> {
                status = "Warning"
                color = Color.parseColor("#B45309")
            }

            else -> {
                status = "Good Budget"
                color = Color.parseColor("#15803D")
            }
        }

        txtStatus.text = "$status - ${
            String.format(Locale.US, "%.1f", percentage)
        }%"

        txtStatus.setTextColor(color)

        budgetProgress.progressTintList =
            ColorStateList.valueOf(color)
    }

    private fun showSetBudget() {

        val input = EditText(this)

        input.hint = "Enter monthly budget"

        input.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        input.setText(budget.toString())

        val dialog = AlertDialog.Builder(this)
            .setTitle("Set Monthly Budget")
            .setView(input)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val newBudget =
                input.text.toString().toDoubleOrNull()

            if (newBudget == null ||
                !newBudget.isFinite() ||
                newBudget <= 0 ||
                newBudget > 1000000
            ) {
                input.error = "Enter a valid budget (RM 0.01 - 1,000,000)"
            } else if (newBudget < 0.01) {
                input.error = "Minimum budget is RM 0.01"
            } else {

                ExpenseStorage.saveBudget(
                    this, newBudget
                )

                updateDashboard()

                Toast.makeText(
                    this,
                    "Budget updated successfully",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
        }
    }

    private fun showAddExpense() {

        val layout = LinearLayout(this)

        layout.orientation = LinearLayout.VERTICAL

        val padding =
            (20 * resources.displayMetrics.density).toInt()

        layout.setPadding(padding, padding, padding, padding)

        val categories = arrayOf(
            "Food",
            "Transport",
            "Education",
            "Shopping",
            "Entertainment",
            "Bills",
            "Others"
        )

        val spinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adapter

        val descriptionInput = EditText(this)

        descriptionInput.hint = "Description"

        val amountInput = EditText(this)

        amountInput.hint = "Amount (RM)"

        amountInput.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        layout.addView(spinner)
        layout.addView(descriptionInput)
        layout.addView(amountInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Add Expense")
            .setView(layout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val category =
                spinner.selectedItem.toString()

            val description =
                descriptionInput.text.toString().trim()

            val amount =
                amountInput.text.toString().toDoubleOrNull()

            if (description.isEmpty()) {

                descriptionInput.error =
                    "Please enter a description"

            } else if (amount == null ||
                !amount.isFinite() ||
                amount < 0.01 ||
                amount > 1000000
            ) {

                amountInput.error =
                    "Enter a valid amount (RM 0.01 - 1,000,000)"

            } else {

                val date = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                ).format(Date())

                val expenses =
                    ExpenseStorage.getExpenses(this)

                val newId =
                    (expenses.maxOfOrNull { it.id } ?: 0) + 1

                val expense = Expense(
                    id = newId,
                    category = category,
                    description = description,
                    amount = amount,
                    date = date
                )

                ExpenseStorage.addExpense(this, expense)

                updateDashboard()

                Toast.makeText(
                    this,
                    "Expense added successfully",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
        }
    }

    private fun showHistory() {

        val expenses = ExpenseStorage.getExpenses(this)

        if (expenses.isEmpty()) {

            AlertDialog.Builder(this)
                .setTitle("Expense History")
                .setMessage("No expenses recorded.")
                .setPositiveButton("Close", null)
                .show()

            return
        }

        val density = resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val scrollView = ScrollView(this).apply {
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }

        val tableLayout = TableLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            isStretchAllColumns = true
        }

        // Table Header
        val headerRow = TableRow(this).apply {
            setBackgroundColor(Color.parseColor("#2563EB"))
            setPadding(dp(6), dp(10), dp(6), dp(10))
        }

        val headers = arrayOf("Date", "Category", "Description", "Amount")
        for (headerText in headers) {
            val tv = TextView(this).apply {
                text = headerText
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                textSize = 13f
                setPadding(dp(4), dp(4), dp(4), dp(4))
                if (headerText == "Amount") {
                    gravity = Gravity.END
                }
            }
            headerRow.addView(tv)
        }
        tableLayout.addView(headerRow)

        // Table Rows
        val reversedExpenses = expenses.reversed()
        for ((index, expense) in reversedExpenses.withIndex()) {
            val dataRow = TableRow(this).apply {
                val bgColor = if (index % 2 == 0) Color.parseColor("#FFFFFF") else Color.parseColor("#F1F5F9")
                setBackgroundColor(bgColor)
                setPadding(dp(6), dp(8), dp(6), dp(8))
            }

            val dateTv = TextView(this).apply {
                text = expense.date
                textSize = 12f
                setTextColor(Color.parseColor("#475569"))
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }

            val categoryTv = TextView(this).apply {
                text = expense.category
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#0F172A"))
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }

            val descTv = TextView(this).apply {
                text = expense.description
                textSize = 12f
                setTextColor(Color.parseColor("#334155"))
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }

            val amountTv = TextView(this).apply {
                text = money(expense.amount)
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#DC2626"))
                gravity = Gravity.END
                setPadding(dp(4), dp(4), dp(4), dp(4))
            }

            dataRow.addView(dateTv)
            dataRow.addView(categoryTv)
            dataRow.addView(descTv)
            dataRow.addView(amountTv)

            tableLayout.addView(dataRow)
        }

        scrollView.addView(tableLayout)

        AlertDialog.Builder(this)
            .setTitle("Expense History")
            .setView(scrollView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun shareSummary() {

        val summary = """
            DoitMate - Budget Summary

            Monthly Budget: ${money(budget)}
            Total Expenses: ${money(totalExpenses)}
            Remaining Balance: ${money(balance)}
            Status: ${txtStatus.text}

            Manage your money wisely with DoitMate!
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND)

        intent.type = "text/plain"

        intent.putExtra(Intent.EXTRA_TEXT, summary)

        startActivity(
            Intent.createChooser(
                intent, "Share Budget Summary"
            )
        )
    }

    private fun showAbout() {

        val githubUrl = "https://github.com/EyyLiiM/DoitMate"

        val information = """
            DoitMate
            Smart Student Budget Tracker

            Developed by: MUHAMMAD ALIM ILMAN BIN KAMARUZAMAN
            Student ID: 2025223794
            Group: CS2703B1
            Programme: CS270

            Copyright © 2026 DoitMate
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("About DoitMate")
            .setMessage(information)
            .setPositiveButton("Close", null)
            .setNeutralButton("Open GitHub") { _, _ ->
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl))
                startActivity(intent)
            }
            .show()
    }
}
