package com.taskflow.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.mobile.MainActivity

@Composable
fun DialogsScreen(activity: MainActivity) {
    var showConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Permissions & Native Dialogs",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TaskFlowColors.Text
        )

        Surface(
            color = TaskFlowColors.Surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, TaskFlowColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Camera Permission", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { activity.requestCameraPermission() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("request-permission-btn")
                ) {
                    Text("Request Camera Permission")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Permission: ${activity.permissionStatus}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = TaskFlowColors.Muted,
                    modifier = Modifier.testTag("permission-status")
                )
            }
        }

        Surface(
            color = TaskFlowColors.Surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, TaskFlowColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Native Confirm Dialog", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open-confirm-dialog")
                ) {
                    Text("Open Native Confirm Dialog")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Dialog result: ${activity.confirmStatus}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = TaskFlowColors.Muted,
                    modifier = Modifier.testTag("confirm-status")
                )
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Archive Workspace?") },
            text = { Text("Confirm this native Android dialog check.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        activity.updateConfirmStatus("Confirmed")
                        showConfirm = false
                    },
                    modifier = Modifier.testTag("confirm-dialog-positive")
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        activity.updateConfirmStatus("Cancelled")
                        showConfirm = false
                    },
                    modifier = Modifier.testTag("confirm-dialog-negative")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
