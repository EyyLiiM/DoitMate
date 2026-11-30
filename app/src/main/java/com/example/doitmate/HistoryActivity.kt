package com.example.doitmate

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var txtHistoryTotal: TextView
    private lateinit var txtTransactionCount: TextView
    private lateinit var txtEmptyHistory: TextView
    private lateinit var historyContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_history)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.historyMain)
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

        txtHistoryTotal =
            findViewById(R.id.txtHistoryTotal)

        txtTransactionCount =
            findViewById(R.id.txtTransactionCount)

        txtEmptyHistory =
            findViewById(R.id.txtEmptyHistory)

        historyContainer =
            findViewById(R.id.historyContainer)

        val btnBack =
            findViewById<Button>(R.id.btnBack)

        displayHistory()

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun money(amount: Double): String {

        return String.format(
            Locale.US,
            "RM %.2f",
            amount
        )
    }

    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }

    private fun displayHistory() {

        val expenses =
            ExpenseStorage.getExpenses(this)

        val total =
            expenses.sumOf { it.amount }

        txtHistoryTotal.text = money(total)

        txtTransactionCount.text =
            "${expenses.size} transactions"

        historyContainer.removeAllViews()

        if (expenses.isEmpty()) {

            txtEmptyHistory.visibility = View.VISIBLE

        } else {

            txtEmptyHistory.visibility = View.GONE

            for (expense in expenses.reversed()) {

                createExpenseCard(expense)
            }
        }
    }

    private fun createExpenseCard(expense: Expense) {

        val card = LinearLayout(this)

        card.orientation = LinearLayout.VERTICAL

        card.setPadding(
            dp(16),
            dp(16),
            dp(16),
            dp(16)
        )

        val background = GradientDrawable()

        background.setColor(Color.parseColor("#1E293B"))

        background.setStroke(dp(1), Color.parseColor("#334155"))

        background.cornerRadius = dp(18).toFloat()

        card.background = background

        card.elevation = dp(4).toFloat()

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.bottomMargin = dp(12)

        card.layoutParams = params

        val category = TextView(this)

        category.text = expense.category

        category.textSize = 18f

        category.setTextColor(
            Color.parseColor("#F8FAFC")
        )

        category.setTypeface(
            null,
            Typeface.BOLD
        )

        val description = TextView(this)

        description.text = expense.description

        description.textSize = 15f

        description.setTextColor(
            Color.parseColor("#94A3B8")
        )

        val amount = TextView(this)

        amount.text = "-${money(expense.amount)}"

        amount.textSize = 20f

        amount.setTextColor(
            Color.parseColor("#F87171")
        )

        amount.setTypeface(
            null,
            Typeface.BOLD
        )

        val date = TextView(this)

        date.text = "Date: ${expense.date}"

        date.textSize = 13f

        date.setTextColor(
            Color.parseColor("#64748B")
        )

        card.addView(category)

        card.addView(description)

        card.addView(amount)

        card.addView(date)

        historyContainer.addView(card)
    }
}
