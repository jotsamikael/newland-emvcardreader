package com.newland.emvl3nakeddemo.ui;

import static com.newland.emvl3nakeddemo.ui.SecondDisplayActivity.KEY_TYPE_DES;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.newland.emvl3nakeddemo.R;
import com.newland.emvl3nakeddemo.emvl3.EmvL3Configuration;
import com.newland.emvl3nakeddemo.emvl3.Emvl3Flow;
import com.newland.emvl3nakeddemo.ui.activity.KeyBoardNumberActivity;
import com.newland.nsdk.core.api.common.ModuleType;
import com.newland.nsdk.core.api.common.crypto.AlgorithmParameters;
import com.newland.nsdk.core.api.common.crypto.KCVMode;
import com.newland.nsdk.core.api.common.exception.NSDKException;
import com.newland.nsdk.core.api.common.keymanager.CipherMode;
import com.newland.nsdk.core.api.common.keymanager.DUKPTKey;
import com.newland.nsdk.core.api.common.keymanager.KeyGenerateMethod;
import com.newland.nsdk.core.api.common.keymanager.KeyInfoID;
import com.newland.nsdk.core.api.common.keymanager.KeyType;
import com.newland.nsdk.core.api.common.keymanager.KeyUsage;
import com.newland.nsdk.core.api.common.keymanager.SymmetricKey;
import com.newland.nsdk.core.api.common.utils.ISOUtils;
import com.newland.nsdk.core.api.common.utils.LogLevel;
import com.newland.nsdk.core.api.common.utils.NativeDebugLevel;
import com.newland.nsdk.core.api.internal.NSDKModuleManager;
import com.newland.nsdk.core.api.internal.devicemanager.DeviceInfo;
import com.newland.nsdk.core.api.internal.devicemanager.DeviceManager;
import com.newland.nsdk.core.api.internal.emvl2.type.publickey;
import com.newland.nsdk.core.api.internal.keymanager.KeyManager;
import com.newland.nsdk.core.internal.NSDKModuleManagerImpl;
import com.newland.sdk.emvl3.api.common.EmvL3Const;
import com.newland.sdk.emvl3.api.common.ErrorCode;
import com.newland.sdk.emvl3.api.common.util.BytesUtils;
import com.newland.sdk.emvl3.api.common.util.LoggerUtils;
import com.newland.sdk.emvl3.internal.transaction.EmvL3Impl;


/**
 * The main interface of app, and entrance of transaction.
 *
 * @author Jose (shamelessly copied from the internet)
 * @date 2021/10/02
 */
public class MainActivity extends AppCompatActivity {
   public String msg = "EMVL3NakedDemo: ";
   public Emvl3Flow mEmvL3Flow = null;
   private boolean isNeedStart = true;
   private KeyManager mKeyManager;
   private EmvL3Configuration mEmvL3Configuration;


   public static MainActivity activity;

   public static final int REQUEST_DISPLAY_ACTIVITY = 1001;

   public static final int RESULT_ERROR = 101;

   public static final int RESULT_CANCEL = 102;
   private TextView tvOperationMessage;
   private Button btnExit;
   private Button btnSale;
   private Button btnLoadConfig;
   private View viewMain;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      try {
         NSDKModuleManagerImpl.getInstance().init(getApplication());
         NSDKModuleManagerImpl.getInstance().setDebugMode(LogLevel.DEBUG);
         NSDKModuleManagerImpl.getInstance().setNativeDebugMode(NativeDebugLevel.ALL_ON);
      } catch (NSDKException e) {
         e.printStackTrace();
      }

      viewMain = this.getLayoutInflater().inflate(R.layout.activity_main, null);
      setContentView(viewMain);
      activity = this;

      btnExit = viewMain.findViewById(R.id.btn_exit);
      btnSale = viewMain.findViewById(R.id.btn_sale);
      btnLoadConfig = viewMain.findViewById(R.id.btn_LoadConfig);
      tvOperationMessage = viewMain.findViewById(R.id.tv_message);
      btnExit.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            mEmvL3Flow.ResponseEvent(EmvL3Const.ResponseEvent.CANCEL, null);
            activity.finish();
         }
      });
      btnSale.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            tvOperationMessage.setText("");
            try{
               //These two steps are to ensure that the previous transaction has ended. They are not necessary steps
               mEmvL3Flow.ResponseEvent(EmvL3Const.ResponseEvent.CANCEL, null);
               mEmvL3Flow.terminate();
               //end
               mEmvL3Flow.start();
            } catch (NSDKException e) {
               e.printStackTrace();
            }
         }
      });
      btnLoadConfig.setOnClickListener(new View.OnClickListener() {
         @Override
         public void onClick(View view) {
            try {
               mEmvL3Configuration.LoadL3EmvConfiguration();
               appendText("EMV Configuration Load Successfully.");
            } catch (NSDKException e) {
               e.printStackTrace();
            }
         }
      });
      Log.d(msg, "The onCreate() event");
   }

   /** Called when the activity is about to become visible. */
   @Override
   protected void onStart() {
      super.onStart();
      Log.d(msg, "The onStart() event");

      if(!isNeedStart){
         return;
      }
      if(mEmvL3Configuration ==null){
         mEmvL3Configuration = new EmvL3Configuration(activity);
      }

      if(mEmvL3Flow == null){
         mEmvL3Flow = new Emvl3Flow();
      }
      mKeyManager = (KeyManager) NSDKModuleManagerImpl.getInstance().getModule(ModuleType.KEY_MANAGER);
      try{
         mEmvL3Flow.initialise(MainActivity.this);
         loadPlainMainKey("9797A76D40B33D37D004859213A28334", null,1);
         loadWorkKey(1, "624930E5B23F711F624930E5B23F711F",null,1,2);
      } catch (NSDKException e) {
         e.printStackTrace();
      }

      try {

         mEmvL3Configuration.LoadL3EmvConfiguration();
         appendText("EML3 Version:" + new EmvL3Impl().getVersion(EmvL3Const.MODULE.L3_MODULE_API));
         appendText("EMV Configuration Load Successfully.");
      } catch (NSDKException e) {
         e.printStackTrace();
      }

   }

   /** Called when the activity is about to become visible. */
   @Override
   protected void onRestart() {
      super.onRestart();

   }

   public void appendText(String message){

      runOnUiThread(new Runnable() {
         @Override
         public void run() {
            String str = tvOperationMessage.getText().toString()  + "\n" + message;
            tvOperationMessage.setText(str);
         }
      });

   }


   /**
    * To download mksk master key into the inner pinpad as a plain key
    *
    * @param mainKey the plain master key, length should be 32 or 24
    * @param kcv     The check value of key
    * @throws Exception Throwed when it is fail to download the key
    */
   private void loadPlainMainKey(String mainKey, String kcv, int keyIndex) throws NSDKException {
      LoggerUtils.d("loadCipherInnerMainKey");
      SymmetricKey desKey = new SymmetricKey();

      desKey.setKeyID((byte) keyIndex);
      desKey.setKeyType(KeyType.DES);
      desKey.setKeyUsage(KeyUsage.KEK);
      desKey.setKeyLen(16);
      byte[] bcdMainKey = BytesUtils.hexToBytes(mainKey);
      desKey.setKeyData(bcdMainKey);
      if (TextUtils.isEmpty(kcv)) {
         desKey.setKCVMode(KCVMode.NONE);
      } else {
         desKey.setKCVMode(KCVMode.ZERO);
         desKey.setKCV(BytesUtils.hexToBytes(kcv));
      }

      AlgorithmParameters algorithmParameters = new AlgorithmParameters();
      algorithmParameters.setCipherMode(CipherMode.ECB);

      try {
         mKeyManager.generateKey(KeyGenerateMethod.CLEAR, algorithmParameters, null, desKey);
      } catch (NSDKException e) {
         e.printStackTrace();
         LoggerUtils.d("loadPlainMainKey failed");
         return;
      }
   }

   public void loadWorkKey(int workKeyType, String keyValue, String kcv, int kekIndex, int workKeyIndex) throws NSDKException {
      SymmetricKey sourceKey = new SymmetricKey();
      SymmetricKey desKey = new SymmetricKey();
      AlgorithmParameters algorithmParameters = new AlgorithmParameters();

      switch (workKeyType) {
         case 1:
            desKey.setKeyUsage(KeyUsage.PIN);
            break;
         case 2:
            desKey.setKeyUsage(KeyUsage.MAC);
            break;
         case 3:
            desKey.setKeyUsage(KeyUsage.DATA);
            break;
      }
      //load work key
      byte[] bcdKey = BytesUtils.hexToBytes(keyValue);

      sourceKey.setKeyID((byte) kekIndex);
      sourceKey.setKeyType(KeyType.DES);
      sourceKey.setKeyUsage(KeyUsage.KEK);

      algorithmParameters.setCipherMode(CipherMode.ECB);

      desKey.setKeyID((byte) workKeyIndex);
      desKey.setKeyType(KeyType.DES);
      desKey.setKeyLen(bcdKey.length);
      desKey.setKeyData(bcdKey);
      if (TextUtils.isEmpty(kcv)) {
         desKey.setKCVMode(KCVMode.NONE);
      } else {
         desKey.setKCVMode(KCVMode.ZERO);
         desKey.setKCV(BytesUtils.hexToBytes(kcv));
      }

      try {
         mKeyManager.generateKey(KeyGenerateMethod.CIPHER, algorithmParameters, sourceKey, desKey);
      } catch (NSDKException e) {
         e.printStackTrace();
         LoggerUtils.d("loadrWorkKey failed");
         return;
      }


   }

   /**
    * To get the check value of the inner pinpad pin key, use to check whether the key is correct downloaded.
    *
    * @return The check value
    */
   public byte[] getPinKCV(int keyIndex) {
      SymmetricKey keyInfo = null;

      keyInfo = new DUKPTKey();
      keyInfo.setKeyID((byte) keyIndex);
      keyInfo.setKeyType(KeyType.DES);
      keyInfo.setKeyUsage(KeyUsage.PIN);
      try {
         byte[] ret;
         ret = mKeyManager.getKeyInfo(KeyInfoID.KCV, keyInfo);
         return ret;
      } catch (NSDKException e) {
         e.printStackTrace();
      }

      return null;
   }

   public void startEnterPin(int Pintype, String pan, publickey pinPK) {
      appendText("Into Enter Pin");
      if(getPinKCV(2) == null){
         appendText("Withput Pin Key,Skip Enter Pin");
         mEmvL3Flow.ResponseEvent(ErrorCode.L3_ERR_SUCC, new byte[]{(byte)0x90,0x00});
         return;
      }
      try {
         NSDKModuleManager moduleManager = NSDKModuleManagerImpl.getInstance();
         DeviceManager deviceManager = (DeviceManager) moduleManager.getModule(ModuleType.DEVICE_MANAGER);
         DeviceInfo deviceInfo = deviceManager.getDeviceInfo();
         String model = deviceInfo.getDeviceModel();
         Log.d(getClass().getName(), "device model : "+model);
         if("X800".equalsIgnoreCase(model)) {
            Intent intent = new Intent(MainActivity.activity, SecondDisplayActivity.class);
            Bundle bundle = new Bundle();
            bundle.putBoolean("isRandomLayout", false);
            bundle.putInt("keyType", KEY_TYPE_DES);
            bundle.putBoolean("isX800", true);
            bundle.putString("moduleItem", "Online PIN");
            bundle.putString("PAN",  new String(pan));
            intent.putExtras(bundle);
            MainActivity.activity.startActivityForResult(intent,MainActivity.REQUEST_DISPLAY_ACTIVITY);
            return;
         }
      } catch (NSDKException e) {
         e.printStackTrace();
      }





      isNeedStart = false;
      Intent intent = new Intent(MainActivity.this, KeyBoardNumberActivity.class);
      intent.putExtra("pinType", Pintype);
      intent.putExtra("pan", pan);
      if(Pintype == EmvL3Const.PINType.PIN_OFFLINE_ENCIPHERED){
         byte[] pk_mod = new byte[pinPK.pk_mod_len];
         System. arraycopy(pinPK.pk_modulus,0,pk_mod,0,pinPK.pk_mod_len);
         intent.putExtra("module", ISOUtils.hexString(pinPK.pk_modulus));
         intent.putExtra("exponent", ISOUtils.hexString(pinPK.pk_exponent));
      }
      startActivityForResult(intent, 1);

   }

   @Override
   protected void onActivityResult(int requestCode, int resultCode, Intent data) {

      super.onActivityResult(requestCode, resultCode, data);

      if(requestCode == REQUEST_DISPLAY_ACTIVITY ){
         String errMsg = data.getStringExtra("errMsg");
         switch (resultCode){
            case RESULT_OK:
               byte[] pinblock = data.getByteArrayExtra("pinblock");
               byte[] ksn = data.getByteArrayExtra("ksn");
               mEmvL3Flow.ResponseEvent(ErrorCode.L3_ERR_SUCC,pinblock);
               break;
            case RESULT_ERROR:
               mEmvL3Flow.ResponseEvent(ErrorCode.L3_ERR_FAIL,null);
               break;
            case RESULT_CANCEL:
               mEmvL3Flow.ResponseEvent(ErrorCode.L3_ERR_CANCEL,null);
               break;
            default:
         }

      }else{
         int errorcode = data.getIntExtra("errorcode", 0);
         mEmvL3Flow.ResponseEvent(errorcode, data.getByteArrayExtra("pinblock"));
      }


   }

   /** Called when the activity has become visible. */
   @Override
   protected void onResume() {
      super.onResume();
      Log.d(msg, "The onResume() event");

   }

   /** Called when another activity is taking focus. */
   @Override
   protected void onPause() {
      super.onPause();
      Log.d(msg, "The onPause() event");
   }

   /** Called when the activity is no longer visible. */
   @Override
   protected void onStop() {
      super.onStop();
      Log.d(msg, "The onStop() event");
   }

   /** Called just before the activity is destroyed. */
   @Override
   public void onDestroy() {
      super.onDestroy();
      try{
         mEmvL3Flow.terminate();
      } catch (NSDKException e) {
         e.printStackTrace();
      }
      Log.d(msg, "The onDestroy() event");
   }
}

