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

function togglePasswordVisibility() {
    const passwordInput = document.getElementById("loginContrasena");
    const visibilityIcon = document.getElementById("icon-visibility");

    if (passwordInput.type === "password") {
        passwordInput.type = "text";
        visibilityIcon.textContent = "visibility_off"; // Cambia el icono a "visibility_off"
    } else {
        passwordInput.type = "password";
        visibilityIcon.textContent = "visibility"; // Cambia el icono a "visibility"
    }
}

document.addEventListener('DOMContentLoaded', () => {

    var tema = getCookie("tema");

    if (tema == "dark") {
        document.getElementById('htmlPage').setAttribute('data-bs-theme', 'dark');
    } else if (tema == "light") {
        document.getElementById('htmlPage').setAttribute('data-bs-theme', 'light');
    }

    // Agrega un event listener al icono para llamar a la función togglePasswordVisibility
    document.getElementById("icon-visibility").addEventListener("click", togglePasswordVisibility);

    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const correo = document.getElementById('loginCorreo').value;
        const contrasena = document.getElementById('loginContrasena').value;

        const response = await fetch('/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ correo, contrasena })
        });

        const data = await response.json();
        if (response.ok) {
            localStorage.setItem('token', data.token);
            if (data.rol === 'admin') {
                window.location.href = '/admin'; // Redirigir a admin.html
            } else if (data.rol === 'regular') {
                window.location.href = '/home'; // Redirigir a home.html
            } else {
                console.warn('Rol de usuario desconocido:', data.rol);
            }
        } else {
            alert(`Error: ${data.message}`);
        }
    });
});