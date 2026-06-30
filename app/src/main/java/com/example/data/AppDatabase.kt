package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [FamilyMember::class, IncomeSource::class, Expense::class, SavingsGoal::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun financeDao(): FinanceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "family_finance_db"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.financeDao()
                    
                    // 1. Populate Family Members
                    val m1 = dao.insertFamilyMember(FamilyMember(name = "Rajesh (Self)", age = 38, relationship = "Self"))
                    val m2 = dao.insertFamilyMember(FamilyMember(name = "Sunita (Spouse)", age = 35, relationship = "Spouse"))
                    val m3 = dao.insertFamilyMember(FamilyMember(name = "Aarav (Son)", age = 12, relationship = "Son"))
                    val m4 = dao.insertFamilyMember(FamilyMember(name = "Ananya (Daughter)", age = 8, relationship = "Daughter"))

                    // 2. Populate Income for Rajesh (Self)
                    dao.insertIncome(
                        IncomeSource(
                            memberId = m1.toInt(),
                            netSalary = 85000.0,
                            dividends = 3000.0,
                            agricultural = 5000.0,
                            other = 2000.0,
                            monthYear = "2026-06"
                        )
                    )

                    // 3. Populate Fixed Expenses
                    val now = System.currentTimeMillis()
                    val oneDay = 24 * 60 * 60 * 1000L
                    
                    dao.insertExpense(Expense(memberId = m1.toInt(), title = "House Rent / EMI", amount = 25000.0, isFixed = true, category = "Rent/EMI", timestamp = now - oneDay * 5))
                    dao.insertExpense(Expense(memberId = m1.toInt(), title = "Electricity & Water", amount = 3500.0, isFixed = true, category = "Electricity/Water/Gas", timestamp = now - oneDay * 4))
                    dao.insertExpense(Expense(memberId = m1.toInt(), title = "Monthly Groceries", amount = 12000.0, isFixed = true, category = "Groceries/Basic Food", timestamp = now - oneDay * 3))
                    dao.insertExpense(Expense(memberId = m3.toInt(), title = "Aarav School Fee", amount = 5000.0, isFixed = true, category = "School Fees/Tutoring", timestamp = now - oneDay * 2))
                    dao.insertExpense(Expense(memberId = m4.toInt(), title = "Ananya School Fee", amount = 4000.0, isFixed = true, category = "School Fees/Tutoring", timestamp = now - oneDay * 2))

                    // 4. Populate Variable Expenses
                    dao.insertExpense(Expense(memberId = m1.toInt(), title = "Mobile & Fiber Subs", amount = 1500.0, isFixed = false, category = "Mobile/Internet/Subscriptions", timestamp = now - oneDay * 6))
                    dao.insertExpense(Expense(memberId = m1.toInt(), title = "Petrol for SUV", amount = 4500.0, isFixed = false, category = "Petrol/Diesel", timestamp = now - oneDay * 3))
                    dao.insertExpense(Expense(memberId = m2.toInt(), title = "Sunday Family Dinner", amount = 3200.0, isFixed = false, category = "Dining out/Food Delivery", timestamp = now - oneDay))
                    dao.insertExpense(Expense(memberId = m3.toInt(), title = "Cinema Tickets & Snacks", amount = 1200.0, isFixed = false, category = "Cinema/Entertainment", timestamp = now - oneDay * 2))
                    dao.insertExpense(Expense(memberId = m2.toInt(), title = "Salon Services", amount = 1800.0, isFixed = false, category = "Salon/Gym", timestamp = now - oneDay * 5))
                    dao.insertExpense(Expense(memberId = m4.toInt(), title = "New Summer Clothes", amount = 2500.0, isFixed = false, category = "Clothes", timestamp = now - oneDay * 4))

                    // 5. Populate Savings & Schemes
                    dao.insertSavingsGoal(SavingsGoal(title = "PPF Fund (Rajesh)", type = "PPF", targetAmount = 150000.0, currentAmount = 45000.0, interestRate = 7.1, tenureYears = 15, notes = "Public Provident Fund (Tax Free)"))
                    dao.insertSavingsGoal(SavingsGoal(title = "Sukanya Suvidha (Ananya)", type = "Sukanya Suvidha", targetAmount = 150000.0, currentAmount = 30000.0, interestRate = 8.2, tenureYears = 15, notes = "Tax Free savings for daughters < 10yrs"))
                    dao.insertSavingsGoal(SavingsGoal(title = "Emergency Fund (6 Months)", type = "Emergency Fund", targetAmount = 510000.0, currentAmount = 150000.0, interestRate = 4.0, tenureYears = 1, notes = "Should cover 3 to 6 months of expenses"))
                    dao.insertSavingsGoal(SavingsGoal(title = "Recurring Deposit (RD)", type = "RD", targetAmount = 60000.0, currentAmount = 25000.0, interestRate = 6.7, tenureYears = 5, notes = "RD through post office/IPPB"))
                }
            }
        }
    }
}
