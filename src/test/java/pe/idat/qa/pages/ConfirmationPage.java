package pe.idat.qa.pages;

import org.openqa.selenium.WebDriver;

public final class ConfirmationPage extends BasePage {
    public ConfirmationPage(WebDriver driver) { super(driver); }
    public boolean visible() { return visible("view-confirmation"); }
    public String orderId() { return text("order-id"); }
    public String summary() { return text("order-summary"); }
    public String emailPreview() { return text("email-body"); }
}
