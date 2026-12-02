package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final By REGISTER_LINK = By.cssSelector("div.header-links a.ico-register");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage goToRegisterPage() {
        log.info("Navigating to the registration page");
        wait.click(REGISTER_LINK);
        return new RegisterPage(driver);
    }
}
