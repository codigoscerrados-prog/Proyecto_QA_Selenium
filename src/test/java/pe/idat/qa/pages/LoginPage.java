package pe.idat.qa.pages;

import org.openqa.selenium.WebDriver;

public final class LoginPage extends BasePage {
    public LoginPage(WebDriver driver) { super(driver); }
    public void submit(String email, String password) {
        fill("login-email", email);
        fill("login-password", password);
        click("login-submit");
    }
    /** Usado después del registro, que ya precarga automáticamente el correo. */
    public void submitPrefilled(String password) {
        fill("login-password", password);
        click("login-submit");
    }
    public String message() { return text("flash-message"); }
    public boolean visible() { return visible("view-login"); }
}
