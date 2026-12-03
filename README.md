 Demo Web Shop – Wishlist to Cart Validation (Scenario 5)

UI test automation for https://demowebshop.tricentis.com/ covering registration, search,
wishlist, wishlist-to-cart migration, quantity update, subtotal validation, invalid coupon
handling and logout.

## Tech stack
Java 17 · Maven · Selenium WebDriver 4 (Selenium Manager) · TestNG · ExtentReports 5 · Log4j2

## Prerequisites
- JDK 17+ (`java -version`)
- Maven 3.8+ (`mvn -version`)
- Chrome, Firefox or Edge installed
- Internet access (Selenium Manager downloads the matching driver on first run)

## Run
```bash
mvn clean test
```

Override configuration from the command line (any key in `config.properties` works):
```bash
mvn clean test -Dbrowser=firefox
mvn clean test -Dheadless=true
mvn clean test -Dcoupon.invalid.code=BADCODE99
```

## Configuration
All settings live in `src/test/resources/config.properties`: URL, browser, headless mode,
timeouts, dummy user data, scenario data and expected message fragments.

## Reports and logs
| Output | Location |
|---|---|
| Extent HTML report (with failure screenshots embedded) | `target/reports/ExtentReport.html` |
| Failure screenshots (PNG) | `target/screenshots/` |
| Execution log | `target/logs/automation.log` |

## Project structure
```
src/main/java/base        BaseTest – ThreadLocal WebDriver, browser setup/teardown
src/main/java/pages       Page Objects – private By locators, action methods, no assertions
src/main/java/utils       ConfigReader, WaitUtils, ScreenshotUtils, PriceParser, DataGenerator, Extent helpers
src/main/java/listeners   TestListener – Extent reporting + screenshot on failure
src/main/java/models      CartItem record
src/test/java/tests       Test class – all assertions live here
src/test/resources        config.properties, log4j2.xml
```

## Design notes
- **POM:** page classes only expose actions and return data; every assertion is in `tests`.
- **Synchronisation:** only explicit waits through `WaitUtils`; no `Thread.sleep()`.
  After postbacks (quantity update, coupon) the code waits for the old element to go stale.
- **Dynamic data:** the user email is generated per run; product names and prices are read
  from the UI; the expected subtotal is calculated as the sum of (unit price × quantity)
  and compared with the displayed value using `BigDecimal`.
- **Parallel safety:** the driver is held in a `ThreadLocal`, and the Extent test node is too.

## Assumptions
- "Any 2 books": the first two results of the keyword search are used (`wishlist.items.count`).
  The test fails with a clear message if the search returns fewer results.
- The wishlist button exists only on the product details page, so each product is opened from
  the results list.
- The expected coupon error is matched case-insensitively by a fragment
  (`coupon.invalid.message.fragment`) so minor wording changes don't break the test.
- The quantity change is applied to the first cart line; the other line stays at 1.
- Only dummy data is used; no real credentials or card numbers are committed.
````

## Suggested commit history

Your assignment grades git hygiene, so don't commit all at once. Something like:

1. `Initialize Maven project with pom.xml and .gitignore`
2. `Add config.properties, ConfigReader and log4j2 setup`
3. `Add WaitUtils and BaseTest with ThreadLocal driver`
4. `Add Extent reporting, TestListener and failure screenshots`
5. `Add POM classes for registration and search`
6. `Add wishlist and product details pages`
7. `Add cart page with quantity, subtotal and coupon actions`
8. `Implement end-to-end wishlist-to-cart test with all validations`
9. `Add testng.xml and README`

Before the review, make sure you can explain three things:
- why `BaseTest` is in `src/main`
- why quantity updates wait for staleness rather than a fixed delay
- why `BigDecimal` is used for money
