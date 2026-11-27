package pe.idat.qa.pages;

import org.openqa.selenium.WebDriver;

public final class CheckoutPage extends BasePage {
    public CheckoutPage(WebDriver driver) { super(driver); }
    public void shipping(String name, String address, String city, String phone) {
        fill("ship-name", name);
        fill("ship-address", address);
        fill("ship-city", city);
        fill("ship-phone", phone);
    }
    public void billing(String type, String document) {
        select("bill-type", type);
        fill("bill-document", document);
    }
    public void payment(String value) { select("payment-method", value); }
    public void confirm() { click("confirm-order"); }
    public String message() { return text("flash-message"); }
    public boolean visible() { return visible("view-checkout"); }
    public String total() { return text("checkout-total"); }
}
