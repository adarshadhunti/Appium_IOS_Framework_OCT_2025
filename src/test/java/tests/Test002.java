package tests;

import com.aventstack.chaintest.plugins.ChainTestListener;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.HomePage;

/**
 * Test class for Food Truck Menu functionality - Ice Cream variant
 * Mirrors Test001 but selects "Ice Cream" from the menu
 */
@Listeners(ChainTestListener.class)
public class Test002 extends BaseTest {

    /**
     * Test case to verify the Food Truck Menu selection functionality for Ice Cream
     * Steps:
     * 1. Navigate to Food Truck Menu
     * 2. Select Ice Cream from the menu options
     */
    @Test(description = "Verify Food Truck Menu Selection - Ice Cream")
    public void testFoodTruckMenuSelectionIceCream() {
        ChainTestListener.log("Starting Food Truck Menu Selection Test - Ice Cream");
        HomePage homePage = new HomePage(driver, this);

        ChainTestListener.log("Step 1: Navigating to Food Truck Menu");
        homePage.navigateToFoodTruckMenu();

        ChainTestListener.log("Step 2: Selecting Ice Cream from Menu");
        homePage.selectFoodTruckMenu("Ice Cream");

        ChainTestListener.log("Test Completed Successfully");
    }
}

