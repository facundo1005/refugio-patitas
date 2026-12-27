/*
 * Pide confirmación antes de enviar formularios con acciones irreversibles
 * (eliminar, aprobar, rechazar). Se usa un archivo externo en lugar de
 * onclick="..." porque la política CSP de la aplicación bloquea el JavaScript inline.
 */
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('form.js-confirmar').forEach(function (form) {
        form.addEventListener('submit', function (evento) {
            var mensaje = form.getAttribute('data-confirmar') || '¿Confirma la operación?';
            if (!window.confirm(mensaje)) {
                evento.preventDefault();
            }
        });
    });
});
