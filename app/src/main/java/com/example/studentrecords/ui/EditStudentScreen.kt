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

    // Controls whether the delete confirmation dialog is visible
    var showDelete by remember { mutableStateOf(false) }

    // Load the student once, and again only if studentId changes
    LaunchedEffect(studentId) {
        val loaded = viewModel.getStudent(studentId)
        if (loaded == null) {
            onDone() // record no longer exists, so close the screen
        } else {
            // Save the student and fill the text fields with its current values
            student = loaded
            name = loaded.name
            course = loaded.course
            year = loaded.yearLevel.toString()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit student") }) }
    ) { innerPadding ->
        // Copy to a local val so Kotlin can smart-cast it to non-null
        val current = student

        // Show the form only after the student has finished loading
        if (current != null) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)            // space for the top bar
                    .padding(16.dp)                   // screen margin
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()), // scrollable on small screens
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name field
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Name") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Course field
                OutlinedTextField(
                    value = course, onValueChange = { course = it },
                    label = { Text("Course") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Year level field (opens the number keyboard)
                OutlinedTextField(
                    value = year, onValueChange = { year = it },
                    label = { Text("Year level (1-5)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                // Show the error message in red only if there is one
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

                // Row of action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Save: validate first, then update the record
                    Button(onClick = {
                        val message = validateStudent(name, course, year)
                        if (message != null) {
                            error = message // invalid input, so show the error
                        } else {
                            // Make a copy of the student with the new values
                            viewModel.updateStudent(
                                current.copy(
                                    name = name.trim(),
                                    course = course.trim(),
                                    yearLevel = year.trim().toInt()
                                )
                            )
                            onDone() // close the screen after saving
                        }
                    }) { Text("Save") }

                    // Cancel: close the screen without saving
                    OutlinedButton(onClick = onDone) { Text("Cancel") }

                    // Pushes the Delete button to the far right
                    Spacer(Modifier.weight(1f))

                    // Delete: opens the confirmation dialog (does not delete yet)
                    TextButton(
                        onClick = { showDelete = true },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error // red text
                        )
                    ) { Text("Delete") }
                }
            }

            // Confirmation dialog before deleting
            if (showDelete) {
                DeleteConfirmDialog(
                    studentName = current.name,
                    onConfirm = {
                        showDelete = false                // hide the dialog
                        viewModel.deleteStudent(current)  // delete the record
                        onDone()                          // close the screen
                    },
                    onDismiss = { showDelete = false }    // user cancelled, hide the dialog
                )
            }
        }
    }
}