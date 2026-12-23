package com.taskflow.mobile.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskflow.mobile.MainActivity

@Composable
fun LoginScreen(
    activity: MainActivity,
    showDebugAuth: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Surface(
            color = TaskFlowColors.Surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, TaskFlowColors.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TaskFlow Mobile Login",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TaskFlowColors.Text
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "API: ${activity.apiBaseUrl}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = TaskFlowColors.Muted
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (showDebugAuth) {
                    Text(
                        text = "QUICK FILL ROLE (DEBUG ONLY)",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TaskFlowColors.Muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("admin", "member", "viewer").forEach { role ->
                            OutlinedButton(
                                onClick = { activity.fillRole(role) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("role-$role")
                            ) {
                                Text(role.replaceFirstChar { it.uppercase() }, fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                OutlinedTextField(
                    value = activity.email,
                    onValueChange = { activity.email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email-input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = activity.password,
                    onValueChange = { activity.password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password-input")
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { activity.performLogin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login-submit")
                ) {
                    Text("Sign In")
                }

                if (showDebugAuth) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { activity.performBiometricStubLogin() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("biometric-login-btn")
                    ) {
                        Text("Biometric Stub Sign In")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = activity.authStatus,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = TaskFlowColors.Muted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TaskFlowColors.Bg, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                        .testTag("auth-status")
                )
            }
        }
    }
}
