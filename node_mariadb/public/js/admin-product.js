function getCookie(nombre) {
    const nombreCookie = nombre + "=";
    const cookies = document.cookie.split(';');
    for (let i = 0; i < cookies.length; i++) {
        let cookie = cookies[i];
        while (cookie.charAt(0) == ' ') {
            cookie = cookie.substring(1);
        }
        if (cookie.indexOf(nombreCookie) == 0) {
            return cookie.substring(nombreCookie.length, cookie.length);
        }
    }
    return "";
}

async function getProductInfo(productID) {
    const token = localStorage.getItem('token');

    try {
        const response = await fetch(`/products/${productID}`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            }
        });

        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);

        const data = await response.json();
        if (response.ok) {
            console.log('Producto recuperado de la BD');
        } else {
            alert(`Error: ${data.message}`);
        }

        return data;
    } catch (error) {
        alert(`Error: ${error.message}`);
    }
}

async function showProductInfo(productID) {
    console.log("showProductInfo funciona: ", productID);
    // Obtener datos del usuario
    const product = await getProductInfo(productID);
    const formFields = document.getElementById('edit-product-form-fields');

    if (product) {
        // Extraer los datos del usuario
        const nombre = product.nombre;
        const marca = product.marca;
        const cantidad = product.cantidad;
        const unidad_medida = product.unidad_medida;
        const detalles = product.detalles;
        const activo = product.activo;

        // Generar los campos del formulario dinámicamente
        formFields.innerHTML = `
            <input type="hidden" name="id" value="${productID}">
            <label>Nombre: <input type="text" name="nombre" value="${nombre}"></label><br>
            <label>Marca: <input type="text" name="marca" value="${marca}"></label><br>
            <label>Cantidad: <input type="text" name="cantidad" value="${cantidad}"></label><br>
            <label>Unidad de medida: <input type="text" name="unidad_medida" value="${unidad_medida}"></label><br>
            <label>Detalles: <input type="text" name="detalles" value="${detalles}"></label><br>
            <label>Activo: <input type="checkbox" name="activo" ${activo ? 'checked' : ''}></label><br>
        `;
    } else {
        formFields.innerHTML = "<p>Product not found.</p>";
    }
}

document.addEventListener('DOMContentLoaded', async () => {
    var productID = getCookie("productID");
    showProductInfo(productID);

    // Evento para enviar el formulario de edición
    document.getElementById('edit-product-form').addEventListener('submit', async function (event) {
        event.preventDefault();

        const formData = new FormData(this);
        const productData = {};

        for (const [key, value] of formData.entries()) {
            productData[key] = value;
        }

        const productId = productData.id;
        const token = localStorage.getItem('token');

        try {
            const response = await fetch(`/editProduct/${productId}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ productData })
            })
                .then(response => {
                    if (!response.ok) {
                        throw new Error(`HTTP error! status: ${response.status}`);
                    }
                    return response.json();
                })
                .then(data => {
                    console.log('Success:', data);
                    const successModal = document.getElementById('success-modal');
                    const overlay = document.getElementById('modal-overlay');
                    const closeButton = document.getElementById('close-modal');

                    successModal.classList.add('show');
                    overlay.classList.add('show');

                    closeButton.addEventListener('click', () => {
                        successModal.classList.remove('show');
                        overlay.classList.remove('show');
                    });
                    setTimeout(() => successMessage.style.display = 'none', 3000);
                    setTimeout(() => window.location.href = '/admin', 3000);


                })
                .catch(error => {
                    console.error('Error:', error);
                    // Handle errors appropriately, e.g., display an error message
                });;
        } catch (error) {
            alert(`Error: ${error.message}`);
        }
    });

    /*const cancelButtons = document.querySelectorAll('.btn-cancel');
    const acceptButtons = document.querySelectorAll('.btn-accept');

    //Evento para ocultar ventanas modales y resetear valores al pulsar Cancelar
    cancelButtons.forEach(button => {
        button.addEventListener('click', function () {
            const targetId = this.getAttribute('data-target');
            document.getElementById(targetId).style.display = 'none';
            const form = document.getElementById(targetId).querySelector('form');
            if (form) {
                form.reset();
                resetFilas();
            }
        });
    });

    //Evento para ocultar ventanas modales y resetear valores al pulsar Aceptar
    acceptButtons.forEach(button => {
        button.addEventListener('click', function () {
            const targetId = this.getAttribute('data-target');
            document.getElementById(targetId).style.display = 'none';
            const form = document.getElementById(targetId).querySelector('form');
            if (form) {
                //form.reset();
                //resetFilas();
                //window.location.reload();
            }
        });
    });*/
});