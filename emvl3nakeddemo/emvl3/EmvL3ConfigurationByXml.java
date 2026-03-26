package com.newland.emvl3nakeddemo.emvl3;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.newland.nsdk.core.api.common.exception.NSDKException;
import com.newland.sdk.emvl3.api.common.EmvL3Const;
import com.newland.sdk.emvl3.api.common.configuration.CAPKEntry;
import com.newland.sdk.emvl3.api.common.configuration.DRLAmexExpress;
import com.newland.sdk.emvl3.api.common.configuration.DRLPaywave;
import com.newland.sdk.emvl3.api.common.configuration.EMVTagAttr;
import com.newland.sdk.emvl3.api.internal.configuration.AID;
import com.newland.sdk.emvl3.api.internal.configuration.CAPK;
import com.newland.sdk.emvl3.internal.configuration.AidImpl;
import com.newland.sdk.emvl3.internal.configuration.CapkImpl;
import com.nlutils.util.BytesUtils;
import com.nlutils.util.LoggerUtils;
import com.nlutils.util.TLVUtils;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;


public class EmvL3ConfigurationByXml {
    //The AID/CAPK configuration file in assets catalog to be download to the terminal
    private final static String FILE_PATH = "emvCfg.xml";
    //private final static String FILE_PATH = "Newland_L3_configuration.xml";
    //The flag to distingush AID is Newland terminal configuration or not.
    private final static String TERMINAL_CONFIG = "Terminal Configuration";
    //The label for contact AID.
    private final static String CONTACT = "CONTACT";
    //The label for contactless AID.
    private final static String CONTACTLESS = "CONTACTLESS";
    //The label for contact CAPK.
    private final static String PUBLIC_KEYS = "PublicKeys";
    private Map<String, Map<String, String>> contactEntries;
    private Map<String, Map<String, String>> contactLessEntries;
    private Map<String, Map<String, String>> capkEntries;
    private Context mContext;
    private AID aidContact;
    private AID aidContactless;
    private CAPK capkLoader;
//    private CommonProgress commonProgress;
    private Handler mHandler;

    public EmvL3ConfigurationByXml(Context context) {
        mContext = context;
        aidContact = new AidImpl(EmvL3Const.CardInterface.CONTACT);
        aidContactless = new AidImpl(EmvL3Const.CardInterface.CONTACTLESS);
        capkLoader = new CapkImpl();
        TLVUtils.PackTLV pack = TLVUtils.newPackTLV();
    }

    public void loadL3EmvConfiguration() {
        loadL3EmvConfiguration(-1);
    }

    public void loadL3EmvConfiguration(int type) {
        try {
//            init();
            loadFile(mContext, FILE_PATH);
            aidContact.flush();
            aidContactless.flush();
            if (type == EmvL3Const.CardInterface.CONTACT || type == EmvL3Const.CardInterface.CONTACTLESS) {
                loadAid(type);
            } else {
                loadAid(EmvL3Const.CardInterface.CONTACT);
                loadAid(EmvL3Const.CardInterface.CONTACTLESS);
            }
            loadCapk();
        } catch (Exception e) {
            e.printStackTrace();
        }/*finally {
            release();
        }*/
    }

//    protected void init(){
//        mHandler = new Handler(Looper.getMainLooper());
//        mHandler.post(new Runnable() {
//            @Override
//            public void run() {
//                String msg = mContext.getString(R.string.trans_aid_capk_load_message);
//                commonProgress = new CommonProgress(mContext, msg);
//                commonProgress.show();
//                LoggerUtils.d(getClass().getName()+"show");
//            }
//        });
//    }

    protected void showToast(final String msg) {
        Handler mHandler = new Handler(Looper.getMainLooper());
        if(true) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

//    protected void release() {
//        mHandler.post(new Runnable() {
//            @Override
//            public void run() {
//                commonProgress.dismissDialog();
//            }
//        });
//    }

    /**
     * Open a inputstream from xml file, and parse AID/CAPK data into Map
     *
     * @param context
     * @param fileName The AID/CAPK configuration file
     * @throws Exception
     */
    public void loadFile(Context context, String fileName) throws Exception {
        Document dom;
        InputStream ins;
        ins = context.getResources().getAssets().open(fileName);
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dombuild = factory.newDocumentBuilder();
        dom = dombuild.parse(ins);

        if (dom == null) {
            LoggerUtils.e("111 bad file-----[" + fileName + "]--------");
            throw new RuntimeException("emv configuration xml parse fail!!");
        }
        contactEntries = new LinkedHashMap<>();
        contactLessEntries = new LinkedHashMap<>();
        capkEntries = new LinkedHashMap<>();
        Element root = dom.getDocumentElement();
        parse(root);
        try {
            ins.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Poll AID data from map and load into the terminal
     *
     * @param type true:contact AID, false:contactless AID
     */
    private void loadAid(int type) throws NSDKException {
        Map<String, Map<String, String>> entries;
        boolean isContact = (type == EmvL3Const.CardInterface.CONTACT);

        if (isContact) {
            entries = contactEntries;
        } else {
            entries = contactLessEntries;
        }


        for (Map.Entry<String, Map<String, String>> entry : entries.entrySet()) {
            String name = entry.getKey();
            Map<String, String> items = entry.getValue();

            TLVUtils.PackTLV pack = TLVUtils.newPackTLV();
            for (Map.Entry<String, String> item : items.entrySet()) {
                String tag = item.getKey();
                String value = item.getValue();
                pack.append(BytesUtils.bytesToInt(BytesUtils.str2bcd(tag, true)), BytesUtils.str2bcd(value, true));
            }

            byte[] aidTlvs = pack.pack();
            boolean isTerminalConfig = name.equalsIgnoreCase(TERMINAL_CONFIG);

            if (isContact) {
                if (isTerminalConfig) {
                    aidContact.loadTerminalConfig(aidTlvs);
                } else {
                    aidContact.loadAID(aidTlvs);
                }
            } else {
                if (isTerminalConfig) {
                    aidContactless.loadTerminalConfig(aidTlvs);
                } else {
                    aidContactless.loadAID(aidTlvs);
                }
            }
        }
    }

    /**
     * Poll CAPK data from map and load into the terminal
     */
    private void loadCapk() throws NSDKException {
        for (Map.Entry<String, Map<String, String>> entry : capkEntries.entrySet()) {
            String name = entry.getKey();
            CAPKEntry capkEntry = new CAPKEntry();
            Map<String, String> items = entry.getValue();

            for (Map.Entry<String, String> item : items.entrySet()) {
                String key = item.getKey();
                String value = item.getValue();

                byte[] tmp = BytesUtils.hexToBytes(value.toUpperCase());
                if ("RID".equalsIgnoreCase(key)) {
                    //System.arraycopy(tmp, 0, capkEntry.rid, 0, 5);
                    capkEntry.setRID(tmp);
                } else if ("Index".equalsIgnoreCase(key)) {
                    capkEntry.setIndex(BytesUtils.str2bcd(value.toUpperCase(), true)[0]);
                } else if ("Hash".equalsIgnoreCase(key)) {
                    //System.arraycopy(tmp, 0, capkEntry.hashValue, 0, tmp.length);
                    capkEntry.setHash(tmp);
                } else if ("Exponent".equalsIgnoreCase(key)) {
                    if ("03".equals(value)) {
                        //capkEntry.pkExponent[0] = 0x00;
                        //capkEntry.pkExponent[1] = 0x00;
                        // capkEntry.pkExponent[2] = 0x03;
                        capkEntry.setExponent(new byte[]{(byte) 0x00, 0x00, 0x03});
                    } else if ("01".equals(value)) {
                        capkEntry.setExponent(new byte[]{(byte) 0x00, 0x00, 0x01});
                    } else {
                        //System.arraycopy(tmp, 0, capkEntry.pkExponent, 0, 3);
                        capkEntry.setExponent(tmp);
                    }
                } else if ("Modulus".equalsIgnoreCase(key)) {
                    //capkEntry.pkModulusLen = tmp.length;
                    //System.arraycopy(tmp, 0, capkEntry.pkModulus, 0, tmp.length);
                    capkEntry.setModulus(tmp);
                    capkEntry.setModuleLen(capkEntry.getModulus().length);
                } else if ("Hash Algorithm".equalsIgnoreCase(key)) {
                    // int h = Integer.valueOf(value);
                    capkEntry.setHashAlgorithm((byte) 0x01);
                } else if ("Sign Algorithm".equalsIgnoreCase(key)) {
                    //int s = Integer.valueOf(value);
//                    capkEntry.setAlgorithmIndicator((byte) 0x01);
                    capkEntry.setAlgorithmIndicator(tmp[0]);
                }
            }
            capkLoader.load(capkEntry);
        }
    }

    /**
     * Parse data from xml file
     *
     * @param root Xml root element
     */
    private void parse(Element root) {
        NodeList configs = root.getChildNodes();
        // config
        for (int index = 0; index < configs.getLength(); index++) {
            if ("config".equalsIgnoreCase(configs.item(index).getNodeName())) {
                Node config = configs.item(index);
                if (!(config instanceof Element)) {
                    continue;
                }
                String configName = ((Element) config).getAttribute("name");
                if (configName == null) {
                    continue;
                }
                Map<String, Map<String, String>> target;
                switch (configName) {
                    case CONTACT:
                        target = contactEntries;
                        break;
                    case CONTACTLESS:
                        target = contactLessEntries;
                        break;
                    case PUBLIC_KEYS:
                        target = capkEntries;
                        break;
                    default:
                        continue;
                }
                NodeList entrys = config.getChildNodes();
                // entry
                for (int i = 0; i < entrys.getLength(); i++) {
                    Node entry = entrys.item(i);
                    if (!(entry instanceof Element)) {
                        continue;
                    }
                    String entryName = ((Element) entry).getAttribute("name");
                    NodeList items = entry.getChildNodes();
                    Map<String, String> itemMap = new LinkedHashMap<>();
                    String drlValue = "";
                    String cusValue = "";
                    StringBuilder customValue = new StringBuilder();
                    Map<String,Map<String, String>>  transMapList = new HashMap<>();


                    // item
                    for (int j = 0; j < items.getLength(); j++) {
                        Node item = items.item(j);
                        if (!(item instanceof Element)) {
                            continue;
                        }
                        if (configName.equalsIgnoreCase(PUBLIC_KEYS)) {
                            String tag = ((Element) item).getAttributeNode("key").getValue();
                            String value = ((Element) item).getAttributeNode("value").getValue();
                            itemMap.put(tag, value);
                        } else {
                            if ("DRL".equalsIgnoreCase(item.getNodeName())) {
                                if (((Element) entry).getAttribute("name").contains("AMEX")) {
                                    drlValue += BytesUtils.bcdToString(getDRLAmexExpress(item).toByteArray());
                                    LoggerUtils.d("qqq-->DRL DF53:" + drlValue);
                                    itemMap.put("DF53", drlValue);
                                } else {
                                    drlValue += BytesUtils.bcdToString(getDRLPaywave(item).toByteArray());
                                    LoggerUtils.d("qqq-->DRL DF3F:" + drlValue);
                                    itemMap.put("DF3F", drlValue);
                                }
                            }else if ("CUSTOM".equalsIgnoreCase(item.getNodeName())) {
                                EMVTagAttr emvTagAttr = getEMVTagAttr(item);
                                LoggerUtils.d("qqq-->1F811F:" + BytesUtils.bcdToString(emvTagAttr.toByteArray()));
                                customValue.append(BytesUtils.bcdToString(emvTagAttr.toByteArray()));
                            }else if("item".equalsIgnoreCase(item.getNodeName())&&((Element) item).hasAttribute("transType")){
                                LoggerUtils.d("1111 found transType.....");
                                String transType = ((Element) item).getAttribute("transType");
                                String tag = ((Element) item).getAttributeNode("tag").getValue();
                                String value = ((Element) item).getAttributeNode("value").getValue();
                                if(transMapList.containsKey(transType)){
                                    Map tempMap = transMapList.get(transType);
                                    tempMap.put(tag,value);
                                    transMapList.put(transType,tempMap);
                                }else{
                                    Map tempMap = new HashMap();
                                    tempMap.put(tag,value);
                                    transMapList.put(transType,tempMap);
                                }

                            }else {
                                String tag = ((Element) item).getAttributeNode("tag").getValue();
                                String value = ((Element) item).getAttributeNode("value").getValue();
                                itemMap.put(tag, value);
                            }
                        }

                    }
                    itemMap.put("1F811F", customValue.toString());

                    if(transMapList.size() == 0){
                        target.put(entryName, itemMap);
                    }else {
                        for (Map.Entry<String, Map<String, String>> transEntry : transMapList.entrySet()) {
                            if ("DEFAULT".equals(transEntry.getKey())) {
                                Map<String, String> itemMapCopy = new HashMap<>();
                                itemMapCopy.putAll(itemMap);
                                addToMap(transEntry.getValue(), itemMapCopy);
                                target.put(entryName + " DEFAULT", itemMapCopy);
                            } else {
                                Map<String, String> itemMapCopy = new HashMap<>();
                                itemMapCopy.putAll(itemMap);
                                addToMap(transEntry.getValue(), itemMapCopy);
                                itemMapCopy.put("DF7D", transEntry.getKey());
                                itemMapCopy.put("1F8101", "01");
                                target.put(entryName + " " + transEntry.getKey(), itemMapCopy);
                            }

                        }
                    }
                }
            }
        }
    }

    private void addToMap(Map<String, String> source, Map<String, String> result){
        for (Map.Entry<String,String> tag : source.entrySet()) {
            String key = tag.getKey();
            String value = tag.getValue();
            result.put(key,value);
        }

    }

    private DRLPaywave getDRLPaywave(Node item) {
        NodeList cNodeList = item.getChildNodes();
        DRLPaywave drlPaywave = new DRLPaywave();
        for (int k = 0; k < cNodeList.getLength(); k++) {
            Node dNode = cNodeList.item(k);
            if (!(dNode instanceof Element)) {
                continue;
            }
            String key = ((Element) dNode).getAttributeNode("key").getValue();
            String value = ((Element) dNode).getAttributeNode("value").getValue();
            if ("APP ID".equalsIgnoreCase(key)) {
                drlPaywave.setApplicationID(BytesUtils.hexToBytes(value));
            } else if ("ClLimitExist".equalsIgnoreCase(key)) {
                drlPaywave.setLimitExist(BytesUtils.hexToBytes(value)[0]);
            } else if ("Clss Transaction Limit".equalsIgnoreCase(key)) {
                drlPaywave.setClTransLimit(BytesUtils.hexToBytes(value));
            } else if ("Clss Offline Limit".equalsIgnoreCase(key)) {
                drlPaywave.setClFloorLimit(BytesUtils.hexToBytes(value));
            } else if ("Cvm Limit".equalsIgnoreCase(key)) {
                drlPaywave.setClCvmLimit(BytesUtils.hexToBytes(value));
            }
        }
        return drlPaywave;
    }

    private DRLAmexExpress getDRLAmexExpress(Node item) {
        NodeList cNodeList = item.getChildNodes();
        DRLAmexExpress drlAmexExpress = new DRLAmexExpress();
        for (int k = 0; k < cNodeList.getLength(); k++) {
            Node dNode = cNodeList.item(k);
            if (!(dNode instanceof Element)) {
                continue;
            }
            String key = ((Element) dNode).getAttributeNode("key").getValue();
            String value = ((Element) dNode).getAttributeNode("value").getValue();
            if ("DRL Exist".equalsIgnoreCase(key)) {
                drlAmexExpress.setDrlEnable(BytesUtils.hexToBytes(value)[0]);
            } else if ("DRL ID".equalsIgnoreCase(key)) {
                drlAmexExpress.setDrlID(BytesUtils.hexToBytes(value)[0]);
            } else if ("Limist Exist".equalsIgnoreCase(key)) {
                drlAmexExpress.setLimitExist(BytesUtils.hexToBytes(value)[0]);
            } else if ("Clss Transaction Limit".equalsIgnoreCase(key)) {
                drlAmexExpress.setClTransLimit(BytesUtils.hexToBytes(value));
            } else if ("Clss Offline Limit".equalsIgnoreCase(key)) {
                drlAmexExpress.setClFloorLimit(BytesUtils.hexToBytes(value));
            } else if ("Cvm Limit".equalsIgnoreCase(key)) {
                drlAmexExpress.setClCvmLimit(BytesUtils.hexToBytes(value));
            }
        }
        return drlAmexExpress;
    }

    private EMVTagAttr getEMVTagAttr(Node item) {
        NodeList cNodeList = item.getChildNodes();
        EMVTagAttr emvTagAttr = new EMVTagAttr();
        for (int k = 0; k < cNodeList.getLength(); k++) {
            Node cNode = cNodeList.item(k);
            if (!(cNode instanceof Element)) {
                continue;
            }
            String key = ((Element) cNode).getAttributeNode("key").getValue();
            String value = ((Element) cNode).getAttributeNode("value").getValue();
            if ("Tag name".equalsIgnoreCase(key)) {
                emvTagAttr.setTag(Integer.parseInt(value, 16));
            } else if ("Template1".equalsIgnoreCase(key)) {
                emvTagAttr.setTemplate1(Integer.parseInt(value, 16));
            } else if ("Template2".equalsIgnoreCase(key)) {
                emvTagAttr.setTemplate2(Integer.parseInt(value, 16));
            } else if ("Source".equalsIgnoreCase(key)) {
                emvTagAttr.setSource(Integer.parseInt(value, 16));
            } else if ("Format".equalsIgnoreCase(key)) {
                emvTagAttr.setFormat(Integer.parseInt(value, 16));
            } else if ("Min lenth".equalsIgnoreCase(key)) {
                emvTagAttr.setMinLen(Integer.parseInt(value, 16));
            } else if ("Max lenth".equalsIgnoreCase(key)) {
                emvTagAttr.setMaxLen(Integer.parseInt(value, 16));
            }
        }
        return emvTagAttr;
    }
}
