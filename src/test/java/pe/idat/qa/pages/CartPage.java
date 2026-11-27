package pe.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CartPage extends BasePage {
    public CartPage(WebDriver driver) { super(driver); }
    public String subtotal() { return text("cart-subtotal"); }
    public String items() { return text("cart-items"); }
    public void checkout() { click("go-checkout"); }
    public String message() { return text("flash-message"); }

    /**
     * Cambia la cantidad como un usuario real. No usar WebElement.clear():
     * en esta tienda, el evento change repinta el carrito y desconecta el input.
     * Actions envía Tab sin reutilizar la referencia al elemento ya sustituido.
     */
    public void quantity(String productId, String value) {
        By selector = By.cssSelector("input[data-qty='" + productId + "']");
        WebElement original = wait.until(ExpectedConditions.elementToBeClickable(selector));
        new Actions(driver)
            .click(original)
            .keyDown(Keys.CONTROL).sendKeys("a").keyUp(Keys.CONTROL)
            .sendKeys(value)
            .sendKeys(Keys.TAB) // El change se dispara al perder el foco.
            .perform();
        // La aplicación reconstruye el HTML del carrito, tanto en éxito como en error.
        wait.until(ExpectedConditions.stalenessOf(original));
    }

    /** Se busca el nuevo input, nunca el WebElement anterior al repintado. */
    public String quantityValue(String productId) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("input[data-qty='" + productId + "']"))).getAttribute("value");
    }
}
