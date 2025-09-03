package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.ArrayList;

public class ProductsPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Selectores
    private By pageTitle = By.className("title");
    private By cartBadge = By.className("shopping_cart_badge");
    private By cartIcon = By.className("shopping_cart_link");
    private By sortDropdown = By.className("product_sort_container");
    private By inventoryItems = By.cssSelector(".inventory_item");
    private By productNames = By.cssSelector(".inventory_item_name");
    private By productPrices = By.cssSelector(".inventory_item_price");
    private By addToCartButtons = By.cssSelector("[data-test^='add-to-cart']");

    public ProductsPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public boolean isOnProductsPage() {
        WebElement title = wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle));
        return title.getText().equals("Products");
    }

    public void sortProducts(String sortOption) {
        WebElement dropdown = driver.findElement(sortDropdown);
        Select select = new Select(dropdown);
        select.selectByValue(sortOption);
        // Esperar un poco para que se reordenen
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void addProductToCartByName(String productName) {
        List<WebElement> names = driver.findElements(productNames);
        List<WebElement> buttons = driver.findElements(addToCartButtons);

        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).getText().equals(productName)) {
                buttons.get(i).click();
                break;
            }
        }
    }

    public int getCartItemCount() {
        try {
            WebElement badge = wait.until(ExpectedConditions.visibilityOfElementLocated(cartBadge));
            return Integer.parseInt(badge.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public void clickCart() {
        driver.findElement(cartIcon).click();
    }

    public List<String> getProductNames() {
        List<WebElement> elements = driver.findElements(productNames);
        List<String> names = new ArrayList<>();
        for (WebElement element : elements) {
            names.add(element.getText());
        }
        return names;
    }

    public List<String> getProductPrices() {
        List<WebElement> elements = driver.findElements(productPrices);
        List<String> prices = new ArrayList<>();
        for (WebElement element : elements) {
            prices.add(element.getText());
        }
        return prices;
    }

    public int getProductCount() {
        return driver.findElements(inventoryItems).size();
    }
}