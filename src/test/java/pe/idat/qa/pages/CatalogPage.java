package pe.idat.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CatalogPage extends BasePage {
    public CatalogPage(WebDriver driver) { super(driver); }
    public void add(String productId) {
        wait.until(ExpectedConditions.elementToBeClickable(
            By.cssSelector("button[data-add='" + productId + "']"))).click();
    }
    public String message() { return text("flash-message"); }
    public boolean visible() { return visible("view-products"); }
}
