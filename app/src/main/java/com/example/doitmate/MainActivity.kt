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
import androidx.core.content.ContextCompat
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

    override fun onResume() {
        super.onResume()
        updateDashboard()
    }

    private fun isValidAmount(value: String): Boolean {

        val text = value.trim()

        val amount = text.toDoubleOrNull()
            ?: return false

        val pattern = Regex("[0-9]+(\\.[0-9]{1,2})?")

        return amount.isFinite() &&
                amount >= 0.01 &&
                amount <= 1000000 &&
                pattern.matches(text)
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
            budget <= 0 -> {
                status = "No Budget Set"
                color = Color.parseColor("#94A3B8")
            }

            totalExpenses > budget -> {
                status = "Over Budget"
                color = Color.parseColor("#F87171")
            }

            percentage >= 80 -> {
                status = "Warning"
                color = Color.parseColor("#FBBF24")
            }

            else -> {
                status = "Good Budget"
                color = Color.parseColor("#4ADE80")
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

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        val pad = (20 * resources.displayMetrics.density).toInt()
        container.setPadding(pad, pad, pad, pad)

        val input = EditText(this)
        input.hint = "Enter monthly budget"
        input.setHintTextColor(Color.parseColor("#94A3B8"))
        input.setTextColor(Color.parseColor("#F8FAFC"))
        input.background = ContextCompat.getDrawable(this, R.drawable.bg_input_field)
        val p = (12 * resources.displayMetrics.density).toInt()
        input.setPadding(p, p, p, p)
        input.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
        input.setText(budget.toString())
        container.addView(input)

        val dialog = AlertDialog.Builder(this, R.style.DarkDialogTheme)
            .setTitle("Set Monthly Budget")
            .setView(container)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_card_surface)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(Color.parseColor("#60A5FA"))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(Color.parseColor("#94A3B8"))

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val budgetText = input.text.toString().trim()

            if (!isValidAmount(budgetText)) {

                input.error =
                    "Enter RM 0.01 - 1,000,000 (max 2 decimal places)"

            } else {

                val newBudget = budgetText.toDouble()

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

        val pad = (20 * resources.displayMetrics.density).toInt()
        val fieldPadding = (12 * resources.displayMetrics.density).toInt()
        val fieldMargin = (12 * resources.displayMetrics.density).toInt()

        layout.setPadding(pad, pad, pad, pad)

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
            R.layout.spinner_item_dark,
            categories
        )
        adapter.setDropDownViewResource(
            R.layout.spinner_dropdown_item_dark
        )
        spinner.adapter = adapter
        spinner.background = ContextCompat.getDrawable(this, R.drawable.bg_input_field)
        spinner.setPadding(fieldPadding, fieldPadding, fieldPadding, fieldPadding)
        val spinnerParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        spinnerParams.bottomMargin = fieldMargin
        spinner.layoutParams = spinnerParams

        val descriptionInput = EditText(this)
        descriptionInput.hint = "Description"
        descriptionInput.setHintTextColor(Color.parseColor("#94A3B8"))
        descriptionInput.setTextColor(Color.parseColor("#F8FAFC"))
        descriptionInput.background = ContextCompat.getDrawable(this, R.drawable.bg_input_field)
        descriptionInput.setPadding(fieldPadding, fieldPadding, fieldPadding, fieldPadding)
        val descParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        descParams.bottomMargin = fieldMargin
        descriptionInput.layoutParams = descParams

        val amountInput = EditText(this)
        amountInput.hint = "Amount (RM)"
        amountInput.setHintTextColor(Color.parseColor("#94A3B8"))
        amountInput.setTextColor(Color.parseColor("#F8FAFC"))
        amountInput.background = ContextCompat.getDrawable(this, R.drawable.bg_input_field)
        amountInput.setPadding(fieldPadding, fieldPadding, fieldPadding, fieldPadding)
        amountInput.inputType =
            InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

        layout.addView(spinner)
        layout.addView(descriptionInput)
        layout.addView(amountInput)

        val dialog = AlertDialog.Builder(this, R.style.DarkDialogTheme)
            .setTitle("Add Expense")
            .setView(layout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
        dialog.window?.setBackgroundDrawableResource(R.drawable.bg_card_surface)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(Color.parseColor("#60A5FA"))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(Color.parseColor("#94A3B8"))

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val category =
                spinner.selectedItem.toString()

            val description =
                descriptionInput.text.toString().trim()

            val amountText =
                amountInput.text.toString().trim()

            if (description.isEmpty()) {

                descriptionInput.error =
                    "Please enter a description"

            } else if (!isValidAmount(amountText)) {

                amountInput.error =
                    "Enter RM 0.01 - 1,000,000 (max 2 decimal places)"

            } else {

                val amount = amountText.toDouble()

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
        val intent = Intent(this, HistoryActivity::class.java)
        startActivity(intent)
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
        val intent = Intent(this, AboutActivity::class.java)
        startActivity(intent)
    }
}
