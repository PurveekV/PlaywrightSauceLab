package com.saucedemo.pages;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.WaitForSelectorState;
import lombok.Getter;

public final class CartPage {
    private final Locator firstName;
    private final Locator lastName;
    private final Locator postcode;
    private final Locator titleHeader;
    private final Locator cartItems;
    private final Locator checkoutButton;
    private final Locator continueShoppingButton;
    private final Locator continueButton;
    private final Locator finishButton;
    private final Locator completeHeader;


    public CartPage(Page page){
        this.firstName = page.locator("[data-test= 'firstName']");
        this.lastName = page.locator("[data-test= 'lastName']");
        this.postcode = page.locator("[data-test= 'postalCode']");
        this.continueButton = page.locator("[data-test='continue']");
        this.titleHeader = page.locator(".title");
        this.cartItems = page.locator(".cart_item");
        this.checkoutButton = page.locator("[data-test='checkout']");
        this.continueShoppingButton = page.locator("[data-test='continue-shopping']");
        this.finishButton = page.locator("[data-test='finish']");
        this.completeHeader = page.locator("[data-test='complete-header']");
    }

    public boolean isLoaded() {
        titleHeader.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return "Your Cart".equals(titleHeader.innerText());
    }

    public int getCartItemCount() {
        return cartItems.count();
    }

    public void clickCheckout(){
        checkoutButton.click();
    }
    public void clickContinueButton(){
        continueButton.click();
    }

    public void clickContinueShopping(){
        continueShoppingButton.click();
    }

    public void clickFinishButton(){
        finishButton.click();
    }

    public Locator getCompleteHeader(){
        return this.completeHeader;
    }

    public void enterUserDetails(String fName, String lName, String zipCode){
        firstName.fill(fName);
        lastName.fill(lName);
        postcode.fill(zipCode);
    }
}
