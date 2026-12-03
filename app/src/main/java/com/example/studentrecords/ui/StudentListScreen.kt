package com.example.studentrecords.ui

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student

/**
 * Read screen (Baniago): shows all students, lets the user search by
 * name or course, and starts the add, edit and delete flows.
 *
 * @param viewModel      shared ViewModel that holds the data and search text
 * @param onAddClick     called when the + button is tapped (go to Add screen)
 * @param onStudentClick called with a student's id when a card is tapped (go to Edit screen)
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBar is still marked experimental
@Composable
fun StudentListScreen(
    viewModel: StudentViewModel,
    onAddClick: () -> Unit,
    onStudentClick: (Int) -> Unit
) {
    // Students matching the current search; the screen redraws whenever this changes
    val students by viewModel.students.collectAsState()

    // Current text in the search box, stored in the ViewModel
    val search by viewModel.searchText.collectAsState()

    // The student waiting to be deleted; null means no dialog is showing
    var toDelete by remember { mutableStateOf<Student?>(null) }

    // Scaffold gives us the standard layout: top bar, floating button and content area
    Scaffold(
        topBar = { TopAppBar(title = { Text("Student Records") }) },
        floatingActionButton = {
            // + button that opens the Add screen
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add student")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding) // keep content clear of the top bar
                .padding(horizontal = 16.dp)
                .fillMaxSize()
        ) {
            // Search field: every keystroke updates searchText, which re-runs the database query
            OutlinedTextField(
                value = search,
                onValueChange = { viewModel.searchText.value = it },
                label = { Text("Search name or course") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (students.isEmpty()) {
                // Empty state: centered message when there are no matching records
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No records yet")
                }
            } else {
                // LazyColumn only draws the cards that are visible, so long lists stay fast
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // key = id helps Compose track each card when the list changes
                    items(students, key = { it.id }) { student ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStudentClick(student.id) } // tap card to edit
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Student details; weight(1f) pushes the delete icon to the right
                                Column(Modifier.weight(1f)) {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    Text(student.course)
                                    Text("Year ${student.yearLevel}")
                                }
                                // Delete icon: does not delete yet, it only opens the confirm dialog
                                IconButton(onClick = { toDelete = student }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete ${student.name}")
                                }
                            }
                        }
                    }
                    // Extra space at the end so the last card is not hidden behind the + button
                    item { Spacer(Modifier.height(88.dp)) }
                }
            }
        }
    }

    // Show the confirmation dialog only while a student is selected for deletion
    toDelete?.let { student ->
        DeleteConfirmDialog(
            studentName = student.name,
            onConfirm = {
                viewModel.deleteStudent(student) // remove the record from the database
                toDelete = null                  // close the dialog
            },
            onDismiss = { toDelete = null }      // Cancel: close the dialog, keep the record
        )
    }
}

/**
 * Preview so the screen can be seen in Split or Design view without running the app.
 * It creates a real StudentViewModel, so the list shows whatever is in the database.
 */
@Preview(showBackground = true)
@Composable
fun StudentListScreenPreview() {
    val context = LocalContext.current
    val viewModel = remember { StudentViewModel(context.applicationContext as Application) }

    StudentListScreen(
        viewModel = viewModel,
        onAddClick = {},
        onStudentClick = {}
    )
}