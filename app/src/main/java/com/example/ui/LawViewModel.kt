package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LawViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LawAppDatabase.getDatabase(application)
    private val repository = LawAppRepository(db)

    // Screen navigation
    var currentScreen by mutableStateOf(Screen.Dashboard)
    
    // Clients state
    val clientFiles: StateFlow<List<ClientFile>> = repository.allClientFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clientCount: StateFlow<Int> = repository.clientCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Appointments state
    val appointments: StateFlow<List<CourtAppointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI form inputs for ClientFile Creation
    var clientFormName by mutableStateOf("")
    var clientFormPhone by mutableStateOf("")
    var clientFormNationalId by mutableStateOf("")
    var clientFormCategory by mutableStateOf("مدني")
    var clientFormStatus by mutableStateOf("قيد الدراسة")
    var clientFormSubject by mutableStateOf("")
    var clientFormNotes by mutableStateOf("")

    // UI form inputs for Appointment Creation
    var appFormClientName by mutableStateOf("")
    var appFormCaseNum by mutableStateOf("")
    var appFormCourt by mutableStateOf("محكمة غرب الأمانة")
    var appFormDate by mutableStateOf("")
    var appFormTime by mutableStateOf("")
    var appFormJudge by mutableStateOf("")
    var appFormObjective by mutableStateOf("")

    // Advisor chatbot state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(
            text = "السلام عليكم ورحمة الله وبركاته. أنا المستشار الرقمي لمكتب المحامي عبدالله الوتيحي. كيف يمكنني مساعدتك اليوم في شؤون القانون والتوثيق اليمني؟",
            isUser = false
        )
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    var chatInputText by mutableStateOf("")
    var isChatLoading by mutableStateOf(false)

    // Library search state
    var lawSearchQuery by mutableStateOf("")
    
    // Tautheeq filter tab
    var activeTautheeqIndex by mutableStateOf(0)

    init {
        // Pre-populate some demo court appointments and client files if empty
        viewModelScope.launch {
            clientFiles.first { true } // Trigger collection
            if (clientFiles.value.isEmpty()) {
                repository.insertClient(
                    ClientFile(
                        name = "صالح أحمد ناصر",
                        phone = "771122334",
                        nationalId = "01010045618",
                        caseCategory = "تجاري",
                        caseStatus = "متداولة",
                        subject = "نزاع شركاء حول محلات تجارية في باب اليمن",
                        notes = "تم تسليم الضمان التجاري ومسودة العقد وجاري إعداد اللائحة الردية."
                    )
                )
                repository.insertClient(
                    ClientFile(
                        name = "أروى محمد صالح",
                        phone = "733445566",
                        nationalId = "02010098177",
                        caseCategory = "أحوال شخصية",
                        caseStatus = "قيد الدراسة",
                        subject = "رفع دعوى نفقة شرعية وحضانة أطفال",
                        notes = "الزوج مقيم بالخارج، جاري متابعة المحكمة لتسليم إعلانات التكليف بالحضور."
                    )
                )
            }

            if (appointments.value.isEmpty()) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val calendar = Calendar.getInstance()
                
                // Session 1: after 2 days
                calendar.add(Calendar.DAY_OF_YEAR, 2)
                val date1 = sdf.format(calendar.time)
                repository.insertAppointment(
                    CourtAppointment(
                        clientName = "صالح أحمد ناصر",
                        caseNumber = "ج-١٣٤ / ٢٠٢٦",
                        courtName = "المحكمة التجارية بالأمانة",
                        sessionDate = date1,
                        sessionTime = "09:30 ص",
                        judgeName = "القاضي يحيى الخالد",
                        sessionObjective = "تقديم وثائق الملكية ودفاتر الحسابات الختامية المعمدة",
                        status = "قادمة"
                    )
                )

                // Session 2: after 5 days
                calendar.add(Calendar.DAY_OF_YEAR, 3)
                val date2 = sdf.format(calendar.time)
                repository.insertAppointment(
                    CourtAppointment(
                        clientName = "عمرو عبدالكريم الجوفي",
                        caseNumber = "م-٥٦ / ٢٠٢٦",
                        courtName = "محكمة غرب الأمانة الابتدائية",
                        sessionDate = date2,
                        sessionTime = "10:45 ص",
                        judgeName = "القاضي عادل المطري",
                        sessionObjective = "الاستماع إلى شهادة الشهود والمعدلين حول حدود الأرض المتنازع عليها",
                        status = "قادمة"
                    )
                )
            }
        }
    }

    // Database Actions: Clients
    fun saveClientFile() {
        if (clientFormName.isBlank() || clientFormPhone.isBlank()) return
        viewModelScope.launch {
            val newClient = ClientFile(
                name = clientFormName,
                phone = clientFormPhone,
                nationalId = clientFormNationalId.ifBlank { "غير مدخل" },
                caseCategory = clientFormCategory,
                caseStatus = clientFormStatus,
                subject = clientFormSubject.ifBlank { "عام" },
                notes = clientFormNotes
            )
            repository.insertClient(newClient)
            clearClientForm()
        }
    }

    fun deleteClientFile(client: ClientFile) {
        viewModelScope.launch {
            repository.deleteClient(client)
        }
    }

    private fun clearClientForm() {
        clientFormName = ""
        clientFormPhone = ""
        clientFormNationalId = ""
        clientFormCategory = "مدني"
        clientFormStatus = "قيد الدراسة"
        clientFormSubject = ""
        clientFormNotes = ""
    }

    // Database Actions: Appointments
    fun saveAppointment() {
        if (appFormClientName.isBlank() || appFormDate.isBlank()) return
        viewModelScope.launch {
            val newApp = CourtAppointment(
                clientName = appFormClientName,
                caseNumber = appFormCaseNum.ifBlank { "بدون رقم" },
                courtName = appFormCourt,
                sessionDate = appFormDate,
                sessionTime = appFormTime.ifBlank { "09:00 ص" },
                judgeName = appFormJudge.ifBlank { "قاضي الهيئة" },
                sessionObjective = appFormObjective.ifBlank { "جلسة اعتيادية" },
                status = "قادمة"
            )
            repository.insertAppointment(newApp)
            clearAppointmentForm()
        }
    }

    fun deleteAppointment(appointment: CourtAppointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    fun updateAppointmentStatus(appointment: CourtAppointment, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
        }
    }

    private fun clearAppointmentForm() {
        appFormClientName = ""
        appFormCaseNum = ""
        appFormCourt = "محكمة غرب الأمانة"
        appFormDate = ""
        appFormTime = ""
        appFormJudge = ""
        appFormObjective = ""
    }

    // Gemini Chat actions
    fun sendChatMessage() {
        val text = chatInputText.trim()
        if (text.isBlank() || isChatLoading) return

        _chatMessages.update { it + ChatMessage(text = text, isUser = true) }
        chatInputText = ""
        isChatLoading = true

        viewModelScope.launch {
            // Build raw contents history for model
            val systemHistory = _chatMessages.value.drop(1).takeLast(6).map { msg ->
                GeminiContent(
                    parts = listOf(GeminiPart(text = msg.text)),
                    role = if (msg.isUser) "user" else "model"
                )
            }

            val response = GeminiClient.askGemini(text, systemHistory)
            
            _chatMessages.update { it + ChatMessage(text = response, isUser = false) }
            isChatLoading = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                text = "مرحباً بك مجدداً في نظام الاستشارات الرقمي لمكتب عبدالله الوتيحي. كيف يمكنني خدمتك قانونياً الآن؟",
                isUser = false
            )
        )
    }
}

enum class Screen {
    Dashboard,
    Clients,
    Appointments,
    Tautheeq,
    LawLibrary,
    ChatConsultant
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
