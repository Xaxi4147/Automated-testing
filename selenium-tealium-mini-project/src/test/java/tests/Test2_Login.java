package tests;

import base.BaseTest;
import pages.HomePage;
import pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class Test2_Login extends BaseTest {

    @Test
    public void loginTest() {

        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = new LoginPage(driver);

        // 1. Open Login page
        homePage.openLoginPage();

        // 2. Login with credentials from Test 1
        loginPage.login(
                "erdi@test.com",      // use same email you registered
                "Test@12345"
        );

        // 3. Verify username displayed
        String welcomeMessage = homePage.getLoggedInUsername();
        Assert.assertTrue(
                welcomeMessage.contains("Erdi"),
                "Username not displayed after login"
        );

        // 4. Logout
        homePage.logout();
    }
}
