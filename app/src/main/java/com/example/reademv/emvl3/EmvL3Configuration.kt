package com.example.reademv.emvl3

import android.content.Context
import android.util.Log
import com.newland.nsdk.core.api.common.exception.NSDKException
import com.newland.sdk.emvl3.api.common.configuration.AIDEntry
import com.newland.sdk.emvl3.api.common.configuration.CAPKEntry
import com.newland.sdk.emvl3.api.common.util.BytesUtils
import com.newland.sdk.emvl3.api.internal.configuration.AID
import com.newland.sdk.emvl3.api.internal.configuration.CAPK
import com.newland.sdk.emvl3.internal.configuration.AidImpl
import com.newland.sdk.emvl3.internal.configuration.CapkImpl
import com.newland.sdk.emvl3.api.common.EmvL3Const.CardInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * EMV L3 Configuration Manager
 * Provides methods to manage AID and CAPK configurations
 */
class EmvL3ConfigurationState(
    private val context: Context
) {
    // EMV L3 Configuration objects
    private val aidContact: AID = AidImpl(CardInterface.CONTACT)
    private val aidContactLess: AID = AidImpl(CardInterface.CONTACTLESS)
    private val capkLoader: CAPK = CapkImpl()

    /**
     * Load L3 EMV configuration from XML file
     * Note: Must run on main thread to match Java implementation behavior
     */
    suspend fun loadL3EmvConfiguration(): Result<Unit> = withContext(Dispatchers.Main) {
        try {
            Log.i(TAG, "=== Starting EMV Configuration Load ===")
            Log.i(TAG, "Creating EmvL3ConfigurationByXml instance...")
            val emvL3ConfigurationByXml = EmvL3ConfigurationByXml(context)
            Log.i(TAG, "EmvL3ConfigurationByXml instance created successfully")
            Log.i(TAG, "Calling loadL3EmvConfiguration()...")
            emvL3ConfigurationByXml.loadL3EmvConfiguration()
            Log.i(TAG, "=== EMV Configuration Load COMPLETED SUCCESSFULLY ===")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "=== EMV Configuration Load FAILED ===", e)
            Log.e(TAG, "Exception type: ${e::class.simpleName}")
            Log.e(TAG, "Exception message: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Get terminal configuration
     */
    suspend fun getTerminalConfig(): Result<Pair<ByteArray?, ByteArray?>> = withContext(Dispatchers.IO) {
        try {
            val ctConfig = aidContact.getTerminalConfig()
            if (ctConfig == null) {
                Log.d(TAG, "aidContact.getTerminalConfig() false")
            }
            Log.d(TAG, byteArrayToHexString(ctConfig ?: ByteArray(0)))

            val clssConfig = aidContactLess.getTerminalConfig()
            if (clssConfig == null) {
                Log.d(TAG, "aidContactLess.getTerminalConfig() false")
            }
            Log.d(TAG, byteArrayToHexString(clssConfig ?: ByteArray(0)))

            Result.success(Pair(ctConfig, clssConfig))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get terminal config", e)
            Result.failure(e)
        }
    }

    /**
     * Get AID configuration
     */
    suspend fun getAidConfig(
        aidHex: String,
        aidLen: Int,
        kernelIdHex: String? = null
    ): Result<Pair<ByteArray?, ByteArray?>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Get L3 AID config data")

            val entryCt = AIDEntry().apply {
                setAid(hexStringToByteArray(aidHex))
                setAidLen(aidLen)
            }

            val entryCl = AIDEntry().apply {
                setAid(hexStringToByteArray(aidHex))
                setAidLen(aidLen)
                kernelIdHex?.let {
                    setKernelId(hexStringToByteArray(it))
                }
            }

            val ctConfig = aidContact.getAID(entryCt)
            if (ctConfig == null) {
                Log.d(TAG, "aidContact.getAID(entryct) false")
            }
            Log.d(TAG, byteArrayToHexString(ctConfig ?: ByteArray(0)))

            val clssConfig = aidContactLess.getAID(entryCl)
            if (clssConfig == null) {
                Log.d(TAG, "aidContactLess.getAID(entrycl) false")
            }
            Log.d(TAG, byteArrayToHexString(clssConfig ?: ByteArray(0)))

            Result.success(Pair(ctConfig, clssConfig))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get AID config", e)
            Result.failure(e)
        }
    }

    /**
     * Delete one AID configuration
     */
    suspend fun deleteOneAidConfig(
        aidHex: String,
        aidLen: Int,
        kernelIdHex: String? = null
    ): Result<Pair<Boolean, Boolean>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Remove one L3 AID config data")

            val entryCt = AIDEntry().apply {
                setAid(hexStringToByteArray(aidHex))
                setAidLen(aidLen)
            }

            val entryCl = AIDEntry().apply {
                setAid(hexStringToByteArray(aidHex))
                setAidLen(aidLen)
                kernelIdHex?.let {
                    setKernelId(hexStringToByteArray(it))
                }
            }

            val ctResult = aidContact.remove(entryCt)
            if (!ctResult) {
                Log.d(TAG, "aidContact.remove(entryct) false")
            }

            val clssResult = aidContactLess.remove(entryCl)
            if (!clssResult) {
                Log.d(TAG, "aidContactLess.remove(entrycl) false")
            }

            Result.success(Pair(ctResult, clssResult))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to delete AID config", e)
            Result.failure(e)
        }
    }

    /**
     * Delete all AID configurations
     */
    suspend fun deleteAllAidConfig(): Result<Pair<Boolean, Boolean>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Remove ALL L3 AID config data")

            val ctResult = aidContact.flush()
            if (!ctResult) {
                Log.d(TAG, "aidContact.flush() false")
            }

            val clssResult = aidContactLess.flush()
            if (!clssResult) {
                Log.d(TAG, "aidContactLess.flush() false")
            }

            Result.success(Pair(ctResult, clssResult))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to delete all AID config", e)
            Result.failure(e)
        }
    }

    /**
     * Get AID count (not including terminal config)
     */
    suspend fun getAidCount(): Result<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Get AID count")

            val ctAidCount = aidContact.getAidCount()
            Log.d(TAG, "aidContact.getAidCount() ctaidcount $ctAidCount")

            val clssAidCount = aidContactLess.getAidCount()
            Log.d(TAG, "aidContactLess.getAidCount() clssaidcount $clssAidCount")

            Result.success(Pair(ctAidCount, clssAidCount))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get AID count", e)
            Result.failure(e)
        }
    }

    /**
     * Get AID list (enumerate all aid configuration, include terminal configuration)
     */
    suspend fun getAidList(): Result<Pair<List<AIDEntry>, List<AIDEntry>>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Enumerate aid configuration")

            val aidContactEntries = aidContact.getAIDList()
            for (entry in aidContactEntries) {
                Log.d(TAG, byteArrayToHexString(entry.aid))
            }

            val aidContactlessEntries = aidContactLess.getAIDList()
            for (entry in aidContactlessEntries) {
                Log.d(TAG, byteArrayToHexString(entry.aid))
            }

            Result.success(Pair(aidContactEntries, aidContactlessEntries))
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get AID list", e)
            Result.failure(e)
        }
    }

    /**
     * Get CAPK configuration
     */
    suspend fun getCAPKConfig(ridHex: String, index: Int): Result<CAPKEntry?> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Get L3 CAPK keys")

            val visaRid = hexStringToByteArray(ridHex)
            val capkEntry = capkLoader.get(visaRid, index)

            if (capkEntry == null) {
                Log.d(TAG, "capkLoader.get returned null")
            } else {
                Log.d(TAG, byteArrayToHexString(capkEntry.modulus))
            }

            Result.success(capkEntry)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get CAPK config", e)
            Result.failure(e)
        }
    }

    /**
     * Remove one CAPK configuration
     */
    suspend fun removeOneCAPKConfig(ridHex: String, index: Int): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Remove ONE L3 CAPK keys")

            val visaRid = hexStringToByteArray(ridHex)
            val isRemoveSucc = capkLoader.remove(visaRid, index)

            if (!isRemoveSucc) {
                Log.d(TAG, "capkLoader.remove() returned false")
            }

            Result.success(isRemoveSucc)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to remove CAPK config", e)
            Result.failure(e)
        }
    }

    /**
     * Remove all CAPK configurations
     */
    suspend fun removeAllCAPKConfig(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Remove ALL L3 CAPK keys")

            val isRemoveSucc = capkLoader.flush()

            if (!isRemoveSucc) {
                Log.d(TAG, "capkLoader.flush() returned false")
            }

            Result.success(isRemoveSucc)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to remove all CAPK config", e)
            Result.failure(e)
        }
    }

    /**
     * Get CAPK count
     */
    suspend fun getCapkCount(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Get All CAPK Count")

            val capkCount = capkLoader.getCapkCount()
            Log.d(TAG, "capkLoader.getCapkCount() capkcount $capkCount")

            Result.success(capkCount)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get CAPK count", e)
            Result.failure(e)
        }
    }

    /**
     * Get CAPK list (whole capk configuration: rid + index)
     */
    suspend fun getCapkList(): Result<List<CAPKEntry>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Get The Whole Capk Configuration(Rid + Index)")

            val capkEntries = capkLoader.getCAPKList()

            for (entry in capkEntries) {
                Log.d(TAG, "capkLoader.getCAPKList() getIndex = ${entry.index}")
            }

            Result.success(capkEntries)
        } catch (e: NSDKException) {
            Log.e(TAG, "Failed to get CAPK list", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "EmvL3Configuration"

        /**
         * Convert hex string to byte array
         */
        fun hexStringToByteArray(s: String): ByteArray {
            val len = s.length
            val data = ByteArray(len / 2)
            for (i in 0 until len step 2) {
                data[i / 2] = ((Character.digit(s[i], 16) shl 4)
                        + Character.digit(s[i + 1], 16)).toByte()
            }
            return data
        }

        /**
         * Convert byte to hex string
         */
        fun byteToHex(num: Byte): String {
            val hexDigits = CharArray(2)
            hexDigits[0] = Character.forDigit((num.toInt() shr 4) and 0xF, 16)
            hexDigits[1] = Character.forDigit((num.toInt() and 0xF), 16)
            return String(hexDigits)
        }

        /**
         * Convert byte array to hex string
         */
        fun byteArrayToHexString(byteArray: ByteArray?): String {
            if (byteArray == null) return ""
            val hexStringBuffer = StringBuilder()
            for (byte in byteArray) {
                hexStringBuffer.append(byteToHex(byte))
            }
            return hexStringBuffer.toString()
        }
    }
}