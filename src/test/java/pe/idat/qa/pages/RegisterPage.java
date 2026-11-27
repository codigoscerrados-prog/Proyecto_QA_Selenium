package pe.idat.qa.pages;

import org.openqa.selenium.WebDriver;

public final class RegisterPage extends BasePage {
    public RegisterPage(WebDriver driver) { super(driver); }
    public void submit(String name, String email, String password) {
        fill("register-name", name);
        fill("register-email", email);
        fill("register-password", password);
        click("register-submit");
    }
    public String message() { return text("flash-message"); }
    public boolean visible() { return visible("view-register"); }
}
