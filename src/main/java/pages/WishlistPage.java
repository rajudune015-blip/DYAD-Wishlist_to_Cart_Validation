package pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class WishlistPage extends BasePage {

    private static final By PRODUCT_NAMES = By.cssSelector("table.cart tr.cart-item-row td.product > a");
    private static final By ADD_TO_CART_CHECKBOXES = By.cssSelector("table.cart tr.cart-item-row input[name='addtocart']");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("input[name='addtocartbutton']");

    public WishlistPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getProductNames() {
        return wait.getVisibleElements(PRODUCT_NAMES).stream()
                .map(element -> element.getText().trim())
                .toList();
    }

    /** Ticks the 'Add to cart' box of every wishlist row and moves the selection into the cart. */
    public CartPage moveAllItemsToCart() {
        List<WebElement> checkboxes = wait.waitForAllVisible(ADD_TO_CART_CHECKBOXES);
        log.info("Moving {} wishlist item(s) to the cart", checkboxes.size());
        for (WebElement checkbox : checkboxes) {
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        }
        wait.click(ADD_TO_CART_BUTTON);
        wait.waitForUrlContains("/cart");
        return new CartPage(driver);
    }
}
