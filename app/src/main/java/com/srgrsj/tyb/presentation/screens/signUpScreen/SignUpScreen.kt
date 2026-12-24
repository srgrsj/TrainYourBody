package com.srgrsj.tyb.presentation.screens.signUpScreen

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.srgrsj.tyb.R
import com.srgrsj.tyb.presentation.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch


@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun SignUpScreen(
    navigateToWorkoutsScreen: (() -> Unit)? = null,
    navigateToSingInScreen: (() -> Unit)? = null,
    viewModel: SignUpScreenViewModel = hiltViewModel()
) {
    val state = viewModel.signUpState.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    Scaffold(
//        topBar = {
//            TopAppBar(
//                backgroundColor = TopBarColor,
//                modifier = Modifier
//                    .fillMaxWidth()
//            ) {
//                Text(
//                    text = stringResource(id = R.string.signup_title),
//                    style = AppTheme.typography.title,
//                    color = TopBarText,
//                    modifier = Modifier
//                        .padding(start = 12.dp)
//                )
//            }
//        }
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MainBackground)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Image(
                    modifier = Modifier.padding(bottom = 50.dp),
                    painter = painterResource(id = R.drawable.train_your_body),
                    contentDescription = null
                )

                SignUpForm(scope) { email, password ->
                    viewModel.registerUser(email, password)
                }
                SignUpResultEffects(state, scope, navigateToWorkoutsScreen)

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (state.value?.isLoading == true) {
                        CircularProgressIndicator()
                    }
                }

                SignInLink(navigateToSingInScreen)
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SignUpForm(
    scope: CoroutineScope,
    onRegister: (String, String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var userEmail by remember { mutableStateOf("") }
    var userPassword by remember { mutableStateOf("") }
    var repeatUserPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val toggleVisibility = { passwordVisible = !passwordVisible }

    TextField(
        value = userEmail,
        onValueChange = { userEmail = it },
        textStyle = AppTheme.typography.textFieldStyle,
        label = {
            Text(
                text = "Email",
                style = AppTheme.typography.text16sp,
                color = AlphaWhiteColor
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
    )

    Spacer(modifier = Modifier.height(10.dp))

    SignUpPasswordField(
        value = userPassword,
        onValueChange = { userPassword = it },
        label = stringResource(R.string.enter_password),
        passwordVisible = passwordVisible,
        onToggleVisibility = toggleVisibility
    )

    Spacer(modifier = Modifier.height(10.dp))

    SignUpPasswordField(
        value = repeatUserPassword,
        onValueChange = { repeatUserPassword = it },
        label = stringResource(R.string.repeat_password),
        passwordVisible = passwordVisible,
        onToggleVisibility = toggleVisibility
    )

    Spacer(modifier = Modifier.height(10.dp))

    Button(
        onClick = {
            if (userPassword != repeatUserPassword) {
                Toast.makeText(
                    context,
                    R.string.passwords_do_not_match,
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                keyboardController?.hide()
                scope.launch {
                    onRegister(userEmail, userPassword)
                }
            }
        },
        colors = ButtonDefaults.buttonColors(Red)
    ) {
        Text(
            text = stringResource(id = R.string.sign_up),
            style = AppTheme.typography.text16sp
        )
    }
}

@Composable
private fun SignUpPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    passwordVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = AppTheme.typography.textFieldStyle,
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.baseline_eye_24),
                contentDescription = "",
                tint = if (passwordVisible) Red else AlphaWhiteColor,
                modifier = Modifier.clickable(onClick = onToggleVisibility)
            )
        },
        label = {
            Text(
                text = label,
                style = AppTheme.typography.text16sp,
                color = AlphaWhiteColor
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
}

@Composable
private fun SignUpResultEffects(
    state: State<SignUpState?>,
    scope: CoroutineScope,
    navigateToWorkoutsScreen: (() -> Unit)?
) {
    val context = LocalContext.current

    LaunchedEffect(key1 = state.value?.successMessage) {
        scope.launch {
            if (state.value?.successMessage?.isNotEmpty() == true) {
                val success = state.value?.successMessage

                Toast.makeText(context, "$success", Toast.LENGTH_LONG).show()

                navigateToWorkoutsScreen?.invoke()
            }
        }
    }

    LaunchedEffect(key1 = state.value?.errorMessage) {
        scope.launch {
            if (state.value?.errorMessage?.isNotEmpty() == true) {
                val error = state.value?.errorMessage

                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SignInLink(onSignIn: (() -> Unit)?) {
    var selected by remember { mutableStateOf(false) }
    val scale = animateFloatAsState(if (selected) 1.1f else 1.0f)

    TextButton(
        onClick = {
            onSignIn?.invoke()
        },
        modifier = Modifier
            .scale(scale.value)
            .pointerInteropFilter {
                when (it.action) {
                    MotionEvent.ACTION_DOWN -> {
                        onSignIn?.invoke()
                        selected = true
                    }

                    MotionEvent.ACTION_UP -> selected = false
                }
                true
            }
    ) {
        Text(
            text = stringResource(id = R.string.already_account),
            style = AppTheme.typography.miniText,
            color = AlphaWhiteColor,
            textDecoration = TextDecoration.Underline,
        )
    }
}
