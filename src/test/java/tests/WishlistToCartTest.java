package tests;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import models.CartItem;
import pages.CartPage;
import pages.HomePage;
import pages.ProductDetailsPage;
import pages.RegisterPage;
import pages.SearchResultsPage;
import pages.WishlistPage;
import utils.ConfigReader;
import utils.DataGenerator;
import utils.TestLogger;

public class WishlistToCartTest extends BaseTest {

    @Test(description = "Register, wishlist two books, move them to the cart, validate subtotal and invalid coupon, logout")
    public void shouldMoveWishlistBooksToCartAndRejectInvalidCoupon() {
        WebDriver driver = getDriver();
        String keyword = ConfigReader.get("search.keyword");
        int wishlistSize = ConfigReader.getInt("wishlist.items.count");
        int updatedQuantity = ConfigReader.getInt("cart.updated.quantity");

        // Step 1: Registration
        TestLogger.step("Step 1: Register a new user with a unique email");
        String email = DataGenerator.uniqueEmail();
        HomePage homePage = new HomePage(driver);
        RegisterPage registerPage = homePage.goToRegisterPage();
        registerPage.registerUser(
                ConfigReader.get("user.first.name"),
                ConfigReader.get("user.last.name"),
                email,
                ConfigReader.get("user.password"));

        Assert.assertEquals(registerPage.getRegistrationResultMessage(),
                ConfigReader.get("registration.success.message"),
                "[Validation 1] Registration confirmation message mismatch");
        homePage = registerPage.clickContinue();
        Assert.assertEquals(homePage.getLoggedInAccountText().toLowerCase(), email.toLowerCase(),
                "[Validation 1] Header should show the newly registered account");

        // Step 2: Search
        TestLogger.step("Step 2: Search for products containing '" + keyword + "'");
        SearchResultsPage resultsPage = homePage.searchFor(keyword);
        Assert.assertTrue(resultsPage.getResultCount() >= wishlistSize,
                "Search for '" + keyword + "' returned fewer than " + wishlistSize + " products: "
                        + resultsPage.getProductTitles());

        // Step 3: Wishlist
        TestLogger.step("Step 3: Add " + wishlistSize + " books to the wishlist");
        Map<String, BigDecimal> listedPrices = new LinkedHashMap<>();
        ProductDetailsPage productPage = null;
        for (int index = 0; index < wishlistSize; index++) {
            BigDecimal listedPrice = resultsPage.getProductPrice(index);
            productPage = resultsPage.openProduct(index);
            String productName = productPage.getProductName();

            String confirmation = productPage.addToWishlist();
            Assert.assertTrue(
                    confirmation.toLowerCase().contains(ConfigReader.get("wishlist.added.message.fragment").toLowerCase()),
                    "Unexpected wishlist confirmation for '" + productName + "': " + confirmation);
            listedPrices.put(productName, listedPrice);

            if (index < wishlistSize - 1) {
                resultsPage = productPage.searchFor(keyword);
            }
        }

        WishlistPage wishlistPage = productPage.openWishlist();
        List<String> wishlistNames = wishlistPage.getProductNames();
        Assert.assertEquals(wishlistNames.size(), wishlistSize,
                "[Validation 2] Wishlist should contain " + wishlistSize + " products");
        Assert.assertEquals(wishlistNames.stream().sorted().toList(),
                listedPrices.keySet().stream().sorted().toList(),
                "[Validation 2] Wishlist products differ from the ones that were added");

        // Step 4: Move to cart
        TestLogger.step("Step 4: Move all wishlist products to the shopping cart");
        CartPage cartPage = wishlistPage.moveAllItemsToCart();
        List<CartItem> cartItems = cartPage.getCartItems();
        Assert.assertEquals(cartItems.size(), wishlistSize,
                "[Validation 3] Cart should contain " + wishlistSize + " line items");
        Assert.assertEquals(cartItems.stream().map(CartItem::name).sorted().toList(),
                listedPrices.keySet().stream().sorted().toList(),
                "[Validation 3] Cart products differ from the wishlist products");
        for (CartItem item : cartItems) {
            Assert.assertEquals(item.unitPrice(), listedPrices.get(item.name()),
                    "[Validation 3] Cart unit price differs from listed price for '" + item.name() + "'");
        }

        // Step 5: Update quantity of one product
        TestLogger.step("Step 5: Update quantity of the first product to " + updatedQuantity);
        String updatedProductName = cartItems.get(0).name();
        cartPage.updateQuantity(0, updatedQuantity);

        // Step 6: Subtotal
        TestLogger.step("Step 6: Verify the cart subtotal");
        List<CartItem> updatedItems = cartPage.getCartItems();
        BigDecimal expectedSubTotal = BigDecimal.ZERO;
        for (CartItem item : updatedItems) {
            int expectedQuantity = item.name().equals(updatedProductName) ? updatedQuantity : 1;
            Assert.assertEquals(item.quantity(), expectedQuantity,
                    "[Validation 4] Unexpected quantity for '" + item.name() + "'");

            BigDecimal expectedLineTotal = item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
            Assert.assertEquals(item.lineTotal(), expectedLineTotal,
                    "[Validation 4] Line total mismatch for '" + item.name() + "'");
            expectedSubTotal = expectedSubTotal.add(expectedLineTotal);
        }
        Assert.assertEquals(cartPage.getDisplayedSubTotal(), expectedSubTotal,
                "[Validation 4] Cart subtotal does not match sum of (unit price x quantity)");

        // Step 7: Invalid coupon
        TestLogger.step("Step 7: Apply an invalid coupon and verify the error message");
        cartPage.applyCoupon(ConfigReader.get("coupon.invalid.code"));
        String couponMessage = cartPage.getCouponMessage();
        Assert.assertTrue(
                couponMessage.toLowerCase().contains(ConfigReader.get("coupon.invalid.message.fragment").toLowerCase()),
                "[Validation 5] Unexpected coupon message: " + couponMessage);
        Assert.assertEquals(cartPage.getDisplayedSubTotal(), expectedSubTotal,
                "[Validation 5] Subtotal must not change after an invalid coupon");

        // Step 8: Logout
        TestLogger.step("Step 8: Logout");
        cartPage.logout();
        Assert.assertTrue(cartPage.isLoginLinkDisplayed(),
                "[Validation 6] 'Log in' link should be visible after logout");
        Assert.assertTrue(cartPage.isLogoutLinkAbsent(),
                "[Validation 6] 'Log out' link should no longer be present");
    }
}
