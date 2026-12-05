document.addEventListener('DOMContentLoaded', function () {
    const rechazoModal = document.getElementById('rechazoModal');
    if (rechazoModal) {
        const id = document.getElementById('rechazoId');
        const descripcion = document.getElementById('rechazoDescripcion');
        const motivo = document.getElementById('rechazoMotivo');
        rechazoModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (!button) {
                return;
            }
            id.value = button.getAttribute('data-id') || '';
            descripcion.textContent = button.getAttribute('data-descripcion') || '';
            motivo.value = '';
        });
    }

    const devolucionModal = document.getElementById('devolucionModal');
    if (devolucionModal) {
        const id = document.getElementById('devolucionId');
        const descripcion = document.getElementById('devolucionDescripcion');
        const observaciones = document.getElementById('devolucionObservaciones');
        devolucionModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            if (!button) {
                return;
            }
            id.value = button.getAttribute('data-id') || '';
            descripcion.textContent = button.getAttribute('data-descripcion') || '';
            observaciones.value = '';
        });
    }
});
