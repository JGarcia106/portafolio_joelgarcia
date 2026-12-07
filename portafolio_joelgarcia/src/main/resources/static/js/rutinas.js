// Funcion para hacer un preview de una imagen
function mostrarImagen(input) {

    if (input.files && input.files[0]) {

        const imagen = input.files[0];
        const maximo = 512 * 1024;
        const preview = document.getElementById('blah');

        if (imagen.size <= maximo) {

            const lector = new FileReader();

            lector.onload = function (e) {

                if (preview) {
                    preview.src = e.target.result;
                    preview.style.height = '200px';
                    preview.style.display = 'block';
                }
            };

            lector.readAsDataURL(imagen);

        } else {

            alert("La imagen seleccionada es muy grande... no debe superar los 512 Kb!");

            input.value = "";

            if (preview) {
                preview.removeAttribute('src');
                preview.style.display = 'none';
            }
        }
    }
}


// Para insertar informacion en el modal segun el registro
document.addEventListener('DOMContentLoaded', function () {

    const confirmModal = document.getElementById('confirmModal');

    if (confirmModal) {

        confirmModal.addEventListener('show.bs.modal', function (event) {

            const button = event.relatedTarget;

            const modalId = document.getElementById('modalId');

            const modalDescripcion =
                    document.getElementById('modalDescripcion');

            if (button && modalId && modalDescripcion) {

                modalId.value =
                        button.getAttribute('data-bs-id');

                modalDescripcion.textContent =
                        button.getAttribute('data-bs-descripcion');
            }
        });
    }

    // Para quitar Toast despues de 4 segundos
    setTimeout(function () {

        document.querySelectorAll('.toast').forEach(function (toast) {

            toast.classList.remove('show');

        });

    }, 4000);
});


// Para agregar productos al carrito
function addCart(formulario) {

    const url = formulario.action;

    const datos = new URLSearchParams(
            new FormData(formulario)
    );

    const csrfToken =
            document.querySelector('meta[name="_csrf"]');

    const csrfHeader =
            document.querySelector('meta[name="_csrf_header"]');

    const headers = {
        'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
    };

    if (csrfToken && csrfHeader) {

        headers[csrfHeader.content] = csrfToken.content;
    }

    const boton =
            formulario.querySelector('button[type="submit"]');

    if (boton) {

        boton.disabled = true;
    }

    fetch(url, {

        method: 'POST',
        headers: headers,
        body: datos,
        credentials: 'same-origin'

    })

    .then(function (respuesta) {

        if (respuesta.redirected) {

            window.location.href = respuesta.url;

            return null;
        }

        if (respuesta.status === 403) {

            throw new Error(
                    'No tiene permisos para realizar esta accion.'
            );
        }

        if (!respuesta.ok) {

            throw new Error(
                    'No se pudo agregar el producto al carrito.'
            );
        }

        return respuesta.text();

    })

    .then(function (html) {

        if (html === null) {
            return;
        }

        const carrito = document.getElementById('verCarrito');

        if (carrito) {

            carrito.innerHTML = html;
        }

    })

    .catch(function (error) {

        console.error(
                'Error al agregar al carrito:', error
        );

        alert(error.message);

    })

    .finally(function () {

        if (boton) {

            boton.disabled = false;
        }

    });

    return false;
}