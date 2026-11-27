# Corrección del error CP-14 en Apache NetBeans

**Síntoma:** `StaleElementReferenceException` en `CartPage.quantity()`, al invocar `sendKeys()`.

**Causa:** El archivo `app.js` registra un `change` sobre `#cart-items`. Al validar la cantidad,
`changeQuantity()` llama `renderCart()`, que reemplaza el campo `input[data-qty=...]`.
`WebElement.clear()` produce un cambio prematuro, por lo que `sendKeys()` utiliza un elemento
que ya no está conectado al DOM.

**Solución:** En `CartPage.quantity()` se usa Selenium `Actions`: clic, Ctrl+A, introducir
la cantidad y Tab. La secuencia no vuelve a usar el elemento original después de
desencadenar `change`. Se espera a `stalenessOf(original)` antes de seguir.

**Aserciones en `cp14_cantidadInvalida`:**
- El mensaje comienza con `Cantidad inválida`.
- La cantidad que aparece después del redibujado es `1` (valor anterior).
- El subtotal continúa en `S/ 60.00`.
- El contador de carrito continúa en `(1)`.

**Validación pendiente:** Ejecutar realmente 14/14 en Google Chrome y Microsoft Edge
en Apache NetBeans. No afirmar que se validó un navegador que todavía no se ejecutó.
