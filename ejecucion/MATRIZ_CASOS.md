# Matriz de 14 pruebas automatizadas

| ID | Etapa | Escenario | Validación principal | Técnica |
|---|---|---|---|---|
| CP-01 | Registro | Usuario válido | Cuenta creada y login visible | Equivalencia válida |
| CP-02 | Registro | Email sin @ | Mensaje de registro inválido | Equivalencia inválida |
| CP-03 | Login | Credenciales válidas | Sesión activa | Caja negra |
| CP-04 | Login | Contraseña incorrecta | Mensaje exacto y sesión bloqueada | Equivalencia inválida |
| CP-05 | Carrito | Laptop y mouse | Subtotal S/ 2560, dos artículos | Caso de uso |
| CP-06 | Stock | Seis laptops con stock cinco | Sexta rechazada, total sin alterarse | Valor límite |
| CP-07 | Checkout | Sin sesión | Solicita login | Transición de estado |
| CP-08 | End-to-end | Compra aprobada | Pedido, monto y correo simulado | Caso de uso |
| CP-09 | Pago | Rechazado | Sin confirmación de pedido | Tabla de decisión |
| CP-10 | Envío | Dirección vacía | Mensaje y sin pedido | Equivalencia inválida |
| CP-11 | Login | Usuario no registrado | Mensaje exacto y sesión bloqueada | Equivalencia inválida |
| CP-12 | Pago | Pendiente | Mensaje y sin pedido confirmado | Tabla de decisión |
| CP-13 | Facturación | RUC con 8 dígitos | Validación de datos de checkout | Valor límite/clase inválida |
| CP-14 | Carrito | Cantidad cero | Se conserva la cantidad anterior | Valor límite |

Las 14 pruebas cubren el flujo exigido para la EFP. Son un subconjunto automatizado de la propuesta de diseño del Bloque I, no sus 55 casos completos.
Cada test usa un navegador nuevo y datos ficticios. No hay pagos, emails ni persistencia real.
