package tests;

import com.aventstack.chaintest.plugins.ChainTestListener;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.HomePage;

/**
 * Test class for Food Truck Menu functionality
 * This class contains test cases related to the Food Truck Menu navigation and selection
 */
@Listeners(ChainTestListener.class)
public class Test001 extends BaseTest {

    /**
     * Test case to verify the Food Truck Menu selection functionality
     * Steps:
     * 1. Navigate to Food Truck Menu
     * 2. Select Donuts from the menu options
     */
    @Test(description = "Verify Food Truck Menu Selection")
    public void testFoodTruckMenuSelection() {
        // Test initialization
        ChainTestListener.log("Starting Food Truck Menu Selection Test");
        HomePage homePage = new HomePage(driver, this);

        // Step 1: Navigate to Food Truck Menu
        ChainTestListener.log("Step 1: Navigating to Food Truck Menu");
                homePage.navigateToFoodTruckMenu();

        // Step 2: Select menu item
        ChainTestListener.log("Step 2: Selecting Donuts from Menu");
        homePage.selectFoodTruckMenu("Donuts");

        // Test completion
        ChainTestListener.log("Test Completed Successfully");
    }
}
