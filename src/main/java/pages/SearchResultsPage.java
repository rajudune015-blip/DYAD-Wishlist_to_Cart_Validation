package pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import utils.PriceParser;

public class SearchResultsPage extends BasePage {

    private static final By PRODUCT_ITEMS = By.cssSelector("div.search-results div.product-item");
    private static final By PRODUCT_TITLE_LINK = By.cssSelector("h2.product-title a");
    private static final By ACTUAL_PRICE = By.cssSelector("div.prices span.actual-price");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public int getResultCount() {
        return wait.getVisibleElements(PRODUCT_ITEMS).size();
    }

    public List<String> getProductTitles() {
        return wait.getVisibleElements(PRODUCT_ITEMS).stream()
                .map(item -> item.findElement(PRODUCT_TITLE_LINK).getText().trim())
                .toList();
    }

    public BigDecimal getProductPrice(int index) {
        WebElement item = wait.waitForAllVisible(PRODUCT_ITEMS).get(index);
        return PriceParser.parse(item.findElement(ACTUAL_PRICE).getText());
    }

    public ProductDetailsPage openProduct(int index) {
        WebElement item = wait.waitForAllVisible(PRODUCT_ITEMS).get(index);
        WebElement titleLink = item.findElement(PRODUCT_TITLE_LINK);
        log.info("Opening product '{}'", titleLink.getText().trim());
        titleLink.click();
        return new ProductDetailsPage(driver);
    }
}
