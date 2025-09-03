package com.automation.web;

import com.automation.pages.LoginPage;
import com.automation.pages.ProductsPage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class SauceDemoTests extends BaseTest {

    @Test
    @DisplayName("Escenario 1: Validar productos disponibles y sus precios")
    public void testProductsAvailableAndPrices() {
        LoginPage loginPage = new LoginPage(driver, wait);
        ProductsPage productsPage = new ProductsPage(driver, wait);

        // Login con usuario válido
        loginPage.login("standard_user", "secret_sauce");

        // Verificar que estamos en la página de productos
        assertTrue(productsPage.isOnProductsPage(), "Debería estar en la página de productos");

        // Verificar que hay productos disponibles
        assertTrue(productsPage.getProductCount() > 0, "Debería haber productos disponibles");

        // Verificar que todos los productos tienen nombres y precios
        List<String> productNames = productsPage.getProductNames();
        List<String> productPrices = productsPage.getProductPrices();

        assertFalse(productNames.isEmpty(), "La lista de productos no debería estar vacía");
        assertEquals(productNames.size(), productPrices.size(), "Cada producto debe tener un precio");

        // Verificar que los precios tienen formato correcto ($X.XX)
        for (String price : productPrices) {
            assertTrue(price.startsWith("$"), "El precio debe empezar con $");
            assertTrue(price.matches("\\$\\d+\\.\\d{2}"), "El precio debe tener formato $X.XX");
        }

        System.out.println("Productos encontrados: " + productsPage.getProductCount());
        System.out.println("Primer precio: " + productPrices.get(0));
    }

    @Test
    @DisplayName("Escenario 2: Ordenamiento de productos por precio (menor a mayor)")
    public void testProductSortingByPriceLowToHigh() {
        LoginPage loginPage = new LoginPage(driver, wait);
        ProductsPage productsPage = new ProductsPage(driver, wait);

        loginPage.login("standard_user", "secret_sauce");
        assertTrue(productsPage.isOnProductsPage());

        // Obtener precios antes del ordenamiento
        List<String> pricesBeforeSort = productsPage.getProductPrices();

        // Ordenar por precio de menor a mayor
        productsPage.sortProducts("lohi");

        // Obtener precios después del ordenamiento
        List<String> pricesAfterSort = productsPage.getProductPrices();

        // Verificar que el ordenamiento cambió los precios
        assertNotEquals(pricesBeforeSort, pricesAfterSort, "Los precios deberían estar reordenados");

        // Verificar que están ordenados correctamente (menor a mayor)
        for (int i = 0; i < pricesAfterSort.size() - 1; i++) {
            double price1 = Double.parseDouble(pricesAfterSort.get(i).replace("$", ""));
            double price2 = Double.parseDouble(pricesAfterSort.get(i + 1).replace("$", ""));
            assertTrue(price1 <= price2, "Los precios deben estar ordenados de menor a mayor");
        }

        System.out.println("Precios ordenados correctamente de menor a mayor");
        System.out.println("Precio más bajo: " + pricesAfterSort.get(0));
        System.out.println("Precio más alto: " + pricesAfterSort.get(pricesAfterSort.size() - 1));
    }

    @Test
    @DisplayName("Escenario 3: Agregar múltiples productos al carrito y verificar total")
    public void testAddMultipleProductsToCart() {
        LoginPage loginPage = new LoginPage(driver, wait);
        ProductsPage productsPage = new ProductsPage(driver, wait);

        loginPage.login("standard_user", "secret_sauce");
        assertTrue(productsPage.isOnProductsPage());

        // Agregar productos específicos al carrito
        productsPage.addProductToCartByName("Sauce Labs Backpack");
        productsPage.addProductToCartByName("Sauce Labs Bike Light");
        productsPage.addProductToCartByName("Sauce Labs Bolt T-Shirt");

        // Verificar que el badge del carrito muestra la cantidad correcta
        int itemCount = productsPage.getCartItemCount();
        assertEquals(3, itemCount, "El carrito debería tener 3 items");

        // Ir al carrito para verificar
        productsPage.clickCart();

        // Verificar que estamos en la página del carrito
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("cart"), "Deberíamos estar en la página del carrito");

        // Verificar que hay 3 items en el carrito
        List<WebElement> cartItems = driver.findElements(By.className("cart_item"));
        assertEquals(3, cartItems.size(), "Debería haber 3 items en el carrito");

        System.out.println("Items agregados al carrito: " + itemCount);
        System.out.println("Items visibles en carrito: " + cartItems.size());
    }

    @Test
    @DisplayName("Escenario 4: Verificar información detallada de producto")
    public void testProductDetailPage() {
        LoginPage loginPage = new LoginPage(driver, wait);
        ProductsPage productsPage = new ProductsPage(driver, wait);

        loginPage.login("standard_user", "secret_sauce");
        assertTrue(productsPage.isOnProductsPage());

        // Obtener información del primer producto
        List<String> productNames = productsPage.getProductNames();
        String expectedProductName = productNames.get(0);

        // Hacer clic en el primer producto para ver detalles
        WebElement firstProductLink = driver.findElement(By.cssSelector(".inventory_item_name"));
        firstProductLink.click();

        // Verificar que estamos en la página de detalles
        String currentUrl = driver.getCurrentUrl();
        assertTrue(currentUrl.contains("inventory-item"), "Deberíamos estar en la página de detalles del producto");

        // Verificar elementos de la página de detalles
        WebElement productName = driver.findElement(By.cssSelector(".inventory_details_name"));
        WebElement productDescription = driver.findElement(By.cssSelector(".inventory_details_desc"));
        WebElement productPrice = driver.findElement(By.cssSelector(".inventory_details_price"));
        WebElement productImage = driver.findElement(By.cssSelector(".inventory_details_img"));

        assertNotNull(productName.getText(), "El nombre del producto no debe estar vacío");
        assertNotNull(productDescription.getText(), "La descripción no debe estar vacía");
        assertTrue(productPrice.getText().startsWith("$"), "El precio debe empezar con $");
        assertTrue(productImage.isDisplayed(), "La imagen debe estar visible");

        System.out.println("Producto: " + productName.getText());
        System.out.println("Precio: " + productPrice.getText());
        System.out.println("Descripción: " + productDescription.getText());
    }

    @Test
    @DisplayName("Escenario 5: Proceso completo de checkout hasta información personal")
    public void testCheckoutProcess() {
        LoginPage loginPage = new LoginPage(driver, wait);
        ProductsPage productsPage = new ProductsPage(driver, wait);

        loginPage.login("standard_user", "secret_sauce");
        assertTrue(productsPage.isOnProductsPage());

        // Agregar producto al carrito
        productsPage.addProductToCartByName("Sauce Labs Backpack");
        assertEquals(1, productsPage.getCartItemCount(), "Debe haber 1 item en el carrito");

        // Ir al carrito
        productsPage.clickCart();
        assertTrue(driver.getCurrentUrl().contains("cart"), "Debe estar en el carrito");

        // Hacer clic en checkout
        WebElement checkoutButton = driver.findElement(By.id("checkout"));
        checkoutButton.click();

        // Verificar que estamos en la página de información del checkout
        assertTrue(driver.getCurrentUrl().contains("checkout-step-one"),
                "Debe estar en la página de información del checkout");

        // Llenar información personal
        driver.findElement(By.id("first-name")).sendKeys("Juan");
        driver.findElement(By.id("last-name")).sendKeys("Perez");
        driver.findElement(By.id("postal-code")).sendKeys("12345");

        // Continuar
        driver.findElement(By.id("continue")).click();

        // Verificar que llegamos a la página de overview
        assertTrue(driver.getCurrentUrl().contains("checkout-step-two"),
                "Debe estar en la página de resumen del checkout");

        // Verificar elementos del resumen
        WebElement itemTotal = driver.findElement(By.className("summary_subtotal_label"));
        WebElement tax = driver.findElement(By.className("summary_tax_label"));
        WebElement total = driver.findElement(By.className("summary_total_label"));

        assertTrue(itemTotal.getText().contains("$"), "El subtotal debe mostrar precio");
        assertTrue(tax.getText().contains("$"), "El tax debe mostrar precio");
        assertTrue(total.getText().contains("$"), "El total debe mostrar precio");

        System.out.println("Checkout completado hasta el resumen");
        System.out.println("Subtotal: " + itemTotal.getText());
        System.out.println("Total: " + total.getText());
    }
}