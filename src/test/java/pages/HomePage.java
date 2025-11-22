package pages;

import com.aventstack.chaintest.plugins.ChainTestListener;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

import java.util.List;

public class HomePage extends BasePage {
    public HomePage(AppiumDriver driver, tests.BaseTest testInstance) {
        super(driver, testInstance);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }


    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeButton[`name == 'BackButton'`]")
    public WebElement foodTruckBtn;


    @iOSXCUITFindBy(xpath = "//XCUIElementTypeButton")
    public List<WebElement> foodTruckMenu;

    public void navigateToFoodTruckMenu() {
        ChainTestListener.log("Clicking Food Truck Button");
        takeScreenshot("FoodTruckButton_Click");
        foodTruckBtn.click();

    }

    public void selectFoodTruckMenu(String menuName) {
        boolean menuFound = false;
        ChainTestListener.log("Looking for menu item: " + menuName);

        for (WebElement menu : foodTruckMenu) {
            String menuText = menu.getText();
            ChainTestListener.log("Found menu item: " + menuText);

            if (menuText.equalsIgnoreCase(menuName)) {
                ChainTestListener.log("Clicking menu item: " + menuName);
                takeScreenshot("MenuSelection_" + menuName);
                menu.click();
                menuFound = true;
                break;
            }
        }

        if (!menuFound) {
            ChainTestListener.log("WARNING: Menu item '" + menuName + "' was not found!");
            Assert.assertTrue(menuFound);
        }
    }
}
