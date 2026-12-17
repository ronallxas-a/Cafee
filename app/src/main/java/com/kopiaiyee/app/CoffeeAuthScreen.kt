package com.kopiaiyee.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun CoffeeLoginPage(
    registerMode: Boolean,
    loginIdentifier: String,
    loginPassword: String,
    registerName: String,
    registerEmail: String,
    registerPhone: String,
    registerPassword: String,
    registerPasswordConfirm: String,
    loading: Boolean,
    message: String,
    messageIsError: Boolean,
    onLoginIdentifier: (String) -> Unit,
    onLoginPassword: (String) -> Unit,
    onRegisterName: (String) -> Unit,
    onRegisterEmail: (String) -> Unit,
    onRegisterPhone: (String) -> Unit,
    onRegisterPassword: (String) -> Unit,
    onRegisterPasswordConfirm: (String) -> Unit,
    onSwitchMode: () -> Unit,
    onGuestOrder: () -> Unit,
    onSubmit: () -> Unit
) {
    val p = LocalCoffeePalette.current
    val pageBackground = if (p.isDark) EspressoCanvas else Color(0xFFFFFFFF)
    val accentLinkColor = if (p.isDark) RoastGold else CoffeeBrown

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .imePadding()
    ) {
        val viewportHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Bagian atas + form utama
            Column(modifier = Modifier.fillMaxWidth()) {
                AuthHeroHeader(
                    registerMode = registerMode,
                    onBackToLogin = onSwitchMode
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 24.dp,
                            vertical = if (registerMode) 22.dp else 28.dp
                        )
                ) {
                    if (registerMode) {
                        Text(
                            text = "Buat Akun Baru",
                            fontSize = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = p.ink
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Daftar akun pelanggan Kopi A/I untuk pesan lebih cepat & pantau riwayat.",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = p.muted
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        AuthPillField(
                            value = registerName,
                            onValueChange = onRegisterName,
                            placeholder = "Nama lengkap",
                            leadingIcon = Icons.Rounded.Person,
                            imeAction = ImeAction.Next
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AuthPillField(
                            value = registerEmail,
                            onValueChange = onRegisterEmail,
                            placeholder = "Email (opsional jika isi nomor HP)",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AuthPillField(
                            value = registerPhone,
                            onValueChange = onRegisterPhone,
                            placeholder = "Nomor HP (opsional jika isi email)",
                            leadingIcon = Icons.Rounded.Phone,
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AuthPillField(
                            value = registerPassword,
                            onValueChange = onRegisterPassword,
                            placeholder = "Kata sandi (minimal 8 karakter)",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            imeAction = ImeAction.Next
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AuthPillField(
                            value = registerPasswordConfirm,
                            onValueChange = onRegisterPasswordConfirm,
                            placeholder = "Konfirmasi kata sandi",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onDone = onSubmit
                        )

                        if (message.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AuthMessageBanner(
                                message = message,
                                isError = messageIsError,
                                darkSurface = p.isDark
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        AuthPillPrimaryButton(
                            text = "Buat Akun Pelanggan",
                            loading = loading,
                            onClick = onSubmit
                        )
                    } else {
                        Text(
                            text = "Selamat Datang",
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = p.ink
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Masuk dengan akun pelanggan, kasir, staf, atau admin.",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = p.muted
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        AuthPillField(
                            value = loginIdentifier,
                            onValueChange = onLoginIdentifier,
                            placeholder = "Email atau nomor HP",
                            leadingIcon = Icons.Rounded.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        AuthPillField(
                            value = loginPassword,
                            onValueChange = onLoginPassword,
                            placeholder = "Kata sandi",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            imeAction = ImeAction.Done,
                            onDone = onSubmit
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Akun Admin, Supervisor, Kasir, Barista, Waiters & Koki dibuat oleh Admin Utama.",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = p.muted,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        if (message.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            AuthMessageBanner(
                                message = message,
                                isError = messageIsError,
                                darkSurface = p.isDark
                            )
                        }

                        Spacer(modifier = Modifier.height(26.dp))

                        AuthPillPrimaryButton(
                            text = "Masuk",
                            loading = loading,
                            onClick = onSubmit
                        )
                    }
                }
            }

            // Bagian footer rapi di bawah layar (tanpa tombol Google / Apple)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (registerMode) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = CoffeeSpacing.TouchMin)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button, onClick = onSwitchMode)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Sudah punya akun? ",
                            fontSize = 13.5.sp,
                            color = p.muted
                        )
                        Text(
                            text = "Masuk",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentLinkColor
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .heightIn(min = CoffeeSpacing.TouchMin)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(role = Role.Button, onClick = onSwitchMode)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Belum punya akun? ",
                            fontSize = 13.5.sp,
                            color = p.muted
                        )
                        Text(
                            text = "Daftar",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentLinkColor
                        )
                    }

                    Surface(
                        onClick = onGuestOrder,
                        modifier = Modifier.heightIn(min = CoffeeSpacing.TouchMin),
                        shape = RoundedCornerShape(24.dp),
                        color = if (p.isDark) EspressoCardAlt else Color(0xFFF7F2EC),
                        border = BorderStroke(
                            1.dp,
                            if (p.isDark) EspressoBorder else Color(0xFFE7DACB)
                        )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Pesan Sebagai Tamu",
                                color = accentLinkColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthHeroHeader(
    registerMode: Boolean,
    onBackToLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF21140D),
                        Color(0xFF472A18),
                        Color(0xFF7B4C2C)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 650f)
                )
            )
    ) {
        // Cahaya lembut di belakang emblem cangkir
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFC4925E).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.56f),
                    radius = size.minDimension * 0.72f
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.82f, size.height * 0.56f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A0F09).copy(alpha = 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.15f),
                    radius = size.minDimension * 0.6f
                ),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.1f, size.height * 0.15f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = if (registerMode) 14.dp else 26.dp,
                    bottom = if (registerMode) 24.dp else 32.dp
                )
        ) {
            if (registerMode) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .heightIn(min = CoffeeSpacing.TouchMin)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(role = Role.Button, onClick = onBackToLogin)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali ke Masuk",
                        tint = CoffeePaper,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Masuk",
                        color = CoffeePaper,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = CoffeePaper)) {
                                append("Kopi ")
                            }
                            withStyle(SpanStyle(color = CoffeePeach)) {
                                append("A/I")
                            }
                        },
                        fontFamily = CoffeeDisplayFont,
                        fontSize = if (registerMode) 28.sp else 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (registerMode) {
                            "Nikmati promo member &\nriwayat pesanan di ponselmu."
                        } else {
                            "Racik momen hangatmu,\nsatu cangkir setiap kali."
                        },
                        color = CoffeeCream.copy(alpha = 0.88f),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    )
                }

                // Emblem logo cangkir baru
                Box(
                    modifier = Modifier
                        .size(if (registerMode) 76.dp else 94.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, CoffeePeach.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_coffee_ai_mark),
                        contentDescription = "Logo Kopi A/I",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(CoffeePaper),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (registerMode) 14.dp else 17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthPillField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: (() -> Unit)? = null
) {
    val p = LocalCoffeePalette.current
    var passwordVisible by remember { mutableStateOf(false) }

    val containerBg = if (p.isDark) EspressoCard else Color(0xFFF6F3EF)
    val unfocusedBorder = if (p.isDark) EspressoBorder else Color(0xFFE7DDD2)
    val focusedBorder = if (p.isDark) RoastGold else CoffeeBrown
    val iconTint = if (p.isDark) MutedTextDark else MutedText

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        placeholder = {
            Text(
                text = placeholder,
                color = iconTint,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(20.dp)
            )
        },
        trailingIcon = if (isPassword) {
            {
                IconButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            autoCorrectEnabled = !(isPassword || keyboardType == KeyboardType.Email || keyboardType == KeyboardType.Phone),
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone?.invoke() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = p.ink,
            unfocusedTextColor = p.ink,
            focusedContainerColor = containerBg,
            unfocusedContainerColor = containerBg,
            focusedBorderColor = focusedBorder,
            unfocusedBorderColor = unfocusedBorder,
            cursorColor = focusedBorder
        )
    )
}

@Composable
private fun AuthPillPrimaryButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF2B190F),
            Color(0xFF5A351F),
            Color(0xFF8B5A36)
        )
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(28.dp))
            .alpha(if (loading) 0.72f else 1f)
            .background(brush)
            .clickable(enabled = !loading, role = Role.Button, onClick = onClick)
            .semantics {
                if (loading) contentDescription = "Memproses $text"
            },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.4.dp
            )
        } else {
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
        }
    }
}
