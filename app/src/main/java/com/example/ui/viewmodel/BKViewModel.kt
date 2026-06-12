package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Student
import com.example.data.model.CounselingLog
import com.example.data.model.ViolationRecord
import com.example.data.repository.BKRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BKViewModel(private val repository: BKRepository) : ViewModel() {

    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val counselingLogs: StateFlow<List<CounselingLog>> = repository.allCounselingLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val violationRecords: StateFlow<List<ViolationRecord>> = repository.allViolationRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addStudent(student: Student) {
        viewModelScope.launch {
            repository.insertStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun addCounselingLog(log: CounselingLog) {
        viewModelScope.launch {
            repository.insertCounselingLog(log)
        }
    }

    fun deleteCounselingLog(id: Int) {
        viewModelScope.launch {
            repository.deleteCounselingLog(id)
        }
    }

    fun addViolation(record: ViolationRecord) {
        viewModelScope.launch {
            repository.addViolation(record)
        }
    }

    fun deleteViolation(record: ViolationRecord) {
        viewModelScope.launch {
            repository.deleteViolation(record)
        }
    }
}

class BKViewModelFactory(private val repository: BKRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BKViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BKViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
