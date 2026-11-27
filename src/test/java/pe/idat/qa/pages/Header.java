package pe.idat.qa.pages;

import org.openqa.selenium.WebDriver;

/** Navegación reutilizable de la tienda. */
public final class Header extends BasePage {
    public Header(WebDriver driver) { super(driver); }
    public void register() { click("nav-register"); }
    public void login() { click("nav-login"); }
    public void logout() { click("nav-logout"); }
    public void products() { click("nav-products"); }
    public void cart() { click("nav-cart"); }
    public String cartCount() { return text("cart-count"); }
    public String welcome() { return text("welcome"); }
    public boolean logoutVisible() { return visible("nav-logout"); }
}
