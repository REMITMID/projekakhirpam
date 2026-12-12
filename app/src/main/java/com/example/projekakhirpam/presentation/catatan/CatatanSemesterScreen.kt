package com.example.projekakhirpam.presentation.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.MataKuliahCatatan

@Composable
fun CatatanSemesterScreen(
    semesters: List<Int>,
    subjectsBySemester: Map<Int, List<MataKuliahCatatan>>,
    onAddSemester: () -> Unit,
    onSemesterClick: (Int) -> Unit,
    onSubjectClick: (Int, MataKuliahCatatan) -> Unit,
    onDeleteSemester: (Int) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Pilih Semester", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = onAddSemester, modifier = Modifier.height(34.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Text("Tambah Semester", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (semesters.isEmpty()) EmptyMessage("Belum Ada Semester", "Tambahkan semester pertama untuk mulai membuat catatan.")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(semesters, key = { it }) { semester ->
                SemesterCard(
                    semester = semester,
                    subjects = subjectsBySemester[semester].orEmpty(),
                    onSemesterClick = { onSemesterClick(semester) },
                    onSubjectClick = { onSubjectClick(semester, it) },
                    onDelete = { onDeleteSemester(semester) }
                )
            }
        }
    }
}

@Composable
private fun SemesterCard(
    semester: Int,
    subjects: List<MataKuliahCatatan>,
    onSemesterClick: () -> Unit,
    onSubjectClick: (MataKuliahCatatan) -> Unit,
    onDelete: () -> Unit
) {
    Card(onClick = onSemesterClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Semester $semester", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus Semester")
                }
            }
            if (subjects.isEmpty()) Text("Belum ada mata kuliah", style = MaterialTheme.typography.bodySmall)
            else subjects.forEach { item ->
                TextButton(onClick = { onSubjectClick(item) }, contentPadding = PaddingValues(0.dp)) {
                    Text(item.nama, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
