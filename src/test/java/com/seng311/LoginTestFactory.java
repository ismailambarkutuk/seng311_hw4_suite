package com.seng311;

import org.testng.annotations.Factory;

public class LoginTestFactory {

    @Factory
    public Object[] createInstances() {
        return new Object[]{
                new LoginTest(BrowserType.CHROME),
                new LoginTest(BrowserType.FIREFOX)
        };
    }
}
