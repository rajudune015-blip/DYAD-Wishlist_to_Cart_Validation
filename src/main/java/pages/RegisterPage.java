package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By GENDER_MALE = By.id("gender-male");
    private static final By FIRST_NAME = By.id("FirstName");
    private static final By LAST_NAME = By.id("LastName");
    private static final By EMAIL = By.id("Email");
    private static final By PASSWORD = By.id("Password");
    private static final By CONFIRM_PASSWORD = By.id("ConfirmPassword");
    private static final By REGISTER_BUTTON = By.id("register-button");
    private static final By RESULT_MESSAGE = By.cssSelector("div.result");
    private static final By CONTINUE_BUTTON = By.cssSelector("input.register-continue-button");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void registerUser(String firstName, String lastName, String email, String password) {
        log.info("Registering user with email {}", email);
        wait.click(GENDER_MALE);
        wait.type(FIRST_NAME, firstName);
        wait.type(LAST_NAME, lastName);
        wait.type(EMAIL, email);
        wait.type(PASSWORD, password);
        wait.type(CONFIRM_PASSWORD, password);
        wait.click(REGISTER_BUTTON);
    }

    public String getRegistrationResultMessage() {
        return wait.getText(RESULT_MESSAGE);
    }

    public HomePage clickContinue() {
        wait.click(CONTINUE_BUTTON);
        return new HomePage(driver);
    }
}
