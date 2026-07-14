package com.amana.data;

import com.amana.utils.JsonDataReader;
import org.testng.annotations.DataProvider;

public class TestData {

    // ---- Static constants ----

    public static final String INVALID_EMAIL            = "not-an-email";
    public static final String EXISTING_EMAIL           = "asd@asd.com";
    public static final String INVALID_EMAIL_ERROR      = "Please enter a valid email address.";
    public static final String EXISTING_EMAIL_ERROR     = "Email already exists";
    public static final String NAME_ENGLISH_ONLY_ERROR  = "English letters only";
    public static final String FIRST_NAME               = "Omar";
    public static final String LAST_NAME                = "Khalaf";
    public static final String STRONG_PASSWORD          = "aSValid1";
    public static final String MISMATCH_PASSWORD        = "Different1";
    public static final String PASSWORD_MISMATCH_ERROR  = "Passwords are not matching";

    // ---- Name field data providers ----

    @DataProvider(name = "nameFieldBVA")
    public static Object[][] nameFieldBVA() {
        return JsonDataReader.getNameBVACases()
                .toArray(new Object[0][]);
    }

    /** Input rejected immediately with an error message */
    @DataProvider(name = "nameFieldInvalidInput")
    public static Object[][] nameFieldInvalidInput() {
        return new Object[][] {
                { "123",   "Khalaf", NAME_ENGLISH_ONLY_ERROR, null                   , "numbers in first name"            },
                { "Omar",  "456",    null,                    NAME_ENGLISH_ONLY_ERROR, "numbers in last name"             },
                { "عمر",   "Khalaf", NAME_ENGLISH_ONLY_ERROR, null,                    "arabic in first name"             },
                { "Omar",  "خلف",    null,                    NAME_ENGLISH_ONLY_ERROR, "arabic in last name"              },
                { "Omar@!","Khalaf", NAME_ENGLISH_ONLY_ERROR, null,                    "special characters in first name" },
                { "Omar",  "Kha#$",  null,                    NAME_ENGLISH_ONLY_ERROR, "special characters in last name"  }
        };
    }

    // ---- Password data providers ----

    @DataProvider(name = "passwordValidation")
    public static Object[][] passwordValidation() {
        return new Object[][] {
                // character-type rule failures (all 8 chars, so only the char rule fails)
                { "avalid12",         false, "no uppercase"            },
                { "AVALID12",         false, "no lowercase"            },
                { "aSvalidd",         false, "no number"               },
                // length boundary cases (all satisfy char rules, so only length varies)
                { "aSvali1",          false, "below min - 7 chars"     },
                { "aSvalid1",         true,  "min boundary - 8 chars"  },
                { "aSvalid12345678",  true,  "max boundary - 15 chars" },
                { "aSvalid123456789", false, "above max - 16 chars"    },
                // fully valid
                { "aSValid1",         true,  "all rules met"           }
        };
    }
}