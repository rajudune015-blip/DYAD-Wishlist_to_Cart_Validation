package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailsPage extends BasePage {

    private static final By PRODUCT_NAME = By.cssSelector("div.product-name h1");
    private static final By ADD_TO_WISHLIST_BUTTON = By.cssSelector("input.add-to-wishlist-button");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public String getProductName() {
        return wait.getText(PRODUCT_NAME);
    }

    /** Adds the product to the wishlist and returns the confirmation text shown by the site. */
    public String addToWishlist() {
        log.info("Adding '{}' to the wishlist", getProductName());
        wait.click(ADD_TO_WISHLIST_BUTTON);
        String message = getNotificationMessage();
        dismissNotification();
        return message;
    }
}

