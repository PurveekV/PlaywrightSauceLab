package com.saucedemo.pages;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;

public final class InventoryPage {
    private final Locator titleHeader;
    private final Locator inventoryItems;
    private final Locator addAllToCartButton;
    private final Locator cartIcon;

    public InventoryPage(Page page) {
        this.titleHeader = page.locator(".title");
        this.inventoryItems = page.locator(".inventory_item");
        this.addAllToCartButton = page.locator("[data-test^='add-to-cart']");
        this.cartIcon = page.locator("[data-test= 'shopping_cart_link']");
    }

    public boolean isLoaded() {
        titleHeader.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE));
        return "Products".equals(titleHeader.innerText());
    }

    public int productCount() {

        return inventoryItems.count();
    }

    public void addAllToCart(){
        int count = addAllToCartButton.count();
        for (int i = 0; i < count; i++) {
            addAllToCartButton.first().click();
        }
    }
    public void clickCartIcon(){
        cartIcon.click();
    }
}
