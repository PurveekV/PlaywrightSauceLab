package com.saucedemo.tests;

import com.saucedemo.listeners.TestListener;
import com.saucedemo.pages.*;
import io.qameta.allure.*;
import io.qameta.allure.internal.shadowed.jackson.databind.ser.Serializers;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.annotations.Listeners;

@Listeners(TestListener.class)


public class CheckoutTest extends BaseTest {

    @Test(description = "A valid user can log in and checkout")
    @Story("Valid Checkout")

    public void validUserCanCheckout() {


        LoginPage loginPage = new LoginPage(manager.page());
        InventoryPage inventoryPage = new InventoryPage(manager.page());
        CartPage cartPage = new CartPage(manager.page());

        loginPage.open(config.baseUrl());
        loginPage.login(config.username(), config.password());
        inventoryPage.addAllToCart();

        manager.page().locator(".shopping_cart_link").click();
        cartPage.clickCheckout();

        cartPage.enterUserDetails(config.firstName(), config.lastName(), config.postcode());
        cartPage.clickContinueButton();

        String currentURl = manager.page().url();
        System.out.println(currentURl);

        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(manager.page()).hasURL(config.baseUrl()+"checkout-step-two.html");
        Assert.assertEquals(currentURl,config.baseUrl()+"checkout-step-two.html");

        cartPage.clickFinishButton();
        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(cartPage.getCompleteHeader()).hasText("Thank you for your order!");





    }


}
