package com.newland.emvl3nakeddemo.emvl3;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import android.widget.Toast;

import com.newland.emvl3nakeddemo.R;
import com.newland.emvl3nakeddemo.ui.MainActivity;
import com.newland.nsdk.core.api.common.ModuleType;
import com.newland.nsdk.core.api.common.exception.NSDKException;
import com.newland.nsdk.core.api.internal.NSDKModuleManager;
import com.newland.nsdk.core.api.internal.devicemanager.DeviceInfo;
import com.newland.nsdk.core.api.internal.devicemanager.DeviceManager;
import com.newland.nsdk.core.api.internal.emvl2.type.publickey;
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl;
import com.newland.sdk.emvl3.api.common.EmvL3Const;
import com.newland.sdk.emvl3.api.common.ErrorCode;
import com.newland.sdk.emvl3.api.common.listener.Candidate;
import com.newland.sdk.emvl3.api.common.util.BytesUtils;
import com.newland.sdk.emvl3.api.internal.EmvL3;
import com.newland.sdk.emvl3.api.internal.listener.CompleteTransactionListener;
import com.newland.sdk.emvl3.api.internal.listener.PerfromTransactionListener;
import com.newland.sdk.emvl3.internal.transaction.EmvL3Impl;
import com.nlutils.util.LoggerUtils;

import java.io.File;
import java.util.ArrayList;

/**
 * This class provides methods to interact with external and internal EMVL3.
 * Includes downloading aid and capk, detecting card,
 * performing an emv process and so on.
 *
 * @author hlh
 */
public class Emvl3Flow {

    private Context context;
    private EmvL3 mEmvL3Module;
    // EMV L3 Configuration objects.


    public void ResponseEvent(int eventResult, byte[] data){

        mEmvL3Module.responseEvent(eventResult, data);

    }

    public void initialise(Context context) throws NSDKException {
        this.context = context;
        Log.d(getClass().getName(), "Initialise() called");
        if(mEmvL3Module ==null){
            mEmvL3Module = new EmvL3Impl();
        }

        // Configure the EMV L3 module
        byte[] config = new byte[10];
        // Disable domestic options
        mEmvL3Module.configUnSet(config, EmvL3Const.CONFIG.L3_CFG_SUPPORT_SM);
        mEmvL3Module.configUnSet(config, EmvL3Const.CONFIG.L3_CFG_SUPPORT_EC);
        //m_EmvL3Module.configSet(config, EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU);

        int retval = mEmvL3Module.init(context.getFilesDir() + File.separator + "emv" + File.separator, config);
        if (retval < 0) {
            Log.d(getClass().getName(), String.format("m_EmvL3Module.init() returned %d", retval));
        }
        mEmvL3Module.setDebugMode(3);

        // you can use setConfig Disable/enable domestic options,and use getConfig to get the status.
        mEmvL3Module.setConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU, (byte)0x01);
        boolean cfgval = mEmvL3Module.getConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU);
        if(!cfgval){
            Log.d(getClass().getName(), "m_EmvL3Module.setConfig - getConfig() fasle");
        }

    }


    private void getEmvVersion() throws NSDKException {

        Log.d(getClass().getName(), "Get EMV vesion");

        // Get EMVL3 API Version ,just to test the API
        String version= mEmvL3Module.getVersion(EmvL3Const.MODULE.L3_MODULE_API);
        Log.d(getClass().getName(), version);

    }

    private void getEmvCheckSum() throws NSDKException {

        Log.d(getClass().getName(), "Get EMV checksum");

        int retval;
        byte[] cheksum = new byte[10];
        // Get capk configuration
        retval= mEmvL3Module.getKernelChecksum(cheksum, 10);
        Log.d(getClass().getName(), String.format("m_EmvL3Module.getKernelChecksum retval = %d", retval));
        if(cheksum != null){
            Log.d(getClass().getName(), EmvL3Configuration.byteArrayToHexString(cheksum));
        }

    }
    //you can detected card in DEMO before performtransaction,but you need set tag:1F8121
    private void detectedCardFlow(int cardinterfce, int[] currentinterface) throws NSDKException {
        Log.d(getClass().getName(), "Detected Crad in Demo, Please make sure tag:1F8121 setted in perform data");

        if((cardinterfce & 0x40) != 0){
            byte[] txn_data = new byte[1024];
            txn_data = EmvL3Configuration.hexStringToByteArray("9F02060000000002009C01029A032110049F21031201015F2A020826");
            mEmvL3Module.clssPreProcess(txn_data);
        }

        mEmvL3Module.detectCard(cardinterfce, 60, currentinterface);

    }


    public void start() throws NSDKException {
        Log.d(getClass().getName(), "Perform Transaction");

        int retval;
        int cardInterface = 0;
        NSDKModuleManager moduleManager = NSDKModuleManagerImpl.getInstance();
        DeviceManager deviceManager = (DeviceManager) moduleManager.getModule(ModuleType.DEVICE_MANAGER);
        DeviceInfo deviceInfo = deviceManager.getDeviceInfo();
        boolean isSupportICCard = deviceInfo.isSupportICCard();
        boolean isSupportMagCard = deviceInfo.isSupportMagCard();
        boolean isSupportQuickPass = deviceInfo.isSupportQuickPass();
        if(isSupportICCard){
            cardInterface |= EmvL3Const.CardInterface.CONTACT ;
        }
        if(isSupportMagCard){
            cardInterface |= EmvL3Const.CardInterface.MAGSTRIPE ;
        }
        if(isSupportQuickPass){
            cardInterface |= EmvL3Const.CardInterface.CONTACTLESS ;
        }

        int finalCardInterface = cardInterface;
        new Thread(){
            @Override
            public void run() {
                super.run();
                try {
                        byte[] txn_data = new byte[1024];
                        // Build transaction data
                        txn_data = EmvL3Configuration.hexStringToByteArray("9F02060000000002009C01009A032110049F21031201015F2A0208261F812903C080001F813903FF0000");
                        LoggerUtils.d("111 m_PerfromTransactionListener=" + m_PerfromTransactionListener);
                        mEmvL3Module.performTransaction(finalCardInterface, 60, txn_data, m_PerfromTransactionListener);
                        Log.d(getClass().getName(), "Perform Transaction complete");

                }catch (Exception e) {
                    Log.d(getClass().getName(), "Perform Transaction exist");
                    e.printStackTrace();
                }
            }
        }.start();

    }

    private void getKernelData(boolean failure) {
        Log.d(getClass().getName(), "GetKernelData() called");

        byte[] tag_list = new byte[256];

        ArrayList<Integer> tagList = new ArrayList<>();
        tagList.add(EmvTag.TAG_9F37_TM_UNPNUM);
        tagList.add(EmvTag.TAG_9F36_IC_ATC);
        tagList.add(EmvTag.TAG_95_TM_TVR);
        tagList.add(EmvTag.TAG_9A_TM_TRANSDATE);
        tagList.add(EmvTag.TAG_9C_TM_TRANSTYPE);
        tagList.add(EmvTag.TAG_9F02_TM_AUTHAMNTN);
        tagList.add(EmvTag.TAG_9F03_TM_OTHERAMNTN);
        tagList.add(EmvTag.TAG_5F2A_TM_CURCODE);
        tagList.add(EmvTag.TAG_82_IC_AIP);
        tagList.add(EmvTag.TAG_9F1A_TM_CNTRYCODE);
        tagList.add(EmvTag.TAG_9F03_TM_OTHERAMNTN);
        tagList.add(EmvTag.TAG_9F33_TM_CAP);
        tagList.add(EmvTag.TAG_9F34_TM_CVMRESULT);
        tagList.add(EmvTag.TAG_9F35_TM_TERMTYPE);
        tagList.add(EmvTag.TAG_9F1E_TM_IFDSN);
        tagList.add(EmvTag.TAG_84_IC_DFNAME);
        tagList.add(EmvTag.TAG_9F09_TM_APPVERNO);
        tagList.add(EmvTag.TAG_9F41_TM_TRSEQCNTR);
        if(!failure) {
            tagList.add(EmvTag.TAG_9F27_IC_CID);
            tagList.add(EmvTag.TAG_9F26_IC_AC);
            tagList.add(EmvTag.TAG_9F10_IC_ISSAPPDATA);
            tag_list = mEmvL3Module.getListData(tagList, true);
        }
        Log.d(getClass().getName(), EmvL3Configuration.byteArrayToHexString(tag_list));
    }

    private void goOnline() {
        Log.d(getClass().getName(), "GoOnline() called");

        byte[] host_data = new byte[256];
        // Add host response data (tags 8A, 91, scripts 71 & 72)
        host_data = EmvL3Configuration.hexStringToByteArray("8A023030");
        mEmvL3Module.completeTransaction(true, host_data, m_CompleteTransactionListener);
    }

    /**
     * Handle the UI event from EMV.
     *
     * @param uiEvent     The ui event which is need to be handled
     * @param uiEventData The data which is need with some UI event
     */
    private void processUIEvent(int uiEvent, byte[] uiEventData) {
        Log.d(getClass().getName(), "ProcessUIEvent() called");

        switch (uiEvent) {
            /**
             * Prompt the customer to tap or insert or swipe the card.
             * The ui event data will be used to distinguish the type .
             */
            case EmvL3Const.UIEvent.UI_PRESENT_CARD:
                //Present card again.
                if (uiEventData[0] == EmvL3Const.UICard.UI_PRESENTCARD_AGAIN) {
                    showMessage("PRESENT CARD AGAIN");
                    break;
                }

                //Contact card fallback,prompting customer to swipe card
                if (uiEventData[0] == EmvL3Const.UICard.UI_FALLBACK_CT) {
                    showMessage("CONTACT FALLBACK");
                    break;
                }

                //Contactless card fallback,prompting customer to insert or swipe card
                if (uiEventData[0] == EmvL3Const.UICard.UI_FALLBACK_CLSS) {
                    showMessage("CONTACTLESS FALLBACK");
                    break;
                }

                //Swiped card which has chip,need to insert the card
                if (uiEventData[0] == EmvL3Const.UICard.UI_USE_CHIP) {
                    showMessage("PLS USE CHIP");
                    break;
                }

                //To show the current card interface type, like EmvL3Const.UICard.UI_STRIPE{@}
                if (uiEventData[0] != EmvL3Const.UICard.UI_KEYIN) {
                    showMessage("TAP/INSERT/SWIP");
                    break;
                }
                break;
            case EmvL3Const.UIEvent.UI_SEE_PHONE:
                // You can show that See Phone for Instructions
                showMessage("PLS SEE PHONE FOR STRUCTION");
                break;
            case EmvL3Const.UIEvent.UI_CHIP_ERR_RETRY:
                //The chip is error or card is reverse inserted
                showMessage("CHIP ERR ,PLS RETRY");
                break;
            case EmvL3Const.UIEvent.UI_PROCESSING:
                showMessage("Processing...");
                break;
            case EmvL3Const.UIEvent.UI_PIN_STATUS:
                showMessage("PIN STATUS");
                break;
        }
    }

    /**
     * Show the candidate list for customer to choose
     *
     * @param candidates The candidate list
     * @return Result of UI,ErrorCode.L3_ERR_SUCC for success, ErrorCode.L3_ERR_CANCEL for cancelled
     */
    private void selectCandidate(final ArrayList<Candidate> candidates) {
        Log.d(getClass().getName(), " selectCandidate:" + candidates.size());
        String[] items = new String[candidates.size()];
        int index = 0;
        for (Candidate candidate : candidates) {
            String name = null;
            int n = 1;
            if (candidate.getIssuerCodeTableIndex() > 8) {
                n -= 1;
                candidate.setIssuerCodeTableIndex((byte)(candidate.getIssuerCodeTableIndex()-8));
            }

            //boolean supportIsscode = ((candidate.getTerminalCodeTable()[n] & (1L << (candidate.getIssuerCodeTableIndex() - 1))) != 0x00);
            if ( candidate.getPreferName()[0] != 0x00) {
                name = new String(candidate.getPreferName());
            } else {
                if (candidate.getLabel()[0] != 0x00) {
                    name = new String(candidate.getLabel());
                } else {
                    name = BytesUtils.bytesToHex(candidate.getAID());
                }
            }

            items[index] = name;
            index++;
        }

        selectItems("Select Candidates", items);
    }

    public void terminate() throws NSDKException {
        Log.d(getClass().getName(), "Terminate() called");
        mEmvL3Module.terminateTransaction();
    }

    public Emvl3Flow() {
    }

    //The listener of internal emvl3 perform listener
    private PerfromTransactionListener m_PerfromTransactionListener = new PerfromTransactionListener() {

        @Override
        public void uiEvent(int i, byte[] bytes) {
            processUIEvent(i, bytes);
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void transResult(int result, int errcode) {
            Log.d(getClass().getName(), String.format("PerfromTransactionListener::transResult():  %d, %d ", result, errcode));
            Log.d(getClass().getName(), mEmvL3Module.errorMessage(errcode));
            /**
             * Handle transaction result
             */
            switch (result) {
                case EmvL3Const.TransResult.L3_TXN_APPROVED:
                    getKernelData(false);
                    showToast("approve offline");
                    endTransaction();
                    break;
                case EmvL3Const.TransResult.L3_TXN_DECLINE:
                    showToast("declined offline");
                    getKernelData(false);
                    endTransaction();
                    break;
                case EmvL3Const.TransResult.L3_TXN_ONLINE:
                    getKernelData(false);
                    goOnline();
                    break;
                default:
                    if (result == EmvL3Const.TransResult.L3_TXN_TRY_ANOTHER) {
                        showMessage("Try Another Interface");
                    } else if (errcode == ErrorCode.L3_ERR_TIMEOUT) {
                        showMessage("User Timeout");
                    } else if (errcode == ErrorCode.L3_ERR_CANCEL || errcode == ErrorCode.EMV_ERR_CANCEL) {
                        showMessage("Transaction Cancelled");
                    } else {
                        showMessage("Transaction Aborted");
                    }
                    getKernelData(true);
                    showToast("transaction terminate");
                    endTransaction();
                    break;
            }
        }

        @Override
        public void getApduData(int i, byte[] bytes, int i1, byte[] bytes1, int i2) {
            Log.d(getClass().getName(), String.format("PerfromTransactionListener::getApduData():  %d, %d, %d ", i, i1, i2));
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void getPIN(int pinType, int pinTryCnt, publickey pinPK) {
            Log.d(getClass().getName(), String.format("PerfromTransactionListener::getPIN():  %d, %d", pinType, pinTryCnt));
            byte[] pan = mEmvL3Module.getData(EmvL3Const.L3_DATA.PAN);


            if(pinType == EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED && pinPK == null){
                showMessage("OfflinePin Without publickey");
                mEmvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, null);
            }

            ((MainActivity) context).startEnterPin(pinType, new String(pan), pinPK);
        }

        @Override
        public void selectCandidateList(ArrayList<Candidate> arrayList) {
            Log.d(getClass().getName(), "PerfromTransactionListener::selectCandidateList");
            selectCandidate(arrayList);
            // m_EmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, nSelect);
        }

        @Override
        public void selectAccount() {
            Log.d(getClass().getName(), "PerfromTransactionListener::selectAccount()");
            String[] items = new String[4];
            items[0] = "Default";
            items[1] = "Savings";
            items[2] = "Cheque/debit";
            items[3] = "Credit";

            selectItems("Select Account", items);
//            m_EmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void selectLanguage(byte[] languageNo) {
            Log.d(getClass().getName(), "PerfromTransactionListener::selectLanguage()");
            if (languageNo == null) {
                mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
                return;
            }

            String[] items = new String[2];
            items[0] = "Chinese";
            items[1] = "English";

            selectItems("Select Language", items);

        }

        @Override
        public void checkCredentials(byte type, byte[] number) {
            com.nlutils.util.LoggerUtils.e(" checkCredentials:");
            String credentTials;
            switch (type) {
                case 0:
                    credentTials = "ID CARD:" + BytesUtils.bytesToBinaryString(number);
                    break;
                case 1:
                    credentTials = "OFFICER:" + BytesUtils.bytesToBinaryString(number);
                    break;
                case 2:
                    credentTials = "PASSPORT:" + BytesUtils.bytesToBinaryString(number);
                    break;
                case 3:
                    credentTials = "ENTRY CARD:" + BytesUtils.bytesToBinaryString(number);
                    break;
                case 4:
                    credentTials = "TEMP IDCARD:" + BytesUtils.bytesToBinaryString(number);
                    break;
                default:
                    credentTials = "OTHER:" + BytesUtils.bytesToBinaryString(number);
                    break;
            }
            userConfirm("CheckCredenTials", credentTials);
        }

        @Override
        public void dek_det(int i, byte[] bytes) {
            Log.d(getClass().getName(), "PerfromTransactionListener::dek_det()");
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void onFinalSelect(int i, byte[] bytes) {
            Log.d(getClass().getName(), "PerfromTransactionListener::onFinalSelect()");
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void getManualData() {
            Log.d(getClass().getName(), "PerfromTransactionListener::getManualData()");
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void confirmPAN(String s) {
            Log.d(getClass().getName(), "PerfromTransactionListener::confirmPAN()");
            userConfirm("CardNumberConFirm", s);
        }

        @Override
        public void selectTrack(byte[] trackFormat, byte[] trackStatus) {
            LoggerUtils.d("Track Format: " + BytesUtils.bytesToHex(trackFormat));
            LoggerUtils.d("Track Status: " + BytesUtils.bytesToHex(trackStatus));
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void checkExceptionList(String pan, int panSn) {
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }
    };

    private CompleteTransactionListener m_CompleteTransactionListener = new CompleteTransactionListener() {
        @Override
        public void voiceReferrals() {
            Log.d(getClass().getName(), "CompleteTransactionListener::voiceReferrals()");
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void getApduData(int i, byte[] bytes, int i1, byte[] bytes1, int i2) {
            Log.d(getClass().getName(), String.format("CompleteTransactionListener::getApduData():  %d, %d, %d ", i, i1, i2));
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }

        @Override
        public void transResult(int result, int errcode) {
            Log.d(getClass().getName(), String.format("CompleteTransactionListener::transResult():  %d, %d ", result, errcode));
            Log.d(getClass().getName(), mEmvL3Module.errorMessage(errcode));
            /**
             * Handle transaction result
             */
            switch (result) {
                case EmvL3Const.TransResult.L3_TXN_APPROVED:
                    getKernelData(false);
                    showToast("approve online");
                    endTransaction();
                    break;
                case EmvL3Const.TransResult.L3_TXN_DECLINE:
                    getKernelData(false);
                    showToast("decline online");
                    endTransaction();
                    break;
                default:
                    getKernelData(true);
                    if (result == EmvL3Const.TransResult.L3_TXN_TRY_ANOTHER) {
                        showMessage("Try Another Interface");
                    } else if (errcode == ErrorCode.L3_ERR_TIMEOUT) {
                        showMessage("User Timeout");
                    } else if (errcode == ErrorCode.L3_ERR_CANCEL || errcode == ErrorCode.EMV_ERR_CANCEL) {
                        showMessage("Transaction Cancelled");
                    } else {
                        showMessage("Transaction Aborted");
                    }
                    showToast("Transaction terminate");
                    endTransaction();
                    break;

            }
        }

        @Override
        public void uiEvent(int i, byte[] bytes) {
            Log.d(getClass().getName(), String.format("CompleteTransactionListener::uiEvent():  %d", i));
            processUIEvent(i, bytes);
            mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
        }
    };


    protected void showMessage(String mess) {
        ((MainActivity) context).appendText(mess);
    }

    protected void selectItems(String title, String[] items) {

        ((MainActivity) context).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                selectMenu(title, items);
            }
        });
    }


    protected void userConfirm(String title, String cardNum) {

        ((MainActivity) context).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                confirm(title, cardNum);
            }
        });
    }

    private void confirm(String title, String cardNum) {

        AlertDialog.Builder builderDiaLog = new AlertDialog.Builder(context).setIcon(R.mipmap.ic_launcher).setTitle(title)
                .setMessage(cardNum).setPositiveButton("sure", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, null);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mEmvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, null);
                    }
                });
        builderDiaLog.create().show();
    }


    private void selectMenu(String title, String[] items) {

        final byte[] choice = {0};

        AlertDialog.Builder builderDiaLog = new AlertDialog.Builder(context).setIcon(R.mipmap.ic_launcher).setTitle(title)
                .setSingleChoiceItems(items, 0, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        choice[0] = (byte) i;
                    }
                }).setPositiveButton("sure", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mEmvL3Module.responseEvent(ErrorCode.L3_ERR_SUCC, choice);
                    }
                }).setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        mEmvL3Module.responseEvent(ErrorCode.L3_ERR_CANCEL, choice);
                    }
                });
        builderDiaLog.create().show();
    }

    /**
     * To show tip in UI thread
     *
     * @param msg The tip to be shown
     */
    protected void showToast(final String msg) {

        ((MainActivity) context).runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * To finish the transaction and clear all transaction data.
     */
    private void endTransaction() {
        showMessage("transaction end");
        //after calling this interface, all transaction data will be cleared.
        //Please make sure that you have already got all transaction data you need
        mEmvL3Module.terminateTransaction();
    }


}
