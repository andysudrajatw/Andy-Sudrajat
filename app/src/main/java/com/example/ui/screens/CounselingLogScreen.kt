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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Student
import com.example.data.model.CounselingLog
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CounselingLogScreen(
    logs: List<CounselingLog>,
    students: List<Student>,
    onAddLog: (CounselingLog) -> Unit,
    onDeleteLog: (Int) -> Unit,
    showAddDialogTrigger: Boolean,
    onAddDialogDismissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }
    var selectedStatusFilter by remember { mutableStateOf("Semua") }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showAddDialogTrigger) {
        if (showAddDialogTrigger) {
            showAddDialog = true
            onAddDialogDismissed()
        }
    }

    val categories = listOf("Semua", "Disiplin", "Pribadi", "Sosial", "Belajar", "Karir")
    val statuses = listOf("Semua", "Selesai", "Pemantauan", "Rujukan Kasus")

    val filteredLogs = logs.filter { log ->
        val matchesSearch = log.studentName.contains(searchQuery, ignoreCase = true) ||
                log.studentNis.contains(searchQuery, ignoreCase = true) ||
                log.description.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategoryFilter == "Semua" || log.issueCategory == selectedCategoryFilter
        val matchesStatus = selectedStatusFilter == "Semua" || log.status == selectedStatusFilter
        matchesSearch && matchesCategory && matchesStatus
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("counseling_log_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_add_log")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Buat Log Baru")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Control panel card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Riwayat Konseling BK",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                        placeholder = { Text("Cari nama siswa, NIS, atau kronologi...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("counseling_search"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Dual Filters Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Category Filter
                var expandedCat by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedCard(
                        onClick = { expandedCat = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kategori: $selectedCategoryFilter",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    DropdownMenu(expanded = expandedCat, onDismissRequest = { expandedCat = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, fontSize = 13.sp) },
                                onClick = {
                                    selectedCategoryFilter = cat
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }

                // Status Filter
                var expandedStatus by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedCard(
                        onClick = { expandedStatus = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Status: $selectedStatusFilter",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    DropdownMenu(expanded = expandedStatus, onDismissRequest = { expandedStatus = false }) {
                        statuses.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st, fontSize = 13.sp) },
                                onClick = {
                                    selectedStatusFilter = st
                                    expandedStatus = false
                                }
                            )
                        }
                    }
                }
            }

            if (filteredLogs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Empty in BK",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Log BK Kosong",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tidak ditemui entri riwayat konseling bimbingan yang cocok dengan penelusuran Anda.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredLogs) { log ->
                        log_item(log = log, onDelete = { onDeleteLog(log.id) })
                    }
                }
            }
        }

        // POPUP DIALOG TO GENERATE NEW RECORD
        if (showAddDialog) {
            AddCounselingLogDialog(
                students = students,
                onDismiss = { showAddDialog = false },
                onAdd = { newLog ->
                    onAddLog(newLog)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun log_item(
    log: CounselingLog,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val categoryColor = when (log.issueCategory) {
        "Disiplin" -> Color(0xFFE11D48)
        "Belajar" -> Color(0xFF10B981)
        "Sosial" -> Color(0xFF3B82F6)
        "Pribadi" -> Color(0xFF8B5CF6)
        else -> Color(0xFFF59E0B)
    }

    val statusColor = when (log.status) {
        "Selesai" -> Color(0xFF137333)
        "Pemantauan" -> Color(0xFFB06000)
        else -> Color(0xFFC5221F)
    }

    val statusBg = when (log.status) {
        "Selesai" -> Color(0xFFE6F4EA)
        "Pemantauan" -> Color(0xFFFEF7E0)
        else -> Color(0xFFFCE8E6)
    }

    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(log.date))

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row (Category and Status Chip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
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

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = log.status,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Student summary info
            Text(
                text = log.studentName,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Kelas: ${log.studentClass} • NIS: ${log.studentNis}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Body text
            Text(
                text = log.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Rencana Tindak Lanjut / Solusi:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = log.solution,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hapus Log ini?",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            // Footer metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Log Bimbingan?") },
            text = { Text("Konfirmasikan apakah Anda benar-benar yakin ingin menghapus data bimbingan ini secara permanen?") },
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
fun AddCounselingLogDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onAdd: (CounselingLog) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var expandStudentSelect by remember { mutableStateOf(false) }

    var counselorName by remember { mutableStateOf("Sri Wahyuni, S.Pd") }
    var selectedCategory by remember { mutableStateOf("Pribadi") }
    var selectedType by remember { mutableStateOf("Individu") }
    var description by remember { mutableStateOf("") }
    var solution by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("Selesai") }

    val categories = listOf("Pribadi", "Sosial", "Belajar", "Karir", "Disiplin")
    val types = listOf("Individu", "Kelompok", "Klasikal", "Home Visit")
    val statuses = listOf("Selesai", "Pemantauan", "Rujukan Kasus")
    val counselors = listOf("Sri Wahyuni, S.Pd", "H. Supriyadi, S.Pd, M.Pd", "Nurlaila, S.Psi")

    var hasError by remember { mutableStateOf(false) }

    val filteredList = students.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.nis.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Input Log Bimbingan & Konseling") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // STUDENT SELECTION BLOCK
                if (selectedStudent == null) {
                    Text("Pilih Siswa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            expandStudentSelect = true
                        },
                        placeholder = { Text("Cari Nama atau NIS siswa...") },
                        leadingIcon = { Icon(Icons.Default.PersonSearch, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().testTag("add_log_search_student")
                    )

                    if (expandStudentSelect && searchQuery.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 140.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(filteredList) { st ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedStudent = st
                                                expandStudentSelect = false
                                            }
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(st.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text("NIS: ${st.nis} • ${st.className}", fontSize = 11.sp)
                                        }
                                        Icon(Icons.Default.Check, contentDescription = "Pilih", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                                }
                            }
                        }
                    }
                } else {
                    // Selected student panel
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(selectedStudent!!.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                Text("NIS: ${selectedStudent!!.nis} • ${selectedStudent!!.className}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { selectedStudent = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Reset", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // COUNSELOR SELECTION
                var expandCounselor by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = counselorName,
                        onValueChange = {},
                        label = { Text("Guru BK (Konselor)") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandCounselor = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandCounselor = true }
                    )
                    DropdownMenu(expanded = expandCounselor, onDismissRequest = { expandCounselor = false }) {
                        counselors.forEach { c ->
                            DropdownMenuItem(text = { Text(c) }, onClick = {
                                counselorName = c
                                expandCounselor = false
                            })
                        }
                    }
                }

                // ISSUE CATEGORY
                var expandCatDialog by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        label = { Text("Kategori Masalah") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandCatDialog = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandCatDialog = true }
                    )
                    DropdownMenu(expanded = expandCatDialog, onDismissRequest = { expandCatDialog = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = {
                                selectedCategory = cat
                                expandCatDialog = false
                            })
                        }
                    }
                }

                // COUNSELING TYPE (METHOD)
                var expandTypeDialog by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedType,
                        onValueChange = {},
                        label = { Text("Metode Konseling") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandTypeDialog = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandTypeDialog = true }
                    )
                    DropdownMenu(expanded = expandTypeDialog, onDismissRequest = { expandTypeDialog = false }) {
                        types.forEach { t ->
                            DropdownMenuItem(text = { Text(t) }, onClick = {
                                selectedType = t
                                expandTypeDialog = false
                            })
                        }
                    }
                }

                // DESCRIPTION (CHRONOLOGY)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; hasError = false },
                    label = { Text("Uraian Singkat / Kronologi Masalah") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("input_log_desc"),
                    maxLines = 5
                )

                // SOLUTION / ACTION PLAN
                OutlinedTextField(
                    value = solution,
                    onValueChange = { solution = it; hasError = false },
                    label = { Text("Rencana Tindak Lanjut / Solusi") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("input_log_sol"),
                    maxLines = 4
                )

                // STATUS SELECTOR
                var expandStatusDialog by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedStatus,
                        onValueChange = {},
                        label = { Text("Status Kasus Akhir") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandStatusDialog = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandStatusDialog = true }
                    )
                    DropdownMenu(expanded = expandStatusDialog, onDismissRequest = { expandStatusDialog = false }) {
                        statuses.forEach { st ->
                            DropdownMenuItem(text = { Text(st) }, onClick = {
                                selectedStatus = st
                                expandStatusDialog = false
                            })
                        }
                    }
                }

                if (hasError) {
                    Text(
                        text = "Anda harus memilih siswa dan melengkapi detail bimbingan!",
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
                    if (selectedStudent == null || description.isBlank() || solution.isBlank()) {
                        hasError = true
                    } else {
                        onAdd(
                            CounselingLog(
                                studentNis = selectedStudent!!.nis,
                                studentName = selectedStudent!!.name,
                                studentClass = selectedStudent!!.className,
                                date = System.currentTimeMillis(),
                                counselorName = counselorName,
                                issueCategory = selectedCategory,
                                counselingType = selectedType,
                                description = description.trim(),
                                solution = solution.trim(),
                                status = selectedStatus
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("dialog_confirm_add_log")
            ) {
                Text("Simpan Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batalkan")
            }
        }
    )
}
