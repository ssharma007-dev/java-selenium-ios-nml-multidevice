package org.example;

import com.applitools.eyes.StdoutLogHandler;
import com.applitools.eyes.appium.Eyes;
import com.applitools.eyes.appium.Target;
import com.applitools.eyes.config.Configuration;
import com.applitools.eyes.visualgrid.model.IosMultiDeviceTarget;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.URL;
import java.time.Duration;

public class Main {

    public static void main(String[] args) throws Exception {

        String appPath = System.getenv("APP_PATH"); // .app or .ipa
        String apiKey = System.getenv("APPLITOOLS_API_KEY");

        if (appPath == null || apiKey == null) {
            throw new RuntimeException("Set APP_PATH and APPLITOOLS_API_KEY");
        }

        // ------------------ Appium ------------------
        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName("iPhone 14")
                .setPlatformVersion("20.0")
                .setAutomationName("XCUITest")
                .setApp(appPath)
                .setNewCommandTimeout(Duration.ofSeconds(300));

        Eyes.setMobileCapabilities(options);

        IOSDriver driver = new IOSDriver(
                new URL("http://127.0.0.1:4723"),
                options
        );

        // ------------------ Eyes ------------------
        Eyes eyes = new Eyes();
        eyes.setApiKey(apiKey);
        eyes.setLogHandler(new StdoutLogHandler(true));

        Configuration config = new Configuration();


        config.addMultiDeviceTarget(
                IosMultiDeviceTarget.iPhone_14_Pro(),
                IosMultiDeviceTarget.iPhone_14_Pro_Max(),
                IosMultiDeviceTarget.iPhone_13()
        );

        eyes.setConfiguration(config);

        try {
            eyes.open(driver, "iOS App", "IOS | Emulator | NML - Multi Device Visual Test");

            eyes.check("Main Page", Target.window().fully());
            System.out.println("Eyes Check Completed");
            eyes.close();
            System.out.println("Eyes Closed");
        } finally {
            eyes.abortIfNotClosed();
            driver.quit();
        }
    }
}