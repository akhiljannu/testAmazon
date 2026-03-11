package tests;

import com.microsoft.playwright.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class AmazonHPPrinterTest {
    Playwright playwright;
    Browser browser;
    BrowserContext context;
    Page page;

    @BeforeMethod
    public void setup() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false).setSlowMo(500));
        context = browser.newContext();
        page = context.newPage();
    }

    @Test
    public void testHPSmartTankPurchase() {
        try {
            // Go to Amazon.in
            page.navigate("https://www.amazon.in");
            System.out.println("✓ Navigated to Amazon.in");

            // Search for "HP smart tank"
            page.waitForSelector("#twotabsearchtextbox", new Page.WaitForSelectorOptions().setTimeout(10000));
            page.fill("#twotabsearchtextbox", "HP smart tank");
            page.click("#nav-search-submit-button");
            System.out.println("✓ Searched for HP smart tank");

            // Verify if the search produces results
            page.waitForSelector("div[data-component-type='s-search-result']", new Page.WaitForSelectorOptions().setTimeout(15000));
            int resultCount = page.locator("div[data-component-type='s-search-result']").count();
            Assert.assertTrue(resultCount > 0, "No search results found");
            System.out.println("✓ Search results verified: " + resultCount + " items found");

            // Select the printer with name "Smart Tank 589"
            // Handle potential new tab opening
            Page productPage = page;
            Locator productLink = page.locator("a:has(span:text-is('HP Smart Tank 589'))").first();
            if (productLink.count() == 0) {
                productLink = page.locator("a:has-text('Smart Tank 589')").first();
            }
            if (productLink.count() == 0) {
                productLink = page.locator("h2 a").filter(new Locator.FilterOptions().setHasText("589")).first();
            }
            
            final Locator finalProductLink = productLink;
            
            // Check if link opens in new tab
            String target = finalProductLink.getAttribute("target");
            if ("_blank".equals(target)) {
                Page newPage = context.waitForPage(() -> {
                    finalProductLink.click();
                });
                productPage = newPage;
            } else {
                finalProductLink.click();
            }
            System.out.println("✓ Clicked on Smart Tank 589");

            // Verify if Product page opens
            productPage.waitForSelector("span#productTitle", new Page.WaitForSelectorOptions().setTimeout(15000));
            String productTitle = productPage.locator("span#productTitle").textContent().trim();
            Assert.assertTrue(productTitle.contains("589"), "Product page did not open correctly");
            System.out.println("✓ Product page verified: " + productTitle);

            // Select Quantity as 2
            productPage.waitForTimeout(1000);
            boolean quantitySet = false;
            
            if (productPage.locator("#quantity").count() > 0) {
                productPage.selectOption("#quantity", "2");
                productPage.waitForTimeout(1000);
                String selectedQty = productPage.locator("#quantity").inputValue();
                System.out.println("✓ Selected quantity as " + selectedQty + " using dropdown");
                quantitySet = selectedQty.equals("2");
            }
            
            if (!quantitySet) {
                System.out.println("⚠ Quantity not set to 2 on product page, will set in cart");
            }

            // Click "Add to cart"
            productPage.locator("#add-to-cart-button").click();
            System.out.println("✓ Clicked Add to cart");

            // Verify if Cart Subtotal appears and verify the price
            productPage.waitForSelector("#sw-subtotal", new Page.WaitForSelectorOptions().setTimeout(15000));
            String subtotalText = productPage.locator("#sw-subtotal").textContent();
            Assert.assertNotNull(subtotalText, "Cart subtotal not found");
            System.out.println("✓ Cart Subtotal: " + subtotalText);

            // Click "Go to Cart"
            productPage.locator("a[href*='/cart']").first().click();
            System.out.println("✓ Clicked Go to Cart");

            // Verify if Shopping Cart opens
            productPage.waitForSelector("h1", new Page.WaitForSelectorOptions().setTimeout(10000));
            String cartHeader = productPage.locator("h1").first().textContent();
            Assert.assertTrue(cartHeader.contains("Shopping Cart") || cartHeader.contains("Cart"), "Shopping Cart page did not open");
            System.out.println("✓ Shopping Cart page verified");
            
            // Wait for cart items to load
            productPage.waitForTimeout(2000);

            // Change quantity to 2 in the cart if it's not already 2
            productPage.waitForTimeout(2000);
            
            // Always set quantity to 2 in cart to ensure it's correct
            if (productPage.locator("select[name='quantity']").count() > 0) {
                productPage.selectOption("select[name='quantity']", "2");
                productPage.waitForTimeout(2000);
                String currentQty = productPage.locator("select[name='quantity']").first().inputValue();
                System.out.println("✓ Set quantity to 2 in cart (current: " + currentQty + ")");
            } else if (productPage.locator("#quantity").count() > 0) {
                productPage.selectOption("#quantity", "2");
                productPage.waitForTimeout(2000);
                String currentQty = productPage.locator("#quantity").first().inputValue();
                System.out.println("✓ Set quantity to 2 in cart (current: " + currentQty + ")");
            } else {
                System.out.println("⚠ Could not find quantity selector in cart");
            }

            // Verify the items in the cart including the item name and the quantity
            productPage.waitForSelector("span.a-truncate-full, span.a-truncate-cut", new Page.WaitForSelectorOptions().setTimeout(10000));
            Locator itemNameLocator = productPage.locator("span.a-truncate-full").first();
            if (itemNameLocator.count() == 0) {
                itemNameLocator = productPage.locator("span.a-truncate-cut").first();
            }
            String cartItemName = itemNameLocator.textContent();
            Assert.assertTrue(cartItemName.contains("589") || cartItemName.contains("Smart Tank"), "Cart item name verification failed");
            System.out.println("✓ Cart item name: " + cartItemName);

            // Verify quantity - try multiple selectors
            productPage.waitForTimeout(2000);
            String quantity = "";
            
            System.out.println("\n=== Verifying Quantity ===");
            
            // Try the actual selector from inspection
            if (productPage.locator("span[data-a-selector='inner-value']").count() > 0) {
                quantity = productPage.locator("span[data-a-selector='inner-value']").first().textContent().trim();
                System.out.println("Found quantity using span[data-a-selector='inner-value']: '" + quantity + "'");
            }
            
            System.out.println("✓ Cart quantity found: '" + quantity + "'");
            Assert.assertTrue(!quantity.isEmpty(), "Quantity not found in cart");
            Assert.assertTrue(quantity.equals("2") || quantity.contains("2"), "Quantity verification failed. Expected: 2, Found: '" + quantity + "'");
            System.out.println("✓ Cart quantity verified: " + quantity);

            System.out.println("\n=== ✓ Test Completed Successfully ===");
        } catch (Exception e) {
            System.err.println("\n=== ✗ Test Failed ===");
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
    }

    @AfterMethod
    public void teardown() {
        if (page != null) page.close();
        if (context != null) context.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
