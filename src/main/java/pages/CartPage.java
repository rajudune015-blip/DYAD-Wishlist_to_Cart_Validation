package pages;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import models.CartItem;
import utils.PriceParser;

public class CartPage extends BasePage {

    private static final By CART_ROWS = By.cssSelector("table.cart tr.cart-item-row");
    private static final By PRODUCT_NAME = By.cssSelector("td.product > a");
    private static final By UNIT_PRICE = By.cssSelector("span.product-unit-price");
    private static final By QUANTITY_INPUT = By.cssSelector("input.qty-input");
    private static final By LINE_TOTAL = By.cssSelector("span.product-subtotal");
    private static final By UPDATE_CART_BUTTON = By.cssSelector("input[name='updatecart']");
    private static final By SUB_TOTAL = By.xpath("//span[text()='Sub-Total:']/../following-sibling::td/span/span");
    private static final By COUPON_INPUT = By.cssSelector("input[name='discountcouponcode']");
    private static final By APPLY_COUPON_BUTTON = By.cssSelector("input[name='applydiscountcouponcode']");
    private static final By COUPON_MESSAGE = By.cssSelector("div.coupon-box div.message, div.discount-box div.message");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public List<CartItem> getCartItems() {
        List<CartItem> items = new ArrayList<>();
        for (WebElement row : wait.waitForAllVisible(CART_ROWS)) {
            items.add(new CartItem(
                    row.findElement(PRODUCT_NAME).getText().trim(),
                    PriceParser.parse(row.findElement(UNIT_PRICE).getText()),
                    Integer.parseInt(row.findElement(QUANTITY_INPUT).getDomProperty("value").trim()),
                    PriceParser.parse(row.findElement(LINE_TOTAL).getText())));
        }
        return items;
    }

    public void updateQuantity(int rowIndex, int quantity) {
        WebElement row = wait.waitForAllVisible(CART_ROWS).get(rowIndex);
        log.info("Setting quantity of row {} to {}", rowIndex, quantity);
        WebElement quantityInput = row.findElement(QUANTITY_INPUT);
        quantityInput.clear();
        quantityInput.sendKeys(String.valueOf(quantity));
        wait.click(UPDATE_CART_BUTTON);
        wait.waitForStaleness(row);
        wait.waitForAllVisible(CART_ROWS);
    }

    public BigDecimal getDisplayedSubTotal() {
        return PriceParser.parse(wait.getText(SUB_TOTAL));
    }

    public void applyCoupon(String couponCode) {
        log.info("Applying coupon '{}'", couponCode);
        WebElement couponInput = wait.waitForVisible(COUPON_INPUT);
        couponInput.clear();
        couponInput.sendKeys(couponCode);
        wait.click(APPLY_COUPON_BUTTON);
        wait.waitForStaleness(couponInput);
    }

    public String getCouponMessage() {
        return wait.getText(COUPON_MESSAGE);
    }
}
