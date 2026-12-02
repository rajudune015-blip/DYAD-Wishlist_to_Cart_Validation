package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

import utils.WaitUtils;

/** Common header, search and notification-bar behaviour shared by every page. */
public abstract class BasePage {

    private static final By LOGIN_LINK = By.cssSelector("div.header-links a.ico-login");
    private static final By LOGOUT_LINK = By.cssSelector("div.header-links a.ico-logout");
    private static final By ACCOUNT_LINK = By.cssSelector("div.header-links a.account");
    private static final By WISHLIST_LINK = By.cssSelector("div.header-links a.ico-wishlist");
    private static final By CART_LINK = By.cssSelector("div.header-links a.ico-cart");
    private static final By SEARCH_BOX = By.id("small-searchterms");
    private static final By SEARCH_BUTTON = By.cssSelector("div.search-box input.search-box-button");
    private static final By NOTIFICATION_CONTENT = By.cssSelector("#bar-notification .content");
    private static final By NOTIFICATION_CLOSE = By.cssSelector("#bar-notification .close");

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public SearchResultsPage searchFor(String keyword) {
        dismissNotification();
        log.info("Searching for '{}'", keyword);
        wait.type(SEARCH_BOX, keyword);
        wait.click(SEARCH_BUTTON);
        return new SearchResultsPage(driver);
    }

    public WishlistPage openWishlist() {
        dismissNotification();
        log.info("Opening wishlist");
        wait.click(WISHLIST_LINK);
        wait.waitForUrlContains("/wishlist");
        return new WishlistPage(driver);
    }

    public CartPage openCart() {
        dismissNotification();
        log.info("Opening shopping cart");
        wait.click(CART_LINK);
        wait.waitForUrlContains("/cart");
        return new CartPage(driver);
    }

    public void logout() {
        dismissNotification();
        log.info("Logging out");
        wait.click(LOGOUT_LINK);
    }

    public String getLoggedInAccountText() {
        return wait.getText(ACCOUNT_LINK);
    }

    public boolean isLoginLinkDisplayed() {
        return wait.isVisible(LOGIN_LINK);
    }

    public boolean isLogoutLinkAbsent() {
        return wait.waitForInvisibility(LOGOUT_LINK);
    }

    protected String getNotificationMessage() {
        return wait.getText(NOTIFICATION_CONTENT);
    }

    protected void dismissNotification() {
        if (!wait.isDisplayedNow(NOTIFICATION_CONTENT)) {
            return;
        }
        try {
            wait.click(NOTIFICATION_CLOSE);
            wait.waitForInvisibility(NOTIFICATION_CONTENT);
        } catch (TimeoutException | StaleElementReferenceException e) {
            log.debug("Notification bar closed on its own before it could be dismissed");
        }
    }
}
