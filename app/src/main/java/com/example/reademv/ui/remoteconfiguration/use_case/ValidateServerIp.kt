import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult


class ValidateServerIp {

    private val ipRegex = Regex(
        """^((25[0-5]|2[0-4]\d|[01]?\d\d?)\.){3}(25[0-5]|2[0-4]\d|[01]?\d\d?)$"""
    )

    private val domainRegex = Regex(
        """^([a-zA-Z0-9-]+\.)+[a-zA-Z]{2,}$"""
    )

    fun execute(serverIp: String): ValidationResult {
        val trimmed = serverIp.trim()

        if (trimmed.isBlank()) {
            return ValidationResult(
                false,
                "Server IP/Domain cannot be blank. If you don't have it, contact admin."
            )
        }

        if (!ipRegex.matches(trimmed) && !domainRegex.matches(trimmed)) {
            return ValidationResult(
                false,
                "Invalid Server IP or Domain format."
            )
        }

        return ValidationResult(true)
    }
}
