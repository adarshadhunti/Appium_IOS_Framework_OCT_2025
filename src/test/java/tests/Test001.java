package tests;

import com.aventstack.chaintest.plugins.ChainTestListener;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.HomePage;


@Listeners(ChainTestListener.class)
public class Test001 extends BaseTest{

    @Test(description = "Verify Food Truck Menu Selection")
    public void testFoodTruckMenuSelection() {
        // Test implementation will go here

        HomePage hp = new HomePage(driver);
        hp.navigateToFoodTruckMenu();
        hp.selectFoodTruckMenu("Donuts3");
    }
}
