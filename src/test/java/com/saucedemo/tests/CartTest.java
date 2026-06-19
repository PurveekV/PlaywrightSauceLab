package com.saucedemo.tests;
import com.saucedemo.listeners.TestListener;
import com.saucedemo.pages.*;
import io.qameta.allure.*;
import io.qameta.allure.internal.shadowed.jackson.databind.ser.Serializers;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.annotations.Listeners;

@Listeners(TestListener.class)


public class CartTest extends BaseTest {

    @Test(description = "A valid user can log in and view cart")
    @Story("Valid Cart Viewing")

    public void validUserCanCheckout() {


        LoginPage loginPage = new LoginPage(manager.page());
        InventoryPage inventoryPage = new InventoryPage(manager.page());
        CartPage cartPage = new CartPage(manager.page());

        loginPage.open(config.baseUrl());
        loginPage.login(config.username(), config.password());
        inventoryPage.addAllToCart();

        manager.page().locator(".shopping_cart_link").click();


        com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat(manager.page()).hasURL("cart.html");
        Assert.assertTrue(cartPage.isLoaded(), "Cart page did not load");
        Assert.assertEquals(cartPage.getCartItemCount(),6,"Expected 6 items in cart");

    }


}
