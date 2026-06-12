package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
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
import com.example.data.model.ViolationRecord
import java.text.SimpleDateFormat
import java.util.*

data class CatalogViolation(val name: String, val points: Int, val category: String)

@Composable
fun ViolationScreen(
    violations: List<ViolationRecord>,
    students: List<Student>,
    onAddViolation: (ViolationRecord) -> Unit,
    onDeleteViolation: (ViolationRecord) -> Unit,
    showAddDialogTrigger: Boolean,
    onAddDialogDismissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showAddDialogTrigger) {
        if (showAddDialogTrigger) {
            showAddDialog = true
            onAddDialogDismissed()
        }
    }

    // Recommended Indonesian SMK Violation Point Catalog
    val violationCatalog = listOf(
        CatalogViolation("Terlambat datang ke sekolah", 5, "Disiplin"),
        CatalogViolation("Atribut seragam tidak lengkap (Dasi/Sabuk/Kaos kaki)", 5, "Kerapian"),
        CatalogViolation("Keluar kelas tanpa izin pada jam belajar", 10, "Disiplin"),
        CatalogViolation("Membolos/Sengaja meninggalkan sekolah tanpa keterangan", 15, "Disiplin"),
        CatalogViolation("Berambut panjang/tidak rapi (khusus putra)", 10, "Kerapian"),
        CatalogViolation("Membawa barang di luar kebutuhan belajar (Kartu/Komik)", 10, "Ketertiban"),
        CatalogViolation("Membawa & mengisap rokok di area sekolah", 25, "Pelanggaran Berat"),
        CatalogViolation("Melakukan tindak perundungan/bullying (Lisan/Tindakan)", 35, "Kekerasan"),
        CatalogViolation("Berkelahi/Tawuran antar siswa di sekolah/luar sekolah", 75, "Kekerasan"),
        CatalogViolation("Merusak sarana prasarana sekolah dengan sengaja", 50, "Ketertiban"),
        CatalogViolation("Membawa senjata tajam/senjata api berbahaya", 100, "Kriminal"),
        CatalogViolation("Membawa/menyebarkan miras & narkoba", 100, "Kriminal")
    )

    val filteredRecords = violations.filter { v ->
        v.studentName.contains(searchQuery, ignoreCase = true) ||
                v.studentNis.contains(searchQuery, ignoreCase = true) ||
                v.violationName.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("violation_screen"),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White,
                modifier = Modifier.testTag("fab_add_violation")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Input Pelanggaran")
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
                        text = "Monitoring Pelanggaran & Poin",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                        placeholder = { Text("Cari nama siswa, NIS, jenis pelanggaran...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("violation_search"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Quick view catalogue segment
            var expandedCatalogCollapse by remember { mutableStateOf(false) }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedCatalogCollapse = !expandedCatalogCollapse },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Standar Buku Saku Tata Tertib Poin",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (expandedCatalogCollapse) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (expandedCatalogCollapse) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            violationCatalog.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        Text(item.category, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.error) {
                                        Text("+${item.points} Poin", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }

            // Recent Infractions Logs Title
            Text(
                text = "Catatan Kejadian Terbaru",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (filteredRecords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "No violations",
                            tint = Color(0xFF10B981).copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tertib & Aman",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tidak ditemui rekam pelanggaran tata tertib yang sesuai kriteria penapisan.",
                            fontSize = 11.sp,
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
                    items(filteredRecords) { v ->
                        violation_item(record = v, onDelete = { onDeleteViolation(v) })
                    }
                }
            }
        }

        // GENERATE DIALOG
        if (showAddDialog) {
            AddViolationDialog(
                students = students,
                catalog = violationCatalog,
                onDismiss = { showAddDialog = false },
                onAdd = { newRecord ->
                    onAddViolation(newRecord)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun violation_item(
    record: ViolationRecord,
    onDelete: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(record.date))

    val warningColor = when {
        record.pointsAdded >= 50 -> Color(0xFFE11D48)
        record.pointsAdded >= 20 -> Color(0xFFEA580C)
        else -> Color(0xFFD97706)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.studentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${record.studentClass} • NIS ${record.studentNis}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(warningColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${record.pointsAdded} Pts",
                        color = warningColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Pelanggaran: ${record.violationName}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = warningColor
            )

            if (record.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Keterangan: ${record.notes}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 16.sp
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Batalkan/Hapus rekam pelanggaran?",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pelapor: ${record.reporter}",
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
            title = { Text("Batalkan Input Pelanggaran?") },
            text = { Text("Apakah Anda yakin ingin membatalkan rekor pelanggaran ini? Skor poin siswa yang bersangkutan akan berkurang kembali secara otomatis.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Kembali")
                }
            }
        )
    }
}

@Composable
fun AddViolationDialog(
    students: List<Student>,
    catalog: List<CatalogViolation>,
    onDismiss: () -> Unit,
    onAdd: (ViolationRecord) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var expandStudentSelect by remember { mutableStateOf(false) }

    var reporterName by remember { mutableStateOf("Sri Wahyuni, S.Pd") }
    var pointsToAdd by remember { mutableStateOf(10) }
    var violationName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var expandedCatalog by remember { mutableStateOf(false) }
    var hasError by remember { mutableStateOf(false) }

    val filteredList = students.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.nis.contains(searchQuery, ignoreCase = true)
    }

    val reporters = listOf("Sri Wahyuni, S.Pd", "H. Supriyadi, S.Pd, M.Pd", "Nurlaila, S.Psi")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Input Pelanggaran Baru (Skor Poin)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // STUDENT SELECTION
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
                        modifier = Modifier.fillMaxWidth().testTag("add_violation_search_student")
                    )

                    if (expandStudentSelect && searchQuery.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 140.dp)
                        ) {
                            LazyColumn(modifier = Modifier.fillMaxWidth()) {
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
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(selectedStudent!!.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.error)
                                Text("NIS: ${selectedStudent!!.nis} • ${selectedStudent!!.className}", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                            }
                            IconButton(onClick = { selectedStudent = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Reset", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                // CHOOSE VIOLATION FROM CATALOG OR MANUAL
                Text("Jenis Pelanggaran", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = violationName,
                        onValueChange = { violationName = it; hasError = false },
                        placeholder = { Text("Pilih katalog atau ketik manual...") },
                        trailingIcon = {
                            IconButton(onClick = { expandedCatalog = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("input_violation_name")
                    )
                    DropdownMenu(expanded = expandedCatalog, onDismissRequest = { expandedCatalog = false }) {
                        catalog.forEach { entry ->
                            DropdownMenuItem(
                                text = { Text("${entry.name} (+${entry.points} Poin)", fontSize = 12.sp) },
                                onClick = {
                                    violationName = entry.name
                                    pointsToAdd = entry.points
                                    expandedCatalog = false
                                }
                            )
                        }
                    }
                }

                // POINTS TO ADD
                OutlinedTextField(
                    value = pointsToAdd.toString(),
                    onValueChange = {
                        val num = it.toIntOrNull()
                        if (num != null) {
                            pointsToAdd = num
                        }
                    },
                    label = { Text("Skor Pelanggaran (Poin)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_violation_points")
                )

                // NOTES / EXPLANATION
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Uraian Singkat / Kronologi (Opsional)") },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    maxLines = 4
                )

                // REPORTER SELECTION
                var expandReporter by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = reporterName,
                        onValueChange = {},
                        label = { Text("Wali Kelas / Pelapor (BK)") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { expandReporter = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { expandReporter = true }
                    )
                    DropdownMenu(expanded = expandReporter, onDismissRequest = { expandReporter = false }) {
                        reporters.forEach { r ->
                            DropdownMenuItem(text = { Text(r) }, onClick = {
                                reporterName = r
                                expandReporter = false
                            })
                        }
                    }
                }

                if (hasError) {
                    Text(
                        text = "Anda harus memilih siswa dan menulis jenis pelanggaran secara lengkap!",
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
                    if (selectedStudent == null || violationName.isBlank()) {
                        hasError = true
                    } else {
                        onAdd(
                            ViolationRecord(
                                studentNis = selectedStudent!!.nis,
                                studentName = selectedStudent!!.name,
                                studentClass = selectedStudent!!.className,
                                date = System.currentTimeMillis(),
                                violationName = violationName.trim(),
                                pointsAdded = pointsToAdd,
                                reporter = reporterName,
                                notes = notes.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("dialog_confirm_add_violation")
            ) {
                Text("Beri Poin Skors")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batalkan")
            }
        }
    )
}
