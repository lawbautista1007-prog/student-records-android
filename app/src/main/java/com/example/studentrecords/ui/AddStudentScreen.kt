package com.example.studentrecords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(viewModel: StudentViewModel, onDone: () -> Unit) {

    // Variables that store the user's input and preserve values during screen recreation
    var name by rememberSaveable { mutableStateOf("") }
    var course by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    // Scaffold provides the basic screen structure, including the top app bar
    Scaffold(
        topBar = { TopAppBar(title = { Text("Add student") }) }
    ) { innerPadding ->
        // Column arranges the input fields and buttons vertically
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Input field for the student's name
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Name") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            // Input field for the student's course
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
            // Displays an error message if validation fails
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // Row places the Save and Cancel buttons beside each other
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                // Save button: validates the inputs before adding a student
                Button(onClick = {
                    // Checks if the entered student information is valid
                    val message = validateStudent(name, course, year)
                    if (message != null) {
                        // If invalid, display the validation error
                        error = message
                    } else {
                        // If valid, create a Student object and add it through the ViewModel
                        viewModel.addStudent(
                            Student(
                                name = name.trim(), // Removes unnecessary spaces
                                course = course.trim(),
                                yearLevel = year.trim().toInt() // Converts year from String to Integer
                            )
                        )
                        // Returns to the previous screen after saving
                        onDone()
                    }
                }) { Text("Save") }
                OutlinedButton(onClick = onDone) { Text("Cancel") }
            }
        }
    }
}
