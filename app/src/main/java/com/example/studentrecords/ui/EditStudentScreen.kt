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
    // The student loaded from the database (null while still loading)
    var student by remember { mutableStateOf<Student?>(null) }

    // States for the text fields (kept as String so the user can type freely)
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    // Validation error message (null means no error)
    var error by remember { mutableStateOf<String?>(null) }

    // Load the student once, and again only if studentId changes
    LaunchedEffect(studentId) {
        val loaded = viewModel.getStudent(studentId)
        if (loaded == null) {
            onDone() // record no longer exists, so close the screen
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
        if (student != null) {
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

                // Show the error message in red only if there is one
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Save: validate the input (saving is added in the next commit)
                    Button(onClick = {
                        error = validateStudent(name, course, year) // null means valid
                    }) { Text("Save") }

                    // Cancel: close the screen without saving
                    OutlinedButton(onClick = onDone) { Text("Cancel") }
                }
            }
        }
    }
}