# Support Question: EMV L3 Transaction Failure with Error -501 and Hardware Communication Errors (-4021)

## Subject
EMV L3 Transaction fails with error -501 and hardware communication errors when using Kotlin/Coroutines, but works correctly with identical Java implementation

---

## SDK Versions
- **EMV L3 SDK**: Newland-EMVL3-4.4.16.aar
- **NSDK**: Newland-NSDK-2.16.0.aar
- **NSDK Dock**: Newland-NSDK-Dock-1.1.3.aar
- **NSDK Plugin Ext**: Newland-NSDK-Plugin-Ext-2.6.0.aar
- **EMV L3 Plugin Ext**: Newland-EMVL3-Plugin-Ext-1.2.4.jar

---

## Problem Summary
We have successfully implemented an EMV L3 transaction flow using Java, which works correctly on Newland terminals. However, when we ported the exact same logic to Kotlin using Jetpack Compose and Coroutines, the transaction fails immediately after the UI_PRESENT_CARD event with error code -501. Additionally, hardware-level system calls fail with error -4021 (CMD_NDK_SysGetPosTime and CMD_NAPI_SecGetRandom).

**Key Issue**: The same SDK calls work in Java but fail in Kotlin, suggesting a threading/context or initialization issue specific to Kotlin/Coroutines usage.

---

## Detailed Problem Description

### What Works (Java Implementation)
- **Location**: Traditional Android Activity-based Java application
- **Initialization**: Runs synchronously on main thread in `onStart()` lifecycle method
- **Transaction Flow**: 
  1. `EmvL3Impl.init()` returns 0 (success)
  2. Configuration loads successfully
  3. Transaction starts successfully
  4. UI_PRESENT_CARD event (Event 0) is processed
  5. UI_PROCESSING event (Event 1) is received and processed
  6. Transaction continues normally
- **Result**: Transaction completes successfully with real cards

### What Fails (Kotlin/Jetpack Compose Implementation)
- **Location**: Jetpack Compose application using ViewModel and Coroutines
- **Initialization**: Runs on main thread using `withContext(Dispatchers.Main)` in coroutine
- **Transaction Flow**:
  1. `EmvL3Impl.init()` returns 0 (success) ✅
  2. Configuration loads successfully ✅
  3. Transaction starts successfully ✅
  4. UI_PRESENT_CARD event (Event 0) is processed ✅
  5. **FAILURE POINT**: Hardware system calls fail immediately after responding to UI_PRESENT_CARD
  6. Transaction fails with error -501
  7. UI_PROCESSING event (Event 1) is never received
- **Result**: Transaction fails immediately with hardware communication errors

---

## Error Codes and Logs

### Error Codes
- **Primary Error**: -501 (transaction step fail in L3)
- **Hardware Errors**: -4021 
  - `CMD_NDK_SysGetPosTime error, ret=-4021`
  - `CMD_NAPI_SecGetRandom error, ret=-4021`

### Key Log Excerpts (Kotlin Implementation - FAILING)
```
2026-01-12 17:14:14.869 Emvl3Flow  m_EmvL3Module.init() returned 0
2026-01-12 17:14:14.869 Emvl3Flow  m_EmvL3Module.init() succeeded (returned 0)
[Configuration loads successfully...]
2026-01-12 17:14:20.105 Emvl3Flow  Perform Transaction
[Transaction starts...]
2026-01-12 17:14:20.790 Emvl3Flow  Event is UI_PRESENT_CARD
2026-01-12 17:14:20.790 Emvl3Flow  uiMessage state updated to: TAP/INSERT/SWIP
2026-01-12 17:14:20.791 Emvl3Flow  Calling responseEvent with L3_ERR_SUCC
2026-01-12 17:14:20.768 NdkpLibClient  Data packed cmd=CMD_NDK_SysGetPosTime:
2026-01-12 17:14:20.769 NdkpLibServer  call CMD_NDK_SysGetPosTime error, ret=-4021
2026-01-12 17:14:20.770 NdkpLibServer  call CMD_NAPI_SecGetRandom error, ret=-4021
2026-01-12 17:14:20.801 Emvl3Flow  === PerfromTransactionListener::transResult() CALLED ===
2026-01-12 17:14:20.801 Emvl3Flow    result: 1
2026-01-12 17:14:20.801 Emvl3Flow    errcode: -501
2026-01-12 17:14:20.801 Emvl3Flow    error message: transaction step fail in L3(EMVErrorCode:-501)
```

### Key Log Excerpts (Java Implementation - WORKING)
```
2026-01-12 17:35:14.719 Emvl3Flow  === JAVA: m_EmvL3Module.init() returned 0
2026-01-12 17:35:14.764 EMVL3NakedDemo  === JAVA: Configuration loaded successfully
2026-01-12 17:35:22.881 Emvl3Flow  === JAVA: cardInterface: 7
2026-01-12 17:35:22.916 Emvl3Flow  === JAVA: uiEvent callback - Event: 0 Thread: pool-2-thread-1
2026-01-12 17:35:22.917 Emvl3Flow  === JAVA: responseEvent called
[NO HARDWARE ERRORS - Transaction continues]
2026-01-12 17:35:26.821 Emvl3Flow  === JAVA: uiEvent callback - Event: 1 Thread: pool-2-thread-2
2026-01-12 17:35:26.828 Emvl3Flow  === JAVA: responseEvent called
[Transaction continues successfully...]
```

---

## Technical Environment

### Platform
- **Android API Level**: minSdk 24, targetSdk 34, compileSdk 34
- **Language**: Kotlin 1.9.0
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with ViewModel and StateFlow
- **Threading**: Kotlin Coroutines (using Dispatchers.Main for initialization)

### Implementation Details

#### Initialization (Kotlin - FAILING)
```kotlin
suspend fun initialize(): Result<Unit> = withContext(Dispatchers.Main) {
    val retval = emvL3Module.init(
        context.filesDir.absolutePath + File.separator + "emv" + File.separator,
        config
    )
    // Returns 0 (success)
    emvL3Module.setDebugMode(3)
    emvL3Module.setConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU, 0x01)
    Result.success(Unit)
}
```

#### Transaction Start (Kotlin - FAILING)
```kotlin
fun start() {
    // Runs on main thread
    val finalCardInterface = cardInterface
    Thread {
        // Background thread for performTransaction
        emvL3Module.performTransaction(finalCardInterface, 60, txnData, listener)
    }.start()
}
```

#### Initialization (Java - WORKING)
```java
public void initialise(Context context) throws NSDKException {
    // Runs synchronously on main thread
    int retval = mEmvL3Module.init(context.getFilesDir() + File.separator + "emv" + File.separator, config);
    // Returns 0 (success)
    mEmvL3Module.setDebugMode(3);
    mEmvL3Module.setConfig(EmvL3Const.CONFIG.L3_CFG_SUPPORT_GET_RFAPDU, (byte)0x01);
}
```

#### Transaction Start (Java - WORKING)
```java
public void start() throws NSDKException {
    // Runs on main thread, then launches Thread
    int finalCardInterface = cardInterface;
    new Thread() {
        @Override
        public void run() {
            mEmvL3Module.performTransaction(finalCardInterface, 60, txn_data, listener);
        }
    }.start();
}
```

---

## Steps to Reproduce

1. Initialize NSDK with Application context in ViewModel init block
2. Call `EmvL3Impl.init()` using `withContext(Dispatchers.Main)` 
3. Load EMV configuration (AID and CAPK) successfully
4. Start transaction by calling `performTransaction()` from a Thread
5. Process UI_PRESENT_CARD event and respond with `responseEvent(L3_ERR_SUCC, null)`
6. **Observe**: Hardware system calls fail immediately with error -4021
7. **Observe**: Transaction fails with error -501

---

## What We've Already Tried

1. ✅ Verified initialization succeeds (init() returns 0)
2. ✅ Verified configuration loads successfully
3. ✅ Matched Java implementation code structure exactly
4. ✅ Changed initialization to use `Dispatchers.Main` (main thread)
5. ✅ Verified transaction data is identical
6. ✅ Verified listener setup is identical
7. ✅ Confirmed device capabilities are detected correctly (cardInterface = 7)
8. ✅ Verified the Java version works on the same terminal with the same SDK versions

---

## Specific Questions

1. **Is there a known issue with EMV L3 SDK when using Kotlin Coroutines or Jetpack Compose?**
   - Are there any threading requirements or restrictions for SDK initialization?
   - Does the SDK require synchronous initialization on the main thread without coroutines?

2. **What causes error -4021 (CMD_NDK_SysGetPosTime and CMD_NAPI_SecGetRandom failures)?**
   - Is this a threading/context issue?
   - Does the SDK require a specific thread context for hardware communication?
   - Are there any initialization steps we might be missing?

3. **What is the recommended approach for using EMV L3 SDK with Kotlin/Coroutines?**
   - Should initialization be synchronous (blocking) rather than using coroutines?
   - Are there any best practices or examples for Kotlin/Compose integration?

4. **Is there a difference in how Application context vs Activity context should be used?**
   - Java version uses Activity context, Kotlin version uses Application context from ViewModel
   - Could this be causing the hardware communication failures?

5. **Are there any additional initialization steps or configuration required?**
   - Any permissions, services, or setup we might be missing?
   - Any SDK configuration flags or settings specific to Kotlin/Coroutines usage?

---

## Additional Information

- Both implementations use the same SDK versions
- Both implementations run on the same Newland terminal device
- The Java version works perfectly with real cards
- The Kotlin version fails at the exact same point in the transaction flow
- The hardware/system calls are the only difference between working and failing implementations

---

## Requested Assistance

We would appreciate:
1. Confirmation if this is a known issue or limitation
2. Guidance on proper SDK initialization with Kotlin/Coroutines
3. Explanation of error -4021 and how to resolve it
4. Any documentation or examples for Kotlin/Compose integration
5. Recommended workarounds or solutions

---

## Contact Information
[Your Name/Company]
[Email]
[Phone (optional)]
[Project/Application Name]
