package com.example.reademv.emvl3

/**
 * Emv Tag
 */
object EmvTag {

    /*
     * IC Card Data
     */

    /** 0 - Application Cryptogram */
    const val TAG_9F26_IC_AC = 0x9F26

    /** 1 - Application Currency Code */
    const val TAG_9F42_IC_APPCURCODE = 0x9F42

    /** 2 - Application Currency Exponent */
    const val TAG_9F44_IC_APPCUREXP = 0x9F44

    /** 3 - Application Discretionary Data */
    const val TAG_9F05_IC_APPDISCDATA = 0x9F05

    /** 4 - Application Effective Date */
    const val TAG_5F25_IC_APPEFFECTDATE = 0x5F25

    /** 5 - Application Expiration Date */
    const val TAG_5F24_IC_APPEXPIREDATE = 0x5F24

    /** 6 - Application File Locator */
    const val TAG_94_IC_AFL = 0x94

    /** 7 - Application Identifier */
    const val TAG_4F_IC_AID = 0x4F

    /** 8 - Application Interchange Profile */
    const val TAG_82_IC_AIP = 0x82

    /** 9 - Application Label */
    const val TAG_50_IC_APPLABEL = 0x50

    /** 10 - Application Preferred Name */
    const val TAG_9F12_IC_APNAME = 0x9F12

    /** 11 - Application Primary Account Number */
    const val TAG_5A_IC_PAN = 0x5A

    /** 12 - Application Primary Account Number Sequence Number */
    const val TAG_5F34_IC_PANSN = 0x5F34

    /** 13 - Application Priority Indicator */
    const val TAG_87_IC_APID = 0x87

    /** 14 - Application Preference Currency */
    const val TAG_9F3B_IC_APCUR = 0x9F3B

    /** 15 - Application Preference Currency Exponent */
    const val TAG_9F43_IC_APCUREXP = 0x9F43

    /** 16 - Application Template */
    const val TAG_61_IC_APPTEMP = 0x61

    /** 17 - Application Transaction Counter */
    const val TAG_9F36_IC_ATC = 0x9F36

    /** 18 - Application Usage Control */
    const val TAG_9F07_IC_AUC = 0x9F07

    /** 19 - Application Version Number */
    const val TAG_9F08_IC_APPVERNO = 0x9F08

    /** 20 - Card Risk Management Data Object List 1 */
    const val TAG_8C_IC_CDOL1 = 0x8C

    /** 21 - Card Risk Management Data Object List 2 */
    const val TAG_8D_IC_CDOL2 = 0x8D

    /** 22 - Cardholder Name */
    const val TAG_5F20_IC_HOLDERNAME = 0x5F20

    /** 23 - Cardholder Name Extended */
    const val TAG_9F0B_IC_HOLDERNAMEEX = 0x9F0B

    /** 24 - Cardholder Verification Method List */
    const val TAG_8E_IC_CVMLIST = 0x8E

    /** 25 - Certification Authority Public Key Index */
    const val TAG_8F_IC_CAPKINDEX = 0x8F

    /** 26 - Cryptogram Information Data */
    const val TAG_9F27_IC_CID = 0x9F27

    /** 27 - Data Authentication Code */
    const val TAG_9F45_IC_DTAUTHCODE = 0x9F45

    /** 28 - Dedicated File Name */
    const val TAG_84_IC_DFNAME = 0x84

    /** 29 - Directory Definition File */
    const val TAG_9D_IC_DDFNAME = 0x9D

    /** 30 - Directory Discretionary Template */
    const val TAG_73_IC_DIRDISCTEMP = 0x73

    /** 31 - Dynamic Data Authentication Data Object List */
    const val TAG_9F49_IC_DDOL = 0x9F49

    /** 32 - File Control Information Issuer Discretionary Data */
    const val TAG_BF0C_IC_FCIDISCDATA = 0xBF0C

    /** 33 - File Control Information Proprietary Template */
    const val TAG_A5_IC_FCIPROPTEMP = 0xA5

    /** 34 - File Control Information Template */
    const val TAG_6F_IC_FCITEMP = 0x6F

    /** 35 - ICC Dynamic Number */
    const val TAG_9F4C_IC_ICCDYNNUM = 0x9F4C

    /** 36 - ICC PIN Encipherment Public Key Certificate */
    const val TAG_9F2D_IC_PECERT = 0x9F2D

    /** 37 - ICC PIN Encipherment Public Key Exponent */
    const val TAG_9F2E_IC_PEEXP = 0x9F2E

    /** 38 - ICC PIN Encipherment Public Key Remainder */
    const val TAG_9F2F_IC_PERMD = 0x9F2F

    /** 39 - ICC Public Key Certificate */
    const val TAG_9F46_IC_ICCPKCERT = 0x9F46

    /** 40 - ICC Public Key Exponent */
    const val TAG_9F47_IC_ICCPKEXP = 0x9F47

    /** 41 - ICC Public Key Remainder */
    const val TAG_9F48_IC_ICCPKRMD = 0x9F48

    /** 42 - Issuer Action Code-Default */
    const val TAG_9F0D_IC_IAC_DEFAULT = 0x9F0D

    /** 43 - Issuer Action Code-Denial */
    const val TAG_9F0E_IC_IAC_DENIAL = 0x9F0E

    /** 44 - Issuer Action Code-Online */
    const val TAG_9F0F_IC_IAC_ONLINE = 0x9F0F

    /** 45 - Issuer Application Data */
    const val TAG_9F10_IC_ISSAPPDATA = 0x9F10

    /** 46 - Issuer Code Table Index */
    const val TAG_9F11_IC_ISSCTINDEX = 0x9F11

    /** 47 - Issuer Country Code */
    const val TAG_5F28_IC_ISSCOUNTRYCODE = 0x5F28

    /** 48 - Issuer Public Key Certificate */
    const val TAG_90_IC_ISSPKCERT = 0x90

    /** 49 - Issuer Public Key Exponent */
    const val TAG_9F32_IC_ISSPKEXP = 0x9F32

    /** 50 - Issuer Public Key Remainder */
    const val TAG_92_IC_ISSPKRMD = 0x92

    /** 51 - Issuer URL */
    const val TAG_5F50_IC_ISSURL = 0x5F50

    /** 52 - Language Preference */
    const val TAG_5F2D_IC_LANGPREF = 0x5F2D

    /** 53 - Last Online Application Transaction Counter Register */
    const val TAG_9F13_IC_LASTATC = 0x9F13

    /** 54 - Lower Consecutive Offline Limit */
    const val TAG_9F14_IC_LCOL = 0x9F14

    /** 55 - Personal Identification Number Try Counter */
    const val TAG_9F17_IC_PINTRYCNTR = 0x9F17

    /** 56 - Processing Options Data Object List */
    const val TAG_9F38_IC_PDOL = 0x9F38

    /** 57 - Response Message Template Format 1 */
    const val TAG_80_IC_RMTF1 = 0x80

    /** 58 - Response Message Template Format 2 */
    const val TAG_77_IC_RMTF2 = 0x77

    /** 59 - Service Code */
    const val TAG_5F30_IC_SERVICECODE = 0x5F30

    /** 60 - Short File Indicator */
    const val TAG_88_IC_SFI = 0x88

    /** 61 - Signed Dynamic Application Data */
    const val TAG_9F4B_IC_SIGNDYNAPPDT = 0x9F4B

    /** 62 - Signed Static Application Data */
    const val TAG_93_IC_SIGNSTAAPPDT = 0x93

    /** 63 - Static Data Authentication Tag List */
    const val TAG_9F4A_IC_SDATAGLIST = 0x9F4A

    /** 64 - Track 1 Discretionary Data */
    const val TAG_9F1F_IC_TRACK1DATA = 0x9F1F

    /** 65 - Track 2 Discretionary Data */
    const val TAG_9F20_IC_TRACK2DATA = 0x9F20

    /** 66 - Track 2 Equivalent Data */
    const val TAG_57_IC_TRACK2EQUDATA = 0x57

    /** 67 - Transaction Certificate Data Object List */
    const val TAG_97_IC_TDOL = 0x97

    /** 68 - Upper Consecutive Offline Limit */
    const val TAG_9F23_IC_UCOL = 0x9F23

    /** 69 - Issuer Script Results */
    const val TAG_DF31_IC_IISSCRIRES = 0xDF31

    /** 70- Card Product Identification */
    const val TAG_9F63_IC_PRODUCTID = 0x9F63

    /*
     * Terminal data
     */

    /** 0 - Acquirer Identifier */
    const val TAG_9F01_TM_ACQID = 0x9F01

    /** 1 - Additional Terminal Capability */
    const val TAG_9F40_TM_CAP_AD = 0x9F40

    /** 2 - Amount, Authorised(Binary) */
    const val TAG_81_TM_AUTHAMNTB = 0x81

    /** 3 - Amount, Authorised(Numeric) */
    const val TAG_9F02_TM_AUTHAMNTN = 0x9F02

    /** 4 - Amount, Other(Binary) */
    const val TAG_9F04_TM_OTHERAMNTB = 0x9F04

    /** 5 - Amount, Other(Numeric) */
    const val TAG_9F03_TM_OTHERAMNTN = 0x9F03

    /** 6 - Amount, Reference Currency */
    const val TAG_9F3A_TM_REFCURAMNT = 0x9F3A

    /** 7 - Terminal Application Identifier */
    const val TAG_9F06_TM_AID = 0x9F06

    /** 8 - Terminal Application Version Number */
    const val TAG_9F09_TM_APPVERNO = 0x9F09

    /** 9 - Authorization Code */
    const val TAG_89_TM_AUTHCODE = 0x89

    /** 10 - Authorisation Response Code */
    const val TAG_8A_TM_ARC = 0x8A

    /** 11 - Cardholder Verification Method Results */
    const val TAG_9F34_TM_CVMRESULT = 0x9F34

    /** 12 - Terminal Certification Authority Public Key Index */
    const val TAG_9F22_TM_CAPKINDEX = 0x9F22

    /** 13 - Interface Device Serial Number */
    const val TAG_9F1E_TM_IFDSN = 0x9F1E

    /** 14 - Issuer Authentication Data */
    const val TAG_91_TM_ISSAUTHDT = 0x91

    /** 15 - Issuer Script Command */
    const val TAG_86_TM_ISSSCRCMD = 0x86

    /** 16 - Issuer Script Identifier */
    const val TAG_9F18_TM_ISSSCRID = 0x9F18

    /** 17 - Merchant Category Code */
    const val TAG_9F15_TM_MCHCATCODE = 0x9F15

    /** 18 - Merchant Identifier */
    const val TAG_9F16_TM_MCHID = 0x9F16

    /** 19 - Point-of-Service Entry Mode */
    const val TAG_9F39_TM_POSENTMODE = 0x9F39

    /** 20 - Terminal Capabilities */
    const val TAG_9F33_TM_CAP = 0x9F33

    /** 21 - Terminal Country Code */
    const val TAG_9F1A_TM_CNTRYCODE = 0x9F1A

    /** 22 - (Terminal Floor Limit) */
    const val TAG_9F1B_TM_FLOORLMT = 0x9F1B

    /** 23 - Terminal Identification */
    const val TAG_9F1C_TM_TERMID = 0x9F1C

    /** 24 - Terminal Risk Management Data */
    const val TAG_9F1D_TM_RMDATA = 0x9F1D

    /** 25 - Terminal Type */
    const val TAG_9F35_TM_TERMTYPE = 0x9F35

    /** 26 - Terminal Verification Result */
    const val TAG_95_TM_TVR = 0x95

    /** 27 - Transaction Certificate Hash Value */
    const val TAG_98_TM_TCHASH = 0x98

    /** 28 - Transaction Currency Code */
    const val TAG_5F2A_TM_CURCODE = 0x5F2A

    /** 29 - Transaction Currency Exponent */
    const val TAG_5F36_TM_CUREXP = 0x5F36

    /** 30 - Transaction Date */
    const val TAG_9A_TM_TRANSDATE = 0x9A

    /** 31 - Transaction Personal Identification Number Data */
    const val TAG_99_TM_PINDATA = 0x99

    /** 32 - Transaction Reference Currency Code */
    const val TAG_9F3C_TM_REFCURCODE = 0x9F3C

    /** 33 - Transaction Reference Currency Exponent */
    const val TAG_9F3D_TM_REFCUREXP = 0x9F3D

    /** 34 - Transaction Sequence Counter */
    const val TAG_9F41_TM_TRSEQCNTR = 0x9F41

    /** 35 - Transaction Status Information */
    const val TAG_9B_TM_TSI = 0x9B

    /** 36 - Transaction Time */
    const val TAG_9F21_TM_TRANSTIME = 0x9F21

    /** 37 - Transaction Type */
    const val TAG_9C_TM_TRANSTYPE = 0x9C

    /** 38 - Unpredictable Number */
    const val TAG_9F37_TM_UNPNUM = 0x9F37
}