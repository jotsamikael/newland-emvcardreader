package com.example.reademv.emvl3

import android.content.Context
import android.util.Log
import com.newland.nsdk.core.api.common.exception.NSDKException
import com.newland.sdk.emvl3.api.common.EmvL3Const
import com.newland.sdk.emvl3.api.common.configuration.CAPKEntry
import com.newland.sdk.emvl3.api.common.configuration.DRLAmexExpress
import com.newland.sdk.emvl3.api.common.configuration.DRLPaywave
import com.newland.sdk.emvl3.api.common.configuration.EMVTagAttr
import com.newland.sdk.emvl3.api.internal.configuration.AID
import com.newland.sdk.emvl3.api.internal.configuration.CAPK
import com.newland.sdk.emvl3.internal.configuration.AidImpl
import com.newland.sdk.emvl3.internal.configuration.CapkImpl
import com.nlutils.util.BytesUtils
import com.nlutils.util.LoggerUtils
import com.nlutils.util.TLVUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.IOException
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * EMV L3 Configuration Loader from XML
 * Loads AID and CAPK configurations from XML file in assets
 */
class EmvL3ConfigurationByXml(
    private val context: Context
) {
    companion object {
        private const val TAG = "EmvL3ConfigurationByXml"
        private const val FILE_PATH = "emvCfg.xml"
        private const val TERMINAL_CONFIG = "Terminal Configuration"
        private const val CONTACT = "CONTACT"
        private const val CONTACTLESS = "CONTACTLESS"
        private const val PUBLIC_KEYS = "PublicKeys"
    }

    private val aidContact: AID = AidImpl(EmvL3Const.CardInterface.CONTACT)
    private val aidContactless: AID = AidImpl(EmvL3Const.CardInterface.CONTACTLESS)
    private val capkLoader: CAPK = CapkImpl()

    private var contactEntries: MutableMap<String, Map<String, String>> = linkedMapOf()
    private var contactLessEntries: MutableMap<String, Map<String, String>> = linkedMapOf()
    private var capkEntries: MutableMap<String, Map<String, String>> = linkedMapOf()

    /**
     * Load L3 EMV configuration
     */
    suspend fun loadL3EmvConfiguration(): Result<Unit> = loadL3EmvConfiguration(-1)

    /**
     * Load L3 EMV configuration with specific type
     * @param type CardInterface.CONTACT, CardInterface.CONTACTLESS, or -1 for both
     */
    suspend fun loadL3EmvConfiguration(type: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "=== loadL3EmvConfiguration START (type=$type) ===")
            Log.i(TAG, "Step 1: Loading XML file: $FILE_PATH")
            loadFile(context, FILE_PATH)
            Log.i(TAG, "Step 1: XML file loaded successfully")
            
            Log.i(TAG, "Step 2: Flushing AID contact and contactless...")
            aidContact.flush()
            aidContactless.flush()
            Log.i(TAG, "Step 2: AID flush completed")

            Log.i(TAG, "Step 3: Loading AID configurations...")
            when (type) {
                EmvL3Const.CardInterface.CONTACT -> {
                    Log.i(TAG, "Loading CONTACT AID only")
                    loadAid(EmvL3Const.CardInterface.CONTACT)
                }
                EmvL3Const.CardInterface.CONTACTLESS -> {
                    Log.i(TAG, "Loading CONTACTLESS AID only")
                    loadAid(EmvL3Const.CardInterface.CONTACTLESS)
                }
                else -> {
                    Log.i(TAG, "Loading both CONTACT and CONTACTLESS AID")
                    loadAid(EmvL3Const.CardInterface.CONTACT)
                    Log.i(TAG, "CONTACT AID loaded")
                    loadAid(EmvL3Const.CardInterface.CONTACTLESS)
                    Log.i(TAG, "CONTACTLESS AID loaded")
                }
            }
            Log.i(TAG, "Step 3: AID loading completed")
            
            Log.i(TAG, "Step 4: Loading CAPK configurations...")
            loadCapk()
            Log.i(TAG, "Step 4: CAPK loading completed")
            
            Log.i(TAG, "=== loadL3EmvConfiguration COMPLETED SUCCESSFULLY ===")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "=== loadL3EmvConfiguration FAILED ===", e)
            Log.e(TAG, "Exception type: ${e::class.simpleName}")
            Log.e(TAG, "Exception message: ${e.message}")
            e.printStackTrace()
            Result.failure(e)
        }
    }

    /**
     * Load XML file and parse AID/CAPK data into Map
     */
    private suspend fun loadFile(context: Context, fileName: String) = withContext(Dispatchers.IO) {
        val ins: InputStream = context.resources.assets.open(fileName)
        try {
            val factory = DocumentBuilderFactory.newInstance()
            val dombuild = factory.newDocumentBuilder()
            val dom: Document = dombuild.parse(ins)

            if (dom == null) {
                LoggerUtils.e("111 bad file-----[$fileName]--------")
                throw RuntimeException("emv configuration xml parse fail!!")
            }

            contactEntries = linkedMapOf()
            contactLessEntries = linkedMapOf()
            capkEntries = linkedMapOf()

            val root = dom.documentElement
            parse(root)
        } finally {
            try {
                ins.close()
            } catch (e: IOException) {
                Log.e(TAG, "Failed to close input stream", e)
            }
        }
    }

    /**
     * Load AID data from map into terminal
     */
    private suspend fun loadAid(type: Int) = withContext(Dispatchers.IO) {
        val entries = if (type == EmvL3Const.CardInterface.CONTACT) {
            contactEntries
        } else {
            contactLessEntries
        }

        val isContact = (type == EmvL3Const.CardInterface.CONTACT)
        val interfaceType = if (isContact) "CONTACT" else "CONTACTLESS"
        Log.i(TAG, "Loading AID for $interfaceType: ${entries.size} entries found")

        var terminalConfigCount = 0
        var aidCount = 0
        for ((name, items) in entries) {
            val pack = TLVUtils.newPackTLV()
            for ((tag, value) in items) {
                pack.append(
                    BytesUtils.bytesToInt(BytesUtils.str2bcd(tag, true)),
                    BytesUtils.str2bcd(value, true)
                )
            }

            val aidTlvs = pack.pack()
            val isTerminalConfig = name.equals(TERMINAL_CONFIG, ignoreCase = true)

            if (isContact) {
                if (isTerminalConfig) {
                    aidContact.loadTerminalConfig(aidTlvs)
                    terminalConfigCount++
                    Log.d(TAG, "  Loaded CONTACT terminal config: $name")
                } else {
                    aidContact.loadAID(aidTlvs)
                    aidCount++
                    Log.d(TAG, "  Loaded CONTACT AID: $name")
                }
            } else {
                if (isTerminalConfig) {
                    aidContactless.loadTerminalConfig(aidTlvs)
                    terminalConfigCount++
                    Log.d(TAG, "  Loaded CONTACTLESS terminal config: $name")
                } else {
                    aidContactless.loadAID(aidTlvs)
                    aidCount++
                    Log.d(TAG, "  Loaded CONTACTLESS AID: $name")
                }
            }
        }
        Log.i(TAG, "AID loading for $interfaceType completed: $terminalConfigCount terminal config(s), $aidCount AID(s)")
    }

    /**
     * Load CAPK data from map into terminal
     */
    private suspend fun loadCapk() = withContext(Dispatchers.IO) {
        Log.i(TAG, "Loading CAPK: ${capkEntries.size} entries found")
        var capkCount = 0
        for ((_, items) in capkEntries) {
            val capkEntry = CAPKEntry()

            for ((key, value) in items) {
                val tmp = BytesUtils.hexToBytes(value.uppercase())

                when (key.uppercase()) {
                    "RID" -> {
                        capkEntry.setRID(tmp)
                    }
                    "INDEX" -> {
                        capkEntry.setIndex(BytesUtils.str2bcd(value.uppercase(), true)[0].toInt() and 0xFF)
                    }
                    "HASH" -> {
                        capkEntry.setHash(tmp)
                    }
                    "EXPONENT" -> {
                        when (value) {
                            "03" -> {
                                capkEntry.setExponent(byteArrayOf(0x00, 0x00, 0x03))
                            }
                            "01" -> {
                                capkEntry.setExponent(byteArrayOf(0x00, 0x00, 0x01))
                            }
                            else -> {
                                capkEntry.setExponent(tmp)
                            }
                        }
                    }
                    "MODULUS" -> {
                        capkEntry.setModulus(tmp)
                        capkEntry.setModuleLen(capkEntry.modulus.size)
                    }
                    "HASH ALGORITHM" -> {
                        capkEntry.setHashAlgorithm(0x01)
                    }
                    "SIGN ALGORITHM" -> {
                        capkEntry.setAlgorithmIndicator(tmp[0])
                    }
                }
            }

            capkLoader.load(capkEntry)
            capkCount++
            Log.d(TAG, "  Loaded CAPK entry $capkCount")
        }
        Log.i(TAG, "CAPK loading completed: $capkCount entries loaded")
    }

    /**
     * Parse data from XML file
     */
    private fun parse(root: Element) {
        val configs: NodeList = root.childNodes

        for (index in 0 until configs.length) {
            if ("config".equals(configs.item(index).nodeName, ignoreCase = true)) {
                val config = configs.item(index)
                if (config !is Element) {
                    continue
                }

                val configName = config.getAttribute("name") ?: continue

                val target = when (configName) {
                    CONTACT -> contactEntries
                    CONTACTLESS -> contactLessEntries
                    PUBLIC_KEYS -> capkEntries
                    else -> continue
                }

                val entrys: NodeList = config.childNodes

                for (i in 0 until entrys.length) {
                    val entry = entrys.item(i)
                    if (entry !is Element) {
                        continue
                    }

                    val entryName = entry.getAttribute("name")
                    val items: NodeList = entry.childNodes
                    val itemMap = linkedMapOf<String, String>()
                    var drlValue = ""
                    val customValue = StringBuilder()
                    val transMapList = mutableMapOf<String, MutableMap<String, String>>()

                    for (j in 0 until items.length) {
                        val item = items.item(j)
                        if (item !is Element) {
                            continue
                        }

                        when {
                            configName.equals(PUBLIC_KEYS, ignoreCase = true) -> {
                                val tag = item.getAttributeNode("key")?.value ?: continue
                                val value = item.getAttributeNode("value")?.value ?: continue
                                itemMap[tag] = value
                            }
                            "DRL".equals(item.nodeName, ignoreCase = true) -> {
                                if (entryName.contains("AMEX", ignoreCase = true)) {
                                    drlValue += BytesUtils.bcdToString(getDRLAmexExpress(item).toByteArray())
                                    LoggerUtils.d("qqq-->DRL DF53: $drlValue")
                                    itemMap["DF53"] = drlValue
                                } else {
                                    drlValue += BytesUtils.bcdToString(getDRLPaywave(item).toByteArray())
                                    LoggerUtils.d("qqq-->DRL DF3F: $drlValue")
                                    itemMap["DF3F"] = drlValue
                                }
                            }
                            "CUSTOM".equals(item.nodeName, ignoreCase = true) -> {
                                val emvTagAttr = getEMVTagAttr(item)
                                LoggerUtils.d("qqq-->1F811F: ${BytesUtils.bcdToString(emvTagAttr.toByteArray())}")
                                customValue.append(BytesUtils.bcdToString(emvTagAttr.toByteArray()))
                            }
                            "item".equals(item.nodeName, ignoreCase = true) && item.hasAttribute("transType") -> {
                                LoggerUtils.d("1111 found transType.....")
                                val transType = item.getAttribute("transType")
                                val tag = item.getAttributeNode("tag")?.value ?: continue
                                val value = item.getAttributeNode("value")?.value ?: continue

                                val tempMap = transMapList.getOrPut(transType) { mutableMapOf() }
                                tempMap[tag] = value
                            }
                            else -> {
                                val tag = item.getAttributeNode("tag")?.value ?: continue
                                val value = item.getAttributeNode("value")?.value ?: continue
                                itemMap[tag] = value
                            }
                        }
                    }

                    itemMap["1F811F"] = customValue.toString()

                    if (transMapList.isEmpty()) {
                        target[entryName] = itemMap
                    } else {
                        for ((transKey, transValue) in transMapList) {
                            val itemMapCopy = itemMap.toMutableMap()
                            addToMap(transValue, itemMapCopy)

                            if ("DEFAULT" == transKey) {
                                target["$entryName DEFAULT"] = itemMapCopy
                            } else {
                                itemMapCopy["DF7D"] = transKey
                                itemMapCopy["1F8101"] = "01"
                                target["$entryName $transKey"] = itemMapCopy
                            }
                        }
                    }
                }
            }
        }
    }

    private fun addToMap(source: Map<String, String>, result: MutableMap<String, String>) {
        result.putAll(source)
    }

    private fun getDRLPaywave(item: Node): DRLPaywave {
        val cNodeList = item.childNodes
        val drlPaywave = DRLPaywave()

        for (k in 0 until cNodeList.length) {
            val dNode = cNodeList.item(k)
            if (dNode !is Element) {
                continue
            }

            val key = dNode.getAttributeNode("key")?.value ?: continue
            val value = dNode.getAttributeNode("value")?.value ?: continue

            when (key.uppercase()) {
                "APP ID" -> {
                    drlPaywave.setApplicationID(BytesUtils.hexToBytes(value))
                }
                "CLLIMITEXIST" -> {
                    drlPaywave.setLimitExist(BytesUtils.hexToBytes(value)[0])
                }
                "CLSS TRANSACTION LIMIT" -> {
                    drlPaywave.setClTransLimit(BytesUtils.hexToBytes(value))
                }
                "CLSS OFFLINE LIMIT" -> {
                    drlPaywave.setClFloorLimit(BytesUtils.hexToBytes(value))
                }
                "CVM LIMIT" -> {
                    drlPaywave.setClCvmLimit(BytesUtils.hexToBytes(value))
                }
            }
        }

        return drlPaywave
    }

    private fun getDRLAmexExpress(item: Node): DRLAmexExpress {
        val cNodeList = item.childNodes
        val drlAmexExpress = DRLAmexExpress()

        for (k in 0 until cNodeList.length) {
            val dNode = cNodeList.item(k)
            if (dNode !is Element) {
                continue
            }

            val key = dNode.getAttributeNode("key")?.value ?: continue
            val value = dNode.getAttributeNode("value")?.value ?: continue

            when (key.uppercase()) {
                "DRL EXIST" -> {
                    drlAmexExpress.setDrlEnable(BytesUtils.hexToBytes(value)[0])
                }
                "DRL ID" -> {
                    drlAmexExpress.setDrlID(BytesUtils.hexToBytes(value)[0])
                }
                "LIMIST EXIST" -> {
                    drlAmexExpress.setLimitExist(BytesUtils.hexToBytes(value)[0])
                }
                "CLSS TRANSACTION LIMIT" -> {
                    drlAmexExpress.setClTransLimit(BytesUtils.hexToBytes(value))
                }
                "CLSS OFFLINE LIMIT" -> {
                    drlAmexExpress.setClFloorLimit(BytesUtils.hexToBytes(value))
                }
                "CVM LIMIT" -> {
                    drlAmexExpress.setClCvmLimit(BytesUtils.hexToBytes(value))
                }
            }
        }

        return drlAmexExpress
    }

    private fun getEMVTagAttr(item: Node): EMVTagAttr {
        val cNodeList = item.childNodes
        val emvTagAttr = EMVTagAttr()

        for (k in 0 until cNodeList.length) {
            val cNode = cNodeList.item(k)
            if (cNode !is Element) {
                continue
            }

            val key = cNode.getAttributeNode("key")?.value ?: continue
            val value = cNode.getAttributeNode("value")?.value ?: continue

            when (key.uppercase()) {
                "TAG NAME" -> {
                    emvTagAttr.setTag(value.toInt(16))
                }
                "TEMPLATE1" -> {
                    emvTagAttr.setTemplate1(value.toInt(16))
                }
                "TEMPLATE2" -> {
                    emvTagAttr.setTemplate2(value.toInt(16))
                }
                "SOURCE" -> {
                    emvTagAttr.setSource(value.toInt(16))
                }
                "FORMAT" -> {
                    emvTagAttr.setFormat(value.toInt(16))
                }
                "MIN LENTH", "MIN LENGTH" -> {
                    emvTagAttr.setMinLen(value.toInt(16))
                }
                "MAX LENTH", "MAX LENGTH" -> {
                    emvTagAttr.setMaxLen(value.toInt(16))
                }
            }
        }

        return emvTagAttr
    }
}