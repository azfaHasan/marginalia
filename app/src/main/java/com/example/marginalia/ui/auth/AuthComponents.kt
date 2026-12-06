package com.example.marginalia.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.marginalia.R
import com.example.marginalia.ui.theme.Cream
import com.example.marginalia.ui.theme.ErrorBg
import com.example.marginalia.ui.theme.ErrorRed
import com.example.marginalia.ui.theme.FieldBorder
import com.example.marginalia.ui.theme.Ink
import com.example.marginalia.ui.theme.InkMuted
import com.example.marginalia.ui.theme.Line
import com.example.marginalia.ui.theme.Olive
import com.example.marginalia.ui.theme.OliveText
import com.example.marginalia.ui.theme.Paper
import com.example.marginalia.ui.theme.Placeholder

private val FieldShape = RoundedCornerShape(10.dp)

/**
 * Kerangka bersama halaman Masuk & Daftar:
 * kartu di tengah dan teks pindah halaman di bawah.
 */
@Composable
fun AuthScaffold(
    footer: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .imePadding()
    ) {
        val minHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = Paper,
                    border = BorderStroke(1.dp, Line)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
                        content()
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center
                ) { footer() }
            }
        }
    }
}

/** Logo kecil + nama "Marginalia". */
@Composable
fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Olive),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_book_open),
                contentDescription = null,
                tint = Paper,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(text = "Marginalia", style = MaterialTheme.typography.titleMedium)
    }
}

/** Judul besar dan deskripsi di bawahnya. */
@Composable
fun AuthHeading(title: String, subtitle: String) {
    Spacer(Modifier.height(16.dp))
    Text(text = title, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(10.dp))
    Text(text = subtitle, style = MaterialTheme.typography.bodyLarge, color = InkMuted)
    Spacer(Modifier.height(22.dp))
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Olive,
    unfocusedBorderColor = FieldBorder,
    focusedContainerColor = Paper,
    unfocusedContainerColor = Paper,
    cursorColor = Olive,
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
    errorBorderColor = ErrorRed,
    errorContainerColor = Paper,
    errorCursorColor = ErrorRed,
    errorTextColor = Ink
)

/** Pesan error kecil di bawah field. */
@Composable
private fun FieldError(error: String?) {
    if (error != null) {
        Text(
            text = error,
            style = MaterialTheme.typography.labelSmall,
            color = ErrorRed,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp)
        )
    }
}

/** Kotak pesan error umum (mis. "Email atau kata sandi salah."). */
@Composable
fun ErrorBanner(message: String?) {
    if (message == null) return
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = ErrorRed,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ErrorBg)
            .border(1.dp, ErrorRed.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    )
}

/** Label di atas field, dengan aksi opsional di kanan (mis. "Lupa kata sandi?"). */
@Composable
private fun FieldLabel(label: String, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        trailing?.invoke()
    }
}

@Composable
fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(bottom = 16.dp)) {
        FieldLabel(label)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = Placeholder)
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            shape = FieldShape,
            colors = fieldColors(),
            isError = error != null,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next)
        )
        FieldError(error)
    }
}

@Composable
fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    labelTrailing: (@Composable () -> Unit)? = null,
    error: String? = null,
    enabled: Boolean = true,
    onDone: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Column(modifier = modifier.padding(bottom = 16.dp)) {
        FieldLabel(label, labelTrailing)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = Placeholder)
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            singleLine = true,
            shape = FieldShape,
            colors = fieldColors(),
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = error != null,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        painter = painterResource(
                            if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility
                        ),
                        contentDescription = if (visible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                        tint = InkMuted
                    )
                }
            }
        )
        FieldError(error)
    }
}

/** Tautan kecil berwarna zaitun, mis. "Lupa kata sandi?". */
@Composable
fun SmallLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = OliveText,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(2.dp)
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, isLoading: Boolean = false) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Olive,
            contentColor = Paper,
            disabledContainerColor = Olive.copy(alpha = 0.75f),
            disabledContentColor = Paper
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Paper, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Pembatas "atau" di antara tombol utama dan tombol Google. */
@Composable
fun OrDivider() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Line)
        Text(
            text = "atau",
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = Line)
    }
}

@Composable
fun GoogleButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, FieldBorder),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Paper, contentColor = Ink)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_account_circle),
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Teks bawah: "Belum punya akun? **Daftar sekarang**". */
@Composable
fun SwitchAuthPrompt(question: String, action: String, onClick: () -> Unit) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = InkMuted)) { append("$question ") }
            withStyle(SpanStyle(color = OliveText, fontWeight = FontWeight.SemiBold)) { append(action) }
        },
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    )
}
