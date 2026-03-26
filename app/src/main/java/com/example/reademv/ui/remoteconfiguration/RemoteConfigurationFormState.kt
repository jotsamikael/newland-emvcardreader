
data class RemoteConfigurationFormState(
    val serverIp:String = "",
    val serverIpError:String? = null,
    val serverPort:String = "",
    val serverPortError:String? = null,
    val securityKey:String = "",
    val securityKeyError:String? = null
)