package pages;

import com.aventstack.chaintest.plugins.ChainTestListener;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

public class HomePage extends BasePage{
    public HomePage(IOSDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }


    @iOSXCUITFindBy(iOSClassChain = "**/XCUIElementTypeButton[`name == 'Food Truck'`]")
    public WebElement foodTruckBtn;

    @iOSXCUITFindBy(xpath = "//XCUIElementTypeButton")
    public List<WebElement> foodTruckMenu;


    public void navigateToFoodTruckMenu() {
        foodTruckBtn.click();
    }

    public void selectFoodTruckMenu(String menuName) {
        for (WebElement menu : foodTruckMenu) {
            System.out.println(menu.getText());
            ChainTestListener.log("Menu Item: " + menu.getText());
            if(menu.getText().equalsIgnoreCase(menuName)){
                menu.click();
                break;
            }
        }
    }


}
