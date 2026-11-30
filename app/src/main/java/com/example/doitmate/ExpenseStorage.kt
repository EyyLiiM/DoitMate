
package com.example.doitmate

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ExpenseStorage {

    private const val PREF_NAME = "DoitMatePrefs"
    private const val KEY_BUDGET = "monthlyBudget"
    private const val KEY_EXPENSES = "expenses"

    private fun preferences(context: Context) =
        context.getSharedPreferences(
            PREF_NAME, Context.MODE_PRIVATE
        )

    fun saveBudget(context: Context, budget: Double) {
        preferences(context).edit()
            .putFloat(KEY_BUDGET, budget.toFloat())
            .apply()
    }

    fun getBudget(context: Context): Double {
        return preferences(context)
            .getFloat(KEY_BUDGET, 500.0f).toDouble()
    }

    fun saveExpenses(context: Context, expenses: List<Expense>) {

        val jsonArray = JSONArray()

        for (expense in expenses) {

            val item = JSONObject()

            item.put("id", expense.id)
            item.put("category", expense.category)
            item.put("description", expense.description)
            item.put("amount", expense.amount)
            item.put("date", expense.date)

            jsonArray.put(item)
        }

        preferences(context).edit()
            .putString(KEY_EXPENSES, jsonArray.toString())
            .apply()
    }

    fun getExpenses(context: Context): MutableList<Expense> {

        val result = mutableListOf<Expense>()

        val savedData = preferences(context)
            .getString(KEY_EXPENSES, "[]") ?: "[]"

        try {

            val jsonArray = JSONArray(savedData)

            for (i in 0 until jsonArray.length()) {

                val item = jsonArray.getJSONObject(i)

                result.add(
                    Expense(
                        id = item.getInt("id"),
                        category = item.getString("category"),
                        description = item.getString("description"),
                        amount = item.getDouble("amount"),
                        date = item.getString("date")
                    )
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return result
    }

    fun addExpense(context: Context, expense: Expense) {

        val expenses = getExpenses(context)

        expenses.add(expense)

        saveExpenses(context, expenses)
    }

    // Delete Expense
    fun deleteExpense(context: Context, expenseId: Int) {

        val expenses = getExpenses(context)

        expenses.removeAll { it.id == expenseId }

        saveExpenses(context, expenses)
    }
}
