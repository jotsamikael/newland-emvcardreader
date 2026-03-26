
import com.example.reademv.ui.remoteconfiguration.use_case.ValidationResult

class ValidateServerPort {

    fun execute(serverPort: String): ValidationResult {
        val trimmed = serverPort.trim()

        if (trimmed.isBlank()) {
            return ValidationResult(
                false,
                "Server port cannot be blank."
            )
        }

        val portNumber = trimmed.toIntOrNull()
        if (portNumber == null || portNumber !in 1..65535) {
            return ValidationResult(
                false,
                "Invalid port. Must be a number between 1 and 65535."
            )
        }

        return ValidationResult(true)
    }
}
