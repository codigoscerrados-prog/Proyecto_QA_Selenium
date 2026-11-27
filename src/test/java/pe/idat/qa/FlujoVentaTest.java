package pe.idat.qa;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import static org.junit.jupiter.api.Assertions.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import pe.idat.qa.pages.*;

/** 14 casos reproducibles: UI, flujo integral y escenarios negativos. */
class FlujoVentaTest {
    private static DemoServer server;
    private WebDriver driver;
    private Header header;
    private RegisterPage registration;
    private LoginPage login;
    private CatalogPage catalog;
    private CartPage cart;
    private CheckoutPage checkout;
    private ConfirmationPage confirmation;

    @BeforeAll
    static void startDemo() throws IOException {
        server = new DemoServer(0); // Puerto libre: no necesita iniciar la tienda manualmente.
        server.start();
    }

    @AfterAll
    static void stopDemo() {
        if (server != null) server.close();
    }

    @BeforeEach
    void setUp() {
        driver = BrowserFactory.create();
        header = new Header(driver);
        registration = new RegisterPage(driver);
        login = new LoginPage(driver);
        catalog = new CatalogPage(driver);
        cart = new CartPage(driver);
        checkout = new CheckoutPage(driver);
        confirmation = new ConfirmationPage(driver);
        driver.get(server.baseUrl());
        assertTrue(catalog.visible(), "La tienda debe abrir en el catálogo");
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        if (driver == null) return;
        try {
            // Una imagen por caso, también si alguna aserción falla.
            String method = testInfo.getTestMethod().map(m -> m.getName()).orElse("caso");
            String browser = System.getProperty("browser", "chrome").toLowerCase();
            Path folder = Path.of("target", "evidencias", browser);
            Files.createDirectories(folder);
            Path file = folder.resolve(method + ".png");
            Files.copy(((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath(),
                       file, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("No se pudo guardar la evidencia: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }

    private String uniqueEmail() {
        return "alumno." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }

    private String registerAndLogin() {
        String email = uniqueEmail();
        header.register();
        registration.submit("Alumno de Prueba", email, "Clave#2026");
        assertEquals("Cuenta creada correctamente. Ahora inicia sesión.", registration.message());
        assertTrue(login.visible());
        login.submitPrefilled("Clave#2026");
        assertTrue(header.welcome().contains("Alumno de Prueba"));
        return email;
    }

    private void startCheckout() {
        header.cart();
        cart.checkout();
        assertTrue(checkout.visible());
    }

    private void validCheckoutData() {
        checkout.shipping("Alumno de Prueba", "Av. Los Alamos 123", "Lima", "999888777");
        checkout.billing("boleta", "12345678");
    }

    @Test @DisplayName("CP-01 Registro correcto")
    void cp01_registroCorrecto() {
        header.register();
        registration.submit("Estudiante QA", uniqueEmail(), "Clave#2026");
        assertEquals("Cuenta creada correctamente. Ahora inicia sesión.", registration.message());
        assertTrue(login.visible());
    }

    @Test @DisplayName("CP-02 Registro con correo inválido")
    void cp02_correoInvalido() {
        header.register();
        registration.submit("Estudiante QA", "correo-sin-arroba", "Clave#2026");
        assertTrue(registration.message().startsWith("Registro inválido"));
        assertTrue(registration.visible());
    }

    @Test @DisplayName("CP-03 Login válido")
    void cp03_loginCorrecto() {
        registerAndLogin();
        assertTrue(header.logoutVisible());
        assertTrue(catalog.visible());
    }

    @Test @DisplayName("CP-04 Login negativo: contraseña incorrecta")
    void cp04_contrasenaIncorrecta() {
        String email = registerAndLogin();
        header.logout();
        login.submit(email, "ClaveIncorrecta");
        assertEquals("Correo o contraseña incorrectos.", login.message());
        assertTrue(login.visible());
        assertFalse(header.logoutVisible(), "No debe quedar una sesión activa");
    }

    @Test @DisplayName("CP-05 Carrito de distintas categorías")
    void cp05_carritoCategorias() {
        registerAndLogin();
        catalog.add("P-01"); // Laptop: 2500
        catalog.add("P-02"); // Mouse: 60
        header.cart();
        assertEquals("S/ 2,560.00", cart.subtotal());
        assertEquals("(2)", header.cartCount());
        assertTrue(cart.items().contains("Laptop"));
        assertTrue(cart.items().contains("Mouse"));
    }

    @Test @DisplayName("CP-06 Límite de stock")
    void cp06_stockExcedido() {
        registerAndLogin();
        for (int i = 0; i < 5; i++) catalog.add("P-01");
        catalog.add("P-01"); // La sexta debe fallar.
        assertEquals("No hay stock suficiente.", catalog.message());
        header.cart();
        assertEquals("S/ 12,500.00", cart.subtotal());
        assertEquals("(5)", header.cartCount());
    }

    @Test @DisplayName("CP-07 Checkout sin sesión")
    void cp07_checkoutSinSesion() {
        catalog.add("P-02");
        header.cart();
        cart.checkout();
        assertTrue(login.visible());
        assertEquals("Debes iniciar sesión para continuar al checkout.", login.message());
    }

    @Test @DisplayName("CP-08 Flujo completo con correo simulado")
    void cp08_compraCompleta() {
        String email = registerAndLogin();
        catalog.add("P-01");
        catalog.add("P-03");
        startCheckout();
        validCheckoutData();
        assertEquals("S/ 2,580.00", checkout.total());
        checkout.payment("aprobado");
        checkout.confirm();
        assertTrue(confirmation.visible());
        assertTrue(confirmation.orderId().matches("N.º de pedido: QA-\\d{4}"));
        assertTrue(confirmation.summary().contains("2,580.00"));
        assertTrue(confirmation.emailPreview().contains(email));
        assertTrue(confirmation.emailPreview().contains("Correo simulado"));
    }

    @Test @DisplayName("CP-09 Pago rechazado")
    void cp09_pagoRechazado() {
        registerAndLogin();
        catalog.add("P-02");
        startCheckout();
        validCheckoutData();
        checkout.payment("rechazado");
        checkout.confirm();
        assertEquals("Pago rechazado por el simulador. No se creó ningún pedido.", checkout.message());
        assertTrue(checkout.visible());
        assertFalse(confirmation.visible());
    }

    @Test @DisplayName("CP-10 Dirección incompleta")
    void cp10_direccionInvalida() {
        registerAndLogin();
        catalog.add("P-02");
        startCheckout();
        validCheckoutData();
        checkout.shipping("Alumno de Prueba", "", "Lima", "999888777");
        checkout.confirm();
        assertTrue(checkout.message().startsWith("Datos de checkout inválidos"));
        assertFalse(confirmation.visible());
    }

    @Test @DisplayName("CP-11 Login negativo: usuario inexistente")
    void cp11_usuarioInexistente() {
        header.login();
        login.submit(uniqueEmail(), "Clave#2026");
        assertEquals("Correo o contraseña incorrectos.", login.message());
        assertTrue(login.visible());
        assertFalse(header.logoutVisible());
    }

    @Test @DisplayName("CP-12 Pago pendiente no confirma pedido")
    void cp12_pagoPendiente() {
        registerAndLogin();
        catalog.add("P-02");
        startCheckout();
        validCheckoutData();
        checkout.payment("pendiente");
        checkout.confirm();
        assertEquals("Pago pendiente. Aún no se confirmó ningún pedido.", checkout.message());
        assertTrue(checkout.visible());
        assertFalse(confirmation.visible());
    }

    @Test @DisplayName("CP-13 Factura con RUC inválido")
    void cp13_rucInvalido() {
        registerAndLogin();
        catalog.add("P-02");
        startCheckout();
        validCheckoutData();
        checkout.billing("factura", "12345678"); // 8 dígitos: se requieren 11 para RUC.
        checkout.confirm();
        assertTrue(checkout.message().startsWith("Datos de checkout inválidos"));
        assertFalse(confirmation.visible());
    }

    @Test @DisplayName("CP-14 Cantidad inválida en carrito")
    void cp14_cantidadInvalida() {
        registerAndLogin();
        catalog.add("P-02");
        header.cart();
        cart.quantity("P-02", "0");
        assertTrue(cart.message().startsWith("Cantidad inválida"));
        assertEquals("1", cart.quantityValue("P-02"),
            "La cantidad inválida no debe reemplazar la cantidad anterior");
        assertEquals("S/ 60.00", cart.subtotal());
        assertEquals("(1)", header.cartCount());
    }
}
