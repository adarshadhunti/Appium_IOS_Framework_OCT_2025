package tests;

import com.aventstack.chaintest.plugins.ChainTestListener;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.Properties;

@Listeners(ChainTestListener.class)
public class BaseTest {
    protected IOSDriver driver;
    public AppiumDriverLocalService service;
    private static final String EXCEL_FILE = System.getProperty("user.dir") + "/src/test/resources/TestResults.xlsx";
    private static final String[] HEADERS = {"Test Case Name", "Start Time", "End Time", "Execution Time (s)", "Result", "Video Path", "Screenshot Paths"};
    private String currentVideoPath; // Add this field to store the video path
    protected StringBuilder screenshotPaths = new StringBuilder(); // Add this field to store screenshot paths

    private long startTimeMillis;
    private long endTimeMillis;

    // Bundle id constant used by setup and teardown
    private static final String BUNDLE_ID = "com.example.apple-samplecode.Food-TruckX8H8P28F4V";

    @BeforeClass
    public void setup() throws MalformedURLException {
        DesiredCapabilities capabilities = new DesiredCapabilities();

        capabilities.setCapability("platformName", "iOS");
        capabilities.setCapability("appium:platformVersion", "26.0.1");
        capabilities.setCapability("appium:udid", "00008130-000460A026BA001C");
        capabilities.setCapability("appium:deviceName", "Adarsh's iPhone");
        capabilities.setCapability("appium:automationName", "XCUITest");
        capabilities.setCapability("appium:bundleId", BUNDLE_ID);
        capabilities.setCapability("appium:newCommandTimeout", 50000);
//        capabilities.setCapability("appium:showXcodeLog", true);

        driver = new IOSDriver(new URL("http://127.0.0.1:4723"), capabilities);


    }
    @BeforeSuite
    public void AppiumSetup()
    {
        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withAppiumJS(new File("/usr/local/bin/appium"))  // Path to appium
                .usingDriverExecutable(new File("/usr/local/bin/node"))  // Path to node
                .usingPort(4723)
                .withIPAddress("127.0.0.1")
                .withTimeout(Duration.ofSeconds(300))
                .withArgument(GeneralServerFlag.LOG_LEVEL, "info")
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                // .withArgument(() -> "--allow-cors")
                .withArgument(() -> "--use-plugins", "images")
                .withArgument(GeneralServerFlag.BASEPATH, "/");  // For Appium 2.x use "/"

        service = AppiumDriverLocalService.buildService(builder);
        service.start();
        System.out.println("SERVER STARTED");
    }


    @BeforeMethod
    public void startRecording() {
        startTimeMillis = System.currentTimeMillis();
        screenshotPaths = new StringBuilder(); // Reset screenshot paths for new test
        try {
            if (driver != null) {
                driver.startRecordingScreen();
                ChainTestListener.log("Started screen recording");
            }
        } catch (Exception e) {
            ChainTestListener.log("Failed to start screen recording: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @AfterMethod
    public void addScreenshotAndVideo(ITestResult result) {
        endTimeMillis = System.currentTimeMillis();
        // Stop and save video recording
        try {
            if (driver != null) {
                String base64Video = driver.stopRecordingScreen();
                if (base64Video != null && !base64Video.isEmpty()) {
                    // Create videos directory if it doesn't exist
                    File videoDir = new File(System.getProperty("user.dir") + File.separator +"target/chaintest/videos");
                    if (!videoDir.exists()) {
                        if (!videoDir.mkdirs()) {
                            throw new IOException("Failed to create video directory");
                        }
                    }

                    // Generate video file path
                    String timestamp = String.valueOf(System.currentTimeMillis());
                    String videoFileName = result.getName() + "_" + timestamp + ".mp4";
                    File videoFile = new File(videoDir, videoFileName);
                    currentVideoPath = "videos/" + videoFileName; // Store the video path

                    try {
                        // Decode and save video
                        byte[] decodedVideo = Base64.getDecoder().decode(base64Video);
                        Files.write(videoFile.toPath(), decodedVideo);

                        if (videoFile.exists() && videoFile.length() > 0) {
                            ChainTestListener.log("Test Recording: <a href='" + currentVideoPath + "' target='_blank'>View Video</a>");
                        } else {
                            throw new IOException("Video file was not created properly");
                        }
                    } catch (IllegalArgumentException e) {
                        ChainTestListener.log("Failed to decode video content: " + e.getMessage());
                        throw e;
                    } catch (IOException e) {
                        ChainTestListener.log("Failed to write video file: " + e.getMessage());
                        throw e;
                    }
                } else {
                    ChainTestListener.log("No video content was recorded");
                    currentVideoPath = "No video recorded";
                }
            }
        } catch (Exception e) {
            ChainTestListener.log("Failed to save video recording: " + e.getMessage());
            currentVideoPath = "Video recording failed";
            e.printStackTrace();
        }

        // Take and save screenshot
        try {
            if (driver instanceof TakesScreenshot) {
                File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                String screenshotName = result.getName() + "_" + System.currentTimeMillis() + ".png";
                String screenshotPath = "screenshots/" + screenshotName;
                File destination = new File(System.getProperty("user.dir") + "/target/chaintest/" + screenshotPath);
                destination.getParentFile().mkdirs();
                screenshot.renameTo(destination);

                if (!screenshotPaths.isEmpty()) {
                    screenshotPaths.append("; ");
                }
                screenshotPaths.append(screenshotPath);

                ChainTestListener.log("Screenshot: <a href='" + screenshotPath + "' target='_blank'>View Screenshot</a>");
            }
        } catch (Exception e) {
            ChainTestListener.log("Failed to capture screenshot: " + e.getMessage());
        }

        // Write test results to Excel
        writeTestResultToExcel(result);

        // Close the app on the device after each test
        try {
            if (driver != null) {
                driver.terminateApp(BUNDLE_ID);
                ChainTestListener.log("Closed app after test: " + BUNDLE_ID);
            }
        } catch (Exception e) {
            ChainTestListener.log("Failed to close app after test: " + e.getMessage());
        }
    }

    /**
     * Writes test execution results to Excel file
     * @param result The TestNG test result object
     */
    private void writeTestResultToExcel(ITestResult result) {
        try {
            File excelFile = new File(EXCEL_FILE);
            Workbook workbook;
            Sheet sheet;

            // Create new workbook if file doesn't exist
            if (!excelFile.exists()) {
                workbook = new XSSFWorkbook();
                sheet = workbook.createSheet("Test Results");

                // Create header row
                Row headerRow = sheet.createRow(0);
                CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);

                for (int i = 0; i < HEADERS.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(HEADERS[i]);
                    cell.setCellStyle(headerStyle);
                    sheet.autoSizeColumn(i);
                }
            } else {
                FileInputStream fis = new FileInputStream(excelFile);
                workbook = WorkbookFactory.create(fis);
                sheet = workbook.getSheet("Test Results");
                fis.close();
            }

            // Get the last row number to append new data
            int lastRowNum = sheet.getLastRowNum();
            Row newRow = sheet.createRow(lastRowNum + 1);

            // Test case name
            newRow.createCell(0).setCellValue(result.getName());

            // Start time
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            newRow.createCell(1).setCellValue(sdf.format(new Date(startTimeMillis)));

            // End time
            newRow.createCell(2).setCellValue(sdf.format(new Date(endTimeMillis)));

            // Execution time (seconds)
            double execTimeSec = (endTimeMillis - startTimeMillis) / 1000.0;
            newRow.createCell(3).setCellValue(execTimeSec);

            // Test result
            String testResult;
            switch (result.getStatus()) {
                case ITestResult.SUCCESS:
                    testResult = "PASS";
                    break;
                case ITestResult.FAILURE:
                    testResult = "FAIL";
                    break;
                case ITestResult.SKIP:
                    testResult = "SKIP";
                    break;
                default:
                    testResult = "UNKNOWN";
            }
            newRow.createCell(4).setCellValue(testResult);

            // Video path
            newRow.createCell(5).setCellValue(currentVideoPath != null ? currentVideoPath : "No video recorded");

            // Screenshot paths
            newRow.createCell(6).setCellValue(screenshotPaths.toString());

            // Auto-size columns
            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write the workbook to file
            try (FileOutputStream fos = new FileOutputStream(excelFile)) {
                workbook.write(fos);
                ChainTestListener.log("Test result written to Excel: " + EXCEL_FILE);
            }

            workbook.close();
        } catch (Exception e) {
            ChainTestListener.log("Failed to write test result to Excel: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sets up email credentials for the test report
     * @param username Email username (Gmail address)
     * @param password App-specific password from Gmail
     */
    public static void setEmailCredentials(String username, String password) {
        System.setProperty("test.email.username", username);
        System.setProperty("test.email.password", password);
    }

    public static void appendScreenshotPath(BaseTest testInstance, String screenshotPath) {
        if (testInstance != null) {
            if (testInstance.screenshotPaths.length() > 0) {
                testInstance.screenshotPaths.append("; ");
            }
            testInstance.screenshotPaths.append(screenshotPath);
        }
    }

    // Teardown: terminate app on device, quit driver and stop Appium service after entire suite
    @AfterSuite(alwaysRun = true)
    public void tearDownSuite() {
        try {
            if (driver != null) {
                try {
                    driver.terminateApp(BUNDLE_ID);
                    ChainTestListener.log("Terminated app on device: " + BUNDLE_ID);
                } catch (Exception e) {
                    ChainTestListener.log("Failed to terminate app: " + e.getMessage());
                }

                try {
                    driver.quit();
                    ChainTestListener.log("Driver quit successfully");
                } catch (Exception e) {
                    ChainTestListener.log("Failed to quit driver: " + e.getMessage());
                }
            }

            if (service != null && service.isRunning()) {
                try {
                    service.stop();
                    ChainTestListener.log("Appium service stopped");
                } catch (Exception e) {
                    ChainTestListener.log("Failed to stop Appium service: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            ChainTestListener.log("Error during suite teardown: " + e.getMessage());
        }
    }
}
