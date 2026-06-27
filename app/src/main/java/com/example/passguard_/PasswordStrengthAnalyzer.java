package com.example.passguard_; // پکیج خودتان را جایگزین کنید

import java.util.regex.Pattern;

public class PasswordStrengthAnalyzer {

    public static class StrengthResult {
        public int score;
        public String strengthText;
        public String feedback;
        public String crackTimeEstimate;
    }

    public StrengthResult analyze(String password) {
        StrengthResult result = new StrengthResult();
        int score = 0;
        StringBuilder feedback = new StringBuilder();

        // 1. طول (حساسیت کاهش یافته)
        int len = password.length();
        if (len >= 12) score += 20;
        else if (len >= 8) score += 12;
        else if (len >= 6) score += 5;
        if (len < 6) feedback.append("• حداقل ۶ کاراکتر توصیه می‌شود.\n");

        // 2. تنوع کاراکترها
        boolean hasUpper = !password.equals(password.toLowerCase());
        boolean hasLower = !password.equals(password.toUpperCase());
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]").matcher(password).find();

        int types = 0;
        if (hasUpper) types++;
        if (hasLower) types++;
        if (hasDigit) types++;
        if (hasSpecial) types++;

        if (types >= 3) score += 35;
        else if (types == 2) score += 25;
        else if (types == 1) score += 10;
        if (types < 2) feedback.append("• حداقل از دو نوع کاراکتر (مثلاً حروف + عدد) استفاده کنید.\n");

        // 3. کلمات رایج
        if (isCommonPassword(password)) {
            score -= 10;
            feedback.append("• این پسورد نسبتاً رایج است، بهتر است تغییرش دهید.\n");
        }

        // 4. الگوهای تکراری
        if (hasRepeatingPattern(password)) {
            score -= 5;
            feedback.append("• بهتر است از الگوهای تکراری مثل 111 یا abc اجتناب کنید.\n");
        }

        score = Math.max(0, Math.min(100, score));

        String strengthText;
        if (score >= 50) {
            strengthText = "قوی ✅";
        } else if (score >= 20) {
            strengthText = "متوسط ⚠️";
        } else {
            strengthText = "ضعیف ❌";
        }

        if (feedback.length() == 0) {
            feedback.append("مناسب است، اما برای امنیت بیشتر می‌توانید طول و تنوع را افزایش دهید.");
        }

        result.score = score;
        result.strengthText = strengthText;
        result.feedback = feedback.toString();
        result.crackTimeEstimate = estimateCrackTime(password);
        return result;
    }

    /**
     * تخمین زمان شکستن پسورد با نمایش عدد دقیق (حتی برای اعداد بسیار بزرگ)
     */
    public String estimateCrackTime(String password) {
        int length = password.length();
        if (length == 0) return "نامشخص";

        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]").matcher(password).find();

        int charSetSize = 0;
        if (hasLower) charSetSize += 26;
        if (hasUpper) charSetSize += 26;
        if (hasDigit) charSetSize += 10;
        if (hasSpecial) charSetSize += 32;
        if (charSetSize == 0) charSetSize = 26;

        double combinations = Math.pow(charSetSize, length);
        double guessesPerSecond = 10_000_000_000.0; // 10 میلیارد حدس در ثانیه
        double seconds = combinations / guessesPerSecond;

        // تبدیل به واحد مناسب با دو رقم اعشار
        if (seconds < 60) {
            return String.format("%.2f ثانیه ⏱️", seconds);
        } else if (seconds < 3600) {
            double minutes = seconds / 60;
            return String.format("%.2f دقیقه ⏱️", minutes);
        } else if (seconds < 86400) {
            double hours = seconds / 3600;
            return String.format("%.2f ساعت ⏱️", hours);
        } else if (seconds < 31536000) { // کمتر از یک سال
            double days = seconds / 86400;
            return String.format("%.2f روز 📅", days);
        } else if (seconds < 31536000000.0) { // کمتر از ۱۰۰۰ سال
            double years = seconds / 31536000;
            return String.format("%.2f سال 📅", years);
        } else if (seconds < 3.1536e12) { // کمتر از ۱۰۰ هزار سال
            double thousandYears = seconds / 3.1536e10;
            return String.format("%.2f هزار سال 🗓️", thousandYears);
        } else if (seconds < 3.1536e15) { // کمتر از ۱۰۰ میلیون سال
            double millionYears = seconds / 3.1536e13;
            return String.format("%.2f میلیون سال 🗓️", millionYears);
        } else {
            double billionYears = seconds / 3.1536e16;
            return String.format("%.2f میلیارد سال 🌌", billionYears);
        }
    }

    private boolean isCommonPassword(String password) {
        String[] common = {
                "123456", "password", "12345678", "qwerty", "12345", "123456789",
                "letmein", "1234567", "football", "iloveyou", "admin", "welcome",
                "monkey", "login", "abc123", "passw0rd", "password1", "123123"
        };
        for (String c : common) {
            if (c.equalsIgnoreCase(password)) return true;
        }
        return false;
    }

    private boolean hasRepeatingPattern(String password) {
        if (password.matches(".*(.)\\1{2,}.*")) return true;
        if (password.matches(".*(012|123|234|345|456|567|678|789|890|abc|bcd|cde|def|efg|fgh|ghi|hij|ijk|jkl|klm|lmn|mno|nop|opq|pqr|qrs|rst|stu|tuv|uvw|vwx|wxy|xyz).*"))
            return true;
        return false;
    }
}