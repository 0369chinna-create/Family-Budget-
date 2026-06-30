package com.example.data

import kotlinx.coroutines.flow.Flow

class FinanceRepository(private val dao: FinanceDao) {
    val allFamilyMembers: Flow<List<FamilyMember>> = dao.getAllFamilyMembers()
    val allIncomes: Flow<List<IncomeSource>> = dao.getAllIncomes()
    val allExpenses: Flow<List<Expense>> = dao.getAllExpenses()
    val allSavingsGoals: Flow<List<SavingsGoal>> = dao.getAllSavingsGoals()

    suspend fun insertFamilyMember(member: FamilyMember): Long = dao.insertFamilyMember(member)
    suspend fun updateFamilyMember(member: FamilyMember) = dao.updateFamilyMember(member)
    suspend fun deleteFamilyMember(member: FamilyMember) = dao.deleteFamilyMember(member)

    suspend fun getIncomeForMonth(monthYear: String): IncomeSource? = dao.getIncomeForMonth(monthYear)
    suspend fun insertIncome(income: IncomeSource) = dao.insertIncome(income)
    suspend fun updateIncome(income: IncomeSource) = dao.updateIncome(income)
    suspend fun deleteIncome(income: IncomeSource) = dao.deleteIncome(income)

    fun getExpensesForPeriod(startTime: Long, endTime: Long): Flow<List<Expense>> = dao.getExpensesForPeriod(startTime, endTime)
    suspend fun insertExpense(expense: Expense) = dao.insertExpense(expense)
    suspend fun updateExpense(expense: Expense) = dao.updateExpense(expense)
    suspend fun deleteExpense(expense: Expense) = dao.deleteExpense(expense)

    suspend fun insertSavingsGoal(goal: SavingsGoal) = dao.insertSavingsGoal(goal)
    suspend fun updateSavingsGoal(goal: SavingsGoal) = dao.updateSavingsGoal(goal)
    suspend fun deleteSavingsGoal(goal: SavingsGoal) = dao.deleteSavingsGoal(goal)
}
