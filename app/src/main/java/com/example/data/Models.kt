package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_members")
data class FamilyMember(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val relationship: String // "Self", "Spouse", "Daughter", "Son", "Parent", "Other"
)

@Entity(tableName = "income_sources")
data class IncomeSource(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int, // Refers to FamilyMember.id, or 0 for "All Household"
    val netSalary: Double = 0.0,
    val dividends: Double = 0.0,
    val agricultural: Double = 0.0,
    val other: Double = 0.0,
    val monthYear: String = "" // "YYYY-MM"
) {
    val totalIncome: Double get() = netSalary + dividends + agricultural + other
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int, // Refers to FamilyMember.id
    val title: String,
    val amount: Double,
    val isFixed: Boolean, // true = Fixed (Needs), false = Variable (Wants)
    val category: String, // e.g., "Rent/EMI", "Groceries/Basic Food", etc.
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "RD", "Sukanya Suvidha", "PPF", "Emergency Fund", "Other"
    val targetAmount: Double,
    val currentAmount: Double,
    val interestRate: Double, // % rate (e.g., 6.7, 8.2, 7.1)
    val tenureYears: Int,
    val notes: String = ""
)
