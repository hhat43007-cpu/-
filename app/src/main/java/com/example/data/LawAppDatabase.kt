package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. Case Entity (القضايا)
// ==========================================
@Entity(tableName = "law_cases")
data class LawCase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val clientPhone: String,
    val clientEmail: String,
    val caseNumber: String,
    val courtName: String,
    val judgeName: String,
    val opponentLawyer: String,
    val priority: String, // منخفضة، متوسطة، عالية
    val status: String,   // جارية، معلقة، منتهية، مؤجلة
    val category: String, // مدني، تجاري، أحوال شخصية، إداري، عمالي، جنائي جسيم، جنائي غير جسيم
    val subject: String,
    val notes: String,
    val previousSessionResult: String,
    val tags: String,                  // Comma-separated tags
    val simulatedAttachmentName: String? = null,
    val simulatedAttachmentData: String? = null, // base64 string
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 2. Court Appointment / Hearing Entity (الجلسات)
// ==========================================
@Entity(tableName = "court_appointments")
data class CourtAppointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val caseNumber: String,
    val courtName: String,
    val sessionType: String, // استماع، مرافعة، حكم، اجتماع، تحقيق، صلح، طعن
    val sessionDateGregorian: String, // e.g. "2026-06-25"
    val sessionDateHijri: String,     // e.g. "12 ذو الحجة 1447"
    val sessionTime: String,
    val judgeName: String,
    val sessionObjective: String,
    val status: String,               // قادمة، مؤجلة، منتهية
    val prevSessionAction: String,    // ما جرى في الجلسة السابقة
    val nextSessionNotes: String,     // ملاحظات الجلسة القادمة
    val notificationsEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 3. Task Entity (المهام)
// ==========================================
@Entity(tableName = "law_tasks")
data class LawTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val caseNumber: String,
    val priority: String, // عالية، متوسطة، منخفضة
    val status: String,   // قيد التنفيذ، مكتملة، متأخرة، ملغاة
    val dueDate: String,  // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 4. Client Profile Entity (الموكلين)
// ==========================================
@Entity(tableName = "client_profiles")
data class ClientProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val nationalId: String,
    val address: String,
    val notes: String,
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// 5. Finance Entry Entity (المالية)
// ==========================================
@Entity(tableName = "finance_entries")
data class FinanceEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseNumber: String,
    val clientName: String,
    val title: String,
    val amount: Double,
    val type: String,   // أتعاب، رسوم محكمة، نفقات، أخرى
    val status: String, // محصّل، معلق
    val date: String,   // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
)

// ==========================================
// DAOs
// ==========================================
@Dao
interface LawCaseDao {
    @Query("SELECT * FROM law_cases ORDER BY createdAt DESC")
    fun getAllCases(): Flow<List<LawCase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(lawCase: LawCase)

    @Update
    suspend fun updateCase(lawCase: LawCase)

    @Delete
    suspend fun deleteCase(lawCase: LawCase)
}

@Dao
interface CourtAppointmentDao {
    @Query("SELECT * FROM court_appointments ORDER BY sessionDateGregorian ASC")
    fun getAllAppointments(): Flow<List<CourtAppointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: CourtAppointment)

    @Update
    suspend fun updateAppointment(appointment: CourtAppointment)

    @Delete
    suspend fun deleteAppointment(appointment: CourtAppointment)
}

@Dao
interface LawTaskDao {
    @Query("SELECT * FROM law_tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<LawTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: LawTask)

    @Update
    suspend fun updateTask(task: LawTask)

    @Delete
    suspend fun deleteTask(task: LawTask)
}

@Dao
interface ClientProfileDao {
    @Query("SELECT * FROM client_profiles ORDER BY name ASC")
    fun getAllClients(): Flow<List<ClientProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientProfile)

    @Update
    suspend fun updateClient(client: ClientProfile)

    @Delete
    suspend fun deleteClient(client: ClientProfile)
}

@Dao
interface FinanceEntryDao {
    @Query("SELECT * FROM finance_entries ORDER BY date DESC")
    fun getAllFinanceEntries(): Flow<List<FinanceEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceEntry(entry: FinanceEntry)

    @Update
    suspend fun updateFinanceEntry(entry: FinanceEntry)

    @Delete
    suspend fun deleteFinanceEntry(entry: FinanceEntry)
}

// ==========================================
// Room Database
// ==========================================
@Database(
    entities = [
        LawCase::class,
        CourtAppointment::class,
        LawTask::class,
        ClientProfile::class,
        FinanceEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LawAppDatabase : RoomDatabase() {
    abstract fun lawCaseDao(): LawCaseDao
    abstract fun courtAppointmentDao(): CourtAppointmentDao
    abstract fun lawTaskDao(): LawTaskDao
    abstract fun clientProfileDao(): ClientProfileDao
    abstract fun financeEntryDao(): FinanceEntryDao

    companion object {
        @Volatile
        private var INSTANCE: LawAppDatabase? = null

        fun getDatabase(context: Context): LawAppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LawAppDatabase::class.java,
                    "alwutaihi_law_v2_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// Unified Repository Pattern
// ==========================================
class LawAppRepository(private val db: LawAppDatabase) {
    val lawCaseDao = db.lawCaseDao()
    val courtAppointmentDao = db.courtAppointmentDao()
    val lawTaskDao = db.lawTaskDao()
    val clientProfileDao = db.clientProfileDao()
    val financeEntryDao = db.financeEntryDao()

    // Cases API
    val allCases: Flow<List<LawCase>> = lawCaseDao.getAllCases()
    suspend fun insertCase(c: LawCase) = lawCaseDao.insertCase(c)
    suspend fun updateCase(c: LawCase) = lawCaseDao.updateCase(c)
    suspend fun deleteCase(c: LawCase) = lawCaseDao.deleteCase(c)

    // Appointments API
    val allAppointments: Flow<List<CourtAppointment>> = courtAppointmentDao.getAllAppointments()
    suspend fun insertAppointment(a: CourtAppointment) = courtAppointmentDao.insertAppointment(a)
    suspend fun updateAppointment(a: CourtAppointment) = courtAppointmentDao.updateAppointment(a)
    suspend fun deleteAppointment(a: CourtAppointment) = courtAppointmentDao.deleteAppointment(a)

    // Tasks API
    val allTasks: Flow<List<LawTask>> = lawTaskDao.getAllTasks()
    suspend fun insertTask(t: LawTask) = lawTaskDao.insertTask(t)
    suspend fun updateTask(t: LawTask) = lawTaskDao.updateTask(t)
    suspend fun deleteTask(t: LawTask) = lawTaskDao.deleteTask(t)

    // Clients API
    val allClients: Flow<List<ClientProfile>> = clientProfileDao.getAllClients()
    suspend fun insertClient(cl: ClientProfile) = clientProfileDao.insertClient(cl)
    suspend fun updateClient(cl: ClientProfile) = clientProfileDao.updateClient(cl)
    suspend fun deleteClient(cl: ClientProfile) = clientProfileDao.deleteClient(cl)

    // Finance API
    val allFinanceEntries: Flow<List<FinanceEntry>> = financeEntryDao.getAllFinanceEntries()
    suspend fun insertFinanceEntry(f: FinanceEntry) = financeEntryDao.insertFinanceEntry(f)
    suspend fun updateFinanceEntry(f: FinanceEntry) = financeEntryDao.updateFinanceEntry(f)
    suspend fun deleteFinanceEntry(f: FinanceEntry) = financeEntryDao.deleteFinanceEntry(f)
}
