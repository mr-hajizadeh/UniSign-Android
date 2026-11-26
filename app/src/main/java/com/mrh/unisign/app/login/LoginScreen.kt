package com.mrh.unisign.app.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewResponder
import androidx.compose.foundation.relocation.bringIntoViewResponder
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrh.unisign.app.R
import com.mrh.unisign.app.ui.component.DefaultOutlineTextField
import com.mrh.unisign.app.ui.component.PasswordOutlineTextField
import com.mrh.unisign.app.ui.theme.UniSignTheme
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    loggedIn: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValue ->
        val scrollState = rememberScrollState()

        @Suppress("DEPRECATION")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValue)
                .verticalScroll(scrollState)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                val color = MaterialTheme.colorScheme.primary
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    val path1 = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(0f, height * 0.5f)
                        cubicTo(
                            width * 0.25f, height + 80f,
                            width * 0.75f, height - 340f,
                            width, height * 0.6f
                        )
                        lineTo(width, 0f)
                        close()
                    }

                    drawPath(path = path1, color = color)

                    val path2 = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(0f, height * 0.5f)
                        cubicTo(
                            width * 0.35f, height + 120f,
                            width * 0.85f, height - 300f,
                            width, height * 0.8f
                        )
                        lineTo(width, 0f)
                        close()
                    }

                    drawPath(path = path2, color = color.copy(alpha = 0.4f))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.welcome_back),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.login),
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                modifier = Modifier.size(210.dp),
                painter = painterResource(R.drawable.login),
                contentDescription = null
            )

            Spacer(modifier = Modifier.height(32.dp))

            DefaultOutlineTextField(
                value = uiState.username,
                placeholder = stringResource(R.string.username),
                onValueChange = { viewModel.setUsername(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            PasswordOutlineTextField(
                value = uiState.password,
                placeholder = stringResource(R.string.password),
                onValueChange = { viewModel.setPassword(it) },
                onDone = { viewModel.login() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.loading)
                    CircularProgressIndicator()
                else
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.login() }
                    ) {
                        Text(text = stringResource(R.string.login))
                    }
            }
        }
    }

    LaunchedEffect(uiState, viewModel) {
        uiState.message?.let { message ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message)
            }
            if (uiState.isLoginSuccess)
                loggedIn()
            viewModel.clearMessage()
        }
    }

}


@Preview
@Composable
fun Preview() {
    UniSignTheme {
        LoginScreen(loggedIn = {})
    }
}