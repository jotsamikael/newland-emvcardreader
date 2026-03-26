package com.newland.emvl3nakeddemo.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.Display;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.newland.emvl3nakeddemo.R;
import com.newland.emvl3nakeddemo.ui.pin.MessageEvent;
import com.newland.emvl3nakeddemo.ui.pin.MessageTag;
import com.newland.emvl3nakeddemo.ui.pin.SecondDisplayManager;
import com.newland.emvl3nakeddemo.ui.pin.SecondPinKeyBoard;
import com.newland.nsdk.core.api.common.ModuleType;
import com.newland.nsdk.core.api.common.exception.NSDKException;
import com.newland.nsdk.core.api.common.keymanager.KeyType;
import com.newland.nsdk.core.api.common.keymanager.KeyUsage;
import com.newland.nsdk.core.api.common.keymanager.SymmetricKey;
import com.newland.nsdk.core.api.common.pinentry.PINBlockMode;
import com.newland.nsdk.core.api.common.utils.ISOUtils;
import com.newland.nsdk.core.api.internal.NSDKModuleManager;
import com.newland.nsdk.core.api.internal.pinentry.PINEntry;
import com.newland.nsdk.core.api.internal.pinentry.PINEntryListener;
import com.newland.nsdk.core.api.internal.pinentry.PINEntryParameters;
import com.newland.nsdk.core.api.internal.pinentry.PINPadButton;
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl;

import org.greenrobot.eventbus.EventBus;

import java.util.Map;

public class SecondDisplayActivity extends AppCompatActivity {
    private SecondDisplayManager secondDisplayManager;
    public static final int KEY_TYPE_DES = 0;
    public static final int KEY_TYPE_AES = 1;
    public static final int KEY_TYPE_DUKPT = 2;
    public static final int KEY_TYPE_AES_DUKPT = 3;
    private TextView firstDisplay_Message, secondDisplayPinNum, pinInputState;
    private int backspaceFlag = -1;
    private SecondPinKeyBoard pkb;
    private NSDKModuleManager nsdkModuleManager = NSDKModuleManagerImpl.getInstance();
    EventBus eventBus = EventBus.getDefault();
    PINEntry pinInput;
    private boolean isRandomLayout = false;
    private int keyType = 0;
    private int currentKeyLen = 0;
    private StringBuffer buffer;
    private String textbuffer;
    private String PAN;
    private AlertDialog firstDisplayDialog;

    private Intent resultIntent = new Intent();




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.firstdisplay_alert_dialog);
        final Display display = SecondDisplayManager.getSecondDisplay(this);
        if (display != null) {
            View view = getLayoutInflater().inflate(R.layout.firstdisplay_alert_dialog, null);
            AlertDialog.Builder firstDisplayAlertDialog = new AlertDialog.Builder(this)
                    .setCancelable(false)
                    .setView(view)
                    .setTitle(getIntent().getStringExtra("moduleItem"));
            firstDisplayDialog = firstDisplayAlertDialog.create();
            firstDisplayDialog.show();
            firstDisplay_Message = view.findViewById(R.id.firstDisplay_PinMessage);
            pinInputState = view.findViewById(R.id.pinInputState);
            secondDisplayManager = new SecondDisplayManager(this, R.layout.activity_second_display);
//            pkb = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyBoard);
//            pkb = new pinKeyBoard2(this);
//            pkb = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyBoard);
//            pkb = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyBoard);
            secondDisplayManager.onDisplayAdded(1);
            secondDisplayPinNum = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyNum);
            Bundle bundle = new Bundle();
            bundle = getIntent().getExtras();
            isRandomLayout = bundle.getBoolean("isRandomLayout", true);
            keyType = bundle.getInt("keyType", 0);
            PAN = bundle.getString("PAN", "6212261402009762466");
            secondDisplayManager.show();
            pinInput = (PINEntry) nsdkModuleManager.getModule(ModuleType.PIN_ENTRY);
            onStartPin();
        }
    }

    private void onStartPin() {
        pkb = new SecondPinKeyBoard(this);
        pkb = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyBoard);
        pkb.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private boolean first;
            @Override
            public boolean onPreDraw() {
                if (!first) {
                    first = true;
                    boolean initialreq = initPINPadLayout();
                    if (!initialreq) {
                        finish();
                        return first;
                    }
                    //false, KeyConstant.PIK_INDEX,isOnline ,
                    //                            pinKey, pan, 4, 6, 60
                    SymmetricKey desKey = new SymmetricKey();
                    desKey = new SymmetricKey();
                    desKey.setKeyUsage(KeyUsage.PIN);
                    desKey.setKeyID((byte) 2);

                    desKey.setKeyType(KeyType.DES);
                    final PINEntryParameters params = new PINEntryParameters();
                    params.setPINBlockMode(PINBlockMode.ISO9564_0);
                    params.setMinPINLen(4);
                    params.setMaxPINLen(6);
                 /*   String mPan = PAN;
                    if (mPan.substring(mPan.length() - 1).equals("F")) {
                        mPan = mPan.substring(0, mPan.length() - 2);
                    }*/

                 /*   LoggerUtils.e("startPinInput:start isOnline:" + isOnline);
                    if (isOnline) {
                        pinEntry.startOnlinePINEntry(desKey, mPan, timeoutSec, params, pinInputListener);
                        return;
                    }

                    LoggerUtils.e("startPinInput startOfflinePinInput------:");
                    if (offlinePubKey == null) {
                        pinEntry.startOfflinePINEntry(null, timeoutSec, params, pinInputListener);
                    } else {
                        byte[] pk_modulus = new byte[offlinePubKey.pk_mod_len];
                        System.arraycopy(offlinePubKey.pk_modulus, 0, pk_modulus, 0, offlinePubKey.pk_mod_len);
                        RSAKey rsaKey = new RSAKey();
                        rsaKey.setExponent(offlinePubKey.pk_exponent);
                        rsaKey.setModulus(pk_modulus);

                        pinEntry.startOfflinePINEntry(rsaKey, timeoutSec, params, pinInputListener);
                    }*/
                    try {

                        pinInput.startOnlinePINEntry(desKey, PAN, 60, params, pinEntryListener);
                    } catch (NSDKException e) {
                        pinEntryListener.onError(e.getCode(), e.getMessage());
                        finish();
                    }
                }
                return first;
            }
        });
    }

    private void setKeyLen(int len) {
        Message msg = new Message();
        msg.what = 100;
        msg.obj = len;
        mHandler.sendMessage(msg);

    }

    private PINEntryListener pinEntryListener = new PINEntryListener() {
        @Override
        public void onFinish(int pinLen, byte[] pinBlock, byte[] KSN) {
            String pinBlockData = "PIN Block = " + (pinBlock.length == 0 ? "null" : ISOUtils.hexString(pinBlock));
            String ksn = "KSN = " + (KSN == null ? "null" : ISOUtils.hexString(KSN));
            String result;
            if (keyType == KEY_TYPE_DUKPT || keyType == KEY_TYPE_AES_DUKPT) {
                result = String.format("%s <br> %s <br> %s", pinBlockData, ksn, getResources().getString(R.string.msg_pin_pininput_check_ksn));
            } else {
                result = pinBlockData;
            }
            currentKeyLen = 0;
            secondDisplayManager.dismiss();
            Message msg = new Message();
            msg.what = 101;
            msg.obj = result;
            resultIntent.putExtra("pinBlock",pinBlock);
            resultIntent.putExtra("ksn",KSN);
            mHandler.sendMessage(msg);

        }

        @Override
        public void onTimeout() {
            finish();
            EventBus.getDefault().post(new MessageEvent(getResources().getString(R.string.msg_pin_pininput_timeout), MessageTag.ERROR));
            pinInputState.setTextColor(Color.RED);
            firstDisplayDialog.dismiss();
            secondDisplayManager.dismiss();
            resultIntent.putExtra("errMsg",getString(R.string.pin_enter_timeout));
            setResult(MainActivity.RESULT_ERROR,resultIntent);
            finish();
        }

        @Override
        public void onKeyPress() {
            currentKeyLen = currentKeyLen + 1;
            setKeyLen(currentKeyLen);
            pinInputState.setText(getResources().getString(R.string.msg_pin_pininput_first_display_tv_state_inputpin));
        }

        @Override
        public void onCancel() {
            eventBus.post(new MessageEvent(getResources().getString(R.string.msg_pin_pininput_oncancel_tip), MessageTag.NORMAL));
            firstDisplayDialog.dismiss();
            secondDisplayManager.dismiss();
            setResult(MainActivity.RESULT_CANCEL,resultIntent);
            finish();
        }

        @Override
        public void onClear() {
            currentKeyLen = 0;
            setKeyLen(currentKeyLen);
            pinInputState.setText(getResources().getString(R.string.msg_pin_pininput_first_display_tv_state_onclear));
            firstDisplay_Message.setText(getResources().getString(R.string.msg_pin_pininput_first_display_tv_onclear));
            eventBus.post(new MessageEvent(getResources().getString(R.string.msg_pin_pininput_onclear), MessageTag.NORMAL));
        }

        @Override
        public void onBackspace() {
            currentKeyLen = currentKeyLen - 1;
            if (currentKeyLen < 0) {
                currentKeyLen = 0;
            }
            setKeyLen(currentKeyLen);
            backspaceFlag = 1;
            pinInputState.setText(getResources().getString(R.string.msg_pin_pininput_first_display_tv_state_onbackspace));
        }

        @Override
        public void onError(int errorCode, String Error) {
            firstDisplayDialog.dismiss();
            secondDisplayManager.dismiss();
            eventBus.post(new MessageEvent(Error, MessageTag.ERROR));
            resultIntent.putExtra("errMsg",Error);
            setResult(MainActivity.RESULT_ERROR,resultIntent);
            finish();
        }
    };

    private Handler mHandler = new Handler() {
        public void handleMessage(Message msg) {
            secondDisplayPinNum = secondDisplayManager.findViewById(R.id.secondDisplay_pinKeyNum);
            switch (msg.what) {
                case 100:
                    int len = (Integer) msg.obj;
                    buffer = new StringBuffer();
                    for (int i = 0; i < len; i++) {
                        buffer.append("*");
                    }
                    if(backspaceFlag != 1) {
                        textbuffer = getResources().getString(R.string.msg_pin_pininput_inputkey_tip);
                    }else {
                        textbuffer= getResources().getString(R.string.msg_pin_pininput_deletekey_tip);
                        backspaceFlag = 0;
                    }
                    secondDisplayPinNum.setText(buffer.toString());
                    firstDisplay_Message.setText(buffer.toString());
                    eventBus.post(new MessageEvent(textbuffer, MessageTag.NORMAL));
                    break;
                case 101:
                    String result = (String) msg.obj;
                    eventBus.post(new MessageEvent(result, MessageTag.NORMAL));
                    firstDisplayDialog.dismiss();
                    setResult(RESULT_OK,resultIntent);
                    finish();
                    break;
                default:
                    break;
            }
        }
    };
    private boolean initPINPadLayout() {
        try {
            Map<PINPadButton, int[]> buttons = pkb.getPINPadButtons();
            byte[] outSeq = pinInput.initKeyLayout(buttons,isRandomLayout);
            pkb.onPINPadInited(outSeq);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            int errCode = -1;
            if (e instanceof NSDKException) {
                errCode = ((NSDKException)e).getCode();
                EventBus.getDefault().post(new MessageEvent(e.getMessage(), MessageTag.ERROR));
            }
            pinEntryListener.onError(errCode, e.getMessage());
        }
        return false;
    }

}