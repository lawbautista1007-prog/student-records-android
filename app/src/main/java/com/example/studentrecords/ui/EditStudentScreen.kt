package com.example.studentrecords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStudentScreen(viewModel: StudentViewModel, studentId: Int, onDone: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        val loaded = viewModel.getStudent(studentId)
        if (loaded == null) {
            onDone() // record no longer exists
        } else {
            student = loaded
            name = loaded.name
            course = loaded.course
            year = loaded.yearLevel.toString()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit student") }) }
    ) { innerPadding ->
        val current = student
        if (current != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = course, onValueChange = { course = it },
                    label = { Text("Course") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = year, onValueChange = { year = it },
                    label = { Text("Year level (1-5)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val message = validateStudent(name, course, year)
                        if (message != null) {
                            error = message
                        } else {
                            viewModel.updateStudent(
                                current.copy(
                                    name = name.trim(),
                                    course = course.trim(),
                                    yearLevel = year.trim().toInt()
                                )
                            )
                            onDone()
                        }
                    }) { Text("Save") }
                    OutlinedButton(onClick = onDone) { Text("Cancel") }
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = { showDelete = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text("Delete") }
                }
            }

            if (showDelete) {
                DeleteConfirmDialog(
                    studentName = current.name,
                    onConfirm = {
                        showDelete = false
                        viewModel.deleteStudent(current)
                        onDone()
                    },
                    onDismiss = { showDelete = false }
                )
            }
        }
    }
}
