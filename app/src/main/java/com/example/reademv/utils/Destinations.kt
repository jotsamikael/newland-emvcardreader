package com.example.reademv.utils

sealed class Destinations (val route:String){
    object HomeScreen: Destinations("homescreen")

    object EMVTestScreen: Destinations("emvtestscreen")
    object RemoteConfigurationScreen: Destinations("remoteconfigurationscreen")
    object ProcessingRemoteConfigurationScreen: Destinations("processing_remoteconfigurationscreen")
    object SuccessfulRemoteConfigurationScreen: Destinations("sucessful_remoteconfigurationscreen")

    object LoginScreen: Destinations("loginscreen")
    object ProfileScreen: Destinations("profilescreen")

    object EnrolmentPageSelectionScreen: Destinations("enrolmentpageselectionscreen")
    object EnrolmentScreen: Destinations("enrolmentscreen")
    object EnrolmentListScreen: Destinations("enrolmentlistscreen")

    object SaleScreen: Destinations("salescreen")
    object JournalScreen: Destinations("journalscreen")
    object DuplicataScreen: Destinations("duplicatascreen")
    object CardPaymentScreen: Destinations("cardpaymentscreen")
    object QrPaymentScreen: Destinations("qrpaymentscreen")
    object ScanQRCodeScreen: Destinations("scanqrcodescreen")
    object GenerateQRCodeScreen: Destinations("generateqrcodescreen")

    object WalletPaymentScreen: Destinations("walletpaymentscreen")


    object DashboardScreen: Destinations("Dashboard")
    object IndustriesScreen: Destinations("industriesscreen")
    object BusinessListScreen: Destinations("businesslistscreen")
}