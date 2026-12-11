**1. Contexto y objetivo**
El catálogo propio de Open Aleph tiene ejemplares físicos, con un código de barras y una ubicación en la estantería. Un lector puede pedir prestado un ejemplar por un tiempo y devolverlo. Hoy los ejemplares existen en el modelo pero no hay forma de saber si están en la estantería o en la casa de alguien, ni qué deberían hacer los ejemplares cuyo plazo se venció. Esta regla define el préstamo, la devolución y el vencimiento de un ejemplar.

**2. Definiciones**
Préstamo: El hecho de que un ejemplar sea entregado a una persona hasta una fecha determinada. Un préstamo vigente es el que todavía no fue devuelto.

Ejemplar disponible: Un ejemplar que no está en préstamo y que no fue destruido. Es el único estado en el que puede entregarse.

Ejemplar prestado: Un ejemplar que está en la mano de una persona y todavía no fue devuelto.

Ejemplar vencido: Un ejemplar que sigue en la mano de una persona pero cuya fecha de vencimiento ya pasó. Es un préstamo vigente que llegó tarde, no un estado aparte.

Devolución: El momento en que un ejemplar vuelve a la biblioteca. Marca el préstamo como cerrado y libera el ejemplar.

**3. Comportamiento esperado**
El sistema permite registrar un préstamo de un ejemplar a un usuario con rol de lector, indicando desde cuándo se entrega y hasta cuándo. Mientras el préstamo esté vigente, el ejemplar no puede prestarse de nuevo y figura como prestado. Cuando el lector devuelve el ejemplar, se registra la devolución con su fecha, el préstamo queda cerrado y el ejemplar vuelve a estar disponible para el préstamo.

El estado del ejemplar no se guarda por separado: se deduce de si tiene un préstamo vigente y de si ese préstamo ya venció. Un ejemplar con un préstamo vigente y vencido figura como vencido, y sigue sin poder prestarse hasta que se registre la devolución.

El usuario que recibe el préstamo es un usuario del portal, con su autenticación y sus roles. Un usuario que ya tiene un préstamo vigente de un mismo ejemplar no puede recibirlo otra vez.

**4. Casos borde**
Devolución después del vencimiento: Un ejemplar devuelto con posterioridad a su fecha de vencimiento cierra el préstamo de todas formas y vuelve a estar disponible. El préstamo queda registrado como devuelto tarde, para poder consultar después cuánto tiempo estuvo fuera de la biblioteca.

Devolución de un ejemplar que ya fue devuelto: Registrar una devolución sobre un préstamo que ya estaba cerrado no modifica nada y no genera un error. Devolver dos veces el mismo ejemplar no deja el estado del ejemplar en un estado inconsistente.

Préstamo de un ejemplar destruido: No se puede prête. Un ejemplar destruido no puede volver a estar disponible ni prestarse, aunque se le registre una devolución.

Préstamo con fecha de vencimiento anterior a la de entrega: No se puede registrar. Un préstamo siempre vence después de entregarse.

Ejemplar prestado a un usuario que ya no existe: El préstamo se conserva y sigue bloquear el ejemplar. El historial de préstamos no depende de que el usuario siga existiendo.

**5. Criterios de aceptación**
Al registrar un préstamo de un ejemplar disponible, el ejemplar queda prestado y no puede prestarse de nuevo mientras el préstamo siga vigente.

Al registrar la devolución de un préstamo, el préstamo queda cerrado y el ejemplar vuelve a estar disponible.

Un préstamo cuya fecha de vencimiento ya pasó sigue bloqueando el ejemplar hasta que se registre la devolución.

Registrar dos veces la devolución del mismo préstamo deja el préstamo cerrado y el ejemplar disponible, sin duplicar el registro de devolución.

No se puede registrar un préstamo sobre un ejemplar que ya tiene un préstamo vigente, ni sobre un ejemplar destruido.

**6. Fuera del alcance**
Notificar al lector que su préstamo se venció, y la forma en que se le avisa.

Reservas de un ejemplar que está prestado: No hay lista de espera ni se guarda quién lo pidió primero.

Histórico de cuántas veces se prestó un ejemplar y métricas de rotación de la biblioteca.

**Referencias**
Entidades: `Ejemplar`, `Prestamo`, `Obra`, `Edicion`
Roles: `ROLE_USER` (lector), `ROLE_ADMIN` (bibliotecario)
ADR 001 — dónde vive el negocio
