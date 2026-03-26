package com.newland.emvl3nakeddemo.emvl3;


import android.content.Context;
import android.util.Log;

import com.newland.nsdk.core.api.common.exception.NSDKException;
import com.newland.sdk.emvl3.api.common.configuration.AIDEntry;
import com.newland.sdk.emvl3.api.common.configuration.CAPKEntry;
import com.newland.sdk.emvl3.api.common.util.BytesUtils;
import com.newland.sdk.emvl3.api.internal.configuration.AID;
import com.newland.sdk.emvl3.api.internal.configuration.CAPK;
import com.newland.sdk.emvl3.internal.configuration.AidImpl;
import com.newland.sdk.emvl3.internal.configuration.CapkImpl;
import com.newland.sdk.emvl3.api.common.EmvL3Const.CardInterface;
import java.util.ArrayList;
import java.util.Locale;

/**
 * This class provides methods to interact with external and internal EMVL3.
 * Includes downloading aid and capk, detecting card,
 * performing an emv process and so on.
 *
 * @author hlh
 */
public class EmvL3Configuration extends Emvl3Flow{
    private Context mContext;

    // EMV L3 Configuration objects.
    private AID aidContact;
    private AID aidContactLess;
    private CAPK capkLoader;



    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }

    public static String byteToHex(byte num) {
        char[] hexDigits = new char[2];
        hexDigits[0] = Character.forDigit((num >> 4) & 0xF, 16);
        hexDigits[1] = Character.forDigit((num & 0xF), 16);
        return new String(hexDigits);
    }

    public static String byteArrayToHexString(byte[] byteArray) {
        StringBuffer hexStringBuffer = new StringBuffer();
        if (byteArray != null) {
            for (int i = 0; i < byteArray.length; i++) {
                hexStringBuffer.append(byteToHex(byteArray[i]));
            }
        }
        return hexStringBuffer.toString();
    }

    public EmvL3Configuration(Context context){
        mContext = context;
        aidContact = new AidImpl(CardInterface.CONTACT);
        aidContactLess = new AidImpl(CardInterface.CONTACTLESS);
        capkLoader = new CapkImpl();

    }

    public void LoadL3EmvConfiguration() throws NSDKException {
        //Load AID CAPK
        EmvL3ConfigurationByXml emvL3ConfigurationByXml = new EmvL3ConfigurationByXml(mContext);
        emvL3ConfigurationByXml.loadL3EmvConfiguration();
    }

    private void getTerminalConfig() throws NSDKException {
        byte[] ctconfig = new byte[2000];
        byte[] clssconfig = new byte[2000];

        ctconfig = aidContact.getTerminalConfig();
        if (ctconfig == null) {
            Log.d(getClass().getName(), "aidContact.getTerminalConfig() fasle");
        }
        Log.d(getClass().getName(), byteArrayToHexString(ctconfig));

        // Now load Contactless default configuration
        clssconfig = aidContactLess.getTerminalConfig();
        if (clssconfig == null) {
            Log.d(getClass().getName(), "aidContactLess.getTerminalConfig() false");
        }
        Log.d(getClass().getName(), byteArrayToHexString(clssconfig));
    }

    private void getAidConfig() throws NSDKException {

        Log.d(getClass().getName(), "Get L3 AID config data");
        byte[] ctconfig = new byte[2000];
        byte[] clssconfig = new byte[2000];

        byte[] VisaAidCfgCt = new byte[1024];
        byte[] VisaAidCfgCl = new byte[1024];

        AIDEntry entryct = new AIDEntry();
        AIDEntry entrycl = new AIDEntry();

        //contact param set
        entryct.setAid(hexStringToByteArray("A0000000031010"));
        entryct.setAidLen(7);

        //contactless param set
        entrycl.setAid(hexStringToByteArray("A0000000031010"));
        entrycl.setAidLen(7);
        entrycl.setKernelId(hexStringToByteArray("0300000000000000"));

        // Get Visa AID Contact configuration
        ctconfig = aidContact.getAID(entryct);
        if (ctconfig == null) {
            Log.d(getClass().getName(), "aidContact.getAID(entryct) false");
        }
        assert ctconfig != null;
        Log.d(getClass().getName(), byteArrayToHexString(ctconfig));
        // Get Visa AID Contactless configuration
        clssconfig = aidContactLess.getAID(entrycl);
        if (clssconfig == null) {
            Log.d(getClass().getName(), "aidContactLess.getAID(entrycl) false");
        }
        assert clssconfig != null;
        Log.d(getClass().getName(), byteArrayToHexString(clssconfig));
    }

    private void deleteOneAidConfig() throws NSDKException {

        Log.d(getClass().getName(), "Remove one L3 AID config data");
        boolean ctconfig;
        boolean clssconfig;

        byte[] VisaAidCfgCt = new byte[1024];
        byte[] VisaAidCfgCl = new byte[1024];

        AIDEntry entryct = new AIDEntry();
        AIDEntry entrycl = new AIDEntry();

        //contact param set
        entryct.setAid(hexStringToByteArray("A0000000031010"));
        entryct.setAidLen(7);

        //contactless param set
        entrycl.setAid(hexStringToByteArray("A0000000031010"));
        entrycl.setAidLen(7);
        entrycl.setKernelId(hexStringToByteArray("0300000000000000"));

        // remove one Visa AID Contact configuration
        ctconfig = aidContact.remove(entryct);
        if (ctconfig == false) {
            Log.d(getClass().getName(), "aidContact.remove(entryct) false");
        }

        // remove one Visa AID Contactless configuration
        clssconfig = aidContactLess.remove(entrycl);
        if (clssconfig == false) {
            Log.d(getClass().getName(), "aidContactLess.remove(entrycl) false");
        }
    }

    private void deleteAllAidConfig() throws NSDKException {

        Log.d(getClass().getName(), "Remove ALL L3 AID config data");
        boolean ctconfig;
        boolean clssconfig;

        // Remove all AID Contact configuration
        ctconfig = aidContact.flush();
        if (ctconfig == false) {
            Log.d(getClass().getName(), "aidContact.flush() false");
        }

        // Remove all AID Contactless configuration
        clssconfig = aidContactLess.flush();
        if (clssconfig == false) {
            Log.d(getClass().getName(), "aidContactLess.flush() false");
        }
    }

    //get all AID count,Not included terminal config
    private void getAidCount() throws NSDKException {

        Log.d(getClass().getName(), "Get AID count");
        int ctaidcount;
        int clssaidcount;

        // Get CT Aid count
        ctaidcount = aidContact.getAidCount();

        Log.d(getClass().getName(), String.format("aidContactLess.getAidCount() ctaidcount %d", ctaidcount));

        // Get  Contactless Aid count
        clssaidcount = aidContactLess.getAidCount();

        Log.d(getClass().getName(), String.format("aidContactLess.getAidCount() clssaidcount %d", clssaidcount));
    }

    //Enumerate all of the aid configuration, include terminal configuration.
    private void getAidList() throws NSDKException {

        Log.d(getClass().getName(), "Enumerate aid configuration");

        // Get Visa AID Contact configuration
        ArrayList<AIDEntry> aidContactEntries = aidContact.getAIDList();
        for (int i = 0; i < aidContactEntries.size(); i++){
            AIDEntry temp = aidContactEntries.get(i);
            Log.d(getClass().getName(), byteArrayToHexString(temp.getAid()));
        }

        // Get Visa AID Contactless configuration
        ArrayList<AIDEntry> aidContactlessEntries = aidContactLess.getAIDList();
        for (int i = 0; i < aidContactlessEntries.size(); i++){
            AIDEntry temp = aidContactlessEntries.get(i);
            Log.d(getClass().getName(), byteArrayToHexString(temp.getAid()));
        }
    }

    private void getCAPKConfig() throws NSDKException {
        CAPKEntry capkentry;
        CAPKEntry capk = new CAPKEntry();
        Log.d(getClass().getName(), "Get L3 CAPK keys");

        // get one key setted, just to test the API
        byte[] visa_rid = new byte[5];

        visa_rid = hexStringToByteArray("A000000003");

        capkentry = capkLoader.get(visa_rid, 0x90);

        if (capkentry == null) {
            Log.d(getClass().getName(), "capkLoader.get returned %d");
            return;
        }

        Log.d(getClass().getName(), byteArrayToHexString(capkentry.getModulus()));

    }

    private void removeOneCAPKConfig() throws NSDKException {

        Log.d(getClass().getName(), "Remove ONE L3 CAPK keys");
        boolean isremovesucc;
        // remove one key setted, just to test the API
        byte[] visa_rid = new byte[5];

        visa_rid = hexStringToByteArray("A000000003");

        isremovesucc = capkLoader.remove(visa_rid, 0x90);

        if (isremovesucc == false) {
            Log.d(getClass().getName(), "capkLoader.get returned %d");
        }


    }

    private void removeAllCAPKConfig() throws NSDKException {

        Log.d(getClass().getName(), "Remove ALL L3 CAPK keys");
        boolean isremovesucc;
        // remove all key setted, just to test the API

        isremovesucc = capkLoader.flush();

        if (isremovesucc == false) {
            Log.d(getClass().getName(), "capkLoader.get returned %d");
        }

    }

    //get all CAPK count
    private void getCapkCount() throws NSDKException {

        Log.d(getClass().getName(), "Get All CAPK Count");
        int capkcount;

        // Get Capk count
        capkcount = capkLoader.getCapkCount();

        Log.d(getClass().getName(), String.format("aidContactLess.getAidCount() ctaidcount %d", capkcount));



    }
    //Get the whole capk configuration(rid + index)
    private void getCapkList() throws NSDKException {

        Log.d(getClass().getName(), "Get The Whole Capk Configuration(Rid + Index)");

        // Get capk configuration
        ArrayList<CAPKEntry> capkEntries = capkLoader.getCAPKList();

        for (int i = 0; i < capkEntries.size(); i++) {
            CAPKEntry temp = capkEntries.get(i);
            Log.d(getClass().getName(), String.format("capkLoader.getCAPKList() getIndex = %d", temp.getIndex()));
        }
    }
}
