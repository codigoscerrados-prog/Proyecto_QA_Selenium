package pe.idat.qa;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

/** Crea un navegador real. Selenium Manager gestiona el driver automáticamente. */
final class BrowserFactory {
    private BrowserFactory() { }

    static WebDriver create() {
        String browser = System.getProperty("browser", "chrome").trim().toLowerCase();
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--window-size=1365,900");
                if (headless) options.addArguments("--headless=new");
                return new ChromeDriver(options);
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.addArguments("--window-size=1365,900");
                if (headless) options.addArguments("--headless=new");
                return new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Navegador no soportado: " + browser + ". Usa chrome o edge.");
        }
    }
}
