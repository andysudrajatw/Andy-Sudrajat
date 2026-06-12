package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Student
import com.example.data.model.CounselingLog
import com.example.data.model.ViolationRecord
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StudentScreen(
    students: List<Student>,
    logs: List<CounselingLog>,
    violations: List<ViolationRecord>,
    onAddStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    selectedStudentFromDashboard: Student?,
    onClearDashboardSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMajorFilter by remember { mutableStateOf("Semua") }
    var showAddDialog by remember { mutableStateOf(false) }
    var activeStudentDetail by remember { mutableStateOf<Student?>(null) }

    // Synchronize selected student from Dashboard click
    LaunchedEffect(selectedStudentFromDashboard) {
        if (selectedStudentFromDashboard != null) {
            activeStudentDetail = selectedStudentFromDashboard
            onClearDashboardSelection()
        }
    }

    val majors = listOf(
        "Semua",
        "Rekayasa Perangkat Lunak",
        "Teknik Kendaraan Ringan Otomotif",
        "Teknik Bisnis Sepeda Motor",
        "Desain Pemodelan dan Informasi Bangunan",
        "Multimedia (DKV)"
    )

    val filteredStudents = students.filter { student ->
        val matchesSearch = student.name.contains(searchQuery, ignoreCase = true) ||
                student.nis.contains(searchQuery, ignoreCase = true) ||
                student.className.contains(searchQuery, ignoreCase = true)
        val matchesMajor = selectedMajorFilter == "Semua" || student.major == selectedMajorFilter
        matchesSearch && matchesMajor
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("student_screen"),
        floatingActionButton = {
            if (activeStudentDetail == null) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_student")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Siswa")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeStudentDetail != null) {
                // STUDENT DETAIL TIMELINE VIEW
                val s = activeStudentDetail!!
                val studentLogs = logs.filter { it.studentNis == s.nis }.sortedByDescending { it.date }
                val studentViolations = violations.filter { it.studentNis == s.nis }.sortedByDescending { it.date }

                StudentDetailTimeline(
                    student = s,
                    studentLogs = studentLogs,
                    studentViolations = studentViolations,
                    onBack = { activeStudentDetail = null },
                    onDelete = {
                        onDeleteStudent(s)
                        activeStudentDetail = null
                    }
                )
            } else {
                // DIRECTORY LIST VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // Search & Title Block
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Direktori Siswa",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                                        }
                                    }
                                },
                                placeholder = { Text("Cari Nama, NIS, atau Kelas...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_search"),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    // Major Horizontal Scroll Filter
                    Text(
                        text = "Filter Kompetensi Keahlian",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    
                    ScrollableTabRow(
                        selectedTabIndex = majors.indexOf(selectedMajorFilter).coerceAtLeast(0),
                        edgePadding = 16.dp,
                        divider = {},
                        containerColor = Color.Transparent,
                        indicator = {}
                    ) {
                        majors.forEach { major ->
                            val isSelected = selectedMajorFilter == major
                            val containerCol = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            val contentCol = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            
                            Box(
                                modifier = Modifier
                                    .padding(end = 8.dp, bottom = 8.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(containerCol)
                                    .clickable { selectedMajorFilter = major }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = major,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = contentCol
                                )
                            }
                        }
                    }

                    // Student List Section
                    if (filteredStudents.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = "Not found",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Siswa Tidak Ditemukan",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Gunakan kueri pencarian lain atau ganti filter jurusan.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredStudents) { student ->
                                StudentItemRow(
                                    student = student,
                                    onClick = { activeStudentDetail = student }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ADD NEW STUDENT REGISTER DIALOG
        if (showAddDialog) {
            AddStudentDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { newStudent ->
                    onAddStudent(newStudent)
                    showAddDialog = false
                },
                majors = majors.filterNot { it == "Semua" }
            )
        }
    }
}

@Composable
fun StudentItemRow(
    student: Student,
    onClick: () -> Unit
) {
    val levelColor = when {
        student.behaviorPoints >= 50 -> Color(0xFFE11D48)
        student.behaviorPoints >= 25 -> Color(0xFFF97316)
        student.behaviorPoints > 0 -> Color(0xFFEAB308)
        else -> Color(0xFF10B981)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (student.gender == "Laki-laki") Color(0xFFE0F2FE) else Color(0xFFFCE7F3)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (student.gender == "Laki-laki") Icons.Default.Male else Icons.Default.Female,
                    contentDescription = null,
                    tint = if (student.gender == "Laki-laki") Color(0xFF0284C7) else Color(0xFFEC4899),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "NIS ${student.nis} • ${student.className}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = student.major,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(levelColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${student.behaviorPoints} Pts",
                        color = levelColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StudentDetailTimeline(
    student: Student,
    studentLogs: List<CounselingLog>,
    studentViolations: List<ViolationRecord>,
    onBack: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Navigation and Delete Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Tutup Detail")
                }
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus Siswa", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Student Profile Main Panel
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = student.name,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kompetensi Keahlian: ${student.major}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    // Key details grid
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RowValue("NIS", student.nis)
                        RowValue("Kelas", student.className)
                        RowValue("Jenis Kelamin", student.gender)
                        RowValue("Wali Murid / Orang Tua", student.parentName)
                        RowValue("No. Telepon Wali", student.parentPhone)
                        RowValue("Poin Kedisiplinan", "${student.behaviorPoints} Poin")
                    }
                }
            }
        }

        // Violations Tracker timeline segment
        item {
            Text(
                text = "Riwayat Pelanggaran & Catatan Skor (${studentViolations.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (studentViolations.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Siswa berperilaku sangat baik. Belum memiliki catatan pelanggaran.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(studentViolations) { v ->
                val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(v.date))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = v.violationName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.error
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "+${v.pointsAdded}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (v.notes.isNotEmpty()) {
                            Text(
                                text = "Keterangan: ${v.notes}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pelapor: ${v.reporter}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateStr,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Counseling Logs timeline segment
        item {
            Text(
                text = "Riwayat Log Konseling & Bimbingan (${studentLogs.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (studentLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Siswa belum pernah diundang ke Ruang BK.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(studentLogs) { log ->
                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(log.date))
                
                val categoryColor = when (log.issueCategory) {
                    "Disiplin" -> Color(0xFFE11D48)
                    "Belajar" -> Color(0xFF10B981)
                    "Sosial" -> Color(0xFF3B82F6)
                    "Pribadi" -> Color(0xFF8B5CF6)
                    else -> Color(0xFFF59E0B)
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(categoryColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = log.issueCategory,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = categoryColor
                                )
                                Text(
                                    text = " • ${log.counselingType}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AssistChip(
                                onClick = {},
                                label = { Text(log.status, fontSize = 9.sp, fontWeight = FontWeight.Bold) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = when (log.status) {
                                        "Selesai" -> Color(0xFFE6F4EA)
                                        "Pemantauan" -> Color(0xFFFEF7E0)
                                        else -> Color(0xFFFCE8E6)
                                    },
                                    labelColor = when (log.status) {
                                        "Selesai" -> Color(0xFF137333)
                                        "Pemantauan" -> Color(0xFFB06000)
                                        else -> Color(0xFFC5221F)
                                    }
                                ),
                                border = null
                            )
                        }

                        Text(
                            text = log.description,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 4.dp),
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rencana Tindak Lanjut: ${log.solution}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Konselor: ${log.counselorName}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = dateStr,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Data Siswa?") },
            text = { Text("Apakah Anda yakin ingin menghapus data atas nama ${student.name}? Semua riwayat pelanggaran dan bimbingan juga akan terhapus dari log bimbingan bimbingan lokal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batalkan")
                }
            }
        )
    }
}

@Composable
fun RowValue(label: String, valStr: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valStr,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun AddStudentDialog(
    onDismiss: () -> Unit,
    onAdd: (Student) -> Unit,
    majors: List<String>
) {
    var name by remember { mutableStateOf("") }
    var nis by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Laki-laki") }
    var selectedMajor by remember { mutableStateOf(majors.firstOrNull() ?: "") }
    var expandedMajor by remember { mutableStateOf(false) }

    var hasError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrasi Siswa Baru") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; hasError = false },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth().testTag("input_student_name"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = nis,
                    onValueChange = { nis = it; hasError = false },
                    label = { Text("NIS (Nomor Induk Siswa)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_student_nis"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it; hasError = false },
                    label = { Text("Kelas (Contoh: X RPL 1, XI TKRO 2)") },
                    modifier = Modifier.fillMaxWidth().testTag("input_student_class"),
                    singleLine = true
                )

                Text("Jenis Kelamin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { selectedGender = "Laki-laki" }
                    ) {
                        RadioButton(selected = selectedGender == "Laki-laki", onClick = { selectedGender = "Laki-laki" })
                        Text("Laki-laki", fontSize = 13.sp)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { selectedGender = "Perempuan" }
                    ) {
                        RadioButton(selected = selectedGender == "Perempuan", onClick = { selectedGender = "Perempuan" })
                        Text("Perempuan", fontSize = 13.sp)
                    }
                }

                // Major Dropdown selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedMajor,
                        onValueChange = {},
                        label = { Text("Kompetensi Keahlian") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandedMajor = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandedMajor = true }
                    )
                    DropdownMenu(
                        expanded = expandedMajor,
                        onDismissRequest = { expandedMajor = false }
                    ) {
                        majors.forEach { mj ->
                            DropdownMenuItem(
                                text = { Text(mj) },
                                onClick = {
                                    selectedMajor = mj
                                    expandedMajor = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it; hasError = false },
                    label = { Text("Nama Wali / Orang Tua") },
                    modifier = Modifier.fillMaxWidth().testTag("input_student_parent"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it; hasError = false },
                    label = { Text("No. HP Orang Tua (Aktif)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("input_student_phone"),
                    singleLine = true
                )

                if (hasError) {
                    Text(
                        text = "Semua kolom input wajib diisi secara valid!",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || nis.isBlank() || className.isBlank() || parentName.isBlank() || parentPhone.isBlank()) {
                        hasError = true
                    } else {
                        onAdd(
                            Student(
                                nis = nis.trim(),
                                name = name.trim(),
                                className = className.trim().uppercase(),
                                major = selectedMajor,
                                gender = selectedGender,
                                parentName = parentName.trim(),
                                parentPhone = parentPhone.trim(),
                                behaviorPoints = 0
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("dialog_confirm_add")
            ) {
                Text("Registrasikan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batalkan")
            }
        }
    )
}
