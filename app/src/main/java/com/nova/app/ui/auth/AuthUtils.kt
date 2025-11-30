package com.nova.app.ui.auth

fun mapAuthError(message: String?): String {
    if (message == null) return "Bilinmeyen bir hata oluştu."
    // Log the raw error for debugging
    android.util.Log.e("AuthError", message)
    
    return when {
        message.contains("Invalid login credentials", ignoreCase = true) -> "E-posta veya şifre hatalı."
        message.contains("Email not confirmed", ignoreCase = true) -> "Lütfen e-posta adresinizi doğrulayın."
        message.contains("User not found", ignoreCase = true) -> "Bu e-posta ile kayıtlı kullanıcı bulunamadı."
        message.contains("Password should be", ignoreCase = true) -> "Şifre çok kısa veya zayıf."
        message.contains("missing email or phone", ignoreCase = true) -> "Lütfen e-posta adresinizi girin."
        message.contains("Signup requires a valid password", ignoreCase = true) -> "Şifre en az 6 karakter olmalıdır."
        else -> "İşlem başarısız. Lütfen bilgilerinizi kontrol edin."
    }
}
