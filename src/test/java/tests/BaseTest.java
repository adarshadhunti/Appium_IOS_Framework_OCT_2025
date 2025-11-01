package tests;

import com.aventstack.chaintest.plugins.ChainTestListener;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
@Listeners(ChainTestListener.class)
public class BaseTest {
    protected  IOSDriver driver;

    @BeforeClass
    public void setup() throws MalformedURLException {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setCapability("platformName", "iOS");
        capabilities.setCapability("appium:platformVersion", "17.0");
        capabilities.setCapability("appium:udid", "083C5B56-8B8E-47BF-AC93-ADBD52A226AA");
        capabilities.setCapability("appium:deviceName", "iPhone 15");
        capabilities.setCapability("appium:automationName", "XCUITest");
        capabilities.setCapability("appium:bundleId", "com.example.apple-samplecode.Food-Truck");
        capabilities.setCapability("appium:newCommandTimeout", 50000);
//        capabilities.setCapability("appium:showXcodeLog", true);

        driver = new IOSDriver(new URL("http://127.0.0.1:4723"), capabilities);
    }

    @AfterMethod
    public void addScreenshOt(org.testng.ITestResult result){
        if (result.getStatus() == ITestResult.FAILURE && driver instanceof TakesScreenshot) {
            TakesScreenshot ts = driver;
            File screenshot = ts.getScreenshotAs(OutputType.FILE);

            String screenshotPath = System.getProperty("user.dir") + "/target/chaintest/screenshots/" + result.getName() + "_" + System.currentTimeMillis() + ".png";
            File destination = new File(screenshotPath);
            screenshot.renameTo(destination);
            destination.getParentFile().mkdirs();
            ChainTestListener.log("Screenshot on failure: <a href='screenshots/" + destination.getName() + "' target='_blank'>View Screenshot</a>");
        } else {
            TakesScreenshot ts = driver;
            File screenshot = ts.getScreenshotAs(OutputType.FILE);

            String screenshotPath = System.getProperty("user.dir") + "/target/chaintest/screenshots/" + result.getName() + "_" + System.currentTimeMillis() + ".png";
            File destination = new File(screenshotPath);
            screenshot.renameTo(destination);
            destination.getParentFile().mkdirs();
            ChainTestListener.log("Screenshot on failure: <a href='screenshots/" + destination.getName() + "' target='_blank'>View Screenshot</a>");


        }
        }
    }

